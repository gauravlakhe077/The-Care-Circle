"""Node 4: Resolve conflicts between evidence sources."""
from typing import List, Dict, Any
from datetime import datetime
from app.pipeline.state import PipelineState, ClaimData


def resolve_conflicts_for_claim(claim: ClaimData) -> str:
    """
    Apply conflict resolution rules to determine final verdict.
    
    Rules:
    1. Newer effective date overrides older
    2. Specific scope overrides general
    3. Explicitly superseded documents are downranked
    4. If unresolvable → Conflicted verdict
    
    Returns:
        Verdict: supported, conditionally_supported, partially_supported, 
                 conflicted, unsupported, contradicted
    """
    # Check for conflicts first
    if claim.conflicts:
        # Try to resolve using rules
        if claim.evidence:
            # Rule 1: Newer overrides older
            supporting = claim.evidence[0] if claim.evidence else None
            conflicting = claim.conflicts[0] if claim.conflicts else None
            
            if supporting and conflicting:
                supporting_date = supporting.get("effective_date")
                conflicting_date = conflicting.get("effective_date")
                
                if supporting_date and conflicting_date:
                    # Convert to datetime for comparison
                    try:
                        supp_dt = supporting_date if isinstance(supporting_date, datetime) else datetime.fromisoformat(str(supporting_date))
                        conf_dt = conflicting_date if isinstance(conflicting_date, datetime) else datetime.fromisoformat(str(conflicting_date))
                        
                        if supp_dt > conf_dt:
                            # Supporting evidence is newer, trust it
                            claim.verdict = determine_support_level(claim)
                            return claim.verdict
                        elif conf_dt > supp_dt:
                            # Conflicting evidence is newer, claim is contradicted
                            return "contradicted"
                    except (ValueError, AttributeError):
                        pass
            
            # Rule 2: Specific scope overrides general
            # If one source has more specific scope tags, prefer it
            if supporting and conflicting:
                supp_tags = set(supporting.get("scope_tags", []))
                conf_tags = set(conflicting.get("scope_tags", []))
                
                if len(supp_tags) > len(conf_tags) and supp_tags & conf_tags:
                    # Supporting is more specific
                    claim.verdict = determine_support_level(claim)
                    return claim.verdict
                elif len(conf_tags) > len(supp_tags) and supp_tags & conf_tags:
                    # Conflicting is more specific
                    return "contradicted"
            
            # Cannot resolve automatically
            return "conflicted"
        else:
            # Only conflicts, no support
            return "contradicted"
    
    # No conflicts, determine support level
    if not claim.evidence:
        return "unsupported"
    
    return determine_support_level(claim)


def determine_support_level(claim: ClaimData) -> str:
    """
    Determine level of support when no conflicts exist.
    
    Returns:
        supported, conditionally_supported, or partially_supported
    """
    if not claim.evidence:
        return "unsupported"
    
    # Check if any evidence fully entails
    has_entailment = any(
        e.get("relation") == "entails" 
        for e in claim.evidence
    )
    
    # Check for conditions in evidence or claim scope
    has_conditions = bool(claim.scope.get("conditions")) or any(
        "only" in e.get("text", "").lower() or 
        "if" in e.get("text", "").lower() or
        "approved" in e.get("text", "").lower()
        for e in claim.evidence
    )
    
    # Check scope coverage
    claim_scope = set(claim.scope.get("what", []))
    if claim_scope:
        # Map to tags
        claim_tags = set()
        for term in claim_scope:
            if "travel" in term or "expense" in term:
                claim_tags.update(["train_travel", "bus_travel", "accommodation", "food"])
            elif "train" in term:
                claim_tags.add("train_travel")
            elif "bus" in term:
                claim_tags.add("bus_travel")
            elif "accommodation" in term or "hotel" in term:
                claim_tags.add("accommodation")
            elif "food" in term:
                claim_tags.add("food")
        
        # Check if evidence covers all claim tags
        evidence_tags = set()
        for e in claim.evidence:
            evidence_tags.update(e.get("scope_tags", []))
        
        if claim_tags and not claim_tags.issubset(evidence_tags):
            # Evidence doesn't cover full scope
            return "partially_supported"
    
    # Decision
    if has_entailment and not has_conditions:
        return "supported"
    elif has_entailment and has_conditions:
        # Store conditions for fact-checking
        extract_conditions(claim)
        return "conditionally_supported"
    else:
        return "partially_supported"


def extract_conditions(claim: ClaimData):
    """Extract conditions from claim and evidence for fact-checking."""
    # From claim scope
    for cond in claim.scope.get("conditions", []):
        claim.conditions.append({
            "type": "scope_condition",
            "description": cond,
            "verified": None
        })
    
    # From evidence text
    for evidence in claim.evidence:
        text = evidence.get("text", "").lower()
        
        if "approved event" in text or "only for approved" in text:
            claim.conditions.append({
                "type": "event_approval",
                "description": "Event must be approved",
                "verified": None,
                "tool": "check_event_approval"
            })
        
        if "eligible student" in text or "enrolled student" in text:
            claim.conditions.append({
                "type": "student_eligibility",
                "description": "Student must be eligible",
                "verified": None,
                "tool": "check_student_eligibility"
            })


def conflict_resolver_node(state: PipelineState) -> PipelineState:
    """
    Pipeline node: Resolve conflicts and assign verdicts to claims.
    """
    unresolved = []
    
    for claim in state.claims:
        verdict = resolve_conflicts_for_claim(claim)
        claim.verdict = verdict
        
        if verdict == "conflicted":
            unresolved.append({
                "claim": claim.text,
                "supporting_evidence": [e.get("document_title") for e in claim.evidence],
                "conflicting_evidence": [e.get("document_title") for e in claim.conflicts]
            })
    
    state.conflicts_resolved = len(unresolved) == 0
    state.unresolved_conflicts = unresolved
    
    return state
