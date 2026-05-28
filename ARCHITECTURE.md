# ARCHITECTURE.md

# Cliniqo AI — System Architecture

> System design, module structure, data flows, and architectural decisions.
> For engineering rules and coding standards, see **AGENTS.md**.
> For product features and business rules, see **PRODUCT_REQUIREMENTS.md**.

---

## 1. Architecture Overview

### Style: Modular Monolith

Cliniqo AI uses a **modular monolith** architecture with clean architecture principles and domain-driven module separation.

```
┌─────────────────────────────────────────────────────────────────┐
│                        FRONTEND (React SPA)                     │
│                  Vercel / Static Hosting                        │
└──────────────────────────┬──────────────────────────────────────┘
                           │ REST API (HTTPS)
                           │ JWT Bearer Token
                           ▼
┌─────────────────────────────────────────────────────────────────┐
│                   BACKEND (Spring Boot Monolith)                │
│                        Railway / Docker                         │
│                                                                 │
│  ┌──────┐ ┌──────┐ ┌───────┐ ┌───────────┐ ┌──────────┐       │
│  │ Auth │ │Clinic│ │Doctor │ │Appointment│ │ Patient  │       │
│  └──────┘ └──────┘ └───────┘ └───────────┘ └──────────┘       │
│  ┌──────────┐ ┌────┐ ┌────────────┐ ┌───────────┐             │
│  │WhatsApp  │ │ AI │ │Notification│ │ Analytics │             │
│  └──────────┘ └────┘ └────────────┘ └───────────┘             │
│                                                                 │
└───────┬──────────────────┬──────────────────┬───────────────────┘
        │                  │                  │
        ▼                  ▼                  ▼
┌──────────────┐  ┌──────────────┐  ┌──────────────────┐
│  PostgreSQL  │  │  OpenAI API  │  │ WhatsApp Business│
│  (Database)  │  │  (AI Engine) │  │      API         │
└──────────────┘  └──────────────┘  └──────────────────┘
```

### Why Modular Monolith (Not Microservices)

| Factor           | Decision                                                    |
| ---------------- | ----------------------------------------------------------- |
| Team size        | Small team — microservices add operational overhead          |
| MVP stage        | Speed of delivery > distributed system complexity            |
| Data consistency | Single database = strong consistency without distributed txn |
| Deployment       | One deployable unit = simpler CI/CD and debugging            |
| Future path      | Modules can be extracted to services later if needed         |

### Architectural Constraints

**Mandatory:** Modular monolith, clean architecture, domain-driven modules.

**Forbidden:** Microservices, event sourcing, CQRS, Kafka, Kubernetes, distributed systems.

> Full constraint list in **AGENTS.md §3**.

---

## 2. System Context

### External Systems

| System               | Role                              | Integration Method          |
| -------------------- | --------------------------------- | --------------------------- |
| WhatsApp Business API| Patient communication channel     | Webhook (inbound) + REST API (outbound) |
| OpenAI API           | Intent classification, NLP, replies| REST API                   |
| PostgreSQL           | Persistent data storage           | JPA/Hibernate               |
| Vercel               | Frontend hosting                  | Static deployment           |
| Railway              | Backend hosting                   | Docker container            |

### Actor Interactions

```
   ┌──────────┐                    ┌──────────────────┐
   │ Patient  │──── WhatsApp ────▶│                  │
   │(WhatsApp)│◀─── WhatsApp ────│                  │
   └──────────┘                    │                  │
                                   │   Cliniqo AI  │
   ┌──────────┐                    │     Backend      │
   │Reception-│──── Dashboard ───▶│                  │
   │   ist    │◀─── Dashboard ────│                  │
   └──────────┘                    │                  │
                                   │                  │
   ┌──────────┐                    │                  │
   │  Clinic  │──── Dashboard ───▶│                  │
   │  Admin   │◀─── Dashboard ────│                  │
   └──────────┘                    │                  │
                                   │                  │
   ┌──────────┐                    │                  │
   │  Super   │──── Dashboard ───▶│                  │
   │  Admin   │◀─── Dashboard ────│                  │
   └──────────┘                    └──────────────────┘
```

---

## 3. Module Architecture

### Module Map

Each module is a self-contained domain with its own controller, service, repository, DTOs, and entities. Modules communicate through service interfaces — never by directly accessing another module's repository or entities.

```
┌─────────────────────────────────────────────────────────┐
│                    API Layer (REST)                      │
│         /api/v1/auth  /api/v1/clinics  /api/v1/...      │
└────────────────────────┬────────────────────────────────┘
                         │
┌────────────────────────▼────────────────────────────────┐
│                   Module Layer                          │
│                                                         │
│  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐  │
│  │     auth     │  │    clinic    │  │    doctor    │  │
│  │              │  │              │  │              │  │
│  │ • Login      │  │ • Clinic CRUD│  │ • Doctor CRUD│  │
│  │ • Register   │  │ • Settings   │  │ • Schedule   │  │
│  │ • JWT tokens │  │ • Onboarding │  │ • Availability│ │
│  │ • Roles      │  │ • FAQ config │  │              │  │
│  └──────────────┘  └──────────────┘  └──────────────┘  │
│                                                         │
│  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐  │
│  │   patient    │  │ appointment  │  │  whatsapp    │  │
│  │              │  │              │  │              │  │
│  │ • Patient    │  │ • Booking    │  │ • Webhook    │  │
│  │   records    │  │ • Reschedule │  │   handler    │  │
│  │ • Auto-reg   │  │ • Cancel     │  │ • Message    │  │
│  │ • History    │  │ • Slot mgmt  │  │   sender     │  │
│  └──────────────┘  └──────────────┘  │ • Conversation│ │
│                                       │   tracking   │  │
│  ┌──────────────┐  ┌──────────────┐  └──────────────┘  │
│  │      ai      │  │ notification │                     │
│  │              │  │              │  ┌──────────────┐  │
│  │ • Intent     │  │ • Reminders  │  │  analytics   │  │
│  │   classify   │  │ • Scheduling │  │              │  │
│  │ • Data       │  │ • Retry      │  │ • Metrics    │  │
│  │   extraction │  │ • Templates  │  │ • Reports    │  │
│  │ • Reply gen  │  │              │  │ • Dashboards │  │
│  └──────────────┘  └──────────────┘  └──────────────┘  │
│                                                         │
└────────────────────────┬────────────────────────────────┘
                         │
┌────────────────────────▼────────────────────────────────┐
│               Shared / Cross-Cutting                    │
│                                                         │
│  • Security (JWT filter, role checks)                   │
│  • Tenant context (clinic_id resolution)                │
│  • Exception handling (global)                          │
│  • Audit fields (created_at, updated_at, created_by)    │
│  • Logging (request ID, clinic ID)                      │
│  • Configuration (environment-based)                    │
└─────────────────────────────────────────────────────────┘
```

### Module Responsibilities

| Module         | Responsibility                                            | Key Dependencies        |
| -------------- | --------------------------------------------------------- | ----------------------- |
| **auth**       | Registration, login, JWT tokens, role management          | clinic                  |
| **clinic**     | Clinic CRUD, settings, FAQ configuration, onboarding      | auth                    |
| **doctor**     | Doctor profiles, schedules, working hours, availability   | clinic                  |
| **patient**    | Patient records, auto-registration, language preferences  | clinic                  |
| **appointment**| Booking, rescheduling, cancellation, slot management      | doctor, patient, clinic |
| **whatsapp**   | Webhook handling, message sending, conversation tracking  | ai, patient, appointment|
| **ai**         | Intent classification, data extraction, reply generation  | _(external: OpenAI)_    |
| **notification**| Reminder scheduling, delivery, retry logic               | appointment, whatsapp   |
| **analytics**  | Metrics aggregation, dashboard data, reporting            | appointment, patient    |

### Module Dependency Rules

* Modules depend **inward** (toward domain services), never outward to other controllers.
* A module may call another module's **service interface** — never its repository directly.
* The **ai** module has zero internal dependencies — it only calls the external OpenAI API.
* The **whatsapp** module orchestrates flows by calling ai, patient, and appointment services.
* Circular dependencies between modules are forbidden.

```
Allowed:     whatsapp.service → appointment.service → doctor.service
Forbidden:   whatsapp.repository → appointment.entity
Forbidden:   appointment.service → whatsapp.service (circular)
```

---

## 4. Layered Architecture (Per Module)

Each module follows a consistent 4-layer structure:

```
┌─────────────────────────────────┐
│     Controller (REST API)       │  ← Thin, validation + delegation only
├─────────────────────────────────┤
│     Service (Business Logic)    │  ← All domain logic lives here
├─────────────────────────────────┤
│     Repository (Data Access)    │  ← JPA repositories, queries
├─────────────────────────────────┤
│     Entity / DTO / Mapper       │  ← Domain models + API contracts
└─────────────────────────────────┘
```

### Layer Rules

| Layer      | Allowed                                   | Forbidden                          |
| ---------- | ----------------------------------------- | ---------------------------------- |
| Controller | Validate input, call service, return DTO  | Business logic, direct repo access |
| Service    | Business logic, call other services       | HTTP concerns, direct entity exposure |
| Repository | Database queries, JPA methods             | Business logic, external API calls |
| DTO        | API request/response contracts            | JPA annotations, business methods  |

### Package Layout (Per Module)

```
com.cliniqo.appointment/
├── controller/
│   └── AppointmentController.java
├── service/
│   ├── AppointmentService.java           (interface)
│   └── AppointmentServiceImpl.java       (implementation)
├── repository/
│   └── AppointmentRepository.java
├── entity/
│   └── Appointment.java
├── dto/
│   ├── AppointmentRequest.java
│   ├── AppointmentResponse.java
│   └── SlotAvailabilityResponse.java
├── mapper/
│   └── AppointmentMapper.java
└── enums/
    └── AppointmentStatus.java
```

---

## 5. Multi-Tenancy Architecture

### Strategy: Shared Database, Discriminator Column

All clinics share a single PostgreSQL database. Tenant isolation is enforced by a `clinic_id` column on every business table.

```
┌──────────────────────────────────────────────┐
│              PostgreSQL Database              │
│                                              │
│  ┌──────────────────────────────────────┐    │
│  │         appointments table           │    │
│  │                                      │    │
│  │  id │ clinic_id │ doctor_id │ ...    │    │
│  │  ── │ ───────── │ ───────── │ ───    │    │
│  │  a1 │  clinic_1 │  doc_1    │ ...    │    │
│  │  a2 │  clinic_1 │  doc_2    │ ...    │    │
│  │  a3 │  clinic_2 │  doc_3    │ ...    │    │  ← Same table, isolated by clinic_id
│  │  a4 │  clinic_2 │  doc_4    │ ...    │    │
│  └──────────────────────────────────────┘    │
└──────────────────────────────────────────────┘
```

### Why Shared Database (Not Database-Per-Tenant)

| Factor             | Shared DB + clinic_id                  | DB per tenant                        |
| ------------------ | -------------------------------------- | ------------------------------------ |
| Complexity         | Simple — single connection pool        | Complex — dynamic connection routing |
| Cost               | One DB instance                        | N DB instances = N × cost            |
| Migrations         | Run once                               | Run N times                          |
| Cross-tenant query | Possible for super admin               | Requires federation                  |
| MVP fit            | Perfect                                | Overkill                             |
| Future migration   | Can shard later if needed              | Already separated                    |

### Tenant Isolation Enforcement

Isolation is enforced at **three layers**:

**1. API Layer — JWT contains clinic_id**

```
JWT Payload:
{
  "sub": "user-uuid",
  "clinicId": "clinic-uuid",       ← Extracted by security filter
  "role": "CLINIC_ADMIN"
}
```

**2. Service Layer — TenantContext**

```java
// TenantContext holds the current clinic_id (set by security filter)
public class TenantContext {
    private static final ThreadLocal<UUID> currentClinicId = new ThreadLocal<>();

    public static UUID getClinicId() { return currentClinicId.get(); }
    public static void setClinicId(UUID clinicId) { currentClinicId.set(clinicId); }
    public static void clear() { currentClinicId.remove(); }
}
```

**3. Repository Layer — All queries include clinic_id**

```java
// Every repository query MUST filter by clinic_id
@Query("SELECT a FROM Appointment a WHERE a.clinicId = :clinicId AND a.status = :status")
List<Appointment> findByClinicIdAndStatus(UUID clinicId, AppointmentStatus status);
```

### Tables Requiring clinic_id

Every business table must include `clinic_id`:

* `users` — staff belong to a clinic
* `doctors` — doctors belong to a clinic
* `doctor_schedules` — schedules belong to a doctor/clinic
* `patients` — patients are scoped per clinic
* `appointments` — appointments belong to a clinic
* `conversations` — WhatsApp conversations per clinic
* `messages` — messages belong to a conversation/clinic
* `faqs` — FAQ entries are per clinic
* `notifications` — reminders are per clinic

### Tenant-Exempt Tables

Only platform-level tables are exempt from clinic_id:

* `clinics` — the tenant registry itself (id serves as the clinic_id for other tables)

---

## 6. Authentication & Authorization Architecture

### Role Hierarchy

```
SUPER_ADMIN          ← Platform level (manages all clinics)
  │
  └── CLINIC_ADMIN   ← Clinic level (manages their own clinic)
        │
        ├── RECEPTIONIST  ← Clinic level (daily operations)
        │
        └── DOCTOR        ← Clinic level (view own schedule)
```

**Patient is NOT a system user** — they interact only via WhatsApp. The phone number identifies them.

### Role Definitions

| Role             | Scope    | Description                                                      |
| ---------------- | -------- | ---------------------------------------------------------------- |
| **SUPER_ADMIN**  | Platform | Manages the entire platform. Creates clinics, assigns clinic admins. Can view all clinic data for support/debugging. Only role without clinic_id scoping. |
| **CLINIC_ADMIN** | Clinic   | Owns a clinic. Manages doctors, receptionists, clinic settings, FAQs, WhatsApp config. Views analytics. Cannot see other clinics' data. |
| **RECEPTIONIST** | Clinic   | Manages appointments, patients, WhatsApp conversations. Cannot modify clinic settings or view analytics. |
| **DOCTOR**       | Clinic   | Views own appointment schedule and patient details. Cannot modify appointments or access other doctors' schedules (MVP). |

### Permission Matrix

| Resource              | SUPER_ADMIN | CLINIC_ADMIN | RECEPTIONIST | DOCTOR |
| --------------------- | ----------- | ------------ | ------------ | ------ |
| Create clinic         | Yes         | No           | No           | No     |
| Manage clinic settings| All clinics | Own clinic   | No           | No     |
| Add/remove users      | All clinics | Own clinic   | No           | No     |
| Add/remove doctors    | All clinics | Own clinic   | No           | No     |
| View appointments     | All clinics | Own clinic   | Own clinic   | Own only |
| Create appointments   | No          | Yes          | Yes          | No     |
| Manage patients       | No          | Yes          | Yes          | View own |
| View analytics        | All clinics | Own clinic   | No           | No     |
| Configure FAQs        | No          | Yes          | No           | No     |
| WhatsApp conversations| No          | Yes          | Yes          | No     |
| Platform settings     | Yes         | No           | No           | No     |

### Authentication Flow

```
┌────────┐     POST /api/v1/auth/login       ┌──────────┐
│ Client │ ──────────────────────────────────▶│   Auth   │
│(React) │     { email, password }            │ Module   │
│        │◀──────────────────────────────────│          │
│        │     { accessToken, refreshToken }  │          │
└────┬───┘                                    └──────────┘
     │
     │  All subsequent requests include:
     │  Authorization: Bearer <accessToken>
     │
     ▼
┌─────────────────────────────────────────────────┐
│              JWT Security Filter                │
│                                                 │
│  1. Extract JWT from Authorization header       │
│  2. Validate token signature and expiry         │
│  3. Extract userId, clinicId, role              │
│  4. Set TenantContext.clinicId                  │
│  5. Set SecurityContext authentication          │
│  6. Proceed to controller                       │
└─────────────────────────────────────────────────┘
```

### JWT Token Structure

```json
{
  "sub": "user-uuid",
  "clinicId": "clinic-uuid",
  "role": "CLINIC_ADMIN",
  "email": "admin@clinic.com",
  "iat": 1716883200,
  "exp": 1716969600
}
```

**Note:** SUPER_ADMIN tokens have `clinicId: null` — they operate across all clinics.

### Clinic Onboarding Flow

```
SUPER_ADMIN creates clinic
  → System generates clinic record (UUID)
  → SUPER_ADMIN creates CLINIC_ADMIN user for that clinic
  → CLINIC_ADMIN logs in, sees only their clinic
  → CLINIC_ADMIN invites RECEPTIONIST and DOCTOR users
  → All invited users are scoped to that clinic_id
```

---

## 7. AI Integration Architecture

### Design Principle: AI as a Stateless Service

The AI module is a **stateless translation layer** between natural language and structured data. It has no database access, no business logic, and no authorization awareness.

```
┌────────────┐    natural     ┌────────────┐   structured   ┌──────────────┐
│  WhatsApp  │───language───▶│  AI Module │────JSON───────▶│ Appointment  │
│  Module    │    message     │            │    response     │   Module     │
│            │◀──reply text──│            │                │              │
└────────────┘                └─────┬──────┘                └──────────────┘
                                    │
                                    │ REST API call
                                    ▼
                              ┌────────────┐
                              │ OpenAI API │
                              └────────────┘
```

### AI Processing Pipeline

```
Incoming WhatsApp message
  │
  ▼
┌──────────────────────────────────┐
│ 1. Intent Classification         │
│    Input: raw message text       │
│    Output: intent enum           │
│    (BOOK_APPOINTMENT, CANCEL,    │
│     FAQ_TIMINGS, etc.)           │
└──────────────┬───────────────────┘
               │
               ▼
┌──────────────────────────────────┐
│ 2. Entity Extraction             │
│    Input: message + intent       │
│    Output: structured data       │
│    { date, time, doctorName }    │
└──────────────┬───────────────────┘
               │
               ▼
┌──────────────────────────────────┐
│ 3. Reply Generation              │
│    Input: intent + context       │
│    Output: patient-facing reply  │
│    (in detected language)        │
└──────────────────────────────────┘
```

### AI Response Format

```json
{
  "intent": "BOOK_APPOINTMENT",
  "confidence": 0.92,
  "entities": {
    "date": "2026-05-29",
    "time": "16:00",
    "doctorName": "Dr. Sharma"
  },
  "reply": "Dr. Sharma is available at 4:00 PM tomorrow. Shall I book it?",
  "language": "en"
}
```

### AI Boundaries (Strict)

| AI CAN do                          | AI CANNOT do                         |
| ---------------------------------- | ------------------------------------ |
| Classify patient intent            | Insert/update/delete database records|
| Extract dates, times, names        | Bypass appointment validation rules  |
| Generate natural language replies  | Execute business logic               |
| Detect language                    | Make authorization decisions         |
| Answer FAQs from clinic data       | Access patient data directly         |

### Prompt Management

* All prompts stored in `/docs/prompts/` as versioned files
* Prompts are loaded at service startup or on-demand
* Never hardcoded inside service classes
* Prompt templates support variable interpolation (clinic name, doctor list, etc.)

```
/docs/prompts/
├── intent-classification.md
├── entity-extraction.md
├── reply-generation.md
└── faq-matching.md
```

---

## 8. WhatsApp Integration Architecture

### Inbound Flow (Patient → System)

```
┌──────────┐    HTTP POST     ┌──────────────┐
│ WhatsApp │────webhook────▶│   WhatsApp   │
│ Business │    /api/v1/      │   Controller │
│   API    │    webhooks/     │              │
└──────────┘    whatsapp      └──────┬───────┘
                                     │
                              ┌──────▼───────┐
                              │  WhatsApp    │
                              │  Service     │
                              └──────┬───────┘
                                     │
              ┌──────────────────────┼──────────────────────┐
              │                      │                      │
       ┌──────▼──────┐       ┌──────▼──────┐       ┌──────▼──────┐
       │  AI Module  │       │   Patient   │       │Conversation │
       │  (classify) │       │  (lookup/   │       │  (store     │
       │             │       │   register) │       │   message)  │
       └──────┬──────┘       └─────────────┘       └─────────────┘
              │
       ┌──────▼──────────────────────────────┐
       │  Route by Intent:                   │
       │                                     │
       │  BOOK → AppointmentService.book()   │
       │  CANCEL → AppointmentService.cancel()│
       │  FAQ → ClinicService.getFaq()       │
       │  HANDOFF → HandoffService.escalate()│
       └─────────────────────────────────────┘
```

### Outbound Flow (System → Patient)

```
┌──────────────┐    sendMessage()    ┌──────────────┐    HTTP POST    ┌──────────┐
│  Appointment │───────────────────▶│   WhatsApp   │──────────────▶│ WhatsApp │
│  Service     │                     │   Service    │                │ Business │
│              │                     │              │◀──────────────│   API    │
│  Notification│───────────────────▶│  (template   │   delivery     │          │
│  Service     │                     │   messages)  │   status       │          │
└──────────────┘                     └──────────────┘                └──────────┘
```

### Webhook Security

* Webhook endpoint validates WhatsApp signature on every request
* Invalid signatures are rejected with 401
* Webhook URL is registered with WhatsApp Business API per clinic
* Each clinic has its own WhatsApp Business number

### Message Types

| Type     | When Used                              | WhatsApp Rule                          |
| -------- | -------------------------------------- | -------------------------------------- |
| Session  | Replying within 24h of patient message | Free-form text allowed                 |
| Template | Reminders, confirmations, notifications| Must use pre-approved templates        |

---

## 9. Notification & Reminder Architecture

### Scheduler Design

Reminders are processed by a **scheduled job** that runs periodically, finds upcoming appointments, and sends WhatsApp notifications.

```
┌─────────────────────────────────────────────────┐
│           Notification Scheduler                 │
│           (Spring @Scheduled)                    │
│                                                  │
│  Every 5 minutes:                                │
│  1. Query appointments due for reminder          │
│     (24h window OR 2h window, not yet sent)      │
│  2. For each appointment:                        │
│     a. Build reminder message from template      │
│     b. Call WhatsApp service to send             │
│     c. Mark reminder as SENT                     │
│     d. On failure → mark as FAILED, schedule retry│
│                                                  │
└─────────────────────────┬───────────────────────┘
                          │
                          ▼
┌─────────────────────────────────────────────────┐
│           Notification Record                    │
│                                                  │
│  id, appointment_id, clinic_id, type,            │
│  status (PENDING/SENT/DELIVERED/READ/FAILED),     │
│  scheduled_at, sent_at, retry_count,             │
│  created_at, updated_at                          │
└─────────────────────────────────────────────────┘
```

### Retry Strategy

| Attempt | Delay       | Action                              |
| ------- | ----------- | ----------------------------------- |
| 1       | Immediate   | First send attempt                  |
| 2       | 5 minutes   | First retry                         |
| 3       | 15 minutes  | Second retry                        |
| 4       | —           | Mark as FAILED, log for manual review |

### Reminder Configuration (Per Clinic)

```json
{
  "clinicId": "clinic-uuid",
  "reminders": [
    { "type": "ADVANCE", "hoursBefore": 24 },
    { "type": "FINAL",   "hoursBefore": 2  }
  ]
}
```

---

## 10. Key Data Flows

### 10.1 Appointment Booking via WhatsApp

```
Patient                WhatsApp API        Backend                    Database
  │                        │                  │                          │
  │  "Book appointment     │                  │                          │
  │   with Dr. Sharma      │                  │                          │
  │   tomorrow"            │                  │                          │
  │───────────────────────▶│                  │                          │
  │                        │  webhook POST    │                          │
  │                        │─────────────────▶│                          │
  │                        │                  │  1. Parse message        │
  │                        │                  │  2. Lookup patient       │
  │                        │                  │     by phone + clinic    │
  │                        │                  │─────────────────────────▶│
  │                        │                  │◀─────────────────────────│
  │                        │                  │  3. Call AI: classify    │
  │                        │                  │     intent + extract    │
  │                        │                  │     entities            │
  │                        │                  │  4. Intent=BOOK         │
  │                        │                  │     doctor="Dr. Sharma" │
  │                        │                  │     date="tomorrow"     │
  │                        │                  │  5. Check availability  │
  │                        │                  │─────────────────────────▶│
  │                        │                  │◀─────────────────────────│
  │                        │                  │  6. Available slots     │
  │                        │  reply message   │     found               │
  │                        │◀─────────────────│                          │
  │  "Dr. Sharma is        │                  │                          │
  │   available at:        │                  │                          │
  │   3PM, 4PM, 5PM.      │                  │                          │
  │   Which one?"          │                  │                          │
  │◀───────────────────────│                  │                          │
  │                        │                  │                          │
  │  "4 PM"                │                  │                          │
  │───────────────────────▶│                  │                          │
  │                        │─────────────────▶│                          │
  │                        │                  │  7. Create appointment  │
  │                        │                  │─────────────────────────▶│
  │                        │                  │◀─────────────────────────│
  │                        │                  │  8. Schedule reminders  │
  │                        │                  │─────────────────────────▶│
  │                        │  confirmation    │                          │
  │                        │◀─────────────────│                          │
  │  "Booked! Dr. Sharma   │                  │                          │
  │   May 29, 4:00 PM     │                  │                          │
  │   at [clinic address]" │                  │                          │
  │◀───────────────────────│                  │                          │
```

### 10.2 Receptionist Handoff Flow

```
Patient                WhatsApp API        Backend                    Receptionist
  │                        │                  │                          │
  │  "I want to speak      │                  │                          │
  │   to someone"          │                  │                          │
  │───────────────────────▶│─────────────────▶│                          │
  │                        │                  │  1. AI classifies:       │
  │                        │                  │     TALK_TO_RECEPTIONIST │
  │                        │                  │  2. Mark conversation    │
  │                        │                  │     as ESCALATED         │
  │                        │                  │  3. Notify receptionist  │
  │                        │◀─────────────────│     dashboard            │
  │  "Connecting you to    │                  │────────────────────────▶│
  │   our receptionist..." │                  │                          │
  │◀───────────────────────│                  │  4. Receptionist sees   │
  │                        │                  │     full conversation   │
  │                        │                  │     history + patient   │
  │                        │                  │     details             │
  │                        │                  │                          │
  │                        │                  │  5. Receptionist types  │
  │                        │                  │◀────────────────────────│
  │                        │◀─────────────────│     reply in dashboard  │
  │  "Hi! This is Priya    │                  │                          │
  │   from the front desk" │                  │                          │
  │◀───────────────────────│                  │                          │
```

### 10.3 Reminder Flow

```
Scheduler                  Backend                WhatsApp API        Patient
  │                          │                        │                  │
  │  trigger (every 5 min)   │                        │                  │
  │─────────────────────────▶│                        │                  │
  │                          │  1. Find appointments  │                  │
  │                          │     within reminder    │                  │
  │                          │     window             │                  │
  │                          │  2. Filter: status =   │                  │
  │                          │     SCHEDULED, not yet │                  │
  │                          │     reminded           │                  │
  │                          │  3. For each:          │                  │
  │                          │     build template msg │                  │
  │                          │─────────────────────▶│                  │
  │                          │                        │─────────────────▶│
  │                          │                        │  "Reminder:      │
  │                          │                        │   Dr. Sharma     │
  │                          │                        │   tomorrow 4 PM  │
  │                          │  4. Mark SENT          │   Reply YES to   │
  │                          │                        │   confirm"       │
  │                          │  5. On failure:        │                  │
  │                          │     mark FAILED,       │                  │
  │                          │     schedule retry     │                  │
```

---

## 11. Database Architecture

### Design Principles

* Single PostgreSQL instance, shared across all clinics
* All tables use UUID primary keys
* All tables include audit columns: `id`, `created_at`, `updated_at`, `created_by`
* All business tables include `clinic_id` for tenant isolation
* Schema changes via migrations only

### Core Entity Relationships

```
clinics ──────────┬──────────────────────────────────────────┐
  │               │                                          │
  │ 1:N           │ 1:N                                      │ 1:N
  ▼               ▼                                          ▼
doctors         users                                     patients
  │            (admin, receptionist, doctor)                  │
  │                                                          │
  │ 1:N                                                      │ 1:N
  ▼                                                          ▼
doctor_schedules                                      ┌─────────────┐
                                                      │appointments │
                  doctors 1:N ──────────────────────▶│             │
                  patients 1:N ─────────────────────▶│             │
                                                      └──────┬──────┘
                                                             │ 1:N
                                                             ▼
                                                      notifications

clinics 1:N ──▶ faqs
clinics 1:N ──▶ conversations 1:N ──▶ messages
```

> For complete table definitions, column types, and constraints, see **DATABASE_SCHEMA.md**.

---

## 12. Frontend Architecture

### Tech Stack

* **React** — Component framework
* **TypeScript** — Type safety
* **TailwindCSS** — Utility-first styling
* **Vite** — Build tool and dev server

### Application Structure

```
frontend/src/
├── components/          # Reusable UI components
│   ├── ui/              # Base components (Button, Input, Modal, Table)
│   ├── layout/          # Layout components (Sidebar, Header, PageWrapper)
│   └── shared/          # Shared business components (AppointmentCard, PatientRow)
│
├── pages/               # Route-level page components
│   ├── auth/            # Login, Register
│   ├── dashboard/       # Home dashboard
│   ├── appointments/    # Appointment management
│   ├── patients/        # Patient list and details
│   ├── doctors/         # Doctor management
│   ├── conversations/   # WhatsApp conversation view
│   ├── analytics/       # Analytics dashboard
│   └── settings/        # Clinic settings, FAQ config
│
├── services/            # API client layer
│   ├── api.ts           # Axios instance with JWT interceptor
│   ├── authService.ts
│   ├── appointmentService.ts
│   ├── patientService.ts
│   └── ...
│
├── hooks/               # Custom React hooks
├── context/             # React context providers (Auth, Tenant)
├── types/               # TypeScript type definitions (mirrors backend DTOs)
├── utils/               # Utility functions
└── routes/              # Route definitions with role guards
```

### Role-Based UI Rendering

```
SUPER_ADMIN  → Platform dashboard, clinic management, all clinic views
CLINIC_ADMIN → Clinic dashboard, appointments, patients, analytics, settings
RECEPTIONIST → Today's appointments, patients, WhatsApp conversations
DOCTOR       → Own schedule view
```

The frontend **never** handles authorization logic — it only renders/hides UI elements based on the role from the JWT. All access control is enforced server-side.

### API Client Pattern

```typescript
// Centralized API client with JWT + error handling
const api = axios.create({
  baseURL: '/api/v1',
  headers: { 'Content-Type': 'application/json' }
});

// JWT interceptor — auto-attaches token to every request
api.interceptors.request.use((config) => {
  const token = getAccessToken();
  if (token) config.headers.Authorization = `Bearer ${token}`;
  return config;
});

// Response interceptor — handle 401 (token expired) globally
api.interceptors.response.use(
  (response) => response,
  (error) => {
    if (error.response?.status === 401) redirectToLogin();
    return Promise.reject(error);
  }
);
```

---

## 13. Deployment Architecture

### MVP Deployment

```
┌──────────────┐         ┌──────────────┐         ┌──────────────┐
│   Vercel     │         │   Railway    │         │   Railway    │
│              │  HTTPS  │              │  TCP    │              │
│   Frontend   │────────▶│   Backend    │────────▶│  PostgreSQL  │
│   (React)    │         │ (Spring Boot)│         │  (Database)  │
│              │         │              │         │              │
│   Static     │         │   Docker     │         │   Managed    │
│   hosting    │         │  container   │         │   instance   │
└──────────────┘         └──────┬───────┘         └──────────────┘
                                │
                    ┌───────────┼───────────┐
                    │           │           │
                    ▼           ▼           ▼
              ┌──────────┐ ┌────────┐ ┌──────────┐
              │ WhatsApp │ │ OpenAI │ │  (Future) │
              │ Business │ │  API   │ │  Redis,   │
              │   API    │ │        │ │  queues   │
              └──────────┘ └────────┘ └──────────┘
```

### Environment Configuration

| Environment | Backend        | Frontend      | Database          | Purpose           |
| ----------- | -------------- | ------------- | ----------------- | ----------------- |
| Local       | localhost:8080 | localhost:5173| localhost:5432    | Development       |
| Production  | Railway (prod) | Vercel (prod) | Railway (prod)    | Live              |

### Configuration Management

* All secrets via environment variables — never in code
* `.env.example` documents all required variables
* Spring profiles: `local`, `prod`
* Frontend: Vite environment files (`.env.local`, `.env.production`)

> For the full list of required environment variables, see **`.env.example`** and **DEPLOYMENT.md §2.3**.

---

## 14. Security Architecture

### Security Layers

```
┌─────────────────────────────────────────┐
│         1. HTTPS (TLS)                  │  ← Transport encryption
├─────────────────────────────────────────┤
│         2. CORS Policy                  │  ← Frontend origin whitelist
├─────────────────────────────────────────┤
│         3. JWT Authentication           │  ← Token validation on every request
├─────────────────────────────────────────┤
│         4. Role-Based Authorization     │  ← @PreAuthorize on controllers
├─────────────────────────────────────────┤
│         5. Tenant Isolation             │  ← clinic_id filter on every query
├─────────────────────────────────────────┤
│         6. Input Validation             │  ← @Valid on all request DTOs
├─────────────────────────────────────────┤
│         7. AI Output Sanitization       │  ← Sanitize before sending to patient
├─────────────────────────────────────────┤
│         8. Audit Logging                │  ← Who did what, when, for which clinic
└─────────────────────────────────────────┘
```

### Public vs Protected Endpoints

| Endpoint                     | Access         | Description                     |
| ---------------------------- | -------------- | ------------------------------- |
| `POST /api/v1/auth/login`   | Public         | User login                      |
| `POST /api/v1/auth/register`| Public         | Self-registration (if enabled)  |
| `POST /api/v1/webhooks/whatsapp` | Public (signature-verified) | WhatsApp webhook |
| `GET  /api/v1/appointments` | Authenticated  | Role + clinic scoped            |
| `POST /api/v1/clinics`      | SUPER_ADMIN    | Create new clinic               |
| Everything else              | Authenticated  | Role + clinic scoped            |

> Full security implementation details in **SECURITY_RULES.md**.

---

## 15. Future Extensibility

The modular monolith is designed so future modules can be added without restructuring. Each future capability maps to a new module or extends an existing one.

### Future Module Roadmap

```
┌────────────────────────────────────────────────────────────┐
│                   CURRENT MVP MODULES                      │
│                                                            │
│  auth │ clinic │ doctor │ patient │ appointment            │
│  whatsapp │ ai │ notification │ analytics                  │
│                                                            │
├──────────────── POST-MVP PHASE A ─────────────────────────┤
│                                                            │
│  payment          │ Razorpay/Stripe integration            │
│                   │ Consultation fee collection             │
│                   │ Payment history per patient             │
│                                                            │
│  feedback         │ Post-appointment patient ratings        │
│                   │ Doctor rating aggregation               │
│                   │ Complaint tracking                      │
│                                                            │
│  reporting        │ CSV/PDF export                          │
│                   │ Custom report builder                   │
│                   │ Scheduled email reports                 │
│                                                            │
├──────────────── POST-MVP PHASE B ─────────────────────────┤
│                                                            │
│  prescription     │ Digital prescriptions                   │
│                   │ Prescription history                    │
│                   │ Medicine database                       │
│                                                            │
│  clinic-trends    │ ML-based no-show prediction             │
│                   │ Demand forecasting                      │
│                   │ Revenue trend analysis                  │
│                   │ Doctor utilization insights             │
│                                                            │
│  advanced-        │ Multi-branch management                 │
│  clinic-mgmt      │ Branch-level analytics                  │
│                   │ Staff shift management                  │
│                   │ Inventory basics                        │
│                                                            │
├──────────────── POST-MVP PHASE C ─────────────────────────┤
│                                                            │
│  voice-ai         │ Voice receptionist (IVR + AI)          │
│                   │ Call transcription                      │
│                                                            │
│  patient-portal   │ Web/mobile app for patients             │
│                   │ Appointment self-service                │
│                   │ Medical records access                  │
│                                                            │
│  integrations     │ Google Calendar sync                    │
│                   │ Insurance verification                  │
│                   │ Lab/diagnostic integrations             │
│                                                            │
└────────────────────────────────────────────────────────────┘
```

### Infrastructure Evolution

| Stage   | Current (MVP)                  | Future (Scale)                        |
| ------- | ------------------------------ | ------------------------------------- |
| Caching | None                           | Redis for session, FAQ, availability  |
| Queues  | @Scheduled jobs                | Async job queue (e.g., Spring + Redis)|
| Real-time| Polling / page refresh        | WebSockets for live dashboard updates |
| Search  | SQL LIKE / ILIKE               | Full-text search (PostgreSQL tsvector)|
| Storage | Database only                  | Object storage for documents/images   |
| Monitoring | Application logs            | Structured logging + metrics dashboard|

### Extraction Path (Monolith → Services)

If scale demands it, modules can be extracted to independent services:

```
Extraction priority (by traffic/independence):
1. notification → standalone worker (high volume, async)
2. ai           → standalone service (external API calls, latency-sensitive)
3. analytics    → standalone service (heavy queries, read-only)
4. whatsapp     → standalone service (webhook handling, high throughput)
```

This is **not planned for MVP** — only documented as a future option.

---

## 16. Architecture Decision Records (ADRs)

### ADR-001: Modular Monolith over Microservices

**Decision:** Use modular monolith architecture.
**Reason:** Small team, MVP stage, need for speed. Microservices add operational overhead (service discovery, distributed tracing, API gateways) without proportional benefit at this scale.
**Consequence:** Must maintain strict module boundaries to preserve future extraction option.

### ADR-002: Shared Database with clinic_id Discriminator

**Decision:** Single PostgreSQL database with `clinic_id` on all business tables.
**Reason:** Simplest multi-tenancy model. One migration, one connection pool, one backup. Supports super admin cross-tenant queries.
**Consequence:** Every query must include clinic_id filter. Risk of cross-tenant data leak if a query misses the filter — mitigated by TenantContext and code review.

### ADR-003: JWT for Authentication (No Session)

**Decision:** Stateless JWT authentication with access + refresh tokens.
**Reason:** Backend must remain stateless for horizontal scaling. JWT eliminates server-side session storage.
**Consequence:** Token revocation requires a blacklist mechanism (future). Token contains clinicId and role — must be refreshed if role changes.

### ADR-004: AI as Stateless Translation Layer

**Decision:** AI module has no database access and cannot execute business logic.
**Reason:** AI outputs are probabilistic and must go through deterministic validation before any state change. Keeps AI failures isolated.
**Consequence:** All AI-suggested actions (book, cancel, reschedule) must be validated and executed by their respective domain services.

### ADR-005: WhatsApp as Primary Channel (No Custom App)

**Decision:** WhatsApp Business API as the sole patient communication channel for MVP.
**Reason:** Zero adoption friction — patients already use WhatsApp. No app download, no onboarding flow for patients.
**Consequence:** Dependent on WhatsApp Business API policies (template approval, 24h session window). Future channels (SMS, voice, patient portal) can be added as new modules.

### ADR-006: SUPER_ADMIN as Platform-Level Role

**Decision:** Introduce a SUPER_ADMIN role that operates above clinic-level roles.
**Reason:** Someone must create clinics and assign clinic admins. This role has no clinic_id scoping — it can view and manage all clinics.
**Consequence:** SUPER_ADMIN endpoints need additional protection. This role should have very few users (platform operators only).

### ADR-007: Spring @Scheduled for Reminders (No External Queue)

**Decision:** Use Spring's built-in `@Scheduled` for reminder processing instead of an external message queue.
**Reason:** Simpler infrastructure for MVP. One process handles scheduling, sending, and retrying.
**Consequence:** If the backend restarts, in-flight reminders may be delayed (but not lost — they're persisted in the database and picked up on next poll). At scale, migrate to a proper job queue.
