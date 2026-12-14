"""Tests for triage assessment service."""
import pytest
from app.models.schemas import TriageRequest
from app.services.triage_service import assess_triage


def make_request(**kwargs):
    defaults = dict(
        age=35, primarySymptom="Headache", severityScore=5,
        symptomDescription="", symptomDuration="1 day",
    )
    defaults.update(kwargs)
    return TriageRequest(**defaults)


def test_low_severity_gives_low_urgency():
    req = make_request(severityScore=2)
    result = assess_triage(req)
    assert result.urgencyLevel.value in ["LOW", "MODERATE"]
    assert result.requiresHumanReview is True


def test_high_severity_critical_vitals_gives_critical():
    req = make_request(
        primarySymptom="Chest pain", severityScore=9,
        oxygenSaturation=85, heartRate=160, temperature=40.5
    )
    result = assess_triage(req)
    assert result.urgencyLevel.value == "CRITICAL"
    assert result.riskScore >= 75


def test_chest_pain_maps_to_cardiology():
    req = make_request(primarySymptom="Severe chest pain radiating to arm")
    result = assess_triage(req)
    assert result.recommendedSpecialty == "Cardiology"


def test_breathing_maps_to_pulmonology():
    req = make_request(primarySymptom="Difficulty breathing and cough")
    result = assess_triage(req)
    assert result.recommendedSpecialty == "Pulmonology"


def test_score_bounded_0_to_100():
    req = make_request(
        severityScore=10, oxygenSaturation=70, heartRate=200,
        temperature=42.0, respiratoryRate=40
    )
    result = assess_triage(req)
    assert 0 <= result.riskScore <= 100


def test_score_type_requires_review():
    req = make_request()
    result = assess_triage(req)
    assert result.scoreType == "RULE_BASED_REVIEW_REQUIRED"


def test_disclaimer_always_present():
    req = make_request()
    result = assess_triage(req)
    assert len(result.disclaimer) > 20


def test_risk_factors_non_empty():
    req = make_request(severityScore=8, heartRate=140)
    result = assess_triage(req)
    assert len(result.riskFactors) > 0
