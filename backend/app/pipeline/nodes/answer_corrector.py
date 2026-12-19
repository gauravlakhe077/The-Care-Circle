"""Node 7: Generate corrected answer using only supported claims."""
from app.pipeline.state import PipelineState


def correct_answer_deterministic(state: PipelineState) -> str:
    """
    Template-based answer correction.
    Uses only supported and conditionally_supported claims.
    """
    sections = []
    
    # Supported claims
    supported = [c for c in state.claims if c.verdict == "supported"]
    if supported:
        sections.append("**Verified Information:**")
        for claim in supported:
            sections.append(f"- {claim.text}")
    
    # Conditionally supported claims
    conditional = [c for c in state.claims if c.verdict == "conditionally_supported"]
    if conditional:
        sections.append("\n**Information with Conditions:**")
        for claim in conditional:
            conditions_text = ", ".join([
                c["description"] for c in claim.conditions
            ])
            sections.append(f"- {claim.text} (Conditions: {conditions_text})")
    
    # Partially supported
    partial = [c for c in state.claims if c.verdict == "partially_supported"]
    if partial:
        sections.append("\n**Partially Verified:**")
        for claim in partial:
            sections.append(f"- {claim.text} (Some aspects covered, others unclear)")
    
    # Unsupported/unknown
    unsupported = [c for c in state.claims if c.verdict == "unsupported"]
    if unsupported:
        sections.append("\n**Information Not Found in Policy:**")
        for claim in unsupported:
            sections.append(f"- {claim.text}")
    
    # Contradicted
    contradicted = [c for c in state.claims if c.verdict == "contradicted"]
    if contradicted:
        sections.append("\n**Contradicted by Policy:**")
        for claim in contradicted:
            sections.append(f"- {claim.text}")
    
    # Conflicted
    conflicted = [c for c in state.claims if c.verdict == "conflicted"]
    if conflicted:
        sections.append("\n**Conflicting Information Found:**")
        for claim in conflicted:
            sections.append(f"- {claim.text} (Requires manual review)")
    
    # Unanswered questions
    if state.unanswered_questions:
        sections.append("\n**Unanswered Questions:**")
        for question in state.unanswered_questions:
            sections.append(f"- {question}")
    
    return "\n".join(sections)


def correct_answer_llm(state: PipelineState, llm) -> str:
    """
    LLM-enhanced answer correction with strict evidence grounding.
    """
    from langchain.prompts import ChatPromptTemplate
    
    # Prepare claims by verdict
    claims_by_verdict = {}
    for claim in state.claims:
        verdict = claim.verdict or "unknown"
        if verdict not in claims_by_verdict:
            claims_by_verdict[verdict] = []
        claims_by_verdict[verdict].append(claim.text)
    
    prompt = ChatPromptTemplate.from_messages([
        ("system", """You are a precise answer corrector. Rewrite the original answer using ONLY verified information.

Rules:
1. Include only claims marked as 'supported'
2. For 'conditionally_supported' claims, explicitly state the conditions
3. Do NOT include unsupported, contradicted, or conflicted claims
4. Add a section for unanswered questions
5. Be clear and direct - no hedging or unnecessary qualifications
6. Do NOT add new information not in the original text"""),
        ("user", """Original answer: {original_text}

Claims by verdict:
{claims_summary}

Unanswered questions:
{unanswered}

Write a corrected answer:""")
    ])
    
    chain = prompt | llm
    
    try:
        claims_summary = "\n".join([
            f"{verdict.upper()}: {', '.join(claims)}"
            for verdict, claims in claims_by_verdict.items()
        ])
        
        result = chain.invoke({
            "original_text": state.original_text,
            "claims_summary": claims_summary,
            "unanswered": "\n".join(state.unanswered_questions)
        })
        
        return result.content if hasattr(result, 'content') else str(result)
    except Exception as e:
        # Fallback to deterministic
        return correct_answer_deterministic(state)


def answer_corrector_node(state: PipelineState, llm=None) -> PipelineState:
    """
    Pipeline node: Generate corrected answer.
    """
    if llm and state.processing_mode == "llm_enhanced":
        try:
            state.corrected_answer = correct_answer_llm(state, llm)
        except Exception as e:
            state.errors.append(f"LLM correction failed: {str(e)}, using deterministic")
            state.corrected_answer = correct_answer_deterministic(state)
    else:
        state.corrected_answer = correct_answer_deterministic(state)
    
    return state
