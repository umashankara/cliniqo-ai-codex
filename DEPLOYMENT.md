# DEPLOYMENT.md

# Cliniqo AI — Deployment Guide

> Step-by-step setup for local development and production deployment.
> For deployment architecture design, see **ARCHITECTURE.md §13**.
> For environment variable reference, see **`.env.example`**.

---

## 1. Environment Overview

| Aspect       | Local                          | Production                      |
| ------------ | ------------------------------ | ------------------------------- |
| Backend      | localhost:8080                 | Railway (Docker)                |
| Frontend     | localhost:5173 (Vite dev)      | Vercel (static)                 |
| Database     | Local PostgreSQL               | Railway PostgreSQL (managed)    |
| Spring Profile| `local`                       | `prod`                          |
| OpenAI API   | Same key (dev usage)           | Same key (production usage)     |
| WhatsApp API | Test number / sandbox          | Live business number            |
| CORS Origin  | `http://localhost:5173`        | `https://cliniqo.ai`         |
| Log Level    | DEBUG                          | INFO or WARN                    |

---

## 2. Local Development Setup

### 2.1 Prerequisites

> For the full list of required tools, verify commands, and install instructions, see **PREREQUISITES.md**.

Ensure these are installed and running before proceeding: Java 21+, Node.js 18+, PostgreSQL 15+, Git 2.40+.

---

### 2.2 Database Setup (Local PostgreSQL)

```bash
# Start PostgreSQL (if not running)
# macOS (Homebrew):
brew services start postgresql@15

# Linux:
sudo systemctl start postgresql

# Create database and user
psql -U postgres
```

```sql
CREATE DATABASE cliniqo;
CREATE USER cliniqo WITH PASSWORD 'cliniqo_local';
GRANT ALL PRIVILEGES ON DATABASE cliniqo TO cliniqo;

-- Connect to the database and grant schema permissions
\c cliniqo
GRANT ALL ON SCHEMA public TO cliniqo;
```

---

### 2.3 Environment Configuration

```bash
# From project root
cp .env.example .env
```

Edit `.env` with local values:

```bash
SPRING_PROFILES_ACTIVE=local
DATABASE_URL=jdbc:postgresql://localhost:5432/cliniqo
DATABASE_USERNAME=postgres
DATABASE_PASSWORD=Admin@123
JWT_SECRET=local-dev-secret-change-in-production-min32chars
OPENAI_API_KEY=your_api_key_here
APP_BASE_URL=http://localhost:8080
CORS_ALLOWED_ORIGINS=http://localhost:5173
LOG_LEVEL=DEBUG
```

---

### 2.4 Start Backend

```bash
cd backend
./mvnw spring-boot:run -Dspring-boot.run.profiles=local
```

**Verify:**

| URL                                    | Expected                 |
| -------------------------------------- | ------------------------ |
| `http://localhost:8080/swagger-ui/index.html` | Swagger UI loads   |
| `http://localhost:8080/v3/api-docs`     | OpenAPI JSON             |
| `http://localhost:8080/api/v1/auth/me`  | 401 (no token — correct) |

---

### 2.5 Start Frontend

```bash
cd frontend
npm install
npm run dev
```

**Verify:** Open `http://localhost:5173` — frontend loads.

---

### 2.6 Run Tests

```bash
# Backend tests
cd backend
./mvnw test

# Frontend tests
cd frontend
npm run test
```

---

## 3. Spring Boot Configuration Strategy

### Principle: Common + Override

`application.properties` holds **all common configuration** — everything that is the same across environments. Environment-specific files (`application-local.properties`, `application-prod.properties`) hold **only the properties that differ**. Nothing is repeated.

```
application.properties              ← All common config (one source of truth)
application-local.properties        ← Only local-specific overrides
application-prod.properties         ← Only prod-specific overrides
```

### What Goes Where

| Property Type                       | Common | Local Override | Prod Override |
| ----------------------------------- | ------ | -------------- | ------------- |
| App name, server port               | Yes    | —              | —             |
| JPA dialect, ddl-auto, format_sql   | Yes    | —              | —             |
| Jackson settings                    | Yes    | —              | —             |
| JWT secret, expiration (via env var)| Yes    | —              | —             |
| OpenAI key, model (via env var)     | Yes    | —              | —             |
| WhatsApp config (via env var)       | Yes    | —              | —             |
| Flyway enabled + locations          | Yes    | —              | —             |
| Database URL, username, password    | —      | Yes            | Yes           |
| show-sql                            | —      | Yes (true)     | —             |
| Swagger enabled/disabled            | —      | Yes (true)     | Yes (false)   |
| CORS allowed origins                | —      | Yes            | Yes           |
| Log levels                          | —      | Yes (DEBUG)    | Yes (INFO)    |

### Profile File Structure

```
backend/src/main/resources/
├── application.properties              # Common (ALL shared config)
├── application-local.properties        # Local overrides ONLY
└── application-prod.properties         # Prod overrides ONLY
```

### application.properties (Common)

```properties
# ==============================================================================
# Application
# ==============================================================================
spring.application.name=cliniqo-api
server.port=${APP_PORT:8080}

# ==============================================================================
# JPA / Hibernate
# ==============================================================================
spring.jpa.hibernate.ddl-auto=validate
spring.jpa.show-sql=false
spring.jpa.properties.hibernate.format_sql=true
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.PostgreSQLDialect

# ==============================================================================
# Jackson (JSON)
# ==============================================================================
spring.jackson.default-property-inclusion=non_null
spring.jackson.serialization.write-dates-as-timestamps=false

# ==============================================================================
# Flyway (Database Migrations)
# ==============================================================================
spring.flyway.enabled=true
spring.flyway.locations=classpath:db/migration

# ==============================================================================
# JWT Authentication
# ==============================================================================
app.jwt.secret=${JWT_SECRET}
app.jwt.access-expiration-ms=${JWT_ACCESS_EXPIRATION_MS:86400000}
app.jwt.refresh-expiration-ms=${JWT_REFRESH_EXPIRATION_MS:604800000}

# ==============================================================================
# OpenAI
# ==============================================================================
openai.api-key=${OPENAI_API_KEY}
openai.model=${OPENAI_MODEL:gpt-4o-mini}

# ==============================================================================
# WhatsApp Business API
# ==============================================================================
whatsapp.api-url=${WHATSAPP_API_URL:https://graph.facebook.com/v17.0}
whatsapp.api-token=${WHATSAPP_API_TOKEN}
whatsapp.verify-token=${WHATSAPP_VERIFY_TOKEN}
whatsapp.phone-number-id=${WHATSAPP_PHONE_NUMBER_ID}
```

### application-local.properties (Local Overrides Only)

```properties
# ==============================================================================
# Local Development Overrides
# Only properties that DIFFER from application.properties
# ==============================================================================

# --- Database (local PostgreSQL) ---
spring.datasource.url=jdbc:postgresql://localhost:5432/cliniqo
spring.datasource.username=cliniqo
spring.datasource.password=cliniqo_local

# --- SQL Logging (enabled for debugging) ---
spring.jpa.show-sql=true

# --- Swagger (enabled for local testing) ---
springdoc.swagger-ui.enabled=true

# --- CORS (local frontend) ---
app.cors.allowed-origins=http://localhost:5173

# --- Logging (verbose for debugging) ---
logging.level.com.cliniqo=DEBUG
logging.level.org.springframework.security=DEBUG
logging.level.org.hibernate.SQL=DEBUG

# --- WhatsApp (optional for local — not needed until Phase 4) ---
# whatsapp.api-token, whatsapp.verify-token, whatsapp.phone-number-id
# are loaded from .env. Leave blank until WhatsApp Business API is set up.
```

### application-prod.properties (Prod Overrides Only)

```properties
# ==============================================================================
# Production Overrides
# Only properties that DIFFER from application.properties
# ==============================================================================

# --- Database (cloud-provided via env vars) ---
spring.datasource.url=${DATABASE_URL}
spring.datasource.username=${DATABASE_USERNAME}
spring.datasource.password=${DATABASE_PASSWORD}

# --- Swagger (disabled in production) ---
springdoc.swagger-ui.enabled=false

# --- CORS (production frontend only) ---
app.cors.allowed-origins=${CORS_ALLOWED_ORIGINS}

# --- Logging (minimal in production) ---
logging.level.com.cliniqo=INFO
logging.level.org.springframework.security=WARN
logging.level.org.hibernate.SQL=WARN
```

### How It Works at Runtime

Spring Boot merges properties in this order (later wins):

```
1. application.properties          ← loaded first (common baseline)
2. application-{profile}.properties ← loaded second (overrides only what it defines)
3. Environment variables            ← loaded last (highest priority)
```

**Example:** `spring.jpa.show-sql`
- Common sets `false` (safe default)
- Local overrides to `true` (developer sees SQL)
- Prod doesn't mention it → stays `false` (from common)

### Activate a Profile

```bash
# Local development
./mvnw spring-boot:run -Dspring-boot.run.profiles=local

# Production (set via environment variable)
SPRING_PROFILES_ACTIVE=prod java -jar app.jar
```

---

## 4. Frontend Environment Files

Vite uses `.env` files for environment-specific configuration.

### File Structure

```
frontend/
├── .env                    # Default values (committed)
├── .env.local              # Local overrides (gitignored)
└── .env.production         # Production build values (committed)
```

### frontend/.env (Default)

```bash
VITE_API_BASE_URL=http://localhost:8080/api/v1
VITE_APP_NAME=Cliniqo AI
```

### frontend/.env.local (Local Overrides)

```bash
# This file is gitignored — local developer overrides
VITE_API_BASE_URL=http://localhost:8080/api/v1
```

### frontend/.env.production (Production Build)

```bash
VITE_API_BASE_URL=https://api.cliniqo.ai/api/v1
VITE_APP_NAME=Cliniqo AI
```

### Usage in Code

```typescript
const API_BASE = import.meta.env.VITE_API_BASE_URL;
```

---

## 5. Production Deployment

### 5.1 Backend — Railway

**Step 1: Dockerize the backend**

```dockerfile
# backend/Dockerfile
FROM eclipse-temurin:21-jre-alpine

WORKDIR /app

COPY target/cliniqo-api-*.jar app.jar

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]
# Profile is set via SPRING_PROFILES_ACTIVE env var (not hardcoded)
# Railway sets this automatically from your environment variables
```

**Step 2: Build the JAR**

```bash
cd backend
./mvnw clean package -DskipTests
```

**Step 3: Deploy to Railway**

```bash
# Install Railway CLI
npm install -g @railway/cli

# Login and link project
railway login
railway link

# Set environment variables in Railway dashboard:
# DATABASE_URL, DATABASE_USERNAME, DATABASE_PASSWORD (auto-provided by Railway PostgreSQL)
# JWT_SECRET, OPENAI_API_KEY, WHATSAPP_API_TOKEN, WHATSAPP_VERIFY_TOKEN
# WHATSAPP_PHONE_NUMBER_ID, APP_BASE_URL, CORS_ALLOWED_ORIGINS
# SPRING_PROFILES_ACTIVE=prod

# Deploy
railway up
```

**Step 4: Provision PostgreSQL on Railway**

```bash
# Add PostgreSQL plugin in Railway dashboard
# Railway auto-provides DATABASE_URL to your service
```

---

### 5.2 Frontend — Vercel

**Step 1: Connect repository**

- Go to [vercel.com](https://vercel.com)
- Import the GitHub repository
- Set root directory: `frontend`
- Framework preset: Vite

**Step 2: Set environment variables in Vercel dashboard**

```
VITE_API_BASE_URL = https://api.cliniqo.ai/api/v1
```

**Step 3: Deploy**

Vercel auto-deploys on every push to the `main` branch.

**Build settings:**

| Setting         | Value              |
| --------------- | ------------------ |
| Root Directory  | `frontend`         |
| Build Command   | `npm run build`    |
| Output Directory| `dist`             |
| Node Version    | 18.x               |

---

### 5.3 Database — Railway PostgreSQL

| Setting           | Value                              |
| ----------------- | ---------------------------------- |
| Provider          | Railway managed PostgreSQL         |
| Connection        | Auto-injected via `DATABASE_URL`   |
| Backups           | Railway auto-backup (daily)        |
| Migrations        | Flyway runs on application startup |

**Run migrations manually (if needed):**

```bash
cd backend
./mvnw flyway:migrate -Dflyway.url=$DATABASE_URL -Dflyway.user=$DATABASE_USERNAME -Dflyway.password=$DATABASE_PASSWORD
```

---

## 6. Environment Checklist

Use this checklist when setting up each environment:

### Local Setup Checklist

- [ ] PostgreSQL installed and running
- [ ] Database `cliniqo` created with user
- [ ] `.env` file created from `.env.example`
- [ ] Java 21 installed
- [ ] Node.js 18 installed
- [ ] Backend starts: `./mvnw spring-boot:run -Dspring-boot.run.profiles=local`
- [ ] Frontend starts: `npm run dev`
- [ ] Swagger UI accessible at `/swagger-ui/index.html`
- [ ] Database migrations applied (Flyway on startup)

### Production Deployment Checklist

- [ ] Railway project created
- [ ] Railway PostgreSQL plugin added
- [ ] All environment variables set in Railway dashboard
- [ ] `SPRING_PROFILES_ACTIVE=prod` set
- [ ] Backend Docker image builds successfully
- [ ] Backend deployed to Railway
- [ ] Vercel project created and linked to repo
- [ ] Frontend environment variables set in Vercel
- [ ] Frontend deploys on push to `main`
- [ ] CORS origins match production frontend URL
- [ ] Swagger UI disabled in production
- [ ] WhatsApp webhook URL registered with production number
- [ ] SSL/HTTPS working on both frontend and backend
- [ ] Database migrations applied on first startup

---

## 7. Files to Gitignore

These files contain secrets and must NEVER be committed:

```gitignore
# Environment files with real secrets
.env
.env.local
backend/.env
frontend/.env.local

# Compiled output
backend/target/
frontend/dist/
frontend/node_modules/

# IDE
.idea/
.vscode/
*.iml
```

**Files that ARE committed:**

```
.env.example              # Template (no real secrets)
frontend/.env             # Default values (no secrets)
frontend/.env.production  # Production URLs (no secrets)
```

---

## 8. Health Check & Monitoring

### Health Check Endpoint

Spring Boot Actuator provides a health endpoint for infrastructure monitoring:

```properties
# application.properties (add to common config)
management.endpoints.web.exposure.include=health
management.endpoint.health.show-details=when-authorized
```

| URL                                  | Purpose                               |
| ------------------------------------ | ------------------------------------- |
| `GET /actuator/health`               | Application health status             |

**Expected response (healthy):**

```json
{
  "status": "UP"
}
```

**Usage:**
* Railway uses this endpoint for container health checks
* Configure Railway health check path: `/actuator/health`
* If the endpoint returns non-200, Railway restarts the container

### Key Monitoring Points

| What to Monitor              | Why                                          |
| ---------------------------- | -------------------------------------------- |
| `/actuator/health` uptime    | Detect crashes or deadlocks                  |
| Database connection pool     | Detect exhaustion (show-details: when-authorized) |
| API response times           | Detect performance degradation               |
| WhatsApp webhook failures    | Detect API token expiration or Meta outages  |
| Flyway migration status      | Detect failed migrations on startup          |

---

## 9. Troubleshooting

| Problem                                    | Solution                                               |
| ------------------------------------------ | ------------------------------------------------------ |
| Backend won't start — DB connection refused| Verify PostgreSQL is running: `pg_isready`             |
| Flyway migration fails                     | Check migration SQL syntax, ensure DB user has permissions |
| CORS errors in browser console             | Verify `app.cors.allowed-origins` matches frontend URL |
| 401 on all protected endpoints             | Check `JWT_SECRET` is set and matches between restarts |
| WhatsApp webhook not receiving messages    | Verify callback URL is registered in Meta dashboard    |
| Frontend can't reach backend               | Check `VITE_API_BASE_URL` in `.env` matches backend URL |
| Swagger UI returns 404                     | Ensure `springdoc.swagger-ui.enabled=true` in active profile |
| Railway deploy fails                       | Check `Dockerfile` path and that JAR was built before deploy |

---

## 10. Quick Reference

### Local Development

```bash
# Start everything
cd backend && ./mvnw spring-boot:run -Dspring-boot.run.profiles=local &
cd frontend && npm run dev &

# Access
# Frontend: http://localhost:5173
# Backend:  http://localhost:8080
# Swagger:  http://localhost:8080/swagger-ui/index.html
# API docs: http://localhost:8080/v3/api-docs
```

### Production URLs

| Service      | URL                                   |
| ------------ | ------------------------------------- |
| Frontend     | `https://cliniqo.ai` (Vercel)      |
| Backend API  | `https://api.cliniqo.ai` (Railway) |
| Database     | Railway managed (internal)            |
| WhatsApp Hook| `https://api.cliniqo.ai/api/v1/webhooks/whatsapp` |
