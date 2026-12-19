# TruthEngine

**Preventing unsupported claims from driving actions.**

TruthEngine is an end-to-end agentic AI system that verifies claims against evidence, corrects unsupported statements, and enforces evidence-based action gating. Built for scenarios where AI-generated answers drive consequential decisions.

## Architecture

```
┌─────────────────────────────────────────────────────────────────┐
│                    Next.js Frontend (Port 3000)                 │
│  ┌──────────┐ ┌──────────┐ ┌──────────┐ ┌──────────────────┐  │
│  │Ask&Verify│ │  Action  │ │ Reviewer │ │Document Library/│  │
│  │          │ │  Center  │ │  Queue   │ │Audit/Evaluation │  │
│  └────┬─────┘ └────┬─────┘ └────┬─────┘ └────────┬─────────┘  │
└───────┼───────────┼────────────┼─────────────────┼─────────────┘
        │           │            │                 │
        └───────────┴────────────┴─────────────────┘
                    │ REST API + WebSocket
        ┌───────────▼───────────────────────────────────────────┐
        │          FastAPI Backend (Port 8000)                   │
        │                                                         │
        │  ┌────────────────────────────────────────────────┐   │
        │  │      LangGraph Verification Pipeline           │   │
        │  │                                                 │   │
        │  │  Input Text                                     │   │
        │  │      ↓                                          │   │
        │  │  [1] Claim Extractor                           │   │
        │  │      ↓ (atomic claims with scope)              │   │
        │  │  [2] Evidence Retriever                        │   │
        │  │      ↓ (FAISS vector + BM25 keyword)           │   │
        │  │  [3] Evidence Judge                            │   │
        │  │      ↓ (entails/conflicts/irrelevant)          │   │
        │  │  [4] Conflict Resolver                         │   │
        │  │      ↓ (newer-overrides-older rules)           │   │
        │  │  [5] Gap Detector                              │   │
        │  │      ↓ (unanswered questions)                  │   │
        │  │  [6] Fact Checker                              │   │
        │  │      ↓ (event approval, eligibility)           │   │
        │  │  [7] Answer Corrector                          │   │
        │  │      ↓ (only supported claims)                 │   │
        │  │  [8] Action Gate ★                             │   │
        │  │      ↓ (per-item: Allowed/Held/Blocked)        │   │
        │  │  [9] Verifier                                  │   │
        │  │      ↓ (self-check evidence grounding)         │   │
        │  │  Results                                        │   │
        │  └────────────────────────────────────────────────┘   │
        │                                                         │
        │  ┌────────────────────────────────────────────────┐   │
        │  │         Data Layer                             │   │
        │  │  ┌──────────┐  ┌──────────┐  ┌──────────┐    │   │
        │  │  │  FAISS   │  │   BM25   │  │  SQLite  │    │   │
        │  │  │ Vector   │  │ Keyword  │  │  13 tables│    │   │
        │  │  │  Index   │  │  Search  │  │ +audit log│    │   │
        │  │  └──────────┘  └──────────┘  └──────────┘    │   │
        │  └────────────────────────────────────────────────┘   │
        └─────────────────────────────────────────────────────────┘

★ Action Gate: Server-enforced, per-line-item decisions with claim
  dependency tracking. Partial progress allowed: safe items proceed
  while uncertain items wait for human review.
```

## Features

- **Claim-level verification**: Breaks answers into atomic claims and checks each against evidence
- **Evidence matrix**: Shows which claims are supported, conflicting, or missing evidence
- **Action gating**: Server-enforced, per-line-item decisions (Allowed/Held/Blocked)
- **Conflict resolution**: Explicit rules for newer-overrides-older, specific-overrides-general
- **Partial progress**: Safe items proceed while uncertain items wait for review
- **Reviewer workflow**: Queue, override with justification, full audit trail
- **Deterministic fallback**: Works without LLM API keys using rule-based extraction and matching
- **Demo mode**: University reimbursement scenario with one-click walkthrough

## Setup

### Prerequisites

- Node.js 18+ and npm
- Python 3.10+
- (Optional) OpenAI API key for LLM-enhanced mode

### Backend Setup

```bash
cd backend
python -m venv venv

# Windows PowerShell
.\venv\Scripts\Activate.ps1

# Install dependencies
pip install -r requirements.txt

# Create .env file
cp .env.example .env
# Edit .env and add OPENAI_API_KEY if available (optional)

# Initialize database and seed demo data
python scripts/init_db.py

# Run backend
uvicorn app.main:app --reload --port 8000
```

Backend will run at http://localhost:8000
API docs at http://localhost:8000/docs

### Frontend Setup

```bash
cd frontend
npm install

# Create .env.local
cp .env.example .env.local

# Run frontend
npm run dev
```

Frontend will run at http://localhost:3000

### Run Tests

```bash
cd backend
pytest tests/ -v
```

### Run Evaluation

```bash
cd backend
python scripts/run_evaluation.py
```

## Demo Scenario: University Reimbursement

**Setup:**
- Older circular: Train fares covered for competition travel
- Newer notice: Only approved events qualify (effective later, supersedes scope)
- Student's draft claim: Train ticket (₹1,200) + Hotel bill (₹3,500)
- AI answer: "All competition travel expenses qualify for reimbursement."

**Expected Results:**
- Claim "all travel expenses qualify": **Contradicted** (overbroad)
- Claim "train fares qualify": **Conditionally Supported** (if event approved)
- Claim "accommodation qualifies": **Unsupported** (no evidence)
- Action gate: Train ticket → Allowed (if approved), Hotel → Held for review

**Try it:**
1. Open http://localhost:3000
2. Click "Run Demo Scenario"
3. Step through: Extraction → Retrieval → Verdicts → Gate Decisions
4. Toggle event approval status to see gate decisions update

## Configuration

### Environment Variables

**Backend (.env):**
```env
# LLM Provider (optional - falls back to deterministic rules)
LLM_PROVIDER=openai  # openai, anthropic, or none
OPENAI_API_KEY=sk-...
# ANTHROPIC_API_KEY=sk-ant-...

# Database
DATABASE_URL=sqlite:///./truthengine.db

# Tracing (optional)
LANGFUSE_ENABLED=false
LANGFUSE_PUBLIC_KEY=
LANGFUSE_SECRET_KEY=
```

**Frontend (.env.local):**
```env
NEXT_PUBLIC_API_URL=http://localhost:8000
```

## Key Concepts

### Claim Verdicts

- **Supported**: Directly entailed by evidence
- **Conditionally Supported**: Valid if stated conditions are met and verified
- **Partially Supported**: Some aspects covered, others missing
- **Conflicted**: Sources disagree, cannot resolve automatically
- **Unsupported**: No evidence found
- **Contradicted**: Evidence refutes the claim

### Action Gate Rules

- All claims Supported → **Allowed**
- Conditionally Supported + condition verified → **Allowed**
- Conditionally Supported + condition unverified → **Held**
- Unsupported / Conflicted / Partially Supported → **Held**
- Contradicted → **Blocked**

Gate enforces on server, per line item, with audit trail.

### Conflict Resolution Rules

1. Newer effective date overrides older
2. Specific scope overrides general
3. Explicitly superseded documents are downranked
4. If unresolvable → Conflicted verdict, escalate to human

## Project Structure

```
truthengine/
├── backend/
│   ├── app/
│   │   ├── main.py                 # FastAPI app
│   │   ├── models/                 # Pydantic & SQLAlchemy models
│   │   ├── routers/                # API endpoints
│   │   ├── pipeline/               # LangGraph verification pipeline
│   │   ├── retrieval/              # Hybrid search (FAISS + BM25)
│   │   ├── gate/                   # Action gate enforcement
│   │   ├── tools/                  # Fact-checking tools
│   │   └── database.py             # DB connection
│   ├── scripts/
│   │   ├── init_db.py              # Schema + seed data
│   │   └── run_evaluation.py      # Test harness
│   ├── tests/                      # pytest suite
│   └── requirements.txt
├── frontend/
│   ├── app/                        # Next.js app router
│   ├── components/                 # React components
│   │   ├── ask-verify.tsx
│   │   ├── evidence-matrix.tsx
│   │   ├── corrected-answer.tsx
│   │   ├── action-center.tsx
│   │   ├── reviewer-queue.tsx
│   │   ├── document-library.tsx
│   │   ├── audit-trail.tsx
│   │   └── evaluation-dashboard.tsx
│   ├── lib/                        # Utilities
│   └── package.json
└── README.md
```

## Testing

### Unit & Integration Tests (pytest)

- Gate bypass prevention
- Superseded document ranking
- Unknown facts never produce Allowed
- Reviewer overrides logged
- Duplicate action rejection
- Conflict resolution rules

### Evaluation Harness

20+ test cases covering:
- Outdated policy
- Partial-scope support
- Group-specific exceptions
- Missing evidence
- Conflicting documents
- Fully supported claims

**Metrics:**
- Unsupported-claim catch rate (target: 100% for consequential actions)
- False-hold rate (should be low)
- Citation faithfulness
- Conflict-resolution accuracy
- Partial-progress allowance rate

## Deterministic Fallback

When no LLM API key is provided:

1. **Claim Extraction**: Rule-based sentence splitting + dependency parsing
2. **Evidence Judgment**: Embedding similarity + keyword/scope matching with thresholds
3. **Answer Correction**: Template-based rewriting

Fallback mode is clearly labeled in UI. Demo scenario works fully in fallback mode.

## Security Notes

- Action gate enforced server-side, never client-side
- Idempotency keys prevent duplicate execution
- Reviewer overrides require justification and are audited
- Document version control prevents accidental use of superseded policy

## License

MIT

## Support

For issues or questions, open an issue on GitHub.
