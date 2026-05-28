# AGENTS.md

# Cliniqo AI — Engineering Constitution

> Single source of truth for all project rules, standards, and architectural constraints.
> For commands, workflow steps, and operational quick-reference, see **CLAUDE.md**.

---

## 1. Project Overview

Cliniqo AI is a multi-tenant AI-powered clinic automation SaaS platform.

**Primary goals:**

* Automate WhatsApp communication
* Appointment bookings, rescheduling, and cancellation through WhatsApp
* Reduce missed appointments
* Provide AI-powered patient interaction
* Improve clinic operational efficiency

**Target clinics:**

* General clinics
* Small healthcare centers

---

## 2. Core Product Features (MVP)

> For detailed user stories, acceptance criteria, and business rules, see **PRODUCT_REQUIREMENTS.md**.

* WhatsApp chatbot
* AI appointment booking
* FAQ automation
* Appointment reminders
* Patient dashboard
* Analytics dashboard
* Multilingual responses
* Receptionist handoff

---

## 3. Architecture Principles

**Mandatory:**

* Modular monolith architecture
* Clean architecture principles
* Domain-driven module separation
* Production-ready MVP

**Forbidden — do NOT introduce:**

* Microservices
* Event sourcing
* CQRS
* Kafka
* Kubernetes
* Distributed systems

---

## 4. Approved Tech Stack

| Layer        | Technologies                              |
| ------------ | ----------------------------------------- |
| Backend      | Java 21, Spring Boot 3, Spring Security, JPA/Hibernate |
| Frontend     | React, TypeScript, TailwindCSS            |
| Database     | PostgreSQL                                |
| AI           | OpenAI API                                |
| Messaging    | WhatsApp Business API                     |
| Deployment   | Docker, Railway (backend), Vercel (frontend) |

> For pinned versions, Maven/npm dependencies, and exact library choices, see **TECH_STACK.md**.

---

## 5. Repository & Package Structure

### Repository Layout

```
/backend
/frontend
/docs
  /prompts/
```

All domain modules must remain isolated.

### Backend Package Structure

```
auth/
clinic/
doctor/
patient/
appointment/
whatsapp/
ai/
notification/
analytics/
```

---

## 6. Backend Standards

* Use constructor injection only.
* Controllers must remain thin.
* Business logic belongs only in services.
* Never expose JPA entities directly.
* Use DTOs for all API communication.
* Validate all incoming requests using validation annotations.
* Use UUID primary keys.
* Use layered architecture.
* Keep module boundaries isolated.

---

## 7. Frontend Standards

* Use functional React components.
* Use reusable UI components.
* Avoid large page components.
* Centralize API clients.
* Use TypeScript types for API contracts.
* Keep business logic outside UI components.
* Target clean dashboard UX with responsive layouts.

---

## 8. Database Standards

* PostgreSQL only.
* All tables must contain:
  * `id` (UUID)
  * `created_at`
  * `updated_at`
  * `created_by` (whatsapp-ai / manual-receptionist)
* Use migrations for all schema changes.
* Never modify production schema manually.

### Multi-Tenancy Rules

* Every business table must include `clinic_id`.
* Data isolation between clinics is mandatory.
* Never expose cross-clinic data.
* All queries must remain tenant-aware.

---

## 9. AI System Rules

### AI Responsibilities

AI may:

* Classify intent
* Extract structured data
* Generate replies
* Support multilingual communication
* Answer FAQs

### AI Constraints

AI must NOT:

* Directly modify database state
* Bypass validation
* Execute business logic
* Make authorization decisions

### AI Response Format

AI responses must return structured JSON:

```json
{
  "intent": "BOOK_APPOINTMENT",
  "date": "2026-05-28",
  "reply": "Available at 4 PM."
}
```

### Prompt Management

* All prompts must live under `/docs/prompts/`.
* Never hardcode prompts inside services.

---

## 10. API Design Rules

* REST APIs only for MVP.
* Use API versioning: `/api/v1/`
* Use consistent response formats.

### Standard API Response

```json
{
  "success": true,
  "data": {},
  "message": ""
}
```

### Naming Conventions

Use plural resource naming:

* `/appointments`, `/patients`, `/clinics`

Avoid verb-based names:

* `/getAppointment`, `/createPatient`

### Pagination

List APIs must support pagination, sorting, and filtering.

Standard query params: `page`, `size`, `sort`.

---

## 11. OpenAPI & Swagger Rules

### Standards

* All REST APIs must use OpenAPI (Swagger) documentation.
* Use `springdoc-openapi-starter-webmvc-ui`.
* Swagger UI must remain enabled in local, development, and staging environments.
* Swagger may be disabled in production if required.
* OpenAPI documentation is the primary API contract and frontend/backend integration source.
* Swagger documentation must remain synchronized with implementation.

### Required Endpoint Documentation

Every endpoint must include:

* Summary and description
* Request schema and response schema
* Validation rules
* Authentication requirements
* Possible error responses

### Required DTO Documentation

All DTOs must include:

* Schema descriptions
* Example values
* Validation annotations

### Authentication Documentation

* Swagger UI must support JWT Bearer authentication for secured endpoint testing.
* Protected APIs must document required roles, authentication requirements, and authorization scopes.

---

## 12. Security Rules

**Mandatory:**

* JWT authentication only
* BCrypt password hashing
* Never hardcode secrets — use environment variables
* Validate all external inputs
* Sanitize AI-generated outputs
* Never trust client-side validation

**Forbidden:**

* Plaintext passwords
* Exposed secrets or tokens
* Direct DB access from frontend

---

## 13. Logging & Monitoring

**Log:**

* All critical flows
* Request IDs and clinic IDs
* AI failures
* WhatsApp webhook failures

**Never log:**

* Sensitive patient information
* Tokens or passwords

---

## 14. Testing Standards

| Layer    | Framework       |
| -------- | --------------- |
| Backend  | JUnit 5, MockMvc |
| Frontend | Vitest          |

**Requirements:**

* Generate unit tests for services.
* Generate integration tests for APIs.

---

## 15. Deployment Standards

* Use Docker containers.
* Backend must remain stateless.
* Use environment-based configuration.
* Frontend deploys separately from backend.

---

## 16. Documentation Requirements

When implementing features, update:

* README
* API_CONTRACTS.md
* DATABASE_SCHEMA.md
* TASKS.md (if scope changes)

---

## 17. Coding Style Preferences

**Prefer:**

* Readability
* Explicit code
* Maintainability
* Simplicity

**Avoid:**

* Premature abstraction
* Excessive generics
* Reflection-heavy code
* Hidden magic

---

## 18. Definition of Done

A task is complete only if:

* Code compiles
* Unit tests pass
* Integration tests pass
* Lint passes
* OpenAPI / Swagger docs updated
* Project documentation updated
* Database migrations created (if needed)
* No architecture violations introduced

---

## 19. Forbidden Actions

Agents must NOT:

* Delete unrelated files
* Refactor unrelated modules
* Introduce microservices, Kubernetes, or distributed queues
* Change the architecture style
* Directly modify production databases
* Create undocumented APIs
* Expose internal entities directly
* Bypass API versioning
* Create inconsistent API response formats
* Bypass validation
* Introduce unnecessary complexity

---

## 20. Future Architecture Notes

Future scalable features may include:

* Redis caching
* Async job queues / processing
* WebSockets
* Voice AI receptionist
* Advanced analytics
* Payment integrations

These should NOT be introduced during MVP stage unless explicitly requested.
