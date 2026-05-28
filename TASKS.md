# TASKS.md

# Cliniqo AI — Task Backlog

> Current development status and task tracking for the entire project.
> For product features and acceptance criteria, see **PRODUCT_REQUIREMENTS.md**.
> For architecture decisions, see **ARCHITECTURE.md**.
> For API endpoint contracts, see **API_CONTRACTS.md**.

---

## Status Legend

| Status | Meaning                     |
| ------ | --------------------------- |
| ⬜      | Not Started                 |
| 🟡      | In Progress                 |
| ✅      | Completed and Tested        |
| 🚫      | Blocked (dependency noted)  |

---

## Phase 1 — Foundation

| #  | Task                                           | Layer    | Status | Notes |
| -- | ---------------------------------------------- | -------- | ------ | ----- |
| 1  | Spring Boot project setup (Java 21, deps)      | Backend  | ✅      | Maven Spring Boot app created |
| 2  | PostgreSQL schema + Flyway migrations           | Backend  | ✅      | Initial MVP schema migration added |
| 3  | Base entity classes (UUID, audit fields)        | Backend  | ✅      | BaseEntity implemented |
| 4  | Global exception handler + ApiResponse wrapper  | Backend  | ✅      | Response envelope and validation errors implemented |
| 5  | Security config (JWT filter chain skeleton)     | Backend  | ✅      | JWT provider/filter and stateless security configured |
| 6  | CORS configuration                              | Backend  | ✅      | Env-driven CORS configured |
| 7  | Request ID filter (MDC tracing)                 | Backend  | ✅      | Adds/propagates X-Request-Id |
| 8  | React + Vite + TypeScript + TailwindCSS setup   | Frontend | ✅      | Vite app and Tailwind config added |
| 9  | API client (Axios + JWT interceptor)            | Frontend | ✅      | Axios client attaches JWT |
| 10 | Layout components (Sidebar, Header, PageWrapper)| Frontend | ✅      | Protected dashboard layout added |

---

## Phase 2 — Auth & Clinic

| #  | Task                                           | Layer    | Status | Notes |
| -- | ---------------------------------------------- | -------- | ------ | ----- |
| 11 | Auth module — login endpoint                    | Backend  | ✅      | JWT login implemented |
| 12 | Auth module — register endpoint                 | Backend  | ⬜      |       |
| 13 | Auth module — refresh token + rotation          | Backend  | ⬜      |       |
| 14 | Auth module — logout, me, change password       | Backend  | ⬜      |       |
| 15 | JwtTokenProvider + JwtAuthenticationFilter      | Backend  | ✅      | Implemented |
| 16 | TenantContext + TenantFilter                    | Backend  | ⬜      |       |
| 17 | Clinic module — CRUD (SUPER_ADMIN only)         | Backend  | ✅      | Core endpoints implemented |
| 18 | Clinic module — settings, user management       | Backend  | ⬜      |       |
| 19 | Login page                                      | Frontend | ✅      | Implemented |
| 20 | Auth context (token storage, auto-refresh)      | Frontend | 🟡      | Token storage implemented; refresh flow pending |
| 21 | Role-based route guards                         | Frontend | 🟡      | Auth guard implemented; role-specific menus pending |
| 22 | Clinic management page (SUPER_ADMIN)            | Frontend | ⬜      |       |

---

## Phase 3 — Core Modules

| #  | Task                                           | Layer    | Status | Notes |
| -- | ---------------------------------------------- | -------- | ------ | ----- |
| 23 | Doctor module — CRUD + link to user             | Backend  | ⬜      |       |
| 24 | Doctor module — schedules (weekly availability) | Backend  | ⬜      |       |
| 25 | Doctor module — availability check endpoint     | Backend  | ⬜      |       |
| 26 | Patient module — CRUD + search                  | Backend  | ⬜      |       |
| 27 | Appointment module — create (with validation)   | Backend  | ⬜      |       |
| 28 | Appointment module — list, filter, today         | Backend  | ⬜      |       |
| 29 | Appointment module — reschedule + cancel         | Backend  | ⬜      |       |
| 30 | Appointment module — status update (COMPLETED/NO_SHOW) | Backend | ⬜ |       |
| 31 | Doctor management pages                         | Frontend | ⬜      |       |
| 32 | Doctor schedule configuration page              | Frontend | ⬜      |       |
| 33 | Patient list + search page                      | Frontend | ⬜      |       |
| 34 | Patient detail page (with appointment history)  | Frontend | ⬜      |       |
| 35 | Appointment list page (filters, pagination)     | Frontend | ⬜      |       |
| 36 | Manual appointment booking form                 | Frontend | ⬜      |       |
| 37 | Appointment reschedule + cancel UI               | Frontend | ⬜      |       |

---

## Phase 4 — WhatsApp & AI

| #  | Task                                           | Layer    | Status | Notes |
| -- | ---------------------------------------------- | -------- | ------ | ----- |
| 38 | WhatsApp webhook — GET verification             | Backend  | ⬜      |       |
| 39 | WhatsApp webhook — POST receive + signature verify | Backend | ⬜   |       |
| 40 | WhatsApp service — send message (outbound)      | Backend  | ⬜      |       |
| 41 | AI module — intent classification (OpenAI)      | Backend  | ⬜      |       |
| 42 | AI module — entity extraction (date, time, doctor) | Backend | ⬜   |       |
| 43 | AI module — reply generation (multilingual)     | Backend  | ⬜      |       |
| 44 | AI output sanitizer                             | Backend  | ⬜      |       |
| 45 | WhatsApp → AI → Appointment booking flow        | Backend  | ⬜      |       |
| 46 | Conversation module — CRUD, escalation           | Backend  | ⬜      |       |
| 47 | Receptionist handoff logic (confidence threshold)| Backend  | ⬜      |       |
| 48 | FAQ module — CRUD + AI matching                  | Backend  | ⬜      |       |
| 49 | Conversation list + chat detail page             | Frontend | ⬜      |       |
| 50 | Receptionist reply interface                     | Frontend | ⬜      |       |
| 51 | FAQ management page                              | Frontend | ⬜      |       |

---

## Phase 5 — Notifications & Analytics

| #  | Task                                           | Layer    | Status | Notes |
| -- | ---------------------------------------------- | -------- | ------ | ----- |
| 52 | Notification scheduler (@Scheduled reminders)   | Backend  | ⬜      |       |
| 53 | Notification retry logic (3 attempts)            | Backend  | ⬜      |       |
| 54 | Notification module — list, retry endpoints      | Backend  | ⬜      |       |
| 55 | Analytics module — dashboard summary endpoint    | Backend  | ⬜      |       |
| 56 | Analytics module — appointment analytics endpoint| Backend  | ⬜      |       |
| 57 | Dashboard home page (metrics + today's appts)    | Frontend | ⬜      |       |
| 58 | Analytics dashboard page (charts + metrics)      | Frontend | ⬜      |       |

---

## Phase 6 — Polish & Local Deploy

| #  | Task                                           | Layer    | Status | Notes |
| -- | ---------------------------------------------- | -------- | ------ | ----- |
| 59 | Swagger/OpenAPI annotations on all endpoints    | Backend  | ⬜      |       |
| 60 | Multilingual templates (en, hi, kn)             | Backend  | ⬜      |       |
| 61 | Prompt files in /docs/prompts/                  | Backend  | ⬜      |       |
| 62 | Unit tests — services                           | Backend  | ⬜      |       |
| 63 | Integration tests — API endpoints               | Backend  | ⬜      |       |
| 64 | Frontend tests (Vitest)                         | Frontend | ⬜      |       |
| 65 | Local end-to-end smoke test                     | Both     | ⬜      |       |
| 66 | Verify Swagger UI works at /swagger-ui/index.html| Backend  | ⬜      |       |
| 67 | Verify all Flyway migrations apply cleanly      | Backend  | ⬜      |       |

> **Gate:** Phase 6 must be reviewed and approved before proceeding to cloud deployment.

---

## Phase 7 — Cloud Deploy

| #  | Task                                           | Layer    | Status | Notes |
| -- | ---------------------------------------------- | -------- | ------ | ----- |
| 68 | Dockerfile for backend                          | Backend  | ⬜      |       |
| 69 | Railway project setup + PostgreSQL plugin        | Backend  | ⬜      |       |
| 70 | Set production env vars in Railway dashboard     | Backend  | ⬜      |       |
| 71 | Deploy backend to Railway                        | Backend  | ⬜      |       |
| 72 | Verify /actuator/health on Railway               | Backend  | ⬜      |       |
| 73 | Vercel project setup + link repo                 | Frontend | ⬜      |       |
| 74 | Set production env vars in Vercel dashboard      | Frontend | ⬜      |       |
| 75 | Deploy frontend to Vercel                        | Frontend | ⬜      |       |
| 76 | Verify CORS between Vercel frontend + Railway API| Both     | ⬜      |       |
| 77 | Register WhatsApp webhook URL with Meta          | Backend  | ⬜      |       |
| 78 | Production end-to-end smoke test                 | Both     | ⬜      |       |

---

## Summary

| Phase | Tasks | Completed |
| ----- | ----- | --------- |
| 1. Foundation             | 10 | 0 |
| 2. Auth & Clinic          | 12 | 0 |
| 3. Core Modules           | 15 | 0 |
| 4. WhatsApp & AI          | 14 | 0 |
| 5. Notifications & Analytics | 7 | 0 |
| 6. Polish & Local Deploy  | 9  | 0 |
| 7. Cloud Deploy           | 11 | 0 |
| **Total**                 | **78** | **0** |
