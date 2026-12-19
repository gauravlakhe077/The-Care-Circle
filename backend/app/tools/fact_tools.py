"""Deterministic fact-checking tools for case-specific verifications."""
from typing import Dict, Any, Optional


class EventApprovalRegistry:
    """Mock registry for checking event approval status."""
    
    def __init__(self):
        # Mock data: event_id -> approval status
        self._registry = {
            "EVT001": {
                "approved": True,
                "event_name": "National Science Olympiad 2024",
                "approval_date": "2024-01-15",
                "approver": "Dean of Students"
            },
            "EVT002": {
                "approved": False,
                "event_name": "Local Hackathon",
                "rejection_reason": "Not on approved list",
                "reviewed_date": "2024-02-01"
            },
            "EVT999": {
                "approved": True,
                "event_name": "Demo Competition",
                "approval_date": "2024-01-01",
                "approver": "System Administrator"
            }
        }
    
    def check_approval(self, event_id: str) -> Dict[str, Any]:
        """
        Check if an event is approved for reimbursement.
        
        Args:
            event_id: Event identifier
            
        Returns:
            Dict with approval status and details
        """
        if event_id in self._registry:
            return self._registry[event_id]
        
        return {
            "approved": None,
            "error": "Event not found in registry"
        }
    
    def add_event(self, event_id: str, approved: bool, details: Dict[str, Any]):
        """Add or update event in registry."""
        self._registry[event_id] = {
            "approved": approved,
            **details
        }


class StudentEligibilityChecker:
    """Mock checker for student eligibility."""
    
    def __init__(self):
        self._students = {
            "STU001": {
                "eligible": True,
                "name": "Demo Student",
                "enrollment_status": "active",
                "academic_standing": "good"
            },
            "STU002": {
                "eligible": False,
                "name": "Inactive Student",
                "enrollment_status": "inactive",
                "reason": "Not currently enrolled"
            }
        }
    
    def check_eligibility(self, student_id: str) -> Dict[str, Any]:
        """Check if a student is eligible for reimbursement."""
        if student_id in self._students:
            return self._students[student_id]
        
        return {
            "eligible": None,
            "error": "Student not found"
        }


class DateRangeChecker:
    """Check if dates fall within policy effective ranges."""
    
    @staticmethod
    def is_date_in_range(
        date_str: str, 
        start_date: Optional[str], 
        end_date: Optional[str]
    ) -> bool:
        """
        Check if a date falls within a range.
        
        Args:
            date_str: Date to check (ISO format)
            start_date: Range start (inclusive, None = no start bound)
            end_date: Range end (inclusive, None = no end bound)
            
        Returns:
            True if date is in range
        """
        from datetime import datetime
        
        try:
            date = datetime.fromisoformat(date_str.replace('Z', '+00:00'))
            
            if start_date:
                start = datetime.fromisoformat(start_date.replace('Z', '+00:00'))
                if date < start:
                    return False
            
            if end_date:
                end = datetime.fromisoformat(end_date.replace('Z', '+00:00'))
                if date > end:
                    return False
            
            return True
        except (ValueError, AttributeError):
            return False


class AmountLimitChecker:
    """Check amount limits from policy."""
    
    def __init__(self):
        self._limits = {
            "train_fare": {"max": 5000, "currency": "INR"},
            "bus_fare": {"max": 2000, "currency": "INR"},
            "accommodation": {"max": 10000, "currency": "INR", "per_night": True},
            "food": {"max": 500, "currency": "INR", "per_day": True}
        }
    
    def check_limit(self, category: str, amount: float) -> Dict[str, Any]:
        """Check if amount is within policy limits."""
        if category.lower() in self._limits:
            limit_info = self._limits[category.lower()]
            within_limit = amount <= limit_info["max"]
            
            return {
                "within_limit": within_limit,
                "max_allowed": limit_info["max"],
                "amount": amount,
                "excess": max(0, amount - limit_info["max"]),
                "currency": limit_info["currency"]
            }
        
        return {
            "within_limit": None,
            "error": f"No limit found for category: {category}"
        }


# Global instances
_event_registry: Optional[EventApprovalRegistry] = None
_eligibility_checker: Optional[StudentEligibilityChecker] = None
_date_checker = DateRangeChecker()
_amount_checker: Optional[AmountLimitChecker] = None


def get_event_registry() -> EventApprovalRegistry:
    """Get global event registry instance."""
    global _event_registry
    if _event_registry is None:
        _event_registry = EventApprovalRegistry()
    return _event_registry


def get_eligibility_checker() -> StudentEligibilityChecker:
    """Get global eligibility checker instance."""
    global _eligibility_checker
    if _eligibility_checker is None:
        _eligibility_checker = StudentEligibilityChecker()
    return _eligibility_checker


def get_date_checker() -> DateRangeChecker:
    """Get date range checker."""
    return _date_checker


def get_amount_checker() -> AmountLimitChecker:
    """Get global amount checker instance."""
    global _amount_checker
    if _amount_checker is None:
        _amount_checker = AmountLimitChecker()
    return _amount_checker
