"""Node 6: Run fact-checking tools for conditional claims."""
from typing import Dict, Any
from app.pipeline.state import PipelineState
from app.tools.fact_tools import (
    get_event_registry,
    get_eligibility_checker,
    get_date_checker,
    get_amount_checker
)


def run_fact_checks(state: PipelineState, context: Dict[str, Any] = None) -> Dict[str, Any]:
    """
    Run deterministic fact checks for conditional claims.
    
    Args:
        state: Pipeline state with claims
        context: Optional context with specific values (event_id, student_id, etc.)
        
    Returns:
        Dict of fact check results
    """
    if context is None:
        context = {}
    
    results = {}
    
    event_registry = get_event_registry()
    eligibility_checker = get_eligibility_checker()
    
    for claim in state.claims:
        if claim.verdict != "conditionally_supported":
            continue
        
        for condition in claim.conditions:
            tool = condition.get("tool")
            
            if tool == "check_event_approval":
                event_id = context.get("event_id")
                if event_id:
                    result = event_registry.check_approval(event_id)
                    condition["verified"] = result.get("approved")
                    results[f"event_{event_id}_approval"] = result
                else:
                    condition["verified"] = None
                    results["event_approval_check"] = {
                        "error": "No event_id provided in context"
                    }
            
            elif tool == "check_student_eligibility":
                student_id = context.get("student_id")
                if student_id:
                    result = eligibility_checker.check_eligibility(student_id)
                    condition["verified"] = result.get("eligible")
                    results[f"student_{student_id}_eligibility"] = result
                else:
                    condition["verified"] = None
                    results["student_eligibility_check"] = {
                        "error": "No student_id provided in context"
                    }
        
        # Update claim verdict based on condition verification
        if all(c.get("verified") is True for c in claim.conditions if c.get("verified") is not None):
            # All verified conditions passed
            if all(c.get("verified") is not None for c in claim.conditions):
                # All conditions were checked and all passed
                claim.verdict = "supported"
        elif any(c.get("verified") is False for c in claim.conditions):
            # At least one condition failed
            claim.verdict = "contradicted"
        # else: remains conditionally_supported (conditions not yet verified)
    
    return results


def fact_checker_node(state: PipelineState, context: Dict[str, Any] = None) -> PipelineState:
    """
    Pipeline node: Run fact-checking tools.
    """
    state.fact_checks = run_fact_checks(state, context)
    return state
