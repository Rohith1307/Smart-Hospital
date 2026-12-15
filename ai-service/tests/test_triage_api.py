from fastapi.testclient import TestClient

from app.main import app


client = TestClient(app)


def test_assessment_accepts_missing_optional_vitals():
    response = client.post(
        "/api/triage/assess",
        json={"age": 35, "primarySymptom": "Headache", "severityScore": 5},
    )

    assert response.status_code == 200
    body = response.json()
    assert body["urgencyLevel"] in {"CRITICAL", "HIGH", "MODERATE", "LOW"}
    assert body["requiresHumanReview"] is True


def test_assessment_requires_age():
    response = client.post(
        "/api/triage/assess",
        json={"primarySymptom": "Headache", "severityScore": 5},
    )

    assert response.status_code == 422


def test_assessment_accepts_saved_profile_context():
    response = client.post(
        "/api/triage/assess",
        json={
            "age": 35,
            "primarySymptom": "Headache",
            "severityScore": 5,
            "relevantHistory": "a" * 4000,
            "allergies": "b" * 2000,
            "currentMedications": "c" * 2000,
        },
    )

    assert response.status_code == 200


def test_guide_asks_follow_up_without_returning_clinical_assessment():
    response = client.post("/api/triage/guide", json={"primarySymptom": "Headache"})

    assert response.status_code == 200
    assert "changed" in response.json()["followUpQuestion"]
    assert set(response.json()) == {"followUpQuestion"}
