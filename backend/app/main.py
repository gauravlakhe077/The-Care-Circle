"""FastAPI application entry point."""
from fastapi import FastAPI
from fastapi.middleware.cors import CORSMiddleware
from dotenv import load_dotenv
import os

from app.database import init_db
from app.routers import verify, documents, actions, reviews, audit, evaluation

# Load environment variables
load_dotenv()

# Create FastAPI app
app = FastAPI(
    title="TruthEngine API",
    description="Evidence-based claim verification and action gating system",
    version="1.0.0"
)

# CORS
cors_origins = os.getenv("CORS_ORIGINS", "http://localhost:3000").split(",")
app.add_middleware(
    CORSMiddleware,
    allow_origins=cors_origins,
    allow_credentials=True,
    allow_methods=["*"],
    allow_headers=["*"],
)

# Initialize database on startup
@app.on_event("startup")
async def startup_event():
    init_db()
    print("Database initialized")
    
    # Rebuild search index
    from app.database import SessionLocal
    from app.retrieval.hybrid_search import rebuild_search_index
    db = SessionLocal()
    try:
        count = rebuild_search_index(db)
        print(f"Search index rebuilt ({count} passages)")
    except Exception as e:
        print(f"Search index rebuild failed: {e}")
    finally:
        db.close()

# Include routers
app.include_router(verify.router, prefix="/api/verify", tags=["Verification"])
app.include_router(documents.router, prefix="/api/documents", tags=["Documents"])
app.include_router(actions.router, prefix="/api/actions", tags=["Actions"])
app.include_router(reviews.router, prefix="/api/reviews", tags=["Reviews"])
app.include_router(audit.router, prefix="/api/audit", tags=["Audit"])
app.include_router(evaluation.router, prefix="/api/evaluation", tags=["Evaluation"])

@app.get("/")
async def root():
    return {
        "name": "TruthEngine API",
        "version": "1.0.0",
        "status": "running",
        "docs": "/docs"
    }

@app.get("/health")
async def health():
    return {"status": "healthy"}


if __name__ == "__main__":
    import uvicorn
    port = int(os.getenv("API_PORT", 8000))
    uvicorn.run(app, host="0.0.0.0", port=port)
