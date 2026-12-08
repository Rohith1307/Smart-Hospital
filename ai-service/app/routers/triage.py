"""Triage router — POST /api/triage/assess, GET /api/triage/health, GET /api/triage/model-info"""
from fastapi import APIRouter
from app.models.schemas import TriageRequest, TriageResponse, HealthResponse, ModelInfoResponse
from app.services.triage_service import assess_triage, MODEL_VERSION, SCORE_TYPE

router = APIRouter(prefix="/api/triage", tags=["Triage"])


@router.post("/assess", response_model=TriageResponse, summary="Submit patient data for triage assessment")
async def triage_assess(request: TriageRequest) -> TriageResponse:
    """
    Accepts patient symptom and vital sign data, returns a demo rule-based urgency assessment.

    **DISCLAIMER:** This endpoint produces demonstration output only. It is not clinically validated
    and must not be used for real patient care decisions.
    """
    return assess_triage(request)


@router.get("/health", response_model=HealthResponse, summary="Service health check")
async def health_check() -> HealthResponse:
    return HealthResponse(status="UP", service="medicore-ai-service", version=MODEL_VERSION)


@router.get("/model-info", response_model=ModelInfoResponse, summary="Triage model metadata")
async def model_info() -> ModelInfoResponse:
    return ModelInfoResponse(
        modelType="DEMO_RULE_BASED",
        modelVersion=MODEL_VERSION,
        scoreType=SCORE_TYPE,
        description=(
            "A transparent, rule-based demonstration triage system. "
            "Risk score (0-100) is computed from patient-reported severity and vital sign patterns. "
            "This system has NOT been clinically validated and is for demonstration purposes only."
        ),
        limitations=[
            "Not clinically validated",
            "Emergency rules not reviewed by qualified clinicians",
            "Trained on no real patient data",
            "Score is a demonstration value, not a medical probability",
            "Should not be used without qualified clinician oversight",
        ],
        datasetNote="No real patient data used. All logic is rule-based for demonstration.",
    )