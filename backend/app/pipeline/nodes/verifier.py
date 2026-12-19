"""Node 9: Self-check to ensure corrected answer is grounded in evidence."""
from app.pipeline.state import PipelineState


def verify_corrected_answer(state: PipelineState) -> tuple[bool, list[str]]:
    """
    Verify that the corrected answer contains no unsupported claims.
    
    Returns:
        (passed, issues)
    """
    issues = []
    
    # Check 1: Corrected answer should not include contradicted claims
    for claim in state.claims:
        if claim.verdict == "contradicted":
            if claim.text.lower() in state.corrected_answer.lower():
                issues.append(
                    f"Corrected answer includes contradicted claim: {claim.text[:50]}..."
                )
    
    # Check 2: Unsupported claims should be listed as unanswered
    unsupported_claims = [
        c for c in state.claims 
        if c.verdict in ["unsupported", "partially_supported"]
    ]
    
    if unsupported_claims and "unanswered" not in state.corrected_answer.lower():
        issues.append(
            "Corrected answer does not list unanswered questions for unsupported claims"
        )
    
    # Check 3: Every supported claim should have evidence
    for claim in state.claims:
        if claim.verdict == "supported" and not claim.evidence:
            issues.append(
                f"Claim marked as supported but has no evidence links: {claim.text[:50]}..."
            )
    
    # Check 4: Conditionally supported claims should state conditions
    for claim in state.claims:
        if claim.verdict == "conditionally_supported":
            if claim.text.lower() in state.corrected_answer.lower():
                # Check if conditions are mentioned
                has_condition_mention = any(
                    word in state.corrected_answer.lower()
                    for word in ["if", "condition", "provided", "subject to", "only"]
                )
                if not has_condition_mention:
                    issues.append(
                        f"Conditionally supported claim lacks condition statement: {claim.text[:50]}..."
                    )
    
    return len(issues) == 0, issues


def verifier_node(state: PipelineState) -> PipelineState:
    """
    Pipeline node: Verify corrected answer.
    
    If verification fails, marks issues but does not retry (escalates to human).
    """
    passed, issues = verify_corrected_answer(state)
    
    state.self_check_passed = passed
    state.self_check_issues = issues
    
    if not passed:
        state.errors.extend(issues)
    
    return state
