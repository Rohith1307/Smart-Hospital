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
