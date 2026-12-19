"""Hybrid search combining FAISS vector search and BM25 keyword search."""
import numpy as np
from typing import List, Dict, Any, Tuple, Optional
from sentence_transformers import SentenceTransformer
from rank_bm25 import BM25Okapi
import faiss
import pickle
import os


class HybridSearchEngine:
    """Combines dense vector search (FAISS) with sparse keyword search (BM25)."""
    
    def __init__(self, embedding_model_name: str = "sentence-transformers/all-MiniLM-L6-v2"):
        self.embedding_model = SentenceTransformer(embedding_model_name)
        self.dimension = self.embedding_model.get_sentence_embedding_dimension()
        self.index = faiss.IndexFlatIP(self.dimension)  # Inner product for cosine similarity
        self.passages: List[Dict[str, Any]] = []
        self.bm25: Optional[BM25Okapi] = None
        self.tokenized_corpus: List[List[str]] = []
        
    def add_passages(self, passages: List[Dict[str, Any]]):
        """
        Add passages to the index.
        
        Args:
            passages: List of dicts with keys: id, text, document_id, document_title, 
                     document_version, effective_date, section, scope_tags
        """
        if not passages:
            return
            
        # Extract texts and compute embeddings
        texts = [p["text"] for p in passages]
        embeddings = self.embedding_model.encode(texts, normalize_embeddings=True)
        
        # Add to FAISS
        self.index.add(embeddings.astype('float32'))
        
        # Store passages
        self.passages.extend(passages)
        
        # Tokenize for BM25 (simple whitespace tokenization)
        self.tokenized_corpus = [text.lower().split() for text in [p["text"] for p in self.passages]]
        self.bm25 = BM25Okapi(self.tokenized_corpus)
        
    def search(
        self, 
        query: str, 
        top_k: int = 5, 
        vector_weight: float = 0.6, 
        bm25_weight: float = 0.4,
        scope_filter: Optional[List[str]] = None
    ) -> List[Tuple[Dict[str, Any], float]]:
        """
        Hybrid search combining vector similarity and BM25.
        
        Args:
            query: Search query
            top_k: Number of results to return
            vector_weight: Weight for vector similarity (0-1)
            bm25_weight: Weight for BM25 score (0-1)
            scope_filter: Optional list of scope tags to filter by
            
        Returns:
            List of (passage, score) tuples, sorted by combined score
        """
        if not self.passages:
            return []
            
        # Vector search
        query_embedding = self.embedding_model.encode([query], normalize_embeddings=True)
        vector_scores, vector_indices = self.index.search(query_embedding.astype('float32'), len(self.passages))
        vector_scores = vector_scores[0]
        vector_indices = vector_indices[0]
        
        # BM25 search
        tokenized_query = query.lower().split()
        bm25_scores = self.bm25.get_scores(tokenized_query)
        
        # Normalize BM25 scores to 0-1 range
        if bm25_scores.max() > 0:
            bm25_scores = bm25_scores / bm25_scores.max()
        
        # Combine scores
        combined_scores = {}
        for idx in range(len(self.passages)):
            vector_score = vector_scores[np.where(vector_indices == idx)[0][0]] if idx in vector_indices else 0.0
            bm25_score = bm25_scores[idx]
            combined_score = (vector_weight * vector_score) + (bm25_weight * bm25_score)
            combined_scores[idx] = combined_score
        
        # Sort by combined score
        sorted_indices = sorted(combined_scores.keys(), key=lambda x: combined_scores[x], reverse=True)
        
        # Apply scope filter if provided
        results = []
        for idx in sorted_indices:
            passage = self.passages[idx]
            
            # Scope filtering
            if scope_filter:
                passage_tags = passage.get("scope_tags", [])
                if not any(tag in passage_tags for tag in scope_filter):
                    continue
            
            results.append((passage, combined_scores[idx]))
            
            if len(results) >= top_k:
                break
        
        return results
    
    def save(self, path: str):
        """Save index and passages to disk."""
        os.makedirs(path, exist_ok=True)
        
        # Save FAISS index
        faiss.write_index(self.index, os.path.join(path, "faiss.index"))
        
        # Save passages and BM25
        with open(os.path.join(path, "passages.pkl"), "wb") as f:
            pickle.dump({
                "passages": self.passages,
                "tokenized_corpus": self.tokenized_corpus
            }, f)
    
    def load(self, path: str):
        """Load index and passages from disk."""
        # Load FAISS index
        self.index = faiss.read_index(os.path.join(path, "faiss.index"))
        
        # Load passages and rebuild BM25
        with open(os.path.join(path, "passages.pkl"), "rb") as f:
            data = pickle.load(f)
            self.passages = data["passages"]
            self.tokenized_corpus = data["tokenized_corpus"]
            self.bm25 = BM25Okapi(self.tokenized_corpus)
    
    def clear(self):
        """Clear all passages and rebuild index."""
        self.index = faiss.IndexFlatIP(self.dimension)
        self.passages = []
        self.tokenized_corpus = []
        self.bm25 = None


# Global instance
_search_engine: Optional[HybridSearchEngine] = None


def get_search_engine() -> HybridSearchEngine:
    """Get or create global search engine instance."""
    global _search_engine
    if _search_engine is None:
        embedding_model = os.getenv("EMBEDDING_MODEL", "sentence-transformers/all-MiniLM-L6-v2")
        _search_engine = HybridSearchEngine(embedding_model)
    return _search_engine


def rebuild_search_index(db_session):
    """Rebuild search index from database."""
    from app.models.db_models import Document, Passage, DocumentStatus
    
    engine = get_search_engine()
    engine.clear()
    
    # Get all active documents
    documents = db_session.query(Document).filter(
        Document.status == DocumentStatus.ACTIVE
    ).all()
    
    passages_data = []
    for doc in documents:
        for passage in doc.passages:
            passages_data.append({
                "id": passage.id,
                "text": passage.text,
                "document_id": doc.id,
                "document_title": doc.title,
                "document_version": doc.version,
                "effective_date": doc.effective_date,
                "section": passage.section,
                "scope_tags": doc.scope_tags or []
            })
    
    if passages_data:
        engine.add_passages(passages_data)
    
    return len(passages_data)

