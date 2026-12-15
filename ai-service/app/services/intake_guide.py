"""Non-diagnostic follow-up questions for the patient intake form."""

from app.models.schemas import IntakeGuideRequest, IntakeGuideResponse


def build_intake_guide(request: IntakeGuideRequest) -> IntakeGuideResponse:
    symptom = request.primarySymptom.lower()
    if any(word in symptom for word in ("pain", "ache", "sore")):
        question = "Where do you feel it, and how has it changed since it began?"
    elif any(word in symptom for word in ("cough", "breath", "wheez")):
        question = "When did it begin, and what other changes have you noticed?"
    elif any(word in symptom for word in ("rash", "itch", "skin")):
        question = "Where did you first notice it, and has it changed?"
    else:
        question = "What else would you like your care team to know about this symptom?"
    return IntakeGuideResponse(followUpQuestion=question)
