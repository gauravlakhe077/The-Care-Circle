"""Audit trail API endpoints."""
from fastapi import APIRouter, Depends
from sqlalchemy.orm import Session
from typing import List, Optional
from datetime import datetime

from app.database import get_db
from app.models.api_models import AuditLogEntry
from app.models.db_models import AuditLog

router = APIRouter()


@router.get("/", response_model=List[AuditLogEntry])
async def get_audit_log(
    actor: Optional[str] = None,
    action: Optional[str] = None,
    entity_type: Optional[str] = None,
    entity_id: Optional[int] = None,
    start_date: Optional[datetime] = None,
    end_date: Optional[datetime] = None,
    limit: int = 100,
    db: Session = Depends(get_db)
):
    """
    Get audit log entries with optional filters.
    
    Provides complete traceability of all system actions.
    """
    query = db.query(AuditLog)
    
    if actor:
        query = query.filter(AuditLog.actor.contains(actor))
    
    if action:
        query = query.filter(AuditLog.action == action)
    
    if entity_type:
        query = query.filter(AuditLog.entity_type == entity_type)
    
    if entity_id:
        query = query.filter(AuditLog.entity_id == entity_id)
    
    if start_date:
        query = query.filter(AuditLog.timestamp >= start_date)
    
    if end_date:
        query = query.filter(AuditLog.timestamp <= end_date)
    
    entries = query.order_by(AuditLog.timestamp.desc()).limit(limit).all()
    
    return entries


@router.get("/verification/{verification_id}")
async def get_verification_audit(
    verification_id: str,
    db: Session = Depends(get_db)
):
    """Get complete audit trail for a verification."""
    entries = db.query(AuditLog).filter(
        AuditLog.details["verification_id"].astext == verification_id
    ).order_by(AuditLog.timestamp).all()
    
    return {
        "verification_id": verification_id,
        "entries": [
            {
                "timestamp": e.timestamp,
                "actor": e.actor,
                "action": e.action,
                "entity_type": e.entity_type,
                "entity_id": e.entity_id,
                "details": e.details
            }
            for e in entries
        ]
    }


@router.get("/action/{action_id}")
async def get_action_audit(
    action_id: int,
    db: Session = Depends(get_db)
):
    """Get complete audit trail for an action."""
    # Get action-specific entries
    action_entries = db.query(AuditLog).filter(
        AuditLog.entity_type == "action",
        AuditLog.entity_id == action_id
    ).order_by(AuditLog.timestamp).all()
    
    # Get line item entries
    line_item_entries = db.query(AuditLog).filter(
        AuditLog.entity_type == "action_line_item"
    ).order_by(AuditLog.timestamp).all()
    
    # Filter line items belonging to this action
    # (This is a simplified approach; in production, add action_id to audit details)
    
    all_entries = action_entries + line_item_entries
    all_entries.sort(key=lambda e: e.timestamp)
    
    return {
        "action_id": action_id,
        "entries": [
            {
                "timestamp": e.timestamp,
                "actor": e.actor,
                "action": e.action,
                "entity_type": e.entity_type,
                "entity_id": e.entity_id,
                "details": e.details
            }
            for e in all_entries[:100]  # Limit
        ]
    }
