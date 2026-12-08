"""
MediCore AI — FastAPI Triage Microservice
Runs independently on port 8000.
Spring Boot backend calls POST /api/triage/assess.
"""
from fastapi import FastAPI
from fastapi.middleware.cors import CORSMiddleware
import os

from app.routers import triage

app = FastAPI(
    title="MediCore AI — Triage Service",
    description=(
        "Demo rule-based patient triage microservice. "
        "NOT clinically validated. For demonstration and development only."
    ),
    version="1.0.0",
    docs_url="/docs",
    redoc_url="/redoc",
)

# CORS — allow Spring Boot backend and local dev
allowed_origins = os.getenv("CORS_ALLOWED_ORIGINS", "http://localhost:8080,http://localhost:3000,http://localhost:5173").split(",")

app.add_middleware(
    CORSMiddleware,
    allow_origins=allowed_origins,
    allow_credentials=True,
    allow_methods=["*"],
    allow_headers=["*"],
)

app.include_router(triage.router)


@app.get("/", include_in_schema=False)
async def root():
    return {"message": "MediCore AI Triage Service is running. See /docs for API documentation."}