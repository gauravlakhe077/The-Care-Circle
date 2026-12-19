"""Action gate API endpoints."""
from fastapi import APIRouter, Depends, HTTPException
from sqlalchemy.orm import Session
from typing import List

from app.database import get_db
from app.models.api_models import ActionRequest, ActionResponse, ActionLineItemResponse
from app.gate.action_gate import ActionGateEngine
from app.models.db_models import Action, GateDecision

router = APIRouter()


@router.post("/", response_model=ActionResponse)
async def submit_action(
    request: ActionRequest,
    db: Session = Depends(get_db)
):
    """
    Submit an action through the gate.
    
    Each line item is evaluated against its dependent claims.
    Server-side enforcement ensures only evidence-backed items proceed.
    """
    gate = ActionGateEngine(db)
    
    try:
        action = gate.process_action(
            action_type=request.action_type,
            requester=request.requester,
            verification_id=request.verification_id,
            line_items=[item.dict() for item in request.line_items],
            idempotency_key=request.idempotency_key
        )
    except ValueError as e:
        raise HTTPException(status_code=400, detail=str(e))
    
    # Format response
    line_items_response = []
    for item in action.line_items:
        line_items_response.append(ActionLineItemResponse(
            id=item.id,
            description=item.description,
            amount=item.amount,
            gate_decision=item.gate_decision,
            gate_reason=item.gate_reason,
            metadata=item.meta
        ))
    
    return ActionResponse(
        id=action.id,
        action_type=action.action_type,
        requester=action.requester,
        verification_id=action.verification_id,
        line_items=line_items_response,
        created_at=action.created_at,
        executed_at=action.executed_at
    )


@router.post("/{action_id}/execute")
async def execute_action(
    action_id: int,
    db: Session = Depends(get_db)
):
    """
    Execute an action if all line items are allowed.
    
    Raises error if any items are held or blocked.
    """
    gate = ActionGateEngine(db)
    
    try:
        result = gate.execute_action(action_id)
        return result
    except ValueError as e:
        raise HTTPException(status_code=400, detail=str(e))


@router.get("/", response_model=List[ActionResponse])
async def list_actions(
    requester: str = None,
    verification_id: str = None,
    db: Session = Depends(get_db)
):
    """List actions with optional filters."""
    query = db.query(Action)
    
    if requester:
        query = query.filter(Action.requester == requester)
    
    if verification_id:
        query = query.filter(Action.verification_id == verification_id)
    
    actions = query.order_by(Action.created_at.desc()).all()
    
    response = []
    for action in actions:
        line_items = []
        for item in action.line_items:
            line_items.append(ActionLineItemResponse(
                id=item.id,
                description=item.description,
                amount=item.amount,
                gate_decision=item.gate_decision,
                gate_reason=item.gate_reason,
                metadata=item.meta
            ))
        
        response.append(ActionResponse(
            id=action.id,
            action_type=action.action_type,
            requester=action.requester,
            verification_id=action.verification_id,
            line_items=line_items,
            created_at=action.created_at,
            executed_at=action.executed_at
        ))
    
    return response


@router.get("/{action_id}", response_model=ActionResponse)
async def get_action(
    action_id: int,
    db: Session = Depends(get_db)
):
    """Get a specific action."""
    action = db.query(Action).filter(Action.id == action_id).first()
    
    if not action:
        raise HTTPException(status_code=404, detail="Action not found")
    
    line_items = []
    for item in action.line_items:
        line_items.append(ActionLineItemResponse(
            id=item.id,
            description=item.description,
            amount=item.amount,
            gate_decision=item.gate_decision,
            gate_reason=item.gate_reason,
            metadata=item.meta
        ))
    
    return ActionResponse(
        id=action.id,
        action_type=action.action_type,
        requester=action.requester,
        verification_id=action.verification_id,
        line_items=line_items,
        created_at=action.created_at,
        executed_at=action.executed_at
    )

