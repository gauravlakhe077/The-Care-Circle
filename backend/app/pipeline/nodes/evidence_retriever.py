"""Node 2: Retrieve evidence passages for each claim."""
from typing import List, Dict, Any
from app.pipeline.state import PipelineState
from app.retrieval.hybrid_search import get_search_engine


def retrieve_evidence_for_claim(
    claim_text: str, 
    scope: Dict[str, Any], 
    top_k: int = 5
) -> List[Dict[str, Any]]:
    """
    Retrieve relevant passages for a claim using hybrid search.
    
    Args:
        claim_text: The claim to find evidence for
        scope: Scope information to filter results
        top_k: Number of passages to retrieve
        
    Returns:
        List of passage dicts with metadata
    """
    search_engine = get_search_engine()
    
    # Build search query from claim and scope
    query_parts = [claim_text]
    if scope.get("what"):
        query_parts.extend(scope["what"])
    query = " ".join(query_parts)
    
    # Extract scope tags for filtering
    scope_filter = None
    if scope.get("what"):
        # Map scope terms to tags
        scope_filter = []
        for term in scope["what"]:
            if "train" in term:
                scope_filter.append("train_travel")
            if "bus" in term:
                scope_filter.append("bus_travel")
            if "accommodation" in term or "hotel" in term:
                scope_filter.append("accommodation")
            if "food" in term:
                scope_filter.append("food")
    
    # Search
    results = search_engine.search(
        query=query,
        top_k=top_k,
        scope_filter=scope_filter
    )
    
    # Format results
    passages = []
    for passage, score in results:
        passages.append({
            "passage_id": passage["id"],
            "text": passage["text"],
            "document_id": passage["document_id"],
            "document_title": passage["document_title"],
            "document_version": passage["document_version"],
            "effective_date": passage["effective_date"],
            "section": passage["section"],
            "scope_tags": passage.get("scope_tags", []),
            "retrieval_score": score
        })
    
    return passages


def evidence_retriever_node(state: PipelineState) -> PipelineState:
    """
    Pipeline node: Retrieve evidence for all claims.
    """
    all_passages = []
    
    for claim in state.claims:
        passages = retrieve_evidence_for_claim(
            claim_text=claim.text,
            scope=claim.scope,
            top_k=5
        )
        
        # Store passages with claim reference
        for passage in passages:
            passage["for_claim_text"] = claim.text
        
        all_passages.extend(passages)
    
    state.retrieved_passages = all_passages
    return state
