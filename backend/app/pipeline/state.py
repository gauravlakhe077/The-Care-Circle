"""Shared state for LangGraph verification pipeline."""
from typing import List, Dict, Any, Optional
from pydantic import BaseModel, Field
from datetime import datetime


class ClaimData(BaseModel):
    """Individual claim extracted from input."""
    id: Optional[int] = None
    text: str
    is_consequential: bool = False
    scope: Dict[str, Any] = Field(default_factory=dict)
    verdict: Optional[str] = None
    confidence: float = 0.0
    evidence: List[Dict[str, Any]] = Field(default_factory=list)
    conflicts: List[Dict[str, Any]] = Field(default_factory=list)
    unanswered_questions: List[str] = Field(default_factory=list)
    conditions: List[Dict[str, Any]] = Field(default_factory=list)  # For conditional support


class PipelineState(BaseModel):
    """Shared state passed through pipeline nodes."""
    
    # Input
    original_text: str
    requester: str = "anonymous"
    verification_id: str
    
    # Claims
    claims: List[ClaimData] = Field(default_factory=list)
    
    # Evidence retrieval
    retrieved_passages: List[Dict[str, Any]] = Field(default_factory=list)
    
    # Conflict resolution
    conflicts_resolved: bool = False
    unresolved_conflicts: List[Dict[str, Any]] = Field(default_factory=list)
    
    # Gap detection
    unanswered_questions: List[str] = Field(default_factory=list)
    
    # Fact-checking
    fact_checks: Dict[str, Any] = Field(default_factory=dict)
    
    # Corrected answer
    corrected_answer: str = ""
    
    # Verification
    self_check_passed: bool = False
    self_check_issues: List[str] = Field(default_factory=list)
    
    # Metadata
    llm_used: bool = False
    processing_mode: str = "deterministic"  # or "llm_enhanced"
    errors: List[str] = Field(default_factory=list)
    timestamp: datetime = Field(default_factory=datetime.utcnow)
    
    class Config:
        arbitrary_types_allowed = True
