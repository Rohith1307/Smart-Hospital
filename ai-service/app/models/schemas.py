"""
Pydantic schemas for MediCore AI triage microservice.
All fields validated before processing.
"""
from pydantic import BaseModel, Field, field_validator
from typing import Optional, List
from enum import Enum


class UrgencyLevel(str, Enum):
    CRITICAL = "CRITICAL"
    HIGH = "HIGH"
    MODERATE = "MODERATE"
    LOW = "LOW"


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

    relevantHistory: Optional[str] = Field(default="", max_length=2000)
    allergies: Optional[str] = Field(default="", max_length=1000)
    currentMedications: Optional[str] = Field(default="", max_length=1000)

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
        "This assessment is a demonstration decision-support tool produced by rule-based logic. "
        "It has NOT been clinically validated and must NOT be used for real clinical decisions. "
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