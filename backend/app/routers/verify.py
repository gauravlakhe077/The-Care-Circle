"""Verification API endpoints."""
from fastapi import APIRouter, Depends, WebSocket, WebSocketDisconnect
from sqlalchemy.orm import Session
from typing import Dict, Any
import json

from app.database import get_db
from app.models.api_models import VerifyRequest, VerificationResult, ClaimResponse
from app.models.db_models import Claim, Passage, EvidenceLink, AuditLog
from app.pipeline.pipeline import run_verification

router = APIRouter()


@router.post("/", response_model=VerificationResult)
async def verify_text(
    request: VerifyRequest,
    db: Session = Depends(get_db)
):
    """
    Verify claims in text against evidence.
    
    Returns verification results with claims, verdicts, and corrected answer.
    """
    # Run pipeline
    result = run_verification(
        text=request.text,
        requester=request.requester
    )
    
    # Save claims and evidence to database
    saved_claims = []
    for claim_data in result.claims:
        # Create claim
        claim = Claim(
            verification_id=result.verification_id,
            text=claim_data.text,
            is_consequential=claim_data.is_consequential,
            scope=claim_data.scope,
            verdict=claim_data.verdict,
            confidence=claim_data.confidence
        )
        db.add(claim)
        db.flush()  # Get claim.id
        
        # Create evidence links
        for evidence in claim_data.evidence:
            link = EvidenceLink(
                claim_id=claim.id,
                passage_id=evidence["passage_id"],
                relation=evidence["relation"],
                score=evidence.get("confidence", 0.0),
                reasoning=evidence.get("reasoning")
            )
            db.add(link)
        
        saved_claims.append(claim)
    
    # Audit log
    audit = AuditLog(
        actor=f"user:{request.requester}",
        action="verification_completed",
        entity_type="verification",
        details={
            "verification_id": result.verification_id,
            "claim_count": len(result.claims),
            "llm_used": result.llm_used
        }
    )
    db.add(audit)
    db.commit()
    
    # Format response
    claims_response = []
    for i, claim in enumerate(saved_claims):
        claim_data = result.claims[i]
        
        evidence_items = []
        for ev in claim_data.evidence:
            evidence_items.append({
                "passage_text": ev["text"],
                "document_title": ev["document_title"],
                "document_id": ev["document_id"],
                "document_version": ev["document_version"],
                "effective_date": ev.get("effective_date"),
                "section": ev.get("section"),
                "relation": ev["relation"],
                "score": ev.get("confidence", 0.0),
                "reasoning": ev.get("reasoning")
            })
        
        claims_response.append(ClaimResponse(
            id=claim.id,
            text=claim.text,
            is_consequential=claim.is_consequential,
            scope=claim.scope,
            verdict=claim.verdict,
            confidence=claim.confidence,
            evidence=evidence_items
        ))
    
    return VerificationResult(
        verification_id=result.verification_id,
        original_text=result.original_text,
        claims=claims_response,
        corrected_answer=result.corrected_answer,
        unanswered_questions=result.unanswered_questions,
        llm_used=result.llm_used,
        timestamp=result.timestamp
    )


@router.websocket("/ws")
async def verify_websocket(websocket: WebSocket, db: Session = Depends(get_db)):
    """
    WebSocket endpoint for real-time pipeline progress.
    
    Client sends: {"text": "...", "requester": "..."}
    Server sends: {"step": "...", "status": "running|completed", "data": {...}}
    """
    await websocket.accept()
    
    try:
        # Receive request
        data = await websocket.receive_json()
        text = data.get("text")
        requester = data.get("requester", "anonymous")
        
        if not text:
            await websocket.send_json({"error": "No text provided"})
            await websocket.close()
            return
        
        # Progress callback
        async def progress_callback(step: str, status: str, data: Any):
            await websocket.send_json({
                "step": step,
                "status": status,
                "data": data
            })
        
        # Run verification with progress
        result = run_verification(
            text=text,
            requester=requester,
            progress_callback=progress_callback
        )
        
        # Send final result
        await websocket.send_json({
            "step": "complete",
            "status": "completed",
            "data": {
                "verification_id": result.verification_id,
                "claim_count": len(result.claims),
                "llm_used": result.llm_used
            }
        })
        
    except WebSocketDisconnect:
        print("WebSocket disconnected")
    except Exception as e:
        await websocket.send_json({"error": str(e)})
    finally:
        await websocket.close()


@router.get("/{verification_id}")
async def get_verification(
    verification_id: str,
    db: Session = Depends(get_db)
):
    """Get verification results by ID."""
    claims = db.query(Claim).filter(
        Claim.verification_id == verification_id
    ).all()
    
    if not claims:
        return {"error": "Verification not found"}
    
    claims_response = []
    for claim in claims:
        evidence_items = []
        for link in claim.evidence_links:
            passage = link.passage
            doc = passage.document
            evidence_items.append({
                "passage_text": passage.text,
                "document_title": doc.title,
                "document_id": doc.id,
                "document_version": doc.version,
                "effective_date": doc.effective_date,
                "section": passage.section,
                "relation": link.relation,
                "score": link.score,
                "reasoning": link.reasoning
            })
        
        claims_response.append({
            "id": claim.id,
            "text": claim.text,
            "is_consequential": claim.is_consequential,
            "scope": claim.scope,
            "verdict": claim.verdict,
            "confidence": claim.confidence,
            "evidence": evidence_items
        })
    
    return {
        "verification_id": verification_id,
        "claims": claims_response
    }
