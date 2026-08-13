# AI Control Plane — Prompt Management Platform

An enterprise-grade platform for managing, versioning, approving, and publishing AI prompt templates.

## Repository Layout

```
ai-control-plane/
├── backend/          # Spring Boot 3 / Java 21 REST API
├── frontend/         # React + TypeScript + IBM Carbon Design System
├── docker-compose.yml
└── README.md
```

---

## Quick Start

### Prerequisites

| Tool | Version |
|------|---------|
| Java | 21+ |
| Maven | 3.9+ |
| Node.js | 18+ |
| npm | 9+ |
| Docker | 24+ (for PostgreSQL) |

---

### 1. Start PostgreSQL (optional — only needed for `prod` profile)

```bash
docker compose up -d postgres
```

This starts PostgreSQL 16 on `localhost:5432` with:
- Database: `aicontrolplane`
- Username: `postgres`
- Password: `postgres`

---

### 2. Run the Backend

The default profile is `dev`, which uses an **H2 in-memory** database — no Docker required.

```bash
cd backend
mvn spring-boot:run
```

The API is available at <http://localhost:8080>.  
H2 console (dev only): <http://localhost:8080/h2-console>

#### Run with PostgreSQL (prod profile)

```bash
cd backend
mvn spring-boot:run -Dspring-boot.run.profiles=prod \
  -Dspring-boot.run.jvmArguments="\
    -DDB_URL=jdbc:postgresql://localhost:5432/aicontrolplane \
    -DDB_USERNAME=postgres \
    -DDB_PASSWORD=postgres"
```

---

### 3. Run the Frontend

```bash
cd frontend
npm install
npm start
```

The UI is available at <http://localhost:3000>.

Configure the backend URL via the environment variable:

```bash
REACT_APP_API_BASE_URL=http://localhost:8080 npm start
```

---

### 4. Run Both Together (development)

Open two terminals:

**Terminal 1 — Backend**
```bash
cd backend && mvn spring-boot:run
```

**Terminal 2 — Frontend**
```bash
cd frontend && npm start
```

---

## Environment Variables

| Variable | Description | Default |
|----------|-------------|---------|
| `DB_URL` | JDBC URL for PostgreSQL | *(prod profile only)* |
| `DB_USERNAME` | Database username | *(prod profile only)* |
| `DB_PASSWORD` | Database password | *(prod profile only)* |
| `APP_JWT_SECRET` | JWT signing secret (256-bit base64) | dev placeholder |
| `APP_JWT_EXPIRATION_MS` | JWT token lifetime in ms | `86400000` (24 h) |
| `REACT_APP_API_BASE_URL` | Backend base URL for the frontend | `http://localhost:8080` |

---

## Build

```bash
# Backend — produce a runnable JAR
cd backend && mvn package -DskipTests

# Frontend — production build
cd frontend && npm run build
```
