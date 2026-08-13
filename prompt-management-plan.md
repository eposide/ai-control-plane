# Prompt Management Platform — Implementation Plan

## Overview

Build an enterprise-grade Prompt Management Platform as a monorepo containing:

- **`/backend`** — Spring Boot 3 / Java 21 REST API with Spring Security (JWT), Spring Data JPA, and Flyway migrations.
- **`/frontend`** — React (Create React App) + IBM Carbon Design System.

The MVP delivers: Prompt CRUD + immutable versioning, an approval workflow (Draft → In Review → Approved → Published → Archived), multi-environment publication (dev / test / prod), a runtime API with Mustache variable resolution, JWT auth with 4-role RBAC, audit logging, and a React UI (Dashboard, Prompt List, Prompt Editor + Workflow panel).

**Database:** H2 in-memory for local development; PostgreSQL configuration provided for production.  
**Templating:** Mustache Java library for `{{variable}}` resolution.  
**Out of scope (MVP):** version diff UI, usage metrics, agent/tool/model config.

---

## Architecture

```
┌──────────────────────────────────────────────────────────┐
│                Browser  (React + Carbon DS)               │
│  Dashboard | Prompt List | Prompt Editor | Workflow       │
└─────────────────────────┬────────────────────────────────┘
                          │ HTTPS REST + JWT
┌─────────────────────────▼────────────────────────────────┐
│             Spring Boot API  (port 8080)                  │
│                                                           │
│  AuthController                                           │
│  PromptController     VersionController                   │
│  ApprovalController   PublicationController               │
│  RuntimeController    (GET /api/v1/prompts/{key})         │
│──────────────────────────────────────────────────────────│
│  Spring Security  (JWT filter + role guards)              │
│  PromptService    VersioningService   WorkflowService     │
│  PublicationService   TemplatingService (Mustache)        │
│  AuditService                                             │
│──────────────────────────────────────────────────────────│
│  Spring Data JPA Repositories                             │
└─────────────────────────┬────────────────────────────────┘
                          │
             ┌────────────▼────────────┐
             │  H2 (dev) / PG (prod)   │
             └─────────────────────────┘
```

---

## Domain Model

| Entity | Key Attributes |
|---|---|
| `Prompt` | id, key (unique slug), name, description, category, createdBy, createdAt, updatedAt |
| `PromptVersion` | id, promptId, versionNumber (auto-increment per prompt), content, variableDefinitions (JSON), status, createdBy, createdAt |
| `Environment` | id, name (DEV / TEST / PROD) |
| `Publication` | id, promptId, versionId, environmentId, publishedBy, publishedAt |
| `ApprovalRequest` | id, versionId, requestedBy, reviewedBy, status, comments, createdAt, reviewedAt |
| `AuditEvent` | id, entityType, entityId, action, userId, oldValue, newValue, timestamp |
| `User` | id, username, email, passwordHash, role (ADMIN / PROMPT_ENGINEER / REVIEWER / CONSUMER) |

**Workflow states on `PromptVersion.status`:**  
`DRAFT` → `IN_REVIEW` → `APPROVED` → `PUBLISHED` → `ARCHIVED`

---

## REST API Surface (MVP)

| Method | Path | Description |
|---|---|---|
| POST | `/api/v1/auth/login` | Obtain JWT token |
| GET | `/api/v1/prompts` | List prompts |
| POST | `/api/v1/prompts` | Create prompt |
| GET | `/api/v1/prompts/{id}` | Get prompt |
| PUT | `/api/v1/prompts/{id}` | Update prompt metadata |
| DELETE | `/api/v1/prompts/{id}` | Archive prompt |
| GET | `/api/v1/prompts/{id}/versions` | List versions |
| POST | `/api/v1/prompts/{id}/versions` | Create new version (auto-increments) |
| GET | `/api/v1/prompts/{id}/versions/{versionId}` | Get version |
| POST | `/api/v1/prompts/{id}/versions/{versionId}/submit` | Submit for review |
| POST | `/api/v1/prompts/{id}/versions/{versionId}/approve` | Approve version |
| POST | `/api/v1/prompts/{id}/versions/{versionId}/reject` | Reject version |
| POST | `/api/v1/prompts/{id}/versions/{versionId}/publish` | Publish to environment |
| GET | `/api/v1/runtime/prompts/{key}?environment=prod` | Runtime fetch + render |
| POST | `/api/v1/runtime/prompts/{key}/render` | Render with variables |

---

## MVP Feature Scope

| Feature | Status |
|---|---|
| Prompt CRUD + immutable versioning | MVP |
| Approval workflow | MVP |
| Runtime API + Mustache rendering | MVP |
| Multi-environment publication | MVP |
| JWT auth + RBAC | MVP |
| Audit logging | MVP |
| React UI: Dashboard, Prompt List, Prompt Editor | MVP ✓ |
| Version diff / comparison UI | Future |
| Usage metrics / observability | Future |
| Agent config, tool definitions, LLM settings | Future |

---

## Sub-Tasks

---

### Sub-Task 1 — Project Scaffolding

**Status:** [x] done

**Intent:**  
Establish the monorepo layout so all subsequent sub-tasks have a stable place to work. This covers the Spring Boot project skeleton and the CRA frontend scaffold with IBM Carbon.

**Expected Outcomes:**
- `/backend` contains a buildable Spring Boot 3 / Java 21 Maven project with no compilation errors.
- `/frontend` contains a runnable CRA project with IBM Carbon Design System installed.
- A root `README.md` explains how to start both projects.
- A `docker-compose.yml` at the root starts a PostgreSQL instance for production-like testing.

**Todo List:**
1. Create `/backend` as a Maven project (`pom.xml`) targeting Java 21 with dependencies: `spring-boot-starter-web`, `spring-boot-starter-data-jpa`, `spring-boot-starter-security`, `spring-boot-starter-validation`, `flyway-core`, `h2` (test scope), `postgresql` (runtime scope), `jjwt` (JWT), `mustache` (com.github.spullara.mustache.java), `lombok`, `mapstruct`.
2. Generate the standard Spring Boot package structure under `backend/src/main/java/com/aicontrolplane/`.
3. Create `backend/src/main/resources/application.yml` with H2 datasource profile (`dev`) and a PostgreSQL profile (`prod`).
4. Create `frontend/` using Create React App with TypeScript template.
5. Install `@carbon/react` and `@carbon/icons-react` in the frontend.
6. Add a root `README.md` with quick-start commands for both projects.
7. Add `docker-compose.yml` at the root that spins up PostgreSQL 16.

**Relevant Context:**
- Stack: Java 21, Spring Boot 3.x, Maven, CRA + TypeScript, IBM Carbon Design System v11.

---

### Sub-Task 2 — Domain Model & Database Schema

**Status:** [x] done

**Intent:**  
Define all JPA entities and Flyway migration scripts that underpin the platform. This is the persistence foundation that all feature sub-tasks depend on.

**Expected Outcomes:**
- All JPA entities exist and map correctly to the schema.
- Flyway migration `V1__initial_schema.sql` creates all tables.
- The backend starts cleanly with H2 and the schema is applied on startup.

**Todo List:**
1. Create JPA entities: `User`, `Prompt`, `PromptVersion`, `Environment`, `Publication`, `ApprovalRequest`, `AuditEvent`.
2. Define enums: `UserRole` (ADMIN, PROMPT_ENGINEER, REVIEWER, CONSUMER), `VersionStatus` (DRAFT, IN_REVIEW, APPROVED, PUBLISHED, ARCHIVED).
3. Map relationships (Prompt 1→N PromptVersion, PromptVersion 1→0..1 ApprovalRequest, Publication N→1 PromptVersion/Environment, AuditEvent is standalone).
4. Write `V1__initial_schema.sql` Flyway migration covering all tables, indexes, and foreign keys.
5. Seed three `Environment` rows (DEV, TEST, PROD) in `V2__seed_environments.sql`.
6. Create Spring Data JPA repository interfaces for each entity.

**Relevant Context:**
- All entities in `com.aicontrolplane.domain.entity`.
- Enums in `com.aicontrolplane.domain.enums`.
- Repositories in `com.aicontrolplane.repository`.
- Flyway scripts in `backend/src/main/resources/db/migration/`.

---

### Sub-Task 3 — JWT Authentication & RBAC

**Status:** [x] done

**Intent:**  
Secure the API with JWT-based authentication and role-based access control. All subsequent controllers rely on the security context established here.

**Expected Outcomes:**
- `POST /api/v1/auth/login` returns a signed JWT for valid credentials.
- `POST /api/v1/auth/register` creates a new user (Admin only in prod; open for dev seed).
- Secured endpoints return 401 for missing/invalid tokens and 403 for insufficient roles.
- A dev seed creates one user per role for testing.

**Todo List:**
1. Implement `JwtTokenProvider` — generates and validates JWT tokens (JJWT library, HS256).
2. Implement `JwtAuthenticationFilter` — extracts and validates token from `Authorization: Bearer` header on each request.
3. Implement `UserDetailsServiceImpl` — loads `User` entity from DB for Spring Security.
4. Configure `SecurityFilterChain` — permit `/api/v1/auth/**` and `/api/v1/runtime/**` (API key later), require auth for all other routes.
5. Add method-level `@PreAuthorize` annotations on controller methods based on roles.
6. Create `AuthController` with login and register endpoints.
7. Create `AuthService` with credential validation and token generation logic.
8. Add a `DataInitializer` component that seeds one user per role on startup in the `dev` profile.

**Relevant Context:**
- Security classes in `com.aicontrolplane.security`.
- `AuthController`, `AuthService` in `com.aicontrolplane.controller` / `com.aicontrolplane.service`.
- JJWT dependency already declared in pom.xml (Sub-Task 1).

---

### Sub-Task 4 — Prompt CRUD & Versioning

**Status:** [x] done

**Intent:**  
Implement the core prompt and version management APIs. Every version is immutable once created; editing a prompt creates a new version automatically.

**Expected Outcomes:**
- Full CRUD for prompts is available and tested via the API.
- Creating or editing prompt content auto-increments `versionNumber` and stores an immutable `PromptVersion` record.
- Version history is queryable per prompt.
- Cloning and archiving a prompt work correctly.

**Todo List:**
1. Implement `PromptController` — endpoints: list, create, get, update metadata, archive, clone.
2. Implement `VersionController` — endpoints: list versions for a prompt, create new version, get single version.
3. Implement `PromptService` — business logic for CRUD, clone, archive.
4. Implement `VersioningService` — auto-increments `versionNumber`, enforces immutability (new content = new version).
5. Create DTOs for request/response: `PromptRequest`, `PromptResponse`, `VersionRequest`, `VersionResponse`.
6. Create MapStruct mappers: `PromptMapper`, `VersionMapper`.
7. Write `AuditService.record(...)` helper and call it from `PromptService` and `VersioningService` for create/update/archive events.

**Relevant Context:**
- Controllers in `com.aicontrolplane.controller`.
- Services in `com.aicontrolplane.service`.
- DTOs in `com.aicontrolplane.dto`.
- Mappers in `com.aicontrolplane.mapper`.

---

### Sub-Task 5 — Approval Workflow

**Status:** [x] done

**Intent:**  
Implement the state-machine transitions that move a `PromptVersion` from DRAFT to PUBLISHED. This enforces the governance model: publishing requires a review/approval cycle.

**Expected Outcomes:**
- A Prompt Engineer can submit a version for review.
- A Reviewer or Admin can approve or reject.
- An Admin or Prompt Engineer can publish an approved version.
- Invalid transitions return a 400 error with a descriptive message.
- Each transition is recorded in `AuditEvent`.

**Todo List:**
1. Implement `WorkflowService` — encapsulates valid transitions and throws `WorkflowException` for invalid ones.
2. Implement `ApprovalController` — endpoints: submit, approve, reject, publish.
3. Implement `ApprovalService` — creates/updates `ApprovalRequest` records; calls `WorkflowService`.
4. Enforce role guards: only REVIEWER or ADMIN can call approve/reject; only PROMPT_ENGINEER or ADMIN can submit/publish.
5. Record every transition in `AuditEvent` via `AuditService`.

**Relevant Context:**
- `WorkflowService` enforces the state machine: `DRAFT → IN_REVIEW → APPROVED → PUBLISHED → ARCHIVED`.
- Rejection sends the version back to `DRAFT`.

---

### Sub-Task 6 — Publication & Runtime API

**Status:** [x] done

**Intent:**  
Enable AI applications to retrieve the currently published prompt for a given key and environment, with optional variable rendering via Mustache.

**Expected Outcomes:**
- `POST /api/v1/prompts/{id}/versions/{versionId}/publish` records a `Publication` for the selected environment.
- `GET /api/v1/runtime/prompts/{key}?environment=prod` returns the latest published version content.
- `POST /api/v1/runtime/prompts/{key}/render` accepts a variables map and returns rendered content.
- Publishing is environment-scoped: a version can be live in TEST but not yet in PROD.

**Todo List:**
1. Implement `PublicationService` — records `Publication` rows; ensures only one active publication per prompt+environment at a time.
2. Implement `PublicationController` — exposes publish endpoint.
3. Implement `RuntimeController` — `GET /{key}` and `POST /{key}/render` endpoints; no auth required (open to API-key consumers in future).
4. Implement `TemplatingService` — wraps Mustache Java library to resolve `{{variable}}` tokens against a provided variables map.
5. Return 404 if no published version exists for the requested key+environment.

**Relevant Context:**
- Mustache dependency: `com.github.spullara.mustache.java:compiler`.
- `RuntimeController` in `com.aicontrolplane.controller.runtime`.

---

### Sub-Task 7 — Audit Logging

**Status:** [x] done

**Intent:**  
Persist a complete audit trail of every significant action (create, update, status change, publish) so administrators can answer "who changed what and when."

**Expected Outcomes:**
- Every create/update/delete/workflow action writes a row to `audit_events`.
- Audit events include: `entityType`, `entityId`, `action`, `userId`, `oldValue` (JSON), `newValue` (JSON), `timestamp`.
- A `GET /api/v1/audit?entityType=PROMPT&entityId=...` endpoint allows admin querying.

**Todo List:**
1. Finalise `AuditService.record(entityType, entityId, action, userId, oldValue, newValue)` — persists `AuditEvent` entity.
2. Ensure all services (PromptService, VersioningService, ApprovalService, PublicationService) call `AuditService.record(...)`.
3. Implement `AuditController` — `GET /api/v1/audit` with filter query params; Admin only.
4. Return paginated `AuditEventResponse` DTOs.

**Relevant Context:**
- `AuditEvent` entity and `AuditEventRepository` defined in Sub-Task 2.
- Keep `AuditService` simple: no Spring AOP — direct service-layer calls only.

---

### Sub-Task 8 — React UI Foundation

**Status:** [x] done

**Intent:**  
Set up the React application shell: routing, authentication context, Axios API client, and Carbon Design System layout so all UI sub-tasks have a stable base.

**Expected Outcomes:**
- The app renders the IBM Carbon `UIShell` with a navigation header and left sidebar.
- A login page authenticates against `POST /api/v1/auth/login` and stores the JWT.
- Protected routes redirect unauthenticated users to login.
- An Axios instance automatically attaches the JWT to every request.
- Routing is in place for Dashboard (`/`), Prompt List (`/prompts`), and Prompt Editor (`/prompts/:id`).

**Todo List:**
1. Configure `react-router-dom` v6 routing with an `AuthGuard` HOC.
2. Implement `AuthContext` and `useAuth` hook (store JWT in `localStorage`).
3. Create an `apiClient` Axios instance with a request interceptor that adds `Authorization: Bearer <token>`.
4. Build the Carbon `UIShell` layout component with header and side navigation links.
5. Build the `LoginPage` component using Carbon `Form`, `TextInput`, and `Button`.
6. Wire up routing so unauthenticated access redirects to `/login`.

**Relevant Context:**
- Frontend in `/frontend/src`.
- Carbon component library: `@carbon/react`.
- API base URL configured via `REACT_APP_API_BASE_URL` env variable.

---

### Sub-Task 9 — React UI: Dashboard & Prompt List

**Status:** [x] done

**Intent:**  
Deliver the two primary read-oriented screens that give users an overview of the platform state and the ability to browse and navigate prompts.

**Expected Outcomes:**
- **Dashboard** shows: total prompts, drafts awaiting review, recently published prompts (stat tiles + a table).
- **Prompt List** shows a Carbon `DataTable` with columns: Name, Key, Status (with a colored tag), Current Version, Last Modified, Environment; supports search/filter.
- Clicking a row navigates to the Prompt Editor.
- Both screens fetch data from the backend API.

**Todo List:**
1. Implement `DashboardPage` — fetch summary stats from `/api/v1/prompts` and `/api/v1/publications`; render Carbon `Tile` stat cards and a recent-publications table.
2. Implement `PromptListPage` — fetch `/api/v1/prompts`; render Carbon `DataTable` with search and status filter using `Dropdown`.
3. Add `PromptStatusTag` component — maps `VersionStatus` enum values to Carbon `Tag` colour variants.
4. Connect row click to navigate to `/prompts/:id`.

**Relevant Context:**
- Use Carbon components: `DataTable`, `TableToolbar`, `Tile`, `Tag`, `Dropdown`.
- Shared API calls in `/frontend/src/api/promptApi.ts`.

---

### Sub-Task 10 — React UI: Prompt Editor & Workflow Panel

**Status:** [x] done

**Intent:**  
Deliver the primary editing surface where Prompt Engineers write content, define variables, preview the rendered output, and drive the approval workflow.

**Expected Outcomes:**
- Monaco Editor displays and edits the prompt template content.
- A right-hand metadata panel shows: name, key, category, description (all editable).
- A variable definitions panel lists extracted `{{variable}}` tokens; users can fill in test values and click Preview to see the rendered output.
- A workflow actions panel shows the current status and context-appropriate action buttons (Submit for Review, Approve, Reject, Publish).
- Saving creates a new `PromptVersion` via the API.
- Workflow actions call the corresponding approval API endpoints.

**Todo List:**
1. Install `@monaco-editor/react` in the frontend.
2. Implement `PromptEditorPage` — fetches `/api/v1/prompts/:id` and latest version; renders Monaco editor.
3. Implement `MetadataPanel` component — Carbon `Form` fields for name, key, category, description.
4. Implement `VariablesPanel` component — parses `{{...}}` tokens from editor content; renders test-value inputs; calls `POST /api/v1/runtime/prompts/{key}/render` for preview.
5. Implement `WorkflowPanel` component — displays current status badge and renders role-appropriate Carbon `Button` actions; calls submit/approve/reject/publish endpoints.
6. On save, call `POST /api/v1/prompts/{id}/versions` and refresh the editor with the new version.

**Relevant Context:**
- Monaco editor package: `@monaco-editor/react`.
- Variable extraction regex: `/\{\{([^}]+)\}\}/g`.
- Workflow actions depend on the authenticated user's role — use `AuthContext`.

---

## Roadmap Reference

| Phase | Scope |
|---|---|
| Phase 1 (MVP) | Sub-Tasks 1–10 above |
| Phase 2 — Governance | Enhanced RBAC, API key management for consumers, detailed audit dashboard |
| Phase 3 — Observability | Prompt usage metrics, LLM call tracking, evaluation rules |
| Phase 4 — AI Control Plane | Agent configurations, tool definitions, LLM model settings, safety policies |
