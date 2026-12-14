# AGENTS.md — MediCore AI: Coding Conventions and Agent Rules
> **For the receiving AI coding agent (Google Antigravity).**
> Read `HANDOFF.md` first for project context, architecture, and current state.
> Delete this file only after reading it fully and after the project owner explicitly confirms the handoff is successful.

---

## 1. General Principles

- **Do not modify, rename, move, delete, or restructure any existing file** unless the task being implemented explicitly requires it.
- **Do not refactor working code** that is unrelated to the current task.
- **Do not add, remove, or update dependencies** unless the new feature requires them and the project owner has approved.
- **Preserve all existing behavior.** If you change a service method, every caller must still compile and behave correctly.
- **Read a file before editing it.** Never overwrite a file you have not inspected.
- **One change at a time.** Complete the current task fully before starting another.

---

## 2. Java Coding Conventions

### 2.1 No Lombok — This Is Non-Negotiable
Lombok was removed because it crashes with the host JDK (Java 25, `TypeTag::UNKNOWN` fatal error). **Never add Lombok back.** Every Java class uses:
- Explicit field declarations
- Handwritten getters and setters
- Inner static `Builder` class (the pattern already used in entities and response DTOs)
- Explicit constructors where needed
- `org.slf4j.Logger` / `LoggerFactory` for logging (not `@Slf4j`)
- Constructor injection (not `@Autowired` on fields, not `@RequiredArgsConstructor`)

### 2.2 Class Structure Pattern (entities)
```java
@Entity
@Table(name = "table_name")
public class MyEntity {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // fields with JPA annotations inline

    public MyEntity() {}   // JPA requires no-arg constructor

    // getters and setters

    public static Builder builder() { return new Builder(); }
    public static class Builder {
        private final MyEntity e = new MyEntity();
        public Builder field(Type v) { e.field = v; return this; }
        public MyEntity build() { return e; }
    }
}
```

### 2.3 Class Structure Pattern (DTOs)
Request DTOs: plain POJO with Bean Validation annotations (`@NotBlank`, `@Email`, `@Min`, etc.).
Response DTOs: plain POJO with Builder inner class (same pattern as entities above).
**Never expose JPA entity classes directly as API responses or request bodies.**

### 2.4 Service Pattern
- All services are `@Service` classes with constructor injection.
- All DB-reading methods are annotated `@Transactional(readOnly=true)`.
- All DB-writing methods are annotated `@Transactional`.
- Throw `ResourceNotFoundException` (extends `RuntimeException`) for missing records.
- Throw `BadRequestException` for invalid business logic.
- Both are caught by `GlobalExceptionHandler` and return structured JSON.

### 2.5 Controller Pattern
- Annotate with `@RestController`, `@RequestMapping`, and `@Tag(name="...")` for Swagger.
- Every endpoint is documented with `@Operation(summary="...")`.
- Every endpoint returns `ResponseEntity<ApiResponse<T>>`.
- Role enforcement is via `@PreAuthorize("hasRole('ROLE_NAME')")` on each method.
- Never put business logic in controllers — delegate entirely to services.

### 2.6 Encoding — UTF-8 Without BOM
All Java source files must be UTF-8 without BOM. When creating Java files programmatically (e.g., via a script):
```powershell
[System.IO.File]::WriteAllText($path, $content, [System.Text.UTF8Encoding]::new($false))
```
PowerShell's `Set-Content -Encoding UTF8` **adds a BOM** and must not be used for Java files. The BOM causes `illegal character: '\ufeff'` compile errors.

### 2.7 Package Structure
All Java classes live under `com.medicore`. The sub-packages are:
`config`, `controller`, `dto.request`, `dto.response`, `entity`, `exception`, `integration`, `repository`, `security`, `service`, `util`, `websocket`

Do not create new sub-packages without a clear architectural reason.

### 2.8 Security and Authorization
- Role names in the database: `ROLE_PATIENT`, `ROLE_DOCTOR`, `ROLE_NURSE`, `ROLE_ADMIN`
- In `@PreAuthorize`: use `hasRole('PATIENT')` — Spring automatically prepends `ROLE_`
- In code checking authority strings directly: use the full `"ROLE_DOCTOR"` form
- Backend security is mandatory. Hiding a UI element is not authorization.
- `UserDetailsImpl.getUsername()` returns the user's email. There is no `getEmail()` method.

### 2.9 API Response Envelope
Every controller endpoint wraps its return in `ApiResponse<T>`:
```java
return ResponseEntity.ok(ApiResponse.success(data, "Optional message"));
return ResponseEntity.ok(ApiResponse.success(data));           // message defaults to "Success"
return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ApiResponse.error("message"));
```
Never return raw objects, raw lists, or bare strings from controllers.

### 2.10 Audit Logging
Any action that modifies sensitive data (triage override, prescription creation, queue status change, abnormal vitals) must write an `AuditLog` entry via `AuditLogRepository.save(AuditLog.builder()...build())`.

---

## 3. Database Conventions

### 3.1 Schema Management
- Schema is managed manually. **Do not change `spring.jpa.hibernate.ddl-auto`** from `validate`.
- Any new table or column must be added to `database/schema.sql` first, then applied to MySQL manually before the backend starts.
- Never alter existing tables by changing JPA entity field types — this will break validation.

### 3.2 Naming
- Table names: `snake_case` plural (e.g., `triage_assessments`)
- Column names: `snake_case` (e.g., `created_at`, `patient_id`)
- JPA entity field names: `camelCase` (Hibernate handles the mapping automatically for `snake_case` column names via Spring Boot's `SpringPhysicalNamingStrategy`)

### 3.3 Timestamps
All entities that are persisted use `@CreationTimestamp` and/or `@UpdateTimestamp` from Hibernate. These fields are set automatically and must not be set manually in service code.

### 3.4 Risk Factors Delimiter
The `risk_factors` column in `triage_assessments` stores multiple factors as a single `TEXT` value delimited by `||`. Always split on `\\|\\|` in Java, `\|\|` in Python. Do not change the delimiter without updating both sides.

---

## 4. Python / FastAPI Conventions

### 4.1 Pydantic Version
The project uses **Pydantic v2**. Use `@field_validator` (not the deprecated `@validator`). Use `model_config = ConfigDict(...)` (not `class Config`). Do not use Pydantic v1 syntax.

### 4.2 Service Layer
Business logic lives in `app/services/`. Routers in `app/routers/` call services. Schemas in `app/models/schemas.py` define input/output contracts. Do not put logic in routers.

### 4.3 AI Safety Requirements — Non-Negotiable
- Every `TriageResponse` must include `requiresHumanReview: True` and the full `disclaimer` string.
- `scoreType` must always be `"DEMO_RULE_BASED"` until a clinically validated model is added.
- Never claim clinical validation. Never present scores as medical probabilities.
- If a machine learning model is added, it must be clearly labeled as `"ML_MODEL"` with dataset provenance documented in `model-info`.

### 4.4 Virtual Environment
The venv is at `ai-service/venv/` and is gitignored. When setting up on a new machine:
```bash
cd ai-service
python -m venv venv
venv\Scripts\activate   # Windows
pip install -r requirements.txt
```
If `pip install` fails with permission errors on Windows, use a venv (not system Python).

### 4.5 Tests
All new logic added to `triage_service.py` must have corresponding tests in `tests/test_triage_service.py`. The test suite must stay at 100% passing. Run with:
```bash
python -m pytest tests/ -v
```

---

## 5. Frontend Conventions (Phase 4 — to be built)

### 5.1 Project Setup
Use Vite with the React template. Do not use Create React App.
```bash
npm create vite@latest . -- --template react
```

### 5.2 Styling
- Primary styling: Tailwind CSS v3
- Do not use inline styles except for dynamic values that cannot be expressed in Tailwind
- Do not introduce a second CSS framework
- Global CSS variables for the brand palette go in `src/styles/globals.css` or Tailwind config
- Design tokens (colors, radii, fonts) must match the values in `frontend/src/assets/ASSETS.md`

### 5.3 Brand Colors (from ASSETS.md — do not deviate)
```
navy:          #0a1628   sidebar background, primary text
teal:          #00b5d8   accent, "AI" in logo
blue:          #1a56db   links, gradients
gradientStart: #0ea5e9
gradientEnd:   #06b6d4
white:         #ffffff   card surfaces, text on dark
lightBlueBg:   #e8f4fd   hero wash
```

### 5.4 Fonts (must match project brief)
Load via CDN links in `frontend/index.html` `<head>`:
```html
<link href="https://fonts.cdnfonts.com/css/samsung-sans-4" rel="stylesheet">
<link href="https://fonts.cdnfonts.com/css/open-sans" rel="stylesheet">
```
CSS usage:
```css
font-family: 'Samsung Sans', sans-serif;   /* headings, navigation, metrics */
font-family: 'Open Sans', sans-serif;      /* body text, forms, descriptions */
font-family: 'Open Sans Light', sans-serif; /* labels, timestamps, metadata */
```
Do not substitute Google Fonts or other font providers. These are the project-specified fonts.

### 5.5 Image Assets
Before building Phase 4 UI, the following files must be physically placed:
- `frontend/src/assets/images/brand/medicore-logo.png`
- `frontend/src/assets/images/brand/medicore-icon.png`
- `frontend/src/assets/images/hero/hero-banner.png`
- `frontend/public/favicon.png` (copy of medicore-icon.png)

These files were provided by the project owner. Do not use placeholder images in their place.
Import them via `frontend/src/assets/index.js` (the stub is already there).

### 5.6 Component Architecture
```
src/
├── components/      Shared/reusable components (Button, Card, Modal, etc.)
├── layouts/         Layout shells (AuthLayout, DashboardLayout with sidebar)
├── pages/
│   ├── auth/        Login, Register
│   ├── patient/     Patient portal pages
│   ├── doctor/      Doctor portal pages
│   ├── nurse/       Nurse portal pages
│   └── admin/       Admin pages (optional)
├── services/        Axios API client functions (one file per domain)
├── hooks/           Custom React hooks (useAuth, useWebSocket, etc.)
├── context/         React context providers (AuthContext, NotificationContext)
├── routes/          React Router route definitions and ProtectedRoute wrapper
├── styles/          Global CSS, Tailwind config extensions
└── utils/           Helper functions (date formatting, validation, etc.)
```

### 5.7 State Management
Use React Context + `useReducer` for auth state. Do not introduce Redux, Zustand, or other state management libraries unless the project owner approves.

### 5.8 API Communication
Use Axios with a configured instance in `src/services/api.js`:
```js
const api = axios.create({ baseURL: import.meta.env.VITE_API_BASE_URL });
// Add JWT interceptor to attach Authorization header automatically
```
Never hardcode backend URLs. Always use `import.meta.env.VITE_*` variables.

### 5.9 WebSocket
Use `@stomp/stompjs` with `sockjs-client` to connect to the Spring Boot WebSocket broker:
```js
const client = new Client({
  webSocketFactory: () => new SockJS(import.meta.env.VITE_WS_URL + '/ws'),
});
client.subscribe('/topic/queue', (message) => { /* update queue state */ });
```
Subscribe to `/topic/queue` for real-time doctor queue updates.

### 5.10 Responsiveness
All layouts must work at these breakpoints:
- Mobile: 320px–767px (hamburger nav, single-column)
- Tablet: 768px–1023px (compact sidebar or drawer)
- Desktop: 1024px–1439px (full sidebar)
- Wide: 1440px+ (max-width 1200px content, centered)

### 5.11 Animations
Use Framer Motion for page transitions and micro-interactions. Keep animations tasteful:
- Page transitions: fade + slide (200ms)
- Card hover: subtle lift (`y: -2px`, `boxShadow` increase)
- Button press: scale down (`scale: 0.97`)
- Sidebar open/close: slide with spring easing
- Respect `prefers-reduced-motion` media query — disable or reduce animations when set

---

## 6. Environment Variables and Secrets

### Rules — Never Violate These
- **Never commit `.env` files, `application-local.properties`, or `secrets.properties`** — all are gitignored.
- **Never hardcode passwords, JWT secrets, API keys, or database credentials** in source files.
- **Never log secrets**, even at DEBUG level.
- Use `${ENV_VAR:default_value}` syntax in `application.properties` for Spring Boot.
- Use `os.getenv("VAR", "default")` in Python.
- Use `import.meta.env.VITE_*` in React (Vite).
- Template files for all three services exist: `backend/.env.example`, `ai-service/.env.example`. Add a `frontend/.env.example` when building Phase 4.

### Required Environment Variables

**Backend** (`backend/.env.example`):
```
PORT=8080
DB_URL=jdbc:mysql://localhost:3306/medicore_db?useSSL=false&...
DB_USERNAME=medicore_user
DB_PASSWORD=<your_password>
JPA_DDL_AUTO=validate
JWT_SECRET=<long_random_string_min_32_chars>
JWT_EXPIRATION_MS=86400000
CORS_ALLOWED_ORIGINS=http://localhost:3000,http://localhost:5173
AI_SERVICE_URL=http://localhost:8000
AI_SERVICE_TIMEOUT=10
```

**AI Service** (`ai-service/.env.example`):
```
PORT=8000
CORS_ALLOWED_ORIGINS=http://localhost:8080,http://localhost:3000
```

**Frontend** (create `frontend/.env.example` in Phase 4):
```
VITE_API_BASE_URL=http://localhost:8080
VITE_WS_URL=http://localhost:8080
```

---

## 7. Git Conventions

- Branch: `main` (single branch; do not create feature branches unless owner requests)
- Commit messages: imperative mood, describe what changed, include affected layer
  - Good: `"Phase 4: Add patient portal dashboard page"`
  - Bad: `"fixed stuff"`, `"updates"`
- Push to `https://github.com/Rohith1307/Smart-Hospital.git` after each meaningful phase or sub-task
- Never commit: `target/`, `venv/`, `node_modules/`, `*.env`, `*.log`, IDE config

---

## 8. Testing Expectations

### Backend
- Build must pass: `mvn clean package -DskipTests`
- Startup must succeed with MySQL running and schema applied
- Key API flows to verify after any backend change:
  1. `POST /api/auth/register` with valid data → 200 + JWT
  2. `POST /api/auth/login` with demo credentials → 200 + JWT
  3. `POST /api/patients/me/triage` with JWT → 200 + urgency level
  4. `GET /api/doctors/queue` with doctor JWT → 200 + queue entries

### AI Service
- All 8 unit tests must pass: `python -m pytest tests/ -v`
- After changes to `triage_service.py`, run tests before committing
- Do not remove or weaken existing test assertions

### Frontend (Phase 4)
- `npm run build` must succeed with no errors before committing
- Key flows to verify: login, triage form submission, doctor queue live update

---

## 9. What Not to Change

The following files must not be modified unless the task being implemented explicitly requires it:

| File / Directory | Reason |
|---|---|
| `database/schema.sql` | Schema is applied to live MySQL. Changes require a manual migration. |
| `database/seed.sql` | Contains calibrated BCrypt hash. Do not alter without re-verifying login. |
| `backend/pom.xml` | Dependency versions are pinned. Do not add or change versions without testing. |
| `backend/src/main/resources/application.properties` | Config is working. Changes require env var coordination. |
| `backend/src/main/java/com/medicore/security/` | JWT auth is working. Incorrect changes break all protected endpoints. |
| `backend/src/main/java/com/medicore/config/SecurityConfig.java` | CORS and security rules are set. Mistakes here affect all endpoints. |
| `ai-service/app/models/schemas.py` | Pydantic contract between FastAPI and Spring Boot. Changes break `AiServiceClient.java`. |
| `ai-service/requirements.txt` | Pinned versions tested together. |
| `.gitignore` | Protects secrets and build artifacts from being committed. |
| `frontend/src/assets/ASSETS.md` | Asset usage documentation. Update only if image usage changes. |

---

## 10. Demo Accounts Reference

All passwords are `MediCore@123`. These are synthetic accounts for development only.

| Email | Role | Notes |
|---|---|---|
| admin@medicore.ai | ROLE_ADMIN | System administrator |
| sarah.chen@medicore.ai | ROLE_DOCTOR | Cardiology |
| james.okafor@medicore.ai | ROLE_DOCTOR | Neurology |
| priya.nair@medicore.ai | ROLE_DOCTOR | General Medicine |
| maria.santos@medicore.ai | ROLE_NURSE | Emergency Ward |
| david.kim@medicore.ai | ROLE_NURSE | Cardiology Ward |
| alex.johnson@example.com | ROLE_PATIENT | Has hypertension in medical history |
| emma.williams@example.com | ROLE_PATIENT | Has Type 2 diabetes |
| michael.brown@example.com | ROLE_PATIENT | Has asthma |

Do not include these accounts or their password hash in any production deployment.