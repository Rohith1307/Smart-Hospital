# MediCore AI

MediCore AI is a full-stack hospital workflow demo that connects patients, nurses, doctors, and administrators in one care workspace. Patients can request appointments and submit symptom assessments; care teams can review the resulting queue, record care, and share updates through the patient portal.

**Live demo:** [Open MediCore AI](https://smart-hospital-production-0686b77b.up.railway.app/). Use synthetic information only. The public demo and a local installation have separate databases.

## What the application does

| Workspace | Main capabilities |
| --- | --- |
| Patient | Create an account, complete symptom assessments, request appointments, view shared records and prescriptions, receive notifications, and manage profile and account settings. |
| Nurse | Review patient intake and assignments, record vital signs, access records for patients under their care, manage appointments, and receive assessment notifications. |
| Doctor | Manage the patient queue and appointments, review assessments and patient records, write consultation notes and prescriptions, and update care status. |
| Administrator | Review staff account requests and manage user accounts, restrictions, and access. |

Changes made through the API are stored in MySQL. The Java service uses WebSocket/STOMP updates for supported live notifications; each portal also loads current records from the API. The Care Guide answers built-in workspace questions and can offer hosted AI replies when its private Python service and provider are available. If online AI is unavailable, built-in replies remain available while the Java service is running.

The symptom assessment service provides rule-based decision support. It is a demonstration workflow, **not a clinically validated diagnostic or treatment system**. A qualified clinician must review assessments; emergencies require local emergency services.

## Architecture

```mermaid
flowchart LR
    Browser[React web app] --> API[Spring Boot API]
    Browser <-->|WebSocket/STOMP| API
    API --> DB[(MySQL)]
    API --> AI[Private FastAPI service]
    AI -. Optional online replies .-> Provider[Groq API]
```

| Component | Technology | Responsibility |
| --- | --- | --- |
| Web app | React 18, Vite 8, Tailwind CSS, React Router | Responsive role-specific pages, forms, and theme preferences |
| API | Java 21, Spring Boot 3.3, Spring Security | Authentication, authorization, clinical workflows, notifications, and OpenAPI docs |
| Database | MySQL 8 | Accounts, appointments, assessments, notes, prescriptions, and other application records |
| AI service | Python, FastAPI | Rule-based triage support and optional provider-backed Care Guide replies |

Passwords are stored as BCrypt hashes. The API uses JWT authentication and enforces role access server-side. Provider keys and database credentials belong in environment variables, never in the browser build or repository.

## Repository layout

```text
ai-service/   FastAPI service, container definition, and tests
backend/      Spring Boot API and tests
database/     MySQL schema and synthetic seed data
deploy/       Railway, Netlify, VM, and review guidance
frontend/     React application and static assets
scripts/      Local AI startup and end-to-end smoke utilities
Dockerfile    Combined frontend and API image used on Railway
netlify.toml  Optional standalone frontend deployment
```

## Run locally

You need Java 21, Maven 3.9, Node.js 22, Python 3.11, and MySQL 8. The Python service is optional for the core portal. Use a fresh database with synthetic records only.

1. Initialize MySQL from the repository root. The seed file is optional and contains **synthetic demonstration accounts and records**; do not import it into a real clinical environment.

   ```bash
   mysql -u root -p < database/schema.sql
   mysql -u root -p < database/seed.sql
   ```

2. Start the API from `backend/`. Set `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, and `JWT_SECRET` in the shell or your process manager before starting Maven. Set `JPA_DDL_AUTO=validate` when you applied `schema.sql`; `update` is available for local development. See [`backend/.env.example`](backend/.env.example) for the full variable list. **Spring Boot does not load that `.env` file automatically.** For example, in PowerShell:

   ```powershell
   $env:DB_URL = 'jdbc:mysql://localhost:3306/medicore_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC'
   $env:DB_USERNAME = 'your_mysql_user'
   $env:DB_PASSWORD = 'your_mysql_password'
   $env:JWT_SECRET = 'replace-with-a-random-secret-of-at-least-32-characters'
   $env:JPA_DDL_AUTO = 'validate'
   cd backend
   mvn spring-boot:run
   ```

   To create the first administrator on an empty database, set `BOOTSTRAP_ADMIN_EMAIL` and `BOOTSTRAP_ADMIN_PASSWORD` (at least 12 characters) before the first API start. These settings do not reset an existing admin password. The API runs at `http://localhost:8080`; its health endpoint is `/api/triage/health` and its OpenAPI UI is `/swagger-ui.html`.

3. Start the web app in a second terminal:

   ```powershell
   cd frontend
   Copy-Item .env.example .env
   npm ci
   npm run dev
   ```

   The example config points the development app at `http://localhost:8080`. Open `http://localhost:5173`.

4. Optionally start the Python service in a third terminal:

   ```powershell
   cd ai-service
   python -m venv .venv
   .\.venv\Scripts\Activate.ps1
   pip install -r requirements.txt
   uvicorn app.main:app --port 8000
   ```

   See [`ai-service/.env.example`](ai-service/.env.example) for optional online Care Guide settings. The Python service loads its local `.env` automatically. Keep `GROQ_API_KEY` private. The Java API connects to the service through `AI_SERVICE_URL` (default `http://localhost:8000`). Without the Python service, the portal and built-in Care Guide answers can still run through Java.

The seed file contains local-only demo accounts. The public Railway installation does not use those accounts; create public demo users through the app and the administrator approval workflow.

## Verification

Run checks from each component directory:

```powershell
cd frontend; npm run build
cd ..\backend; mvn test
cd ..\ai-service; python -m pip install pytest; python -m pytest tests
```

The [predeployment review](deploy/PREDEPLOY.md) records the broader checks and remaining manual device/accessibility work. Use synthetic accounts for end-to-end testing and remove temporary records afterward.

## Deployment

The current public demo runs the React build and Java API in one Railway service, with private MySQL and Python services. The API, database, and AI service use separate environment variables. Railway usage limits or service sleep can interrupt the public demo; they do not affect a local installation.

- [Railway setup](deploy/RAILWAY.md) explains service creation, environment variables, and hosted AI.
- [Netlify setup](deploy/NETLIFY.md) describes an optional frontend-only deployment; the API and database remain on Railway.
- [VM deployment](deploy/README.md) documents an alternative self-managed setup.

Do not commit `.env` files, JWT secrets, database passwords, or AI provider keys. This repository is a portfolio demonstration and has not undergone clinical or production security validation.
