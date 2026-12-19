# TruthEngine Setup Guide

## Quick Start

### 1. Backend Setup

```powershell
cd backend

# Create virtual environment
python -m venv venv
.\venv\Scripts\Activate.ps1

# Install dependencies
pip install -r requirements.txt

# Create .env file
cp .env.example .env

# Initialize database and seed demo data
python scripts/init_db.py

# Run backend
uvicorn app.main:app --reload --port 8000
```

Backend will be available at http://localhost:8000
API docs at http://localhost:8000/docs

### 2. Frontend Setup

```powershell
cd frontend

# Install dependencies
npm install

# Create .env.local
cp .env.example .env.local

# Run frontend
npm run dev
```

Frontend will be available at http://localhost:3000

### 3. Run Tests

```powershell
cd backend
pytest tests/ -v
```

### 4. Run Evaluation

```powershell
cd backend
python scripts/run_evaluation.py
```

## Demo Scenario

The system is preloaded with a university reimbursement scenario:

**Documents:**
- Circular 42/2023 (Jan 2023): Train fares covered for competition travel
- Notice 03/2024 (Jan 2024): Only approved events qualify (supersedes scope)
- Library policy (irrelevant document for retrieval testing)

**Test Claim:**
"All competition travel expenses qualify for reimbursement."

**Expected Results:**
- "All expenses qualify" → Contradicted (overbroad)
- "Train fares qualify" → Conditionally Supported (if event approved)
- "Accommodation qualifies" → Unsupported (no evidence)

**Action Gate:**
- Train ticket line → Allowed (if event EVT999 is approved, which it is in demo data)
- Hotel bill line → Held for review

## Demo Mode in Frontend

1. Navigate to "Ask & Verify" tab
2. Click "Run Demo Scenario" button
3. Step through the pipeline stages
4. See Evidence Matrix with verdict-to-passage mappings
5. View Corrected Answer side-by-side
6. Try submitting an action to see gate decisions

Toggle event approval status to see gate decisions update in real-time.

## Architecture Components

### Backend Pipeline (LangGraph)
1. **Claim Extractor**: Breaks text into atomic claims
2. **Evidence Retriever**: Hybrid FAISS + BM25 search
3. **Evidence Judge**: Classify relation (entails/conflicts/irrelevant)
4. **Conflict Resolver**: Apply newer-overrides-older rules
5. **Gap Detector**: Identify unanswered questions
6. **Fact Checker**: Run deterministic tools (event approval, etc.)
7. **Answer Corrector**: Rewrite using only supported claims
8. **Action Gate**: Server-enforced per-line-item decisions
9. **Verifier**: Self-check for evidence grounding

### Frontend Screens
- **Ask & Verify**: Input and claim-level results
- **Evidence Matrix**: Verdict ⟷ Passage links with metadata
- **Corrected Answer**: Original vs. corrected side-by-side
- **Action Center**: Submit actions, view gate decisions
- **Reviewer Queue**: Held items awaiting human review
- **Document Library**: Upload, version, supersede
- **Audit Trail**: Complete history with filters
- **Evaluation Dashboard**: Test metrics and runs

## Deterministic Fallback

Works without LLM API keys:
- Rule-based sentence splitting for claims
- Keyword + scope matching for evidence judgment
- Template-based answer correction
- UI clearly shows "Deterministic Mode" badge

## Configuration

### LLM Providers (Optional)
Set in `backend/.env`:
```
LLM_PROVIDER=openai  # or anthropic, or none
OPENAI_API_KEY=sk-...
```

### Embedding Model
```
EMBEDDING_MODEL=sentence-transformers/all-MiniLM-L6-v2
```

### Database
```
DATABASE_URL=sqlite:///./truthengine.db
```

Portable to Postgres by changing URL and installing psycopg2.

## Testing Focus

The pytest suite covers:
- Gate bypass prevention (server-side enforcement)
- Superseded document handling
- Unknown facts → HELD (never ALLOWED)
- Reviewer override logging
- Duplicate action rejection (idempotency)
- Partial progress (some items allowed, others held)

Run with: `pytest tests/test_gate.py -v`

## Troubleshooting

**"Module not found" errors:**
- Activate venv: `.\venv\Scripts\Activate.ps1`
- Reinstall: `pip install -r requirements.txt`

**Search index errors:**
- Rebuild: `python scripts/init_db.py`

**Frontend connection refused:**
- Check backend is running on port 8000
- Verify NEXT_PUBLIC_API_URL in `.env.local`

**CORS errors:**
- Add frontend URL to CORS_ORIGINS in backend `.env`

## Production Considerations

1. Replace SQLite with Postgres
2. Add authentication/authorization
3. Use production LLM deployment (Azure OpenAI, etc.)
4. Scale search with dedicated vector DB (Pinecone, Weaviate)
5. Add Redis for caching
6. Implement webhook notifications for review queue
7. Add Langfuse for LLM tracing (set LANGFUSE_ENABLED=true)

## License

MIT
