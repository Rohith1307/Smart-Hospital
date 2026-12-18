"""Triage router — POST /api/triage/assess, GET /api/triage/health, GET /api/triage/model-info"""
from fastapi import APIRouter
from app.models.schemas import TriageRequest, TriageResponse, HealthResponse, ModelInfoResponse, IntakeGuideRequest, IntakeGuideResponse, CareGuideRequest, CareGuideResponse, CareGuideCapabilities
from app.services.triage_service import assess_triage, MODEL_VERSION, SCORE_TYPE
from app.services.intake_guide import build_intake_guide
from app.services.care_guide import reply_to_care_question, answer_online, online_available, is_health_question, is_app_question

router = APIRouter(prefix="/api/triage", tags=["Triage"])


@router.post("/chat", response_model=CareGuideResponse, summary="Answer a Care Guide question")
async def care_guide_chat(request: CareGuideRequest) -> CareGuideResponse:
    local_reply = reply_to_care_question(request)
    if is_health_question(request.message) or local_reply.reply.startswith("If this may be an emergency"):
        return local_reply
    online_reply = await answer_online(request)
    if online_reply:
        if is_app_question(request.message):
            online_reply.actionLabel = local_reply.actionLabel
            online_reply.actionPath = local_reply.actionPath
        return online_reply
    return local_reply


@router.get("/chat-capabilities", response_model=CareGuideCapabilities)
async def care_guide_capabilities() -> CareGuideCapabilities:
    return CareGuideCapabilities(onlineAvailable=online_available())


@router.post("/guide", response_model=IntakeGuideResponse, summary="Get a non-diagnostic intake question")
async def triage_guide(request: IntakeGuideRequest) -> IntakeGuideResponse:
    return build_intake_guide(request)


@router.post("/assess", response_model=TriageResponse, summary="Submit patient data for triage assessment")
async def triage_assess(request: TriageRequest) -> TriageResponse:
    """
    Accepts patient symptom and vital sign data, returns a rule-based urgency assessment.

    This rule-based output has not been clinically validated. A qualified clinician must review
    the result before making care decisions.
    """
    return assess_triage(request)


@router.get("/health", response_model=HealthResponse, summary="Service health check")
async def health_check() -> HealthResponse:
    return HealthResponse(status="UP", service="medicore-ai-service", version=MODEL_VERSION)


@router.get("/model-info", response_model=ModelInfoResponse, summary="Triage model metadata")
async def model_info() -> ModelInfoResponse:
    return ModelInfoResponse(
        modelType="RULE_BASED",
        modelVersion=MODEL_VERSION,
        scoreType=SCORE_TYPE,
        description=(
            "A transparent, rule-based triage support system. "
            "Risk score (0-100) is computed from patient-reported severity and vital sign patterns. "
            "This system has not been clinically validated and requires qualified clinical review."
        ),
        limitations=[
            "Not clinically validated",
            "Emergency rules not reviewed by qualified clinicians",
            "Trained on no real patient data",
            "Score is a heuristic support value, not a medical probability",
            "Should not be used without qualified clinician oversight",
        ],
        datasetNote="No real patient data used to develop the rule set. All logic is rule-based.",
    )
