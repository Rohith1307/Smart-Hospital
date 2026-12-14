"""
MediCore AI — Triage Assessment Service

IMPORTANT LIMITATIONS:
This rule-based system has not been clinically validated.
- It has NOT been clinically validated.
- It is NOT suitable for real clinical decision-making.
- Emergency warning rules have NOT been reviewed by qualified clinicians.
- Do NOT present scores as real medical probabilities.
- Do NOT use with real patient data without proper authorization.
- Score type is labeled RULE_BASED_REVIEW_REQUIRED to distinguish it from validated models.
"""
from typing import List, Tuple, Optional
from app.models.schemas import TriageRequest, TriageResponse, UrgencyLevel

MODEL_VERSION = "rules-1.0"
SCORE_TYPE = "RULE_BASED_REVIEW_REQUIRED"


# ── Specialty mapping ──────────────────────────────────────────────────────────
SPECIALTY_KEYWORDS = {
    "Cardiology":        ["chest", "heart", "palpitat", "cardiac", "angina", "arrhythmia"],
    "Neurology":         ["headache", "seizure", "dizz", "stroke", "neuro", "numbness", "weakness", "speech"],
    "Pulmonology":       ["breath", "cough", "asthma", "lung", "wheez", "respiratory", "pneumonia"],
    "Gastroenterology":  ["stomach", "abdomen", "nausea", "vomit", "diarrhea", "bowel", "liver", "gastric"],
    "Orthopedics":       ["bone", "joint", "fracture", "back pain", "knee", "hip", "shoulder", "spine"],
    "Dermatology":       ["skin", "rash", "itch", "hives", "wound", "sore", "lesion"],
    "Pediatrics":        ["child", "infant", "baby", "pediatric", "newborn"],
    "Nephrology":        ["kidney", "urin", "renal", "dialysis"],
    "Endocrinology":     ["diabetes", "thyroid", "insulin", "hormone"],
    "Psychiatry":        ["anxiety", "depression", "mental", "panic", "suicid", "psychi"],
}


def map_to_specialty(symptom: str, description: str = "") -> str:
    combined = (symptom + " " + (description or "")).lower()
    for specialty, keywords in SPECIALTY_KEYWORDS.items():
        if any(kw in combined for kw in keywords):
            return specialty
    return "General Medicine"


# ── Risk factor evaluation ─────────────────────────────────────────────────────
def evaluate_risk_factors(req: TriageRequest) -> Tuple[List[str], int]:
    """
    Returns (risk_factor_descriptions, cumulative_score_addition).
    Score additions are heuristic values, not medical probabilities.
    """
    factors: List[str] = []
    score_add = 0

    # Severity
    if req.severityScore >= 8:
        factors.append("High patient-reported symptom severity")
        score_add += 20
    elif req.severityScore >= 6:
        factors.append("Moderate-high patient-reported symptom severity")
        score_add += 10

    # SpO2
    if req.oxygenSaturation is not None:
        if req.oxygenSaturation < 88:
            factors.append(f"Critically low oxygen saturation ({req.oxygenSaturation}%)")
            score_add += 30
        elif req.oxygenSaturation < 92:
            factors.append(f"Low oxygen saturation ({req.oxygenSaturation}%)")
            score_add += 20
        elif req.oxygenSaturation < 95:
            factors.append(f"Mildly reduced oxygen saturation ({req.oxygenSaturation}%)")
            score_add += 8

    # Heart rate
    if req.heartRate is not None:
        if req.heartRate < 40 or req.heartRate > 150:
            factors.append(f"Heart rate significantly outside normal range ({req.heartRate} bpm)")
            score_add += 25
        elif req.heartRate < 50 or req.heartRate > 120:
            factors.append(f"Heart rate outside normal range ({req.heartRate} bpm)")
            score_add += 12

    # Temperature
    if req.temperature is not None:
        if req.temperature < 35.0:
            factors.append(f"Hypothermia indicated ({req.temperature}°C)")
            score_add += 25
        elif req.temperature > 40.0:
            factors.append(f"High fever ({req.temperature}°C)")
            score_add += 20
        elif req.temperature > 38.5:
            factors.append(f"Elevated temperature ({req.temperature}°C)")
            score_add += 10
        elif req.temperature < 35.5:
            factors.append(f"Sub-normal temperature ({req.temperature}°C)")
            score_add += 15

    # Respiratory rate
    if req.respiratoryRate is not None:
        if req.respiratoryRate > 30 or req.respiratoryRate < 8:
            factors.append(f"Respiratory rate outside normal range ({req.respiratoryRate} breaths/min)")
            score_add += 20
        elif req.respiratoryRate > 24:
            factors.append(f"Elevated respiratory rate ({req.respiratoryRate} breaths/min)")
            score_add += 10

    # Blood pressure (systolic)
    if req.bloodPressure:
        try:
            systolic = int(req.bloodPressure.split("/")[0])
            if systolic >= 180 or systolic < 80:
                factors.append(f"Blood pressure significantly abnormal ({req.bloodPressure} mmHg)")
                score_add += 20
            elif systolic >= 160 or systolic < 90:
                factors.append(f"Blood pressure outside normal range ({req.bloodPressure} mmHg)")
                score_add += 10
        except (ValueError, IndexError):
            pass

    # Age
    if req.age is not None and req.age > 0:
        if req.age > 75 or req.age < 2:
            factors.append("Age-related elevated risk group")
            score_add += 10
        elif req.age > 65:
            factors.append("Older adult age group")
            score_add += 5

    # Emergency keyword check
    emergency_keywords = ["chest pain", "can't breathe", "cannot breathe", "unconscious",
                          "unresponsive", "severe bleeding", "stroke", "heart attack", "suicide"]
    symptom_text = (req.primarySymptom + " " + (req.symptomDescription or "")).lower()
    if any(kw in symptom_text for kw in emergency_keywords):
        factors.append("Potential emergency symptom pattern detected — urgent clinical review required")
        score_add += 25

    return factors, score_add


def classify_urgency(score: int) -> Tuple[UrgencyLevel, str]:
    if score >= 75:
        return UrgencyLevel.CRITICAL, "Immediate clinical evaluation required — do not delay"
    elif score >= 55:
        return UrgencyLevel.HIGH, "Prompt clinical evaluation strongly recommended"
    elif score >= 35:
        return UrgencyLevel.MODERATE, "Clinical evaluation within a reasonable timeframe"
    else:
        return UrgencyLevel.LOW, "Routine clinical evaluation"


def assess_triage(req: TriageRequest) -> TriageResponse:
    """
    Produce a rule-based triage assessment for clinician review.
    Base score = severityScore * 7 (max 70), then add risk factor adjustments.
    Total capped at 100.
    """
    base_score = req.severityScore * 7
    risk_factors, score_add = evaluate_risk_factors(req)
    total_score = min(base_score + score_add, 100)

    urgency, action = classify_urgency(total_score)
    specialty = map_to_specialty(req.primarySymptom, req.symptomDescription)

    if not risk_factors:
        risk_factors = ["No specific high-risk vital sign patterns detected by the current rules"]

    return TriageResponse(
        urgencyLevel=urgency,
        riskScore=total_score,
        scoreType=SCORE_TYPE,
        recommendedSpecialty=specialty,
        riskFactors=risk_factors,
        recommendedAction=action,
        requiresHumanReview=True,
        modelVersion=MODEL_VERSION,
    )
