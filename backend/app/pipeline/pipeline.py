"""LangGraph verification pipeline orchestrator."""
import os
from typing import Dict, Any, Optional, Callable, TypedDict
from langgraph.graph import StateGraph, END
from app.pipeline.state import PipelineState
from app.pipeline.nodes.claim_extractor import claim_extractor_node
from app.pipeline.nodes.evidence_retriever import evidence_retriever_node
from app.pipeline.nodes.evidence_judge import evidence_judge_node
from app.pipeline.nodes.conflict_resolver import conflict_resolver_node
from app.pipeline.nodes.gap_detector import gap_detector_node
from app.pipeline.nodes.fact_checker import fact_checker_node
from app.pipeline.nodes.answer_corrector import answer_corrector_node
from app.pipeline.nodes.verifier import verifier_node
import uuid
from datetime import datetime


class GraphState(TypedDict):
    """LangGraph needs a dict state; the PipelineState object lives under 'state'."""
    state: Any


def create_verification_pipeline(
    llm=None, 
    progress_callback: Optional[Callable[[str, str, Any], None]] = None
) -> StateGraph:
    """
    Create the LangGraph verification pipeline.
    
    Args:
        llm: Optional LLM for enhanced processing
        progress_callback: Optional callback for progress updates (step, status, data)
        
    Returns:
        Compiled StateGraph
    """
    
    # Create graph
    workflow = StateGraph(GraphState)
    
    # Wrapper functions to add progress callbacks
    def with_progress(node_fn, node_name):
        def wrapper(graph_state: dict):
            state = graph_state["state"]
            if progress_callback:
                progress_callback(node_name, "running", None)
            result = node_fn(state, llm) if llm else node_fn(state)
            if progress_callback:
                progress_callback(node_name, "completed", None)
            return {"state": result}
        return wrapper
    
    # Add nodes
    workflow.add_node("extract_claims", with_progress(claim_extractor_node, "extract_claims"))
    workflow.add_node("retrieve_evidence", with_progress(evidence_retriever_node, "retrieve_evidence"))
    workflow.add_node("judge_evidence", with_progress(evidence_judge_node, "judge_evidence"))
    workflow.add_node("resolve_conflicts", with_progress(conflict_resolver_node, "resolve_conflicts"))
    workflow.add_node("detect_gaps", with_progress(gap_detector_node, "detect_gaps"))
    workflow.add_node("check_facts", with_progress(fact_checker_node, "check_facts"))
    workflow.add_node("correct_answer", with_progress(answer_corrector_node, "correct_answer"))
    workflow.add_node("verify", with_progress(verifier_node, "verify"))
    
    # Define edges
    workflow.set_entry_point("extract_claims")
    workflow.add_edge("extract_claims", "retrieve_evidence")
    workflow.add_edge("retrieve_evidence", "judge_evidence")
    workflow.add_edge("judge_evidence", "resolve_conflicts")
    workflow.add_edge("resolve_conflicts", "detect_gaps")
    workflow.add_edge("detect_gaps", "check_facts")
    workflow.add_edge("check_facts", "correct_answer")
    workflow.add_edge("correct_answer", "verify")
    workflow.add_edge("verify", END)
    
    return workflow.compile()


def run_verification(
    text: str,
    requester: str = "anonymous",
    context: Optional[Dict[str, Any]] = None,
    progress_callback: Optional[Callable[[str, str, Any], None]] = None
) -> PipelineState:
    """
    Run the full verification pipeline on input text.
    
    Args:
        text: Text to verify
        requester: User requesting verification
        context: Optional context for fact checking (event_id, student_id, etc.)
        progress_callback: Optional progress callback
        
    Returns:
        Final PipelineState with results
    """
    # Initialize LLM if configured
    llm = None
    llm_provider = os.getenv("LLM_PROVIDER", "none").lower()
    
    if llm_provider == "openai":
        try:
            from langchain_openai import ChatOpenAI
            api_key = os.getenv("OPENAI_API_KEY")
            if api_key:
                llm = ChatOpenAI(model="gpt-4", temperature=0)
        except Exception as e:
            print(f"Failed to initialize OpenAI LLM: {e}")
    
    elif llm_provider == "anthropic":
        try:
            from langchain_anthropic import ChatAnthropic
            api_key = os.getenv("ANTHROPIC_API_KEY")
            if api_key:
                llm = ChatAnthropic(model="claude-3-sonnet-20240229", temperature=0)
        except Exception as e:
            print(f"Failed to initialize Anthropic LLM: {e}")
    
    # Determine processing mode
    processing_mode = "llm_enhanced" if llm else "deterministic"
    
    # Create initial state
    state = PipelineState(
        original_text=text,
        requester=requester,
        verification_id=str(uuid.uuid4()),
        processing_mode=processing_mode,
        llm_used=llm is not None
    )
    
    # Create and run pipeline
    pipeline = create_verification_pipeline(llm, progress_callback)
    
    # Run pipeline
    result = pipeline.invoke({"state": state})["state"]
    
    # Run fact checks with context if provided
    if context:
        from app.pipeline.nodes.fact_checker import run_fact_checks
        result.fact_checks = run_fact_checks(result, context)
    
    return result


# Global pipeline instance cache
_pipeline_cache: Optional[StateGraph] = None


def get_pipeline(llm=None) -> StateGraph:
    """Get or create cached pipeline instance."""
    global _pipeline_cache
    if _pipeline_cache is None:
        _pipeline_cache = create_verification_pipeline(llm)
    return _pipeline_cache