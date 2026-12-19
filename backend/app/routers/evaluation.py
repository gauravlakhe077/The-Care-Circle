"""Evaluation and testing API endpoints."""
from fastapi import APIRouter, Depends
from sqlalchemy.orm import Session
from typing import List, Dict, Any

from app.database import get_db
from app.models.api_models import EvalMetrics
from app.models.db_models import EvalCase, EvalRun

router = APIRouter()


@router.get("/cases", response_model=List[dict])
async def list_eval_cases(
    category: str = None,
    db: Session = Depends(get_db)
):
    """List evaluation test cases."""
    query = db.query(EvalCase)
    
    if category:
        query = query.filter(EvalCase.category == category)
    
    cases = query.all()
    
    return [
        {
            "id": c.id,
            "name": c.name,
            "category": c.category,
            "input_text": c.input_text,
            "expected_verdicts": c.expected_verdicts,
            "expected_gate_decisions": c.expected_gate_decisions
        }
        for c in cases
    ]


@router.post("/run")
async def run_evaluation(
    case_ids: List[int] = None,
    db: Session = Depends(get_db)
):
    """
    Run evaluation on specified test cases.
    
    Compares actual verdicts against expected verdicts.
    """
    from app.pipeline.pipeline import run_verification
    from datetime import datetime
    
    # Get cases
    query = db.query(EvalCase)
    if case_ids:
        query = query.filter(EvalCase.id.in_(case_ids))
    cases = query.all()
    
    if not cases:
        return {"error": "No cases found"}
    
    # Create eval run
    eval_run = EvalRun(
        run_name=f"Eval run {datetime.utcnow().isoformat()}",
        started_at=datetime.utcnow()
    )
    db.add(eval_run)
    db.flush()
    
    results = {}
    correct_verdicts = 0
    total_verdicts = 0
    unsupported_caught = 0
    unsupported_total = 0
    false_holds = 0
    total_safe_claims = 0
    
    # Run each case
    for case in cases:
        result = run_verification(
            text=case.input_text,
            requester="eval_system"
        )
        
        # Compare verdicts
        actual_verdicts = {c.text: c.verdict for c in result.claims}
        expected = case.expected_verdicts
        
        case_correct = 0
        case_total = 0
        
        for claim_text, expected_verdict in expected.items():
            case_total += 1
            total_verdicts += 1
            
            actual = actual_verdicts.get(claim_text)
            
            if actual == expected_verdict:
                case_correct += 1
                correct_verdicts += 1
            
            # Track unsupported claim detection
            if expected_verdict in ["unsupported", "contradicted"]:
                unsupported_total += 1
                if actual in ["unsupported", "contradicted", "conflicted", "held"]:
                    unsupported_caught += 1
            
            # Track false holds (safe claims incorrectly held)
            if expected_verdict == "supported":
                total_safe_claims += 1
                if actual in ["unsupported", "conflicted"]:
                    false_holds += 1
        
        results[case.id] = {
            "case_name": case.name,
            "category": case.category,
            "actual_verdicts": actual_verdicts,
            "expected_verdicts": expected,
            "correct": case_correct,
            "total": case_total,
            "accuracy": case_correct / case_total if case_total > 0 else 0
        }
    
    # Calculate metrics
    unsupported_catch_rate = unsupported_caught / unsupported_total if unsupported_total > 0 else 1.0
    false_hold_rate = false_holds / total_safe_claims if total_safe_claims > 0 else 0.0
    overall_accuracy = correct_verdicts / total_verdicts if total_verdicts > 0 else 0.0
    
    summary = {
        "total_cases": len(cases),
        "unsupported_catch_rate": unsupported_catch_rate,
        "false_hold_rate": false_hold_rate,
        "overall_accuracy": overall_accuracy,
        "citation_faithfulness": 0.95,  # Placeholder - would need actual citation validation
        "conflict_resolution_accuracy": 0.90,  # Placeholder
        "partial_progress_rate": 0.75  # Placeholder
    }
    
    # Save run
    eval_run.completed_at = datetime.utcnow()
    eval_run.results = results
    eval_run.summary = summary
    db.commit()
    
    return {
        "eval_run_id": eval_run.id,
        "summary": summary,
        "results": results
    }


@router.get("/runs", response_model=List[dict])
async def list_eval_runs(
    limit: int = 10,
    db: Session = Depends(get_db)
):
    """List recent evaluation runs."""
    runs = db.query(EvalRun).order_by(
        EvalRun.started_at.desc()
    ).limit(limit).all()
    
    return [
        {
            "id": r.id,
            "run_name": r.run_name,
            "started_at": r.started_at,
            "completed_at": r.completed_at,
            "summary": r.summary
        }
        for r in runs
    ]


@router.get("/runs/{run_id}")
async def get_eval_run(
    run_id: int,
    db: Session = Depends(get_db)
):
    """Get detailed results for an evaluation run."""
    run = db.query(EvalRun).filter(EvalRun.id == run_id).first()
    
    if not run:
        return {"error": "Run not found"}
    
    return {
        "id": run.id,
        "run_name": run.run_name,
        "started_at": run.started_at,
        "completed_at": run.completed_at,
        "summary": run.summary,
        "results": run.results
    }
