"""Node 1: Extract atomic claims from input text."""
import re
from typing import List, Dict, Any
from app.pipeline.state import PipelineState, ClaimData


# Consequential keywords that mark claims as requiring verification
CONSEQUENTIAL_KEYWORDS = [
    "qualify", "eligible", "entitled", "reimbursement", "covered", "allowed",
    "must", "required", "approval", "expense", "payment", "grant", "benefit",
    "restricted", "prohibited", "mandatory", "deadline", "submit", "apply"
]


def extract_claims_deterministic(text: str) -> List[ClaimData]:
    """
    Rule-based claim extraction without LLM.
    Splits on sentence boundaries and identifies consequential claims.
    """
    # Split into sentences
    sentences = re.split(r'(?<=[.!?])\s+', text.strip())
    
    claims = []
    for sentence in sentences:
        if len(sentence.strip()) < 10:  # Skip very short fragments
            continue
        
        # Check if consequential
        is_consequential = any(
            keyword in sentence.lower() 
            for keyword in CONSEQUENTIAL_KEYWORDS
        )
        
        # Extract scope hints
        scope = extract_scope_deterministic(sentence)
        
        claims.append(ClaimData(
            text=sentence.strip(),
            is_consequential=is_consequential,
            scope=scope
        ))
    
    return claims


def extract_scope_deterministic(sentence: str) -> Dict[str, Any]:
    """Extract scope information from sentence using pattern matching."""
    scope = {
        "who": [],
        "what": [],
        "when": None,
        "conditions": []
    }
    
    # Who patterns
    who_patterns = [
        r'\b(students?|employees?|staff|faculty|participants?|applicants?)\b',
    ]
    for pattern in who_patterns:
        matches = re.findall(pattern, sentence.lower())
        scope["who"].extend(matches)
    
    # What patterns (expense types)
    what_patterns = [
        r'\b(travel|train|bus|flight|accommodation|hotel|food|transport|fare|ticket|expense)\w*\b',
    ]
    for pattern in what_patterns:
        matches = re.findall(pattern, sentence.lower())
        scope["what"].extend(matches)
    
    # Condition patterns
    condition_patterns = [
        r'if\s+([^,.]+)',
        r'provided\s+([^,.]+)',
        r'subject to\s+([^,.]+)',
        r'only for\s+([^,.]+)',
    ]
    for pattern in condition_patterns:
        matches = re.findall(pattern, sentence.lower())
        scope["conditions"].extend(matches)
    
    # Deduplicate
    scope["who"] = list(set(scope["who"]))
    scope["what"] = list(set(scope["what"]))
    
    return scope


def extract_claims_llm(text: str, llm) -> List[ClaimData]:
    """
    LLM-enhanced claim extraction.
    Breaks text into atomic, verifiable claims with detailed scope.
    """
    from langchain.prompts import ChatPromptTemplate
    from langchain.output_parsers import PydanticOutputParser
    from pydantic import BaseModel
    
    class ClaimList(BaseModel):
        claims: List[Dict[str, Any]]
    
    parser = PydanticOutputParser(pydantic_object=ClaimList)
    
    prompt = ChatPromptTemplate.from_messages([
        ("system", """You are a precise claim extractor. Break the input into atomic, verifiable claims.

For each claim, identify:
- text: The exact claim statement
- is_consequential: Does it affect money, eligibility, deadlines, or access?
- scope: {{
    "who": list of affected groups,
    "what": list of specific items/actions,
    "when": time constraint if any,
    "conditions": list of conditions that must be met
}}

Extract only explicit claims. Do not infer or add information not stated.

{format_instructions}"""),
        ("user", "{input}")
    ])
    
    chain = prompt | llm | parser
    
    try:
        result = chain.invoke({
            "input": text,
            "format_instructions": parser.get_format_instructions()
        })
        
        return [
            ClaimData(
                text=c["text"],
                is_consequential=c.get("is_consequential", False),
                scope=c.get("scope", {})
            )
            for c in result.claims
        ]
    except Exception as e:
        # Fallback to deterministic
        return extract_claims_deterministic(text)


def claim_extractor_node(state: PipelineState, llm=None) -> PipelineState:
    """
    Pipeline node: Extract claims from input text.
    
    Uses LLM if available, otherwise falls back to deterministic extraction.
    """
    if llm and state.processing_mode == "llm_enhanced":
        try:
            claims = extract_claims_llm(state.original_text, llm)
            state.llm_used = True
        except Exception as e:
            state.errors.append(f"LLM extraction failed: {str(e)}, using deterministic")
            claims = extract_claims_deterministic(state.original_text)
    else:
        claims = extract_claims_deterministic(state.original_text)
    
    state.claims = claims
    return state
