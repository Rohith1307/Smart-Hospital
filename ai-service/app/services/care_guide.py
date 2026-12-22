"""Care Guide answers app and general questions without providing medical advice."""

import re
import os

import httpx

from app.models.schemas import CareGuideRequest, CareGuideResponse


def _has(text: str, *words: str) -> bool:
    return any(re.search(r"\b" + re.escape(word) + r"\b", text) for word in words)


def online_available() -> bool:
    return bool(os.getenv("GROQ_API_KEY", "").strip()) and os.getenv("CARE_GUIDE_ONLINE_ENABLED", "false").lower() == "true"


def is_health_question(text: str) -> bool:
    return _has(text.lower(), "emergency", "pain", "fever", "cough", "rash", "diagnosis", "medicine", "medication", "treatment", "dose", "dosage", "symptom", "symptoms", "sick", "unwell", "dizzy", "headache", "breath", "bleeding", "pregnant")


def is_app_question(text: str) -> bool:
    return _has(text.lower(), "medicore", "app", "dashboard", "page", "menu", "account", "login", "settings", "appointment", "appointments", "notification", "notifications", "record", "records", "queue", "intake", "profile", "photo")


def contains_private_details(text: str) -> bool:
    return is_health_question(text) or bool(re.search(r"[\w.+-]+@[\w.-]+\.[A-Za-z]{2,}|\+?\d[\d\s()-]{7,}\d", text))


async def answer_online(request: CareGuideRequest) -> CareGuideResponse | None:
    if not request.allowOnline or not online_available() or contains_private_details(request.message):
        return None
    history = request.history[-6:]
    private_indices = [index for index, turn in enumerate(history) if contains_private_details(turn.content)]
    if private_indices:
        history = history[private_indices[-1] + 1:]
    prompt = (f"You are MediCore AI's helpful assistant for a {request.role}. Answer general knowledge, writing, learning, and app-use questions. "
              "Patients can use appointments, records, prescriptions, notifications, settings, and symptom assessment. "
              "Doctors have a patient queue and records; nurses have patient intake and assigned patients. "
              "When discussing MediCore AI, only describe features available to this role. Do not claim access to live account data or current events. "
              "Do not diagnose, triage, or recommend treatments or medication. "
              "If the question concerns health or an emergency, ask the user to contact a clinician or local emergency services. "
              "Keep answers brief and clear.")
    try:
        async with httpx.AsyncClient(timeout=6) as client:
            response = await client.post(
                "https://api.groq.com/openai/v1/chat/completions",
                headers={"Authorization": f"Bearer {os.environ['GROQ_API_KEY']}", "Content-Type": "application/json"},
                json={"model": os.getenv("GROQ_MODEL", "openai/gpt-oss-20b"), "messages": [
                    {"role": "system", "content": prompt},
                    *(turn.model_dump() for turn in history),
                    {"role": "user", "content": request.message}],
                    "max_tokens": 240, "temperature": 0.2},
            )
            response.raise_for_status()
            answer = response.json()["choices"][0]["message"]["content"]
            if isinstance(answer, str) and answer.strip():
                return CareGuideResponse(reply=answer.strip()[:1500], source="hosted")
    except (httpx.HTTPError, KeyError, IndexError, TypeError, ValueError):
        pass
    return None


def reply_to_care_question(request: CareGuideRequest) -> CareGuideResponse:
    text = request.message.lower().strip()
    role = request.role
    introduction = {
        "patient": "Hello, I’m the MediCore AI Care Guide. How can I help you today? I can guide you to appointments, medical records, symptom assessments, and account settings. Choose a suggested question below or type your own.",
        "doctor": "Hello, I’m the MediCore AI Care Guide. How can I help you today? I can guide you to the patient queue, appointments, patient records, and account settings. Choose a suggested question below or type your own.",
        "nurse": "Hello, I’m the MediCore AI Care Guide. How can I help you today? I can guide you to patient intake, assigned patients, appointments, and account settings. Choose a suggested question below or type your own.",
    }[role]
    if _has(text, "who are you", "what can you do", "ask some questions", "how can you help"):
        return CareGuideResponse(reply=introduction, showOptions=True)
    if _has(text, "emergency", "chest pain", "can't breathe", "cannot breathe", "severe bleeding", "unconscious"):
        return CareGuideResponse(reply="If this may be an emergency, contact local emergency services immediately. The Care Guide cannot assess an emergency or replace urgent care.")
    if is_health_question(text):
        if role == "patient":
            return CareGuideResponse(reply="I can help you share what you are experiencing with your care team. Use the symptom assessment to record your symptoms, how long they have lasted, and any vital signs you have. A clinician reviews the result; I cannot diagnose or recommend treatment.", actionLabel="Start symptom assessment", actionPath="/patient/assessment")
        return CareGuideResponse(reply="Open the patient queue or record to review the information available to your care team. Clinical decisions remain with qualified staff.", actionLabel="Open patient queue" if role == "doctor" else "Open patient intake", actionPath="/doctor/queue" if role == "doctor" else "/nurse/intake")
    if _has(text, "appointment", "appointments", "book", "schedule", "visit"):
        return CareGuideResponse(reply="You can view your appointments in the Appointments section." + (" Patients can book a new appointment there." if role == "patient" else " Your workspace shows the visits relevant to your role."), actionLabel="Open appointments", actionPath=f"/{role}/appointments")
    if _has(text, "notification", "notifications", "alert", "updates"):
        return CareGuideResponse(reply="Your recent updates are in Notifications. Open a notification to review it and mark it as read.", actionLabel="Open notifications", actionPath=f"/{role}/notifications")
    if _has(text, "profile", "photo", "picture", "settings", "account", "password", "help", "contact"):
        return CareGuideResponse(reply="Open Settings to review your account, update your profile image, change display preferences, and find Help and Contact options. For account access problems, contact your hospital’s support desk.", actionLabel="Open settings", actionPath=f"/{role}/settings")
    if _has(text, "record", "records", "prescription", "prescriptions"):
        path = "/patient/records" if role == "patient" else "/doctor/patients" if role == "doctor" else "/nurse/records"
        return CareGuideResponse(reply="Open the records available in your workspace to review care information. Access depends on your role and assignments.", actionLabel="Open records", actionPath=path)
    if _has(text, "assigned", "assignment") and role == "nurse":
        return CareGuideResponse(reply="Open My patients to view the patients assigned to you.", actionLabel="Open my patients", actionPath="/nurse/assignments")
    if _has(text, "queue", "intake", "vital", "vitals") and role != "patient":
        path = "/doctor/queue" if role == "doctor" else "/nurse/intake"
        return CareGuideResponse(reply="Your workspace has the current patient worklist. Open it to review the items assigned to your care team.", actionLabel="Open worklist", actionPath=path)
    return CareGuideResponse(reply=introduction, showOptions=True)
