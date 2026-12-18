from fastapi.testclient import TestClient
import asyncio
import httpx
import json

from app.main import app
from app.models.schemas import CareGuideRequest, CareGuideTurn
from app.services import care_guide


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


def test_care_guide_routes_app_question_and_avoids_treatment_advice():
    appointment = client.post("/api/triage/chat", json={"message": "How do I book an appointment?", "role": "patient"})
    assert appointment.status_code == 200
    assert appointment.json()["actionPath"] == "/patient/appointments"
    health = client.post("/api/triage/chat", json={"message": "What medicine should I take for my fever?", "role": "patient"})
    assert health.status_code == 200
    assert "cannot diagnose or recommend treatment" in health.json()["reply"]


def test_care_guide_reports_online_unavailable_without_key(monkeypatch):
    monkeypatch.delenv("GROQ_API_KEY", raising=False)
    capabilities = client.get("/api/triage/chat-capabilities")
    assert capabilities.json() == {"onlineAvailable": False}
    answer = client.post("/api/triage/chat", json={"message": "Tell me about MediCore AI", "role": "patient", "allowOnline": True})
    assert answer.json()["source"] == "built_in"


def test_care_guide_introduces_itself_with_options():
    response = client.post("/api/triage/chat", json={"message": "who are you", "role": "patient"})
    assert response.json()["reply"].startswith("Hello, I’m the MediCore AI Care Guide")
    assert response.json()["showOptions"] is True


def test_online_care_guide_answers_general_questions_without_app_shortcuts(monkeypatch):
    monkeypatch.setenv("GROQ_API_KEY", "test-key")
    monkeypatch.setenv("CARE_GUIDE_ONLINE_ENABLED", "true")
    calls = []

    def handle(request):
        calls.append(request)
        return httpx.Response(200, json={"choices": [{"message": {"content": "Open the dashboard to begin."}}]})

    real_client = httpx.AsyncClient
    monkeypatch.setattr(care_guide.httpx, "AsyncClient", lambda **kwargs: real_client(transport=httpx.MockTransport(handle), **kwargs))
    answer = asyncio.run(care_guide.answer_online(CareGuideRequest(message="What does the MediCore dashboard do?", role="patient", allowOnline=True)))
    assert answer.source == "hosted"
    assert len(calls) == 1
    general = client.post("/api/triage/chat", json={"message": "Can you suggest a book about ancient Rome?", "role": "patient", "allowOnline": True})
    assert general.json()["source"] == "hosted"
    assert general.json()["actionPath"] is None
    assert len(calls) == 2
    opted_out = client.post("/api/triage/chat", json={"message": "Can you explain photosynthesis?", "role": "patient", "allowOnline": False})
    assert opted_out.json()["source"] == "built_in"
    assert len(calls) == 2
    blocked = asyncio.run(care_guide.answer_online(CareGuideRequest(message="What dose should I take?", role="patient", allowOnline=True)))
    assert blocked is None
    assert len(calls) == 2


def test_online_care_guide_uses_short_history_and_keeps_navigation(monkeypatch):
    monkeypatch.setenv("GROQ_API_KEY", "test-key")
    monkeypatch.setenv("CARE_GUIDE_ONLINE_ENABLED", "true")
    calls = []

    def handle(request):
        calls.append(json.loads(request.content))
        return httpx.Response(200, json={"choices": [{"message": {"content": "Open Appointments and choose a time."}}]})

    real_client = httpx.AsyncClient
    monkeypatch.setattr(care_guide.httpx, "AsyncClient", lambda **kwargs: real_client(transport=httpx.MockTransport(handle), **kwargs))
    response = client.post("/api/triage/chat", json={"message": "How do I book an appointment?", "role": "patient", "allowOnline": True})
    assert response.json()["source"] == "hosted"
    assert response.json()["actionPath"] == "/patient/appointments"

    follow_up = CareGuideRequest(message="Can you explain that?", role="patient", allowOnline=True,
                                  history=[CareGuideTurn(role="user", content="Where are appointments?"),
                                           CareGuideTurn(role="assistant", content="Open the Appointments page.")])
    assert asyncio.run(care_guide.answer_online(follow_up)).source == "hosted"
    assert calls[-1]["messages"][1:] == [
        {"role": "user", "content": "Where are appointments?"},
        {"role": "assistant", "content": "Open the Appointments page."},
        {"role": "user", "content": "Can you explain that?"},
    ]

    private_follow_up = CareGuideRequest(message="Can you explain that?", role="patient", allowOnline=True,
                                          history=[CareGuideTurn(role="user", content="I have chest pain")])
    assert asyncio.run(care_guide.answer_online(private_follow_up)).source == "hosted"
    assert calls[-1]["messages"][1:] == [{"role": "user", "content": "Can you explain that?"}]
    assert len(calls) == 3
