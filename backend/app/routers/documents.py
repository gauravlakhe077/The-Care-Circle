"""Document management API endpoints."""
from fastapi import APIRouter, Depends, HTTPException
from sqlalchemy.orm import Session
from typing import List
import re

from app.database import get_db
from app.models.api_models import DocumentUploadRequest, DocumentResponse
from app.models.db_models import Document, Passage, DocumentStatus, AuditLog
from app.retrieval.hybrid_search import rebuild_search_index

router = APIRouter()


def chunk_text(text: str, chunk_size: int = 500, overlap: int = 50) -> List[tuple]:
    """Split text into overlapping chunks."""
    # Split by paragraphs first
    paragraphs = text.split('\n\n')
    chunks = []
    current_chunk = ""
    start_char = 0
    
    for para in paragraphs:
        if len(current_chunk) + len(para) > chunk_size and current_chunk:
            chunks.append((current_chunk.strip(), start_char, start_char + len(current_chunk)))
            # Keep overlap
            current_chunk = current_chunk[-overlap:] + " " + para
            start_char += len(current_chunk) - overlap
        else:
            current_chunk += " " + para if current_chunk else para
    
    if current_chunk:
        chunks.append((current_chunk.strip(), start_char, start_char + len(current_chunk)))
    
    return chunks


@router.post("/", response_model=DocumentResponse)
async def upload_document(
    request: DocumentUploadRequest,
    db: Session = Depends(get_db)
):
    """Upload a new document and index it for search."""
    # Mark superseded document if specified
    if request.supersedes_id:
        old_doc = db.query(Document).filter(Document.id == request.supersedes_id).first()
        if old_doc:
            old_doc.status = DocumentStatus.SUPERSEDED
    
    # Create document
    document = Document(
        title=request.title,
        content=request.content,
        effective_date=request.effective_date,
        supersedes_id=request.supersedes_id,
        scope_tags=request.scope_tags,
        meta=request.metadata,
        status=DocumentStatus.ACTIVE
    )
    db.add(document)
    db.flush()
    
    # Chunk and create passages
    chunks = chunk_text(request.content)
    for text, start, end in chunks:
        passage = Passage(
            document_id=document.id,
            text=text,
            start_char=start,
            end_char=end
        )
        db.add(passage)
    
    # Audit log
    audit = AuditLog(
        actor="system",
        action="document_uploaded",
        entity_type="document",
        entity_id=document.id,
        details={
            "title": request.title,
            "passage_count": len(chunks)
        }
    )
    db.add(audit)
    
    db.commit()
    db.refresh(document)
    
    # Rebuild search index
    rebuild_search_index(db)
    
    return document


@router.get("/", response_model=List[DocumentResponse])
async def list_documents(
    status: str = None,
    db: Session = Depends(get_db)
):
    """List all documents."""
    query = db.query(Document)
    
    if status:
        query = query.filter(Document.status == status)
    
    documents = query.order_by(Document.uploaded_at.desc()).all()
    return documents


@router.get("/{document_id}", response_model=DocumentResponse)
async def get_document(
    document_id: int,
    db: Session = Depends(get_db)
):
    """Get a specific document."""
    document = db.query(Document).filter(Document.id == document_id).first()
    
    if not document:
        raise HTTPException(status_code=404, detail="Document not found")
    
    return document


@router.delete("/{document_id}")
async def delete_document(
    document_id: int,
    db: Session = Depends(get_db)
):
    """Delete a document (soft delete - mark as archived)."""
    document = db.query(Document).filter(Document.id == document_id).first()
    
    if not document:
        raise HTTPException(status_code=404, detail="Document not found")
    
    document.status = DocumentStatus.ARCHIVED
    
    audit = AuditLog(
        actor="system",
        action="document_deleted",
        entity_type="document",
        entity_id=document.id,
        details={"title": document.title}
    )
    db.add(audit)
    
    db.commit()
    
    # Rebuild search index
    rebuild_search_index(db)
    
    return {"status": "deleted", "document_id": document_id}

