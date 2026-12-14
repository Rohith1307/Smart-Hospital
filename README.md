# MediCore AI — Smart Hospital Triage & Patient Portal

> **Intelligent Healthcare. Faster Decisions. Better Care.**

A full-stack healthcare SaaS-style platform connecting patients, doctors, and nurses through AI-assisted triage, real-time clinical queues, appointment management, and medical records.

---

## Project Status

| Phase | Status | Description |
|---|---|---|
| Phase 1 | ✅ Implemented | Backend foundation — Spring Boot, MySQL schema, JWT auth |
| Phase 2 | ✅ Implemented | Patient, doctor, and nurse backend modules |
| Phase 3 | ✅ Implemented | Python FastAPI demo triage microservice |
| Phase 4 | 🚧 In progress | React frontend and role-based portals |
| Phase 5 | 🚧 In progress | Live queue and notification integration; end-to-end verification pending |
| Phase 6 | ⏳ Pending | Polish & quality |
| Phase 7 | ⏳ Pending | Deployment |

Phase 4 currently includes the landing and authentication pages, patient and staff portals, patient records and prescriptions, and an assessment guide with optional browser voice input. Phase 5 has authenticated live queue subscriptions and personal notification refresh events. Remaining work includes fuller portal coverage, responsive and accessibility review, and real-service end-to-end checks.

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
└── README.md           Project overview and setup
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

### 3. AI Service

```bash
cd ai-service
python -m venv venv
venv\Scripts\activate   # Windows
pip install -r requirements.txt
uvicorn app.main:app --reload --port 8000
```

### 4. Frontend

```bash
cd frontend
cp .env.example .env.local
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

### Live updates

The frontend connects to `/ws` with SockJS and sends `Authorization: Bearer <JWT>` in the STOMP `CONNECT` headers. Doctors, nurses, and admins can subscribe to `/topic/queue`. Any authenticated user can subscribe to `/user/queue/notifications`; that destination sends a `refresh` signal after a new notification is committed, and the frontend reloads the user's own notifications through the REST API.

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
