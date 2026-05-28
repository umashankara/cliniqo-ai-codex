# CLAUDE.md

# Cliniqo AI — Quick-Start Operations Guide

> Operational quick-reference: commands, workflow, priorities, and document index.
> For all project rules, standards, and constraints, see **AGENTS.md**.

---

## 0. AI Agent — Start Here

If you are an AI agent (Claude Code, Codex, or similar), follow this exact sequence:

### Step 1 — Understand the Rules

Read **AGENTS.md** completely. This is the engineering constitution. Every rule in it is mandatory. Do not violate any constraint listed there.

### Step 2 — Understand the Architecture

Read **ARCHITECTURE.md** completely. This defines the modular monolith structure, multi-tenancy strategy, auth model, AI integration, and all module boundaries.

### Step 3 — Understand What to Build

Read **TECH_STACK.md** for exact dependencies, versions, and shared code (ApiResponse, BaseEntity, exceptions). Then read **DATABASE_SCHEMA.md** for all tables, enums, and migration files. Then read **API_CONTRACTS.md** for all endpoint contracts.

### Step 4 — Build in Order

Open **TASKS.md**. Work through tasks **sequentially by phase** — Phase 1 first, then Phase 2, and so on. Each phase builds on the previous one. Do not skip phases.

### Step 5 — Reference as Needed

Use these docs during implementation:

| When you need...               | Read...                          |
| ------------------------------ | -------------------------------- |
| Security patterns & code       | **SECURITY_RULES.md**            |
| UI colors, components, layouts | **UI_UX_GUIDE.md**               |
| Environment config & profiles  | **DEPLOYMENT.md**                |
| AI prompt templates            | **docs/prompts/*.md**            |
| Product features & business rules | **PRODUCT_REQUIREMENTS.md**   |

### Rules for Every Task

- Read the relevant doc section before writing code
- Follow the layered architecture: Controller → Service → Repository → Entity/DTO
- Never expose JPA entities in API responses — always use DTOs
- Every business table query must include `clinic_id` (multi-tenant isolation)
- Run tests after each task. Do not move to the next task if tests fail
- Update TASKS.md status (⬜ → 🟡 → ✅) as you work
- Commit after each completed task

---

## 1. Document Index

### Core Documents (Read before coding)

| Document                    | Purpose                                    |
| --------------------------- | ------------------------------------------ |
| **AGENTS.md**               | Engineering constitution — all rules & standards |
| **ARCHITECTURE.md**         | System architecture and module design      |
| **TASKS.md**                | Current task backlog and status (78 tasks, 7 phases) |
| **TECH_STACK.md**           | Pinned dependencies, pom.xml/package.json  |
| **PRODUCT_REQUIREMENTS.md** | Full product requirements                  |
| **DATABASE_SCHEMA.md**      | Database schema reference (11 tables, 9 enums) |
| **API_CONTRACTS.md**        | API endpoint contracts (40+ endpoints)     |

### Supporting Documents (Reference during implementation)

| Document                 | Purpose                                    |
| ------------------------ | ------------------------------------------ |
| **SECURITY_RULES.md**    | Security implementation details            |
| **DEPLOYMENT.md**        | Deployment guide and configuration         |
| **UI_UX_GUIDE.md**       | UI/UX design guidelines                    |
| **PREREQUISITES.md**     | Tool installation & environment setup      |
| **MANUAL_SETUP.md**      | External accounts, API keys, credentials   |

---

## 2. Quick-Start Commands

### Backend

```bash
# Start development server
cd backend
./mvnw spring-boot:run -Dspring-boot.run.profiles=local

# Build
./mvnw clean install

# Run tests
./mvnw test
```

### Frontend

```bash
# Start development server
cd frontend
npm install
npm run dev

# Build
npm run build

# Run tests
npm run test
```

---

## 3. Key URLs (Development)

| URL                        | Purpose              |
| -------------------------- | -------------------- |
| `http://localhost:5173`    | Frontend (Vite)      |
| `http://localhost:8080`    | Backend API          |
| `/swagger-ui/index.html`   | Swagger UI           |
| `/v3/api-docs`             | OpenAPI JSON spec    |
| `/api/v1/...`              | All API endpoints    |

---

## 4. Development Workflow

Follow this order for every task:

1. Read the relevant docs for the task (architecture, schema, API contract)
2. Implement following the layered architecture pattern
3. Write unit tests for services
4. Write integration tests for API endpoints
5. Run all tests — fix any failures before proceeding
6. Verify Swagger documentation is updated
7. Update TASKS.md status
8. Commit with a clear message

---

## 5. MVP Priorities (Current Focus)

| Priority | Feature              | Phases     |
| -------- | -------------------- | ---------- |
| 1        | Foundation + Auth    | Phase 1–2  |
| 2        | Core Modules         | Phase 3    |
| 3        | WhatsApp + AI        | Phase 4    |
| 4        | Notifications + Analytics| Phase 5    |
| 5        | Polish + Deploy      | Phase 6–7  |

**Do not build:** advanced analytics, microservices, Kubernetes, distributed queues, Redis, WebSockets, or enterprise workflows unless explicitly requested.

---

## 6. Observability Checklist

When implementing a feature, ensure logging covers:

* Request IDs for traceability
* Clinic IDs for tenant context
* AI call failures and fallback paths
* WhatsApp webhook delivery failures

**Never log:** patient PII, tokens, passwords.
