"""SQLAlchemy database models."""
from sqlalchemy import Column, Integer, String, Text, DateTime, Float, Boolean, ForeignKey, JSON, Enum as SQLEnum
from sqlalchemy.orm import relationship
from datetime import datetime
import enum

from app.database import Base


class DocumentStatus(str, enum.Enum):
    ACTIVE = "active"
    SUPERSEDED = "superseded"
    DRAFT = "draft"
    ARCHIVED = "archived"


class ClaimVerdict(str, enum.Enum):
    SUPPORTED = "supported"
    CONDITIONALLY_SUPPORTED = "conditionally_supported"
    PARTIALLY_SUPPORTED = "partially_supported"
    CONFLICTED = "conflicted"
    UNSUPPORTED = "unsupported"
    CONTRADICTED = "contradicted"


class GateDecision(str, enum.Enum):
    ALLOWED = "allowed"
    HELD = "held"
    BLOCKED = "blocked"


class ReviewStatus(str, enum.Enum):
    PENDING = "pending"
    APPROVED = "approved"
    REJECTED = "rejected"


class Document(Base):
    __tablename__ = "documents"

    id = Column(Integer, primary_key=True, index=True)
    title = Column(String(500), nullable=False)
    content = Column(Text, nullable=False)
    version = Column(Integer, default=1)
    status = Column(SQLEnum(DocumentStatus), default=DocumentStatus.ACTIVE)
    effective_date = Column(DateTime, nullable=True)
    supersedes_id = Column(Integer, ForeignKey("documents.id"), nullable=True)
    scope_tags = Column(JSON, default=list)  # ["approved_events", "train_travel", etc.]
    meta = Column("metadata", JSON, default=dict)
    uploaded_by = Column(String(100), default="system")
    uploaded_at = Column(DateTime, default=datetime.utcnow)
    
    # Relationships
    passages = relationship("Passage", back_populates="document", cascade="all, delete-orphan")
    supersedes = relationship("Document", remote_side=[id], foreign_keys=[supersedes_id])


class Passage(Base):
    """Chunked passages from documents for retrieval."""
    __tablename__ = "passages"

    id = Column(Integer, primary_key=True, index=True)
    document_id = Column(Integer, ForeignKey("documents.id", ondelete="CASCADE"), nullable=False)
    text = Column(Text, nullable=False)
    section = Column(String(200), nullable=True)
    start_char = Column(Integer, nullable=True)
    end_char = Column(Integer, nullable=True)
    embedding = Column(JSON, nullable=True)  # Store as JSON array for portability
    
    document = relationship("Document", back_populates="passages")


class Claim(Base):
    __tablename__ = "claims"

    id = Column(Integer, primary_key=True, index=True)
    verification_id = Column(String(100), index=True)  # Groups claims from same verification
    text = Column(Text, nullable=False)
    is_consequential = Column(Boolean, default=False)
    scope = Column(JSON, default=dict)  # {"who": "students", "what": "train_fares", "when": null, "conditions": []}
    verdict = Column(SQLEnum(ClaimVerdict), nullable=True)
    confidence = Column(Float, default=0.0)
    created_at = Column(DateTime, default=datetime.utcnow)
    
    # Relationships
    evidence_links = relationship("EvidenceLink", back_populates="claim", cascade="all, delete-orphan")
    action_dependencies = relationship("ActionLineItem", secondary="action_claim_dependencies", back_populates="dependent_claims")


class EvidenceLink(Base):
    """Links claims to supporting/conflicting passages."""
    __tablename__ = "evidence_links"

    id = Column(Integer, primary_key=True, index=True)
    claim_id = Column(Integer, ForeignKey("claims.id", ondelete="CASCADE"), nullable=False)
    passage_id = Column(Integer, ForeignKey("passages.id", ondelete="CASCADE"), nullable=False)
    relation = Column(String(50))  # entails, partially_supports, conflicts, irrelevant
    score = Column(Float, default=0.0)
    reasoning = Column(Text, nullable=True)
    
    claim = relationship("Claim", back_populates="evidence_links")
    passage = relationship("Passage")


class Action(Base):
    __tablename__ = "actions"

    id = Column(Integer, primary_key=True, index=True)
    action_type = Column(String(100), nullable=False)  # submit_reimbursement, approve_payment, etc.
    requester = Column(String(100), nullable=False)
    verification_id = Column(String(100), index=True)
    idempotency_key = Column(String(100), unique=True, nullable=False)
    meta = Column("metadata", JSON, default=dict)
    created_at = Column(DateTime, default=datetime.utcnow)
    executed_at = Column(DateTime, nullable=True)
    
    line_items = relationship("ActionLineItem", back_populates="action", cascade="all, delete-orphan")


class ActionLineItem(Base):
    __tablename__ = "action_line_items"

    id = Column(Integer, primary_key=True, index=True)
    action_id = Column(Integer, ForeignKey("actions.id", ondelete="CASCADE"), nullable=False)
    description = Column(String(500), nullable=False)
    amount = Column(Float, nullable=True)
    gate_decision = Column(SQLEnum(GateDecision), nullable=False)
    gate_reason = Column(Text, nullable=True)
    meta = Column("metadata", JSON, default=dict)
    
    action = relationship("Action", back_populates="line_items")
    dependent_claims = relationship("Claim", secondary="action_claim_dependencies", back_populates="action_dependencies")


# Association table for many-to-many between ActionLineItem and Claim
class ActionClaimDependency(Base):
    __tablename__ = "action_claim_dependencies"

    id = Column(Integer, primary_key=True, index=True)
    line_item_id = Column(Integer, ForeignKey("action_line_items.id", ondelete="CASCADE"))
    claim_id = Column(Integer, ForeignKey("claims.id", ondelete="CASCADE"))


class Review(Base):
    __tablename__ = "reviews"

    id = Column(Integer, primary_key=True, index=True)
    line_item_id = Column(Integer, ForeignKey("action_line_items.id", ondelete="CASCADE"), nullable=False)
    reviewer = Column(String(100), nullable=False)
    status = Column(SQLEnum(ReviewStatus), nullable=False)
    justification = Column(Text, nullable=False)
    override_evidence = Column(Boolean, default=False)  # True if approved despite incomplete evidence
    created_at = Column(DateTime, default=datetime.utcnow)
    
    line_item = relationship("ActionLineItem")


class AuditLog(Base):
    __tablename__ = "audit_log"

    id = Column(Integer, primary_key=True, index=True)
    timestamp = Column(DateTime, default=datetime.utcnow, index=True)
    actor = Column(String(100), nullable=False)  # system, user:email, reviewer:email
    action = Column(String(100), nullable=False)  # claim_extracted, evidence_retrieved, gate_decision, etc.
    entity_type = Column(String(50), nullable=True)  # claim, action, review, etc.
    entity_id = Column(Integer, nullable=True)
    details = Column(JSON, default=dict)


class EvalCase(Base):
    """Test cases for evaluation harness."""
    __tablename__ = "eval_cases"

    id = Column(Integer, primary_key=True, index=True)
    name = Column(String(200), nullable=False)
    category = Column(String(100), nullable=False)  # outdated_policy, partial_scope, etc.
    input_text = Column(Text, nullable=False)
    expected_verdicts = Column(JSON, nullable=False)  # {claim_text: expected_verdict}
    expected_gate_decisions = Column(JSON, default=dict)
    meta = Column("metadata", JSON, default=dict)


class EvalRun(Base):
    """Results from evaluation runs."""
    __tablename__ = "eval_runs"

    id = Column(Integer, primary_key=True, index=True)
    run_name = Column(String(200), nullable=True)
    started_at = Column(DateTime, default=datetime.utcnow)
    completed_at = Column(DateTime, nullable=True)
    results = Column(JSON, default=dict)  # {case_id: {actual_verdicts, gate_decisions, metrics}}
    summary = Column(JSON, default=dict)  # Aggregate metrics

