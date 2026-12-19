"""Review workflow API endpoints."""
from fastapi import APIRouter, Depends, HTTPException
from sqlalchemy.orm import Session
from typing import List

from app.database import get_db
from app.models.api_models import ReviewRequest, ReviewResponse
from app.models.db_models import Review, ActionLineItem, AuditLog, GateDecision

router = APIRouter()


@router.post("/", response_model=ReviewResponse)
async def create_review(
    request: ReviewRequest,
    db: Session = Depends(get_db)
):
    """
    Create a review for a held line item.
    
    Reviewers can approve, reject, or request more evidence.
    All overrides are logged with justification.
    """
    # Check line item exists and is held
    line_item = db.query(ActionLineItem).filter(
        ActionLineItem.id == request.line_item_id
    ).first()
    
    if not line_item:
        raise HTTPException(status_code=404, detail="Line item not found")
    
    if line_item.gate_decision == GateDecision.ALLOWED:
        raise HTTPException(
            status_code=400,
            detail="Cannot review an already allowed item"
        )
    
    # Create review
    review = Review(
        line_item_id=request.line_item_id,
        reviewer=request.reviewer,
        status=request.status,
        justification=request.justification,
        override_evidence=request.override_evidence
    )
    db.add(review)
    
    # Update line item if approved
    if request.status.value == "approved":
        line_item.gate_decision = GateDecision.ALLOWED
        line_item.gate_reason = f"Approved by reviewer: {request.justification}"
    
    # Audit log
    audit = AuditLog(
        actor=f"reviewer:{request.reviewer}",
        action="review_submitted",
        entity_type="review",
        details={
            "line_item_id": request.line_item_id,
            "status": request.status.value,
            "override_evidence": request.override_evidence
        }
    )
    db.add(audit)
    
    db.commit()
    db.refresh(review)
    
    return review


@router.get("/queue", response_model=List[dict])
async def get_review_queue(
    db: Session = Depends(get_db)
):
    """
    Get all line items waiting for review (HELD status).
    """
    held_items = db.query(ActionLineItem).filter(
        ActionLineItem.gate_decision == GateDecision.HELD
    ).all()
    
    queue = []
    for item in held_items:
        # Check if already reviewed
        existing_review = db.query(Review).filter(
            Review.line_item_id == item.id
        ).first()
        
        if not existing_review or existing_review.status.value == "pending":
            queue.append({
                "line_item_id": item.id,
                "action_id": item.action_id,
                "description": item.description,
                "amount": item.amount,
                "gate_reason": item.gate_reason,
                "action": {
                    "type": item.action.action_type,
                    "requester": item.action.requester,
                    "created_at": item.action.created_at
                }
            })
    
    return queue


@router.get("/{review_id}", response_model=ReviewResponse)
async def get_review(
    review_id: int,
    db: Session = Depends(get_db)
):
    """Get a specific review."""
    review = db.query(Review).filter(Review.id == review_id).first()
    
    if not review:
        raise HTTPException(status_code=404, detail="Review not found")
    
    return review


@router.get("/line-item/{line_item_id}", response_model=List[ReviewResponse])
async def get_reviews_for_line_item(
    line_item_id: int,
    db: Session = Depends(get_db)
):
    """Get all reviews for a line item."""
    reviews = db.query(Review).filter(
        Review.line_item_id == line_item_id
    ).order_by(Review.created_at.desc()).all()
    
    return reviews
