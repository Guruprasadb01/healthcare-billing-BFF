# Healthcare Billing System

A full-stack take-home assignment for Linx Health that calculates consultation charges, appointment discounts, tax, insurance contributions and patient copayments. The application uses a single Kotlin/Micronaut API and a React frontend. All demonstration records are synthetic; no database or external business API is required.

## 1. Technology stack

| Layer | Technology |
| --- | --- |
| Backend | Kotlin 2.0.21, Micronaut platform 4.8.3, Java 21, Maven 3.9+ |
| Frontend | React 19, TypeScript 5.7, Vite 6, Tailwind CSS 4 |
| Routing and forms | React Router 7, React Hook Form, Zod |
| HTTP and security | Axios, Micronaut Security JWT, BCrypt |
| Testing | JUnit 5, Vitest, React Testing Library, axe-core |
| Quality | JaCoCo, V8/LCOV, ESLint, Prettier, frontend SonarQube configuration |
| Persistence | In-memory repository |

## 2. Repository structure

```text
healthcare-billing-enterprise/
├── README.md
├── backend/
│   ├── pom.xml
│   └── src/
│       ├── main/kotlin/com/linx/billing/
│       │   ├── controller/  # REST API
│       │   ├── service/     # orchestration
│       │   ├── domain/      # billing calculations
│       │   ├── repository/  # persistence abstraction
│       │   ├── dto/         # request/response models
│       │   ├── security/    # authentication and authorization
│       │   ├── audit/       # audit events
│       │   └── common/      # errors and privacy filters
│       ├── main/resources/  # environment configuration
│       └── test/kotlin/     # JUnit tests
└── frontend/
    ├── package.json
    ├── vite.config.ts
    ├── sonar-project.properties
    └── src/
        ├── app/             # routing and route guards
        ├── features/auth/   # login
        ├── features/billing/# forms, API and summary
        └── shared/          # Axios, session and reusable UI
```

This structure assumes the enterprise backend and replacement frontend v2 are combined in one repository.

## 3. Prerequisites

Install JDK 21, Maven 3.9 or later, Node.js 22 LTS, npm and Git. IntelliJ IDEA is optional. No Docker, database, Keycloak or Spring Boot service is needed. Internet access is required for initial dependency installation.

```sh
java -version
mvn -version
node -v
npm -v
```

Ensure Maven reports Java 21, even if another JDK is installed. Set JAVA_HOME to the JDK 21 directory and place its bin directory before other Java installations on PATH. Ports 8080 and 5173 must be available.

## 4. Run locally

From the repository root, open two terminals. Use only synthetic data.

### Backend — Windows PowerShell

```powershell
cd backend
$env:MICRONAUT_ENVIRONMENTS = 'dev'
$bytes = New-Object byte[] 64
$rng = [System.Security.Cryptography.RandomNumberGenerator]::Create()
$rng.GetBytes($bytes)
$env:BILLING_JWT_SECRET = [Convert]::ToBase64String($bytes)
$rng.Dispose()
mvn clean compile
mvn mn:run
```

### Backend — Linux/macOS

```sh
cd backend
export MICRONAUT_ENVIRONMENTS=dev
export BILLING_JWT_SECRET="$(openssl rand -base64 64 | tr -d '\n')"
mvn clean compile
mvn mn:run
```

If OpenSSL is unavailable, supply a securely generated random signing secret through your environment. Do not commit secrets. Explicit configuration works with both the original configuration and the locally discussed automatic-secret startup change. If the latter has been applied, local startup can generate a temporary secret automatically; this is not required for the commands above.

### IntelliJ alternative

Open backend/pom.xml as a Maven project. Set Project SDK and Maven Runner JRE to Java 21. Under Run > Edit Configurations create a Maven configuration with working directory backend and command `mn:run`. Set `MICRONAUT_ENVIRONMENTS=dev` and a generated `BILLING_JWT_SECRET` in that configuration. Run Maven clean and compile before starting. If `mvn` is unavailable in the terminal, use IntelliJ's bundled Maven.

### Frontend — second terminal

```sh
cd frontend
npm install
npm run dev
```

The Vite development proxy forwards `/login` and `/api` to `http://127.0.0.1:8080`. To change the target, set `BILLING_URL` before starting Vite. No frontend secret or CORS workaround is needed for this same-origin proxy.

| Resource | Address |
| --- | --- |
| Application | http://localhost:5173 |
| API health | http://localhost:8080/health |
| Swagger UI (dev) | http://localhost:8080/swagger-ui/index.html |
| OpenAPI specification (dev) | http://localhost:8080/swagger/healthcare-billing-1.0.0.yml |

## 5. Demo authentication and workflow

| Role | Username | Development password |
| --- | --- | --- |
| Billing staff | billinguser | LocalStaff123! |
| Patient (optional demonstration) | patientuser | LocalPatient123! |

The staff account is the primary assessment workflow. Patient access is an additional architectural choice, not an assignment requirement; it is limited to quoting member DEMO-003. Staff can quote and complete consultations. Demo passwords can be overridden by BILLING_STAFF_PASSWORD and BILLING_PATIENT_PASSWORD. The dev profile must be active for default credentials. Never use these accounts in production.

1. Log in as billing staff.
2. Enter patient name, date of birth, insurance BIN, PCN and member ID.
3. Enter doctor name, NPI, specialty and practice start date.
4. Calculate a quote and review the financial breakdown.
5. Complete the consultation to update appointment history.
6. Log out when finished.

Listing pages are intentionally outside scope. The backend is authoritative for calculations and authorization.

## 6. Business rules and assumptions

| Experience (completed years) | Orthopedics (ORTHO) | Cardiology (CARDIO) |
| --- | ---: | ---: |
| Below 20 | $800 | $1,000 |
| 20 through 30 inclusive | $1,000 | $1,500 |
| Above 30 | $1,500 | $2,000 |

Age and experience use completed calendar years. Dates are sent as ISO `yyyy-MM-dd`; native browser date display depends on locale. Future dates are rejected. BIN must contain six digits and NPI ten digits; this is format validation, not external insurance or provider verification. Required names, PCN and member ID must be nonblank and at most 100 characters.

Discount equals the number of previous completed appointments as a percentage, capped at 10%. A quote does not increment history. Completion increments history once per unique completion UUID; repeating the same UUID and payload returns the original result, while a different payload with the same UUID conflicts. History is keyed by member ID. DEMO-003 starts with three visits; DEMO-014 starts with fourteen; other members start at zero. Restart resets in-memory records.

Calculation order:

1. Discount = fee × discount percentage / 100.
2. Subtotal = fee − discount.
3. GST = subtotal × 12%.
4. Total = subtotal + GST.
5. Insurance = total × 90%.
6. Copay = total − insurance.

Money uses BigDecimal and two-decimal HALF_UP rounding. Tax and insurance percentages are assignment rules, not real-world tax or coverage advice.

Example: an orthopedic doctor with 25 years of experience and three prior visits yields fee $1,000.00, discount $30.00, subtotal $970.00, GST $116.40, total $1,086.40, insurance $977.76 and copay $108.64.

## 7. API contract

| Method | Path | Authorization |
| --- | --- | --- |
| GET | /health | Anonymous |
| POST | /login | Credentials |
| POST | /api/v1/billing/quote | Staff or authorized patient |
| POST | /api/v1/billing/complete/{id} | Staff; UUID required |

Login JSON:

```json
{"username":"billinguser","password":"LocalStaff123!"}
```

Use the returned `access_token` in `Authorization: Bearer <token>` for protected calls. Send `Content-Type: application/json`.

Example quote request (synthetic data):

```json
{
  "patient": {
    "firstName": "Demo", "lastName": "Patient", "dob": "1990-05-15",
    "bin": "123456", "pcn": "DEMO", "memberId": "DEMO-003"
  },
  "doctor": {
    "firstName": "Demo", "lastName": "Doctor", "npi": "1234567890",
    "specialty": "ORTHO", "practiceStartDate": "2001-01-01"
  }
}
```

Response fields: age, experience, priorVisits, fee, discountPercent, discount, subtotal, gst, total, insurance and copay. Age and experience depend on the calculation date. Typical error statuses include 400 for invalid input, 401 for missing/invalid authentication, 403 for forbidden access and 409 for conflicting completion identifiers. Do not display raw server exceptions to end users.

## 8. Architecture and design decisions

Backend flow: Controller → Service → BillingEngine and BillingRepository. Constructor injection separates dependencies. The repository interface supports replacement of the in-memory implementation without changing the billing engine. DTOs define the HTTP contract; Jakarta validation and domain checks provide layered validation. The calculation accepts a date argument for deterministic tests. Synchronized repository operations protect process-local completion and history updates. Audit and privacy filters address cross-cutting concerns.

Frontend flow: entry point → router and session guard → lazy feature routes → feature API → shared Axios client → backend. React Hook Form manages local form state; Zod validates input; the session store handles authentication. Shared controls and error boundaries avoid duplication. Axios interceptors attach bearer tokens to permitted API paths, handle unauthorized sessions and sanitize errors. No Redux or microfrontend architecture is necessary for the current scope.

Performance design includes route-level code splitting, Suspense, memoized billing summary, selective stable callbacks, request cancellation and duplicate submission protection. Vite builds optimized static assets. Measure actual performance using React Profiler and Lighthouse; no benchmark results are claimed.

## 9. Tests and coverage

Backend commands from backend/:

```sh
mvn clean test
mvn clean verify
```

For isolated unit tests only:

```sh
mvn -Dtest=BillingTest,RepositoryTest,SecurityTest test
```

BillingTest covers calculation and validation scenarios; RepositoryTest covers history and idempotency; SecurityTest covers access rules. HttpIntegrationTest is supplementary and starts an embedded server, not an external service. The core unit tests do not require a database, network API or running application. If the local dev JWT fallback was removed, supply BILLING_JWT_SECRET when running the integration test because it may bypass Application.kt.

JaCoCo report: `backend/target/site/jacoco/index.html`; XML report normally at `backend/target/site/jacoco/jacoco.xml`. Surefire results: `backend/target/surefire-reports/`.

Frontend commands from frontend/:

```sh
npm run lint
npm test
npm run test:coverage
npm run build
```

Frontend coverage: `coverage/index.html` and `coverage/lcov.info`. Configured thresholds are 80% lines, statements and functions; 75% branches. Tests cover session, Axios, login, schema and billing summary, including an automated accessibility smoke check. These thresholds are targets, not achieved coverage.

For stronger submission evidence, add isolated tests for both specialties at all experience boundaries, zero visits, discount cap, rounding, date boundaries, invalid inputs, service orchestration and controller delegation. Record actual passing test counts and coverage before submission.

## 10. SonarQube and CI

Frontend includes sonar-project.properties. After generating LCOV, configure SONAR_HOST_URL and SONAR_TOKEN securely and run `sonar-scanner` from frontend/. A running SonarQube service and scanner are required; neither is needed to run the application or unit tests. Configure the quality gate on the server.

Backend JaCoCo reporting exists; backend Sonar configuration is not included in the original archive. To add analysis, configure a Kotlin-capable SonarQube server and run the Maven scanner after verify, supplying the project key and JaCoCo XML report path. Do not commit scanner tokens. Detekt, ktlint and enforced backend coverage gates are future improvements, not existing features.

GitHub Actions workflows are supplied in the source archives. When combining them into one repository, move the frontend workflow to root `.github/workflows/` and adjust working directories and scanner base directory to frontend/. Review the original root workflow to avoid duplicate or obsolete frontend commands. Generate and commit package-lock.json, then use npm ci in CI. Verify workflows actually pass before reporting success.

## 11. Privacy and security (HIPAA-aligned design)

The demo uses JWT authentication, role and member-level access checks, BCrypt, input validation, process-local rate limiting, audit events and privacy headers. Frontend tokens and patient data are not intentionally persisted in localStorage or sessionStorage. Sessions expire; logout clears protected UI. No analytics integration is included. The local HTTP server binds to loopback and is for synthetic data only.

Production requires HTTPS, managed persistent signing secrets, strong identity management, revocation, durable audit logs, encryption at rest, retention policies, risk assessment, incident response, access reviews and appropriate agreements. In-memory state, console audit events and local rate limiting are not sufficient production controls. Avoid PHI in URLs, logs, telemetry and screenshots. Do not use real patient data. HIPAA compliance is not asserted.

## 12. Accessibility and responsive design

The frontend targets WCAG 2.2 AA with semantic HTML, labels, fieldsets, keyboard controls, visible focus, skip navigation, accessible validation, status announcements, reduced motion and responsive Tailwind layouts. Controls target 44px height. The billing review step supports financial error prevention.

Verify manually in a real browser: keyboard-only operation, screen reader announcements, focus order and visibility, contrast, 320 CSS pixel reflow, 200% and 400% zoom, password manager support and mobile interaction. Automated axe checks do not establish full conformance; jsdom does not validate real rendered contrast. WCAG conformance is not asserted.

## 13. Troubleshooting

| Symptom | Resolution |
| --- | --- |
| Maven not recognized | Install Maven or use IntelliJ Maven runner. |
| Java version rejected | Ensure Maven and child processes use JDK 21, not Java 25. |
| KAPT processor version missing | Use explicit managed versions for validation and OpenAPI processors. |
| KAPT NoSuchMethodError | Align Micronaut core, inject, core-processor and inject-java processor versions. |
| Duplicate Introspected annotation | Remove the duplicate annotation above BillingRequest. |
| BILLING_JWT_SECRET missing | Set the environment variable before startup. |
| billing.staff-password missing | Activate dev and verify application-dev.properties is copied to target/classes. |
| Swagger 401/404 | Check dev static-resource mappings, anonymous URL rules and generated files. |
| Frontend API fails | Check backend health, Vite proxy and browser Network response. |
| Login fails | Check dev credentials, token expiration and active profile. |

The original backend ZIP predates the locally discussed KAPT and DTO corrections. Use the corrected local backend, not an unmodified copy of the old archive.

## 14. Assignment checklist and Git submission

- Kotlin/Micronaut and React: implemented in source.
- Modular code and decoupled classes: implemented in source.
- No listing pages, database or external business APIs: by design.
- Unit tests and cross-platform build tools: provided; verify locally.
- Comprehensive README and assumptions: this document.
- Meaningful Git commits and repository sharing: submitter responsibility.

Use genuine incremental commits, for example `test: cover billing experience boundaries`, `fix: align KAPT processor versions`, `docs: document local startup and assumptions`. Do not fabricate historical commits. Exclude target/, node_modules/, dist/, coverage/, local environment files and credentials. Commit dependency lock files and share the repository URL with Linx using the requested access settings.

## 15. Known limitations and verification status

This README documents the original enterprise backend archive, replacement frontend v2 and the local fixes discussed during setup. The latest locally edited project was not available for inspection. Backend startup and OpenAPI generation were observed in earlier logs, but current end-to-end behavior, test pass counts, actual coverage, Sonar quality gates and Git history have not been independently verified. Frontend dependency installation and execution were not verified in the authoring environment. No production readiness, HIPAA compliance or WCAG conformance claim is made.

The application intentionally uses process-local storage, temporary local credentials/configuration and no external insurance verification. Durable transactions, distributed idempotency, production identity, refresh token rotation, full security testing, E2E testing and operational monitoring remain outside the implemented assessment scope.
