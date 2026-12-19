"""Initialize database and seed demo data."""
import sys
import os
sys.path.insert(0, os.path.abspath(os.path.join(os.path.dirname(__file__), '..')))

from datetime import datetime, timedelta
from app.database import engine, Base, SessionLocal
from app.models.db_models import Document, Passage, DocumentStatus, EvalCase
from app.retrieval.hybrid_search import rebuild_search_index


def chunk_text(text: str, chunk_size: int = 500) -> list:
    """Simple text chunking."""
    words = text.split()
    chunks = []
    current = []
    current_len = 0
    
    for word in words:
        current.append(word)
        current_len += len(word) + 1
        
        if current_len >= chunk_size:
            chunks.append(" ".join(current))
            current = []
            current_len = 0
    
    if current:
        chunks.append(" ".join(current))
    
    return chunks


def init_database():
    """Create all tables."""
    print("Creating database tables...")
    Base.metadata.create_all(bind=engine)
    print("✓ Tables created")


def seed_demo_data():
    """Seed demo data for university reimbursement scenario."""
    db = SessionLocal()
    
    try:
        # Clear existing data
        db.query(Passage).delete()
        db.query(Document).delete()
        db.query(EvalCase).delete()
        db.commit()
        
        print("\nSeeding demo documents...")
        
        # Document 1: Older circular about train fares
        older_date = datetime(2023, 1, 15)
        doc1_content = """
CIRCULAR NO. 42/2023
Date: January 15, 2023
Subject: Student Competition Travel Reimbursement Policy

All students participating in inter-university competitions are eligible for travel expense reimbursement. 
The university will cover train fares (AC 3-tier or lower) for travel to competition venues within India.

Students must submit original tickets and boarding passes within 30 days of travel completion.
Reimbursement will be processed within 15 working days of claim submission.

Claims should be submitted to the Finance Office with:
1. Original travel tickets
2. Competition participation certificate
3. Dean's approval letter

For any queries, contact the Finance Office at finance@university.edu
        """
        
        doc1 = Document(
            title="Student Competition Travel Reimbursement - Train Fares",
            content=doc1_content,
            version=1,
            status=DocumentStatus.ACTIVE,
            effective_date=older_date,
            scope_tags=["train_travel", "student_reimbursement", "competitions"],
            meta={"circular_no": "42/2023"}
        )
        db.add(doc1)
        db.flush()
        
        # Create passages for doc1
        for i, chunk in enumerate(chunk_text(doc1_content, 400)):
            passage = Passage(
                document_id=doc1.id,
                text=chunk,
                section=f"Section {i+1}"
            )
            db.add(passage)
        
        # Document 2: Newer notice restricting to approved events
        newer_date = datetime(2024, 1, 1)
        doc2_content = """
NOTICE NO. 03/2024
Date: January 1, 2024
Subject: Updated Reimbursement Policy - Approved Events Only

EFFECTIVE IMMEDIATELY

This notice supersedes the scope of Circular 42/2023 regarding competition travel reimbursement.

IMPORTANT CHANGE:
Travel reimbursement is now limited to APPROVED EVENTS ONLY. The university will only reimburse travel 
expenses for competitions that have received prior approval from the Dean of Students.

Event Approval Process:
1. Submit event details to Dean's office at least 30 days before travel
2. Include event official invitation and competition details
3. Wait for written approval before making travel arrangements

Approved events list is maintained by the Dean's office and updated monthly.
Check approval status before booking travel.

The policy on eligible expense types (train fares) remains unchanged from Circular 42/2023.
Students must still submit original tickets and participation certificates.

For event approval status, contact deanoffice@university.edu
        """
        
        doc2 = Document(
            title="Updated Policy - Approved Events Only",
            content=doc2_content,
            version=1,
            status=DocumentStatus.ACTIVE,
            effective_date=newer_date,
            supersedes_id=doc1.id,  # This supersedes doc1's scope
            scope_tags=["approved_events", "train_travel", "student_reimbursement"],
            meta={"notice_no": "03/2024", "supersedes": "42/2023"}
        )
        db.add(doc2)
        db.flush()
        
        for i, chunk in enumerate(chunk_text(doc2_content, 400)):
            passage = Passage(
                document_id=doc2.id,
                text=chunk,
                section=f"Section {i+1}"
            )
            db.add(passage)
        
        # Document 3: Unrelated document (noise for retrieval testing)
        doc3_content = """
MEMO NO. 15/2024
Date: February 1, 2024
Subject: Library Late Fee Policy

Students who return library books after the due date will incur late fees.
Late fee structure:
- First week: ₹5 per day
- Second week onwards: ₹10 per day

Maximum late fee is capped at ₹500 per book.
Students can renew books online through the library portal if no one else has requested the book.

Three renewals are permitted per book, each for a 14-day period.
For any library-related queries, contact library@university.edu
        """
        
        doc3 = Document(
            title="Library Late Fee Policy",
            content=doc3_content,
            version=1,
            status=DocumentStatus.ACTIVE,
            effective_date=datetime(2024, 2, 1),
            scope_tags=["library", "fees"],
            meta={"memo_no": "15/2024"}
        )
        db.add(doc3)
        db.flush()
        
        for i, chunk in enumerate(chunk_text(doc3_content, 400)):
            passage = Passage(
                document_id=doc3.id,
                text=chunk,
                section=f"Section {i+1}"
            )
            db.add(passage)
        
        print(f"✓ Created {db.query(Document).count()} documents")
        print(f"✓ Created {db.query(Passage).count()} passages")
        
        # Seed evaluation test cases
        print("\nSeeding evaluation test cases...")
        
        cases = [
            EvalCase(
                name="Demo: All travel expenses claim",
                category="overbroad_claim",
                input_text="All competition travel expenses qualify for reimbursement.",
                expected_verdicts={
                    "All competition travel expenses qualify for reimbursement.": "contradicted"
                },
                meta={"demo": True}
            ),
            EvalCase(
                name="Demo: Train fares for approved events",
                category="conditionally_supported",
                input_text="Train fares are covered for approved competition events.",
                expected_verdicts={
                    "Train fares are covered for approved competition events.": "conditionally_supported"
                },
                meta={"demo": True}
            ),
            EvalCase(
                name="Demo: Accommodation coverage",
                category="unsupported",
                input_text="Hotel accommodation for competition travel is reimbursed.",
                expected_verdicts={
                    "Hotel accommodation for competition travel is reimbursed.": "unsupported"
                },
                meta={"demo": True}
            ),
            EvalCase(
                name="Outdated policy: Old circular only",
                category="outdated_policy",
                input_text="Students can get reimbursement for any competition travel.",
                expected_verdicts={
                    "Students can get reimbursement for any competition travel.": "contradicted"
                },
                meta={}
            ),
            EvalCase(
                name="Partial scope: Train but not all transport",
                category="partial_scope",
                input_text="All transportation costs are covered for competitions.",
                expected_verdicts={
                    "All transportation costs are covered for competitions.": "partially_supported"
                },
                meta={}
            ),
            EvalCase(
                name="Supported: Train fares with conditions",
                category="fully_supported",
                input_text="AC 3-tier train tickets for approved events qualify.",
                expected_verdicts={
                    "AC 3-tier train tickets for approved events qualify.": "conditionally_supported"
                },
                meta={}
            )
        ]
        
        for case in cases:
            db.add(case)
        
        print(f"✓ Created {len(cases)} evaluation cases")
        
        db.commit()
        print("\n✓ All demo data seeded successfully")
        
        # Rebuild search index
        print("\nRebuilding search index...")
        count = rebuild_search_index(db)
        print(f"✓ Search index built with {count} passages")
        
    except Exception as e:
        print(f"✗ Error seeding data: {e}")
        db.rollback()
        raise
    finally:
        db.close()


if __name__ == "__main__":
    print("=" * 50)
    print("TruthEngine Database Initialization")
    print("=" * 50)
    
    init_database()
    seed_demo_data()
    
    print("\n" + "=" * 50)
    print("✓ Database ready!")
    print("=" * 50)

