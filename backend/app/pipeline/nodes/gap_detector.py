"""Node 5: Detect gaps in evidence coverage."""
from typing import List
from app.pipeline.state import PipelineState


def detect_gaps(state: PipelineState) -> List[str]:
    """
    Identify specific unanswered questions based on unsupported claims.
    
    Returns:
        List of specific questions that need answers
    """
    questions = []
    
    for claim in state.claims:
        if claim.verdict in ["unsupported", "partially_supported"]:
            # Generate specific questions based on claim scope
            scope_what = claim.scope.get("what", [])
            
            if claim.verdict == "unsupported":
                # No evidence at all
                if scope_what:
                    for item in scope_what:
                        questions.append(f"Is {item} covered under the reimbursement policy?")
                else:
                    questions.append(f"Is the following covered: {claim.text}")
            
            elif claim.verdict == "partially_supported":
                # Some evidence but incomplete
                # Find what's missing
                covered_tags = set()
                for evidence in claim.evidence:
                    covered_tags.update(evidence.get("scope_tags", []))
                
                # Map claim scope to tags
                claim_tags = set()
                for term in scope_what:
                    if "train" in term:
                        claim_tags.add("train_travel")
                    if "bus" in term:
                        claim_tags.add("bus_travel")
                    if "accommodation" in term or "hotel" in term:
                        claim_tags.add("accommodation")
                    if "food" in term:
                        claim_tags.add("food")
                
                missing_tags = claim_tags - covered_tags
                for tag in missing_tags:
                    # Convert tag back to readable format
                    readable = tag.replace("_", " ")
                    questions.append(f"Are {readable} expenses covered for approved events?")
        
        # Check for conflicted claims
        if claim.verdict == "conflicted":
            questions.append(
                f"Which policy applies: {claim.text}? "
                f"(Found conflicting information in documents)"
            )
    
    return list(set(questions))  # Deduplicate


def gap_detector_node(state: PipelineState) -> PipelineState:
    """
    Pipeline node: Detect and record gaps in evidence.
    """
    state.unanswered_questions = detect_gaps(state)
    return state
