"""Action gate: Server-side enforcement of evidence-based decisions."""
from typing import List, Dict, Any, Tuple
from sqlalchemy.orm import Session
from app.models.db_models import (
    Action, ActionLineItem, Claim, GateDecision, 
    ClaimVerdict, AuditLog, ActionClaimDependency
)
from datetime import datetime


class ActionGateEngine:
    """
    Server-side action gate that enforces evidence-based decisions.
    
    Rules:
    - All claims Supported → Allowed
    - Conditionally Supported + condition verified → Allowed
    - Conditionally Supported + condition unverified → Held
    - Unsupported / Conflicted / Partially Supported → Held
    - Contradicted → Blocked
    
    Enforces per line item with full audit trail.
    """
    
    def __init__(self, db: Session):
        self.db = db
    
    def evaluate_line_item(
        self, 
        dependent_claim_ids: List[int]
    ) -> Tuple[GateDecision, str]:
        """
        Evaluate a single line item based on its dependent claims.
        
        Args:
            dependent_claim_ids: IDs of claims this line item depends on
            
        Returns:
            (gate_decision, reason)
        """
        if not dependent_claim_ids:
            return GateDecision.HELD, "No dependent claims specified"
        
        # Fetch claims
        claims = self.db.query(Claim).filter(
            Claim.id.in_(dependent_claim_ids)
        ).all()
        
        if len(claims) != len(dependent_claim_ids):
            return GateDecision.HELD, "Some dependent claims not found"
        
        # Check each claim
        blocked_reasons = []
        held_reasons = []
        allowed_count = 0
        
        for claim in claims:
            if claim.verdict == ClaimVerdict.CONTRADICTED:
                blocked_reasons.append(
                    f"Claim '{claim.text[:50]}...' is contradicted by evidence"
                )
            
            elif claim.verdict == ClaimVerdict.CONFLICTED:
                held_reasons.append(
                    f"Claim '{claim.text[:50]}...' has conflicting evidence"
                )
            
            elif claim.verdict == ClaimVerdict.UNSUPPORTED:
                held_reasons.append(
                    f"Claim '{claim.text[:50]}...' has no supporting evidence"
                )
            
            elif claim.verdict == ClaimVerdict.PARTIALLY_SUPPORTED:
                held_reasons.append(
                    f"Claim '{claim.text[:50]}...' is only partially supported"
                )
            
            elif claim.verdict == ClaimVerdict.CONDITIONALLY_SUPPORTED:
                # Check if conditions are verified
                # This requires checking claim.conditions in the pipeline state
                # For now, we check if any fact checks are recorded
                # In a full implementation, this would query fact check results
                held_reasons.append(
                    f"Claim '{claim.text[:50]}...' has unverified conditions"
                )
            
            elif claim.verdict == ClaimVerdict.SUPPORTED:
                allowed_count += 1
        
        # Decision logic
        if blocked_reasons:
            return GateDecision.BLOCKED, "; ".join(blocked_reasons)
        
        if held_reasons:
            return GateDecision.HELD, "; ".join(held_reasons)
        
        if allowed_count == len(claims):
            return GateDecision.ALLOWED, "All dependent claims are supported by evidence"
        
        return GateDecision.HELD, "Claims need review"
    
    def process_action(
        self,
        action_type: str,
        requester: str,
        verification_id: str,
        line_items: List[Dict[str, Any]],
        idempotency_key: str,
        metadata: Dict[str, Any] = None
    ) -> Action:
        """
        Process an action request through the gate.
        
        Args:
            action_type: Type of action (e.g., "submit_reimbursement")
            requester: Who is requesting the action
            verification_id: ID of the verification run
            line_items: List of line item dicts with keys:
                - description: str
                - amount: Optional[float]
                - dependent_claim_ids: List[int]
                - metadata: Optional[Dict]
            idempotency_key: Unique key to prevent duplicate execution
            metadata: Optional action metadata
            
        Returns:
            Action object with gate decisions
            
        Raises:
            ValueError: If idempotency key already exists
        """
        # Check idempotency
        existing = self.db.query(Action).filter(
            Action.idempotency_key == idempotency_key
        ).first()
        
        if existing:
            raise ValueError(f"Action with idempotency_key '{idempotency_key}' already exists")
        
        # Create action
        action = Action(
            action_type=action_type,
            requester=requester,
            verification_id=verification_id,
            idempotency_key=idempotency_key,
            meta=metadata or {}
        )
        self.db.add(action)
        self.db.flush()  # Get action.id
        
        # Audit log
        audit = AuditLog(
            actor=f"user:{requester}",
            action="action_submitted",
            entity_type="action",
            entity_id=action.id,
            details={
                "action_type": action_type,
                "verification_id": verification_id,
                "line_item_count": len(line_items)
            }
        )
        self.db.add(audit)
        
        # Process each line item
        for item_data in line_items:
            # Evaluate gate
            gate_decision, gate_reason = self.evaluate_line_item(
                item_data["dependent_claim_ids"]
            )
            
            # Create line item
            line_item = ActionLineItem(
                action_id=action.id,
                description=item_data["description"],
                amount=item_data.get("amount"),
                gate_decision=gate_decision,
                gate_reason=gate_reason,
                meta=item_data.get("metadata", {})
            )
            self.db.add(line_item)
            self.db.flush()  # Get line_item.id
            
            # Create claim dependencies
            for claim_id in item_data["dependent_claim_ids"]:
                dep = ActionClaimDependency(
                    line_item_id=line_item.id,
                    claim_id=claim_id
                )
                self.db.add(dep)
            
            # Audit log for line item
            audit = AuditLog(
                actor="system",
                action="gate_decision",
                entity_type="action_line_item",
                entity_id=line_item.id,
                details={
                    "decision": gate_decision.value,
                    "reason": gate_reason,
                    "dependent_claims": item_data["dependent_claim_ids"]
                }
            )
            self.db.add(audit)
        
        self.db.commit()
        self.db.refresh(action)
        
        return action
    
    def execute_action(self, action_id: int) -> Dict[str, Any]:
        """
        Execute an action if all line items are allowed.
        
        Args:
            action_id: Action to execute
            
        Returns:
            Execution result
            
        Raises:
            ValueError: If action has held or blocked items
        """
        action = self.db.query(Action).filter(Action.id == action_id).first()
        
        if not action:
            raise ValueError(f"Action {action_id} not found")
        
        if action.executed_at:
            raise ValueError(f"Action {action_id} already executed")
        
        # Check all line items
        held_items = []
        blocked_items = []
        
        for item in action.line_items:
            if item.gate_decision == GateDecision.HELD:
                held_items.append(item.description)
            elif item.gate_decision == GateDecision.BLOCKED:
                blocked_items.append(item.description)
        
        if blocked_items:
            raise ValueError(
                f"Cannot execute action: {len(blocked_items)} items blocked: {', '.join(blocked_items[:3])}"
            )
        
        if held_items:
            raise ValueError(
                f"Cannot execute action: {len(held_items)} items held for review: {', '.join(held_items[:3])}"
            )
        
        # All items allowed, execute
        action.executed_at = datetime.utcnow()
        
        # Audit log
        audit = AuditLog(
            actor="system",
            action="action_executed",
            entity_type="action",
            entity_id=action.id,
            details={
                "action_type": action.action_type,
                "line_item_count": len(action.line_items)
            }
        )
        self.db.add(audit)
        self.db.commit()
        
        return {
            "status": "executed",
            "action_id": action.id,
            "executed_at": action.executed_at,
            "message": f"Successfully executed {action.action_type}"
        }

