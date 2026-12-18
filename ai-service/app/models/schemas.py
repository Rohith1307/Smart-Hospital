"""
Pydantic schemas for MediCore AI triage microservice.
All fields validated before processing.
"""
from pydantic import BaseModel, Field, field_validator
from typing import Optional, List, Literal
from enum import Enum


class UrgencyLevel(str, Enum):
    CRITICAL = "CRITICAL"
    HIGH = "HIGH"
    MODERATE = "MODERATE"
    LOW = "LOW"


class IntakeGuideRequest(BaseModel):
    primarySymptom: str = Field(min_length=1, max_length=200)


class IntakeGuideResponse(BaseModel):
    followUpQuestion: str


class CareGuideTurn(BaseModel):
    role: Literal["user", "assistant"]
    content: str = Field(min_length=1, max_length=500)


class CareGuideRequest(BaseModel):
    message: str = Field(min_length=1, max_length=1000)
    role: Literal["patient", "doctor", "nurse"]
    allowOnline: bool = False
    history: List[CareGuideTurn] = Field(default_factory=list, max_length=6)


class CareGuideResponse(BaseModel):
    reply: str
    actionLabel: Optional[str] = None
    actionPath: Optional[str] = None
    source: Literal["built_in", "hosted"] = "built_in"
    showOptions: bool = False


class CareGuideCapabilities(BaseModel):
    onlineAvailable: bool


class TriageRequest(BaseModel):
    age: int = Field(ge=0, le=150, description="Patient age in years")
    primarySymptom: str = Field(min_length=1, max_length=200)
    symptomDescription: Optional[str] = Field(default="", max_length=2000)
    symptomDuration: Optional[str] = Field(default="", max_length=100)
    severityScore: int = Field(ge=1, le=10, description="Patient-reported severity 1-10")

    # Vitals (all optional — patient may not have all values)
    temperature: Optional[float] = Field(default=None, ge=30.0, le=45.0, description="Celsius")
    heartRate: Optional[int] = Field(default=None, ge=1, le=350, description="bpm")
    bloodPressure: Optional[str] = Field(default=None, description="Format: 120/80")
    oxygenSaturation: Optional[int] = Field(default=None, ge=1, le=100, description="SpO2 %")
    respiratoryRate: Optional[int] = Field(default=None, ge=1, le=100, description="breaths/min")

    relevantHistory: Optional[str] = Field(default="", max_length=5000)
    allergies: Optional[str] = Field(default="", max_length=5000)
    currentMedications: Optional[str] = Field(default="", max_length=5000)

    @field_validator("bloodPressure")
    def validate_blood_pressure(cls, v):
        if v and v.strip():
            parts = v.split("/")
            if len(parts) != 2:
                raise ValueError("Blood pressure must be in format 120/80")
            try:
                systolic, diastolic = int(parts[0]), int(parts[1])
                if not (40 <= systolic <= 300 and 20 <= diastolic <= 200):
                    raise ValueError("Blood pressure values out of plausible range")
            except ValueError as e:
                raise ValueError(str(e))
        return v


class TriageResponse(BaseModel):
    urgencyLevel: UrgencyLevel
    riskScore: int = Field(ge=0, le=100)
    scoreType: str
    recommendedSpecialty: str
    riskFactors: List[str]
    recommendedAction: str
    requiresHumanReview: bool = True
    modelVersion: str
    disclaimer: str = (
        "This rule-based assessment has not been clinically validated and is not a diagnosis. "
        "A qualified clinician must review the result before making care decisions. "
        "If you believe you are experiencing a medical emergency, contact emergency services immediately."
    )


class HealthResponse(BaseModel):
    status: str
    service: str
    version: str


class ModelInfoResponse(BaseModel):
    modelType: str
    modelVersion: str
    scoreType: str
    description: str
    limitations: List[str]
    datasetNote: str
