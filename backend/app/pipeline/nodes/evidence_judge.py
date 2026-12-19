"""Node 3: Judge the relationship between claims and evidence."""
from typing import List, Dict, Any, Literal
from app.pipeline.state import PipelineState


RelationType = Literal["entails", "partially_supports", "conflicts", "irrelevant"]


def judge_evidence_deterministic(
    claim_text: str,
    claim_scope: Dict[str, Any],
    passage_text: str,
    passage_scope_tags: List[str]
) -> tuple[RelationType, float, str]:
    """
    Rule-based evidence judgment using keyword matching and scope comparison.
    
    Returns:
        (relation, confidence, reasoning)
    """
    claim_lower = claim_text.lower()
    passage_lower = passage_text.lower()
    
    # Keyword overlap
    claim_keywords = set(claim_text.lower().split())
    passage_keywords = set(passage_text.lower().split())
    overlap = claim_keywords & passage_keywords
    overlap_ratio = len(overlap) / len(claim_keywords) if claim_keywords else 0
    
    # Scope matching
    claim_what = set(claim_scope.get("what", []))
    passage_tags = set(passage_scope_tags)
    
    # Map claim terms to tags
    claim_tags = set()
    for term in claim_what:
        if "train" in term:
            claim_tags.add("train_travel")
        if "bus" in term:
            claim_tags.add("bus_travel")
        if "accommodation" in term or "hotel" in term:
            claim_tags.add("accommodation")
        if "food" in term:
            claim_tags.add("food")
    
    scope_match = len(claim_tags & passage_tags) / len(claim_tags) if claim_tags else 0.5
    
    # Negation detection
    negation_words = ["not", "no", "never", "prohibited", "excluded", "except"]
    has_negation = any(word in passage_lower for word in negation_words)
    
    # Conflict indicators
    conflict_words = ["only", "restricted", "limited", "approved", "except"]
    has_restriction = any(word in passage_lower for word in conflict_words)
    
    # Decision logic
    reasoning = []
    
    # Check for direct conflicts
    if has_negation and overlap_ratio > 0.3:
        reasoning.append(f"Passage contains negation with keyword overlap ({overlap_ratio:.2f})")
        return "conflicts", 0.7, "; ".join(reasoning)
    
    # Check for scope conflicts (claim says "all", passage says "only X")
    if "all" in claim_lower and has_restriction:
        reasoning.append("Claim is broad ('all'), passage has restrictions")
        return "conflicts", 0.75, "; ".join(reasoning)
    
    # Strong support: high overlap + scope match
    if overlap_ratio > 0.5 and scope_match > 0.7:
        reasoning.append(f"High keyword overlap ({overlap_ratio:.2f}) and scope match ({scope_match:.2f})")
        return "entails", 0.8, "; ".join(reasoning)
    
    # Partial support: moderate overlap or scope match
    if overlap_ratio > 0.3 or scope_match > 0.5:
        if has_restriction:
            reasoning.append(f"Moderate match ({overlap_ratio:.2f}) but passage has restrictions")
            return "partially_supports", 0.6, "; ".join(reasoning)
        else:
            reasoning.append(f"Moderate keyword overlap ({overlap_ratio:.2f}) and scope match ({scope_match:.2f})")
            return "partially_supports", 0.6, "; ".join(reasoning)
    
    # Irrelevant
    reasoning.append(f"Low keyword overlap ({overlap_ratio:.2f}) and scope match ({scope_match:.2f})")
    return "irrelevant", 0.5, "; ".join(reasoning)


def judge_evidence_llm(
    claim_text: str,
    claim_scope: Dict[str, Any],
    passage_text: str,
    passage_scope_tags: List[str],
    llm
) -> tuple[RelationType, float, str]:
    """
    LLM-enhanced evidence judgment with scope awareness.
    """
    from langchain.prompts import ChatPromptTemplate
    
    prompt = ChatPromptTemplate.from_messages([
        ("system", """You are a precise evidence judge. Classify the relationship between a claim and a passage.

Relation types:
- entails: Passage directly supports the claim with matching scope
- partially_supports: Passage supports part of the claim or has narrower scope
- conflicts: Passage contradicts or restricts the claim
- irrelevant: Passage is not about the claim's topic

CRITICAL: Check scope carefully. If claim says "all expenses" but passage only covers "train fares", that's partially_supports or conflicts, not entails.

Respond in this format:
RELATION: <relation_type>
CONFIDENCE: <0.0-1.0>
REASONING: <brief explanation>"""),
        ("user", """Claim: {claim_text}
Claim scope: {claim_scope}

Passage: {passage_text}
Passage tags: {passage_tags}

Classify the relationship:""")
    ])
    
    chain = prompt | llm
    
    try:
        result = chain.invoke({
            "claim_text": claim_text,
            "claim_scope": claim_scope,
            "passage_text": passage_text,
            "passage_tags": passage_scope_tags
        })
        
        # Parse result
        content = result.content if hasattr(result, 'content') else str(result)
        lines = content.strip().split('\n')
        
        relation = "irrelevant"
        confidence = 0.5
        reasoning = ""
        
        for line in lines:
            if line.startswith("RELATION:"):
                relation = line.split(":", 1)[1].strip().lower()
            elif line.startswith("CONFIDENCE:"):
                try:
                    confidence = float(line.split(":", 1)[1].strip())
                except ValueError:
                    confidence = 0.5
            elif line.startswith("REASONING:"):
                reasoning = line.split(":", 1)[1].strip()
        
        return relation, confidence, reasoning
    except Exception as e:
        # Fallback to deterministic
        return judge_evidence_deterministic(claim_text, claim_scope, passage_text, passage_scope_tags)


def evidence_judge_node(state: PipelineState, llm=None) -> PipelineState:
    """
    Pipeline node: Judge evidence for each claim.
    """
    # Group passages by claim
    claim_passages = {}
    for passage in state.retrieved_passages:
        claim_text = passage.get("for_claim_text")
        if claim_text not in claim_passages:
            claim_passages[claim_text] = []
        claim_passages[claim_text].append(passage)
    
    # Judge evidence for each claim
    for claim in state.claims:
        passages = claim_passages.get(claim.text, [])
        
        for passage in passages:
            if llm and state.processing_mode == "llm_enhanced":
                try:
                    relation, confidence, reasoning = judge_evidence_llm(
                        claim.text,
                        claim.scope,
                        passage["text"],
                        passage.get("scope_tags", []),
                        llm
                    )
                except Exception as e:
                    state.errors.append(f"LLM judgment failed: {str(e)}, using deterministic")
                    relation, confidence, reasoning = judge_evidence_deterministic(
                        claim.text,
                        claim.scope,
                        passage["text"],
                        passage.get("scope_tags", [])
                    )
            else:
                relation, confidence, reasoning = judge_evidence_deterministic(
                    claim.text,
                    claim.scope,
                    passage["text"],
                    passage.get("scope_tags", [])
                )
            
            # Store evidence link
            evidence_item = {
                **passage,
                "relation": relation,
                "confidence": confidence,
                "reasoning": reasoning
            }
            
            if relation in ["entails", "partially_supports"]:
                claim.evidence.append(evidence_item)
            elif relation == "conflicts":
                claim.conflicts.append(evidence_item)
    
    return state
