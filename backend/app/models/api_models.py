"""Pydantic models for API requests and responses."""
from pydantic import BaseModel, Field
from typing import List, Optional, Dict, Any
from datetime import datetime
from enum import Enum


class ClaimVerdictEnum(str, Enum):
    SUPPORTED = "supported"
    CONDITIONALLY_SUPPORTED = "conditionally_supported"
    PARTIALLY_SUPPORTED = "partially_supported"
    CONFLICTED = "conflicted"
    UNSUPPORTED = "unsupported"
    CONTRADICTED = "contradicted"


class GateDecisionEnum(str, Enum):
    ALLOWED = "allowed"
    HELD = "held"
    BLOCKED = "blocked"


class ReviewStatusEnum(str, Enum):
    PENDING = "pending"
    APPROVED = "approved"
    REJECTED = "rejected"


class DocumentUploadRequest(BaseModel):
    title: str
    content: str
    effective_date: Optional[datetime] = None
    supersedes_id: Optional[int] = None
    scope_tags: List[str] = Field(default_factory=list)
    metadata: Dict[str, Any] = Field(default_factory=dict)


class DocumentResponse(BaseModel):
    id: int
    title: str
    version: int
    status: str
    effective_date: Optional[datetime]
    scope_tags: List[str]
    uploaded_at: datetime

    class Config:
        from_attributes = True


class VerifyRequest(BaseModel):
    text: str
    requester: str = "anonymous"


class ClaimResponse(BaseModel):
    id: int
    text: str
    is_consequential: bool
    scope: Dict[str, Any]
    verdict: Optional[ClaimVerdictEnum]
    confidence: float
    evidence: List[Dict[str, Any]] = Field(default_factory=list)


class EvidenceItem(BaseModel):
    passage_text: str
    document_title: str
    document_id: int
    document_version: int
    effective_date: Optional[datetime]
    section: Optional[str]
    relation: str
    score: float
    reasoning: Optional[str]


class VerificationResult(BaseModel):
    verification_id: str
    original_text: str
    claims: List[ClaimResponse]
    corrected_answer: str
    unanswered_questions: List[str]
    llm_used: bool
    timestamp: datetime


class ActionLineItemRequest(BaseModel):
    description: str
    amount: Optional[float] = None
    dependent_claim_ids: List[int]
    metadata: Dict[str, Any] = Field(default_factory=dict)


class ActionRequest(BaseModel):
    action_type: str
    requester: str
    verification_id: str
    line_items: List[ActionLineItemRequest]
    idempotency_key: str


class ActionLineItemResponse(BaseModel):
    id: int
    description: str
    amount: Optional[float]
    gate_decision: GateDecisionEnum
    gate_reason: str
    metadata: Dict[str, Any]


class ActionResponse(BaseModel):
    id: int
    action_type: str
    requester: str
    verification_id: str
    line_items: List[ActionLineItemResponse]
    created_at: datetime
    executed_at: Optional[datetime]


class ReviewRequest(BaseModel):
    line_item_id: int
    reviewer: str
    status: ReviewStatusEnum
    justification: str
    override_evidence: bool = False


class ReviewResponse(BaseModel):
    id: int
    line_item_id: int
    reviewer: str
    status: ReviewStatusEnum
    justification: str
    override_evidence: bool
    created_at: datetime

    class Config:
        from_attributes = True


class AuditLogEntry(BaseModel):
    id: int
    timestamp: datetime
    actor: str
    action: str
    entity_type: Optional[str]
    entity_id: Optional[int]
    details: Dict[str, Any]

    class Config:
        from_attributes = True


class EvalMetrics(BaseModel):
    unsupported_catch_rate: float
    false_hold_rate: float
    citation_faithfulness: float
    conflict_resolution_accuracy: float
    partial_progress_rate: float
    total_cases: int


class PipelineProgress(BaseModel):
    step: str
    status: str  # running, completed, error
    data: Optional[Dict[str, Any]] = None
