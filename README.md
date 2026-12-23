# MediCore AI — Smart Hospital Triage & Patient Portal

> **Intelligent Healthcare. Faster Decisions. Better Care.**

A full-stack healthcare SaaS-style platform connecting patients, doctors, and nurses through AI-assisted triage, real-time clinical queues, appointment management, and medical records.

---

## Project Status

| Phase | Status | Description |
|---|---|---|
| Phase 1 | Complete | Backend foundation — Spring Boot, MySQL, JWT auth |
| Phase 2 | Complete | Core patient, doctor, nurse, and admin modules |
| Phase 3 | Local implementation complete | Python FastAPI triage and Care Guide; online AI needs a hosted service and private provider key |
| Phase 4 | Complete | React frontend |
| Phase 5 | Complete for demo workflows | Frontend, Java API, database, notifications, and built-in Care Guide integrated |
| Phase 6 | Live demo acceptance complete; real-device review pending | Responsive and accessibility checks, builds, automated tests, dependency audit, and synthetic live user flows passed; verify a physical phone and tablet before presenting |
| Phase 7 | Railway demo live; Netlify optional | Railway serves the frontend, Java API, and MySQL; Netlify is prepared but not published |

---

## Technology Stack

| Layer | Technology |
|---|---|
| Frontend | React.js, Tailwind CSS, Framer Motion, Lucide React |
| Backend | Java 21, Spring Boot 3.3, Hibernate, Spring Data JPA |
| Security | Spring Security, JWT, BCrypt |
| Database | MySQL 8.x |
| AI Service | Python 3.x, FastAPI, Pydantic, Scikit-learn |
| Real-time | Spring WebSocket / STOMP |
| API Docs | Swagger / OpenAPI (SpringDoc) |
| Fonts | Samsung Sans, Open Sans |

---

## Repository Structure

```
medicore-ai/
├── frontend/          React application
├── backend/           Spring Boot backend
├── ai-service/        Python FastAPI AI microservice
├── database/
│   ├── schema.sql     Database schema
│   └── seed.sql       Synthetic demo data
└── docs/              Architecture and API docs
```

---

## Prerequisites

- Java 21+
- Maven 3.9+
- Node.js 20+
- Python 3.11+
- MySQL 8.x running locally or remote

---

## Running Locally

For an Oracle Always Free VM deployment, see [deploy/README.md](deploy/README.md). For a no-card Railway interview demo, see [deploy/RAILWAY.md](deploy/RAILWAY.md). To host the frontend separately on Netlify, see [deploy/NETLIFY.md](deploy/NETLIFY.md). The [predeployment checklist](deploy/PREDEPLOY.md) records completed checks and the remaining live checks.

### 1. Database Setup

```bash
mysql -u root -p < database/schema.sql
mysql -u root -p < database/seed.sql
```

### 2. Backend

```bash
cd backend
cp .env.example .env
# Edit .env with your MySQL credentials
mvn spring-boot:run
```

Backend runs at: http://localhost:8080  
Swagger UI: http://localhost:8080/swagger-ui.html

### 3. AI Service (Phase 3)

```bash
cd ai-service
python -m venv venv
venv\Scripts\activate   # Windows
pip install -r requirements.txt
uvicorn app.main:app --reload --port 8000
```

For local Care Guide AI replies, set `GROQ_API_KEY` and `CARE_GUIDE_ONLINE_ENABLED=true` in `ai-service/.env`. The AI service loads this file at startup, while process environment variables take precedence. The Care Guide asks users to opt in before sending eligible questions to the online provider.

On Windows, run `scripts/install-ai-autostart.ps1` once in PowerShell to start and monitor the AI service after each Windows sign-in. This uses the Python environment at `ai-service/venv` and keeps the service running while the user is signed in. Check `http://127.0.0.1:8000/api/triage/chat-capabilities` for `onlineAvailable: true`. Availability still depends on the computer, internet connection, and AI provider being available. Continuous access from other devices requires a hosted deployment of the frontend, backend, database, and AI service.

### 4. Frontend (Phase 4)

```bash
cd frontend
npm install
npm run dev
```

Frontend runs at: http://localhost:5173

---

## Demo Credentials (Synthetic Data Only)

| Email | Password | Role |
|---|---|---|
| admin@medicore.ai | MediCore@123 | Admin |
| sarah.chen@medicore.ai | MediCore@123 | Doctor (Cardiology) |
| james.okafor@medicore.ai | MediCore@123 | Doctor (Neurology) |
| priya.nair@medicore.ai | MediCore@123 | Doctor (General Medicine) |
| maria.santos@medicore.ai | MediCore@123 | Nurse |
| david.kim@medicore.ai | MediCore@123 | Nurse |
| alex.johnson@example.com | MediCore@123 | Patient |
| emma.williams@example.com | MediCore@123 | Patient |
| michael.brown@example.com | MediCore@123 | Patient |

> These are **synthetic accounts for demonstration only**. Never use real patient data.

---

## API Documentation

After starting the backend: http://localhost:8080/swagger-ui.html

### Core Endpoints (Phase 1)

| Method | Endpoint | Access | Description |
|---|---|---|---|
| POST | /api/auth/register | Public | Register new patient |
| POST | /api/auth/login | Public | Login, returns JWT |
| GET | /api/auth/me | Authenticated | Current user profile |
| GET | /api/triage/health | Public | Service health check |

---

## Security Notes

- Passwords are hashed with BCrypt (cost=10)
- JWT tokens expire after 24 hours
- All sensitive endpoints require a valid JWT (`Authorization: Bearer <token>`)
- Role-based access enforced at the backend — hiding a UI element is not security
- Never commit `.env` files or real credentials
- Production uses environment variables only

---

## AI Disclaimer

The AI triage feature is a **decision-support tool** for clinical staff review. It does not diagnose conditions, prescribe treatment, or replace clinical judgment. Assessment output is clearly labeled as demo rule-based or model-based. No clinical validation has been performed. Emergency symptoms require immediate contact with emergency services.

---

## License

For demonstration and portfolio purposes.
