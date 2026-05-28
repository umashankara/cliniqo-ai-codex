# PRODUCT_REQUIREMENTS.md

# Cliniqo AI — Product Requirements

> Complete product specification: vision, users, features, business rules, and acceptance criteria.
> For engineering rules and standards, see **AGENTS.md**.
> For current task backlog and priorities, see **TASKS.md**.

---

## 1. Product Vision

### Problem Statement

Small clinics and general healthcare centers struggle with:

* High no-show rates due to lack of reminders
* Manual appointment scheduling via phone calls — time-consuming and error-prone
* Receptionists overwhelmed with repetitive inquiries (timings, location, fees)
* No centralized patient communication history
* Limited visibility into clinic performance (missed appointments, patient retention)

### Solution

Cliniqo AI is a multi-tenant AI-powered clinic automation platform that uses WhatsApp as the primary communication channel. It automates appointment booking, sends intelligent reminders, answers FAQs, and provides clinics with operational dashboards — all without requiring patients to install a new app.

### Why WhatsApp?

* Patients already use WhatsApp daily — zero adoption friction
* No app download required
* Works on low-end smartphones
* Supports rich media (images, documents, location)
* Business API provides delivery receipts and read status

---

## 2. Target Users

### 2.1 Clinic Owner / Admin

* Registers the clinic on the platform
* Manages doctors, schedules, and clinic settings
* Views analytics and performance dashboards
* Configures WhatsApp business number
* Manages subscription and billing (future)

### 2.2 Receptionist

* Handles patient queries escalated by AI (handoff)
* Manually books/reschedules/cancels appointments when needed
* Views today's appointment schedule
* Manages patient records
* Monitors incoming WhatsApp conversations

### 2.3 Doctor

* Views their own appointment schedule
* Sets availability and working hours
* Views patient history before appointments (future)

### 2.4 Patient (WhatsApp User)

* Interacts entirely via WhatsApp — no app, no portal
* Books, reschedules, or cancels appointments through chat
* Receives appointment reminders
* Asks FAQs (clinic timings, location, fees, services)
* Receives confirmations and follow-up messages

---

## 3. MVP Feature Requirements

### 3.1 WhatsApp Chatbot

**Description:** AI-powered conversational interface on WhatsApp that serves as the clinic's virtual receptionist.

**User Stories:**

* As a patient, I can send a WhatsApp message to the clinic number and get an instant response, so I don't have to wait on hold.
* As a patient, I can ask questions in my preferred language, so I feel comfortable communicating.
* As a patient, I can type naturally (e.g., "I want to see a doctor tomorrow") instead of navigating menus.

**Acceptance Criteria:**

* Bot responds to incoming messages within 5 seconds
* Bot correctly classifies patient intent (book, reschedule, cancel, FAQ, other)
* Bot extracts structured data from natural language (date, time, doctor name)
* Bot supports at least English and Hindi for MVP
* Bot gracefully handles unrecognized intents with a fallback message
* Bot maintains conversation context within a session
* All conversations are linked to a patient record via phone number

**Supported Intents:**

| Intent                  | Example Message                              |
| ----------------------- | -------------------------------------------- |
| BOOK_APPOINTMENT        | "I want to book an appointment for tomorrow" |
| RESCHEDULE_APPOINTMENT  | "Can I change my appointment to Monday?"     |
| CANCEL_APPOINTMENT      | "Cancel my appointment"                      |
| CHECK_AVAILABILITY      | "Is Dr. Sharma available on Friday?"         |
| FAQ_TIMINGS             | "What are your clinic hours?"                |
| FAQ_LOCATION            | "Where is the clinic located?"               |
| FAQ_SERVICES            | "What services do you offer?"                |
| FAQ_FEES                | "How much does a consultation cost?"         |
| FAQ_DOCTORS             | "Which doctors are available?"               |
| FAQ_GENERAL             | "Do I need to bring reports?"                |
| TALK_TO_HUMAN           | "I want to speak to someone"                 |

---

### 3.2 AI Appointment Booking

**Description:** Patients can book appointments through WhatsApp by chatting naturally with the AI bot.

**User Stories:**

* As a patient, I can book an appointment by simply stating my preferred date and doctor, so I don't need to call the clinic.
* As a patient, I can see available time slots before confirming, so I can choose what works for me.
* As a patient, I receive a confirmation message with appointment details after booking.

**Booking Flow:**

```
Patient sends message → AI classifies intent as BOOK_APPOINTMENT
  → AI extracts: preferred date, time, doctor (if mentioned)
  → System checks doctor availability
  → Bot presents available slots
  → Patient selects a slot
  → System creates appointment
  → Bot sends confirmation with details
  → Patient receives reminder before appointment
```

**Acceptance Criteria:**

* Patient can book by specifying doctor + date/time
* If no doctor specified, system shows available doctors for the date
* If no date specified, bot asks for preferred date
* System prevents double-booking the same slot
* Confirmation message includes: doctor name, date, time, clinic address
* Appointment status is set to SCHEDULED on creation
* Appointment is linked to patient (via phone number) and clinic (via clinic_id)

---

### 3.3 Appointment Rescheduling

**Description:** Patients can change their existing appointment to a different date/time via WhatsApp.

**User Stories:**

* As a patient, I can reschedule my appointment by telling the bot my new preferred time.
* As a patient, I want the system to find my existing appointment automatically using my phone number.

**Acceptance Criteria:**

* System finds the patient's upcoming appointment by phone number
* If multiple upcoming appointments exist, bot asks which one to reschedule
* System checks availability for the new requested slot
* Old slot is released and new slot is reserved
* Patient receives updated confirmation
* Rescheduling is only allowed up to a configurable cutoff time before the appointment (e.g., 2 hours)

---

### 3.4 Appointment Cancellation

**Description:** Patients can cancel their appointment via WhatsApp.

**User Stories:**

* As a patient, I can cancel my appointment by sending a simple message.
* As a patient, I receive a confirmation that my appointment has been cancelled.

**Acceptance Criteria:**

* System finds upcoming appointment by phone number
* If multiple appointments exist, bot asks which one to cancel
* Appointment status changes to CANCELLED
* Cancelled slot becomes available for other patients
* Patient receives cancellation confirmation
* Cancellation reason is optionally captured
* Cancellation is only allowed up to a configurable cutoff time

---

### 3.5 Appointment Reminders

**Description:** Automated WhatsApp reminders sent to patients before their appointments to reduce no-shows.

**User Stories:**

* As a patient, I receive a reminder the day before my appointment so I don't forget.
* As a clinic owner, I want automated reminders so my staff doesn't have to call each patient.
* As a clinic owner, I can configure when reminders are sent.

**Reminder Schedule (Default):**

| Timing            | Message Type          |
| ----------------- | --------------------- |
| 24 hours before   | Reminder with details |
| 2 hours before    | Final reminder        |

**Acceptance Criteria:**

* Reminders are sent automatically via WhatsApp
* Reminder includes: doctor name, date, time, clinic address
* Patient can confirm or cancel directly from the reminder message
* Reminder timing is configurable per clinic
* Failed reminder deliveries are logged and retried
* Reminders are only sent for SCHEDULED appointments (not CANCELLED or COMPLETED)

---

### 3.6 FAQ Automation

**Description:** AI-powered responses to common patient questions, reducing repetitive work for receptionists.

**User Stories:**

* As a patient, I can ask about clinic hours, location, or fees and get an instant answer.
* As a clinic owner, I can configure FAQ responses specific to my clinic.

**Default FAQ Categories:**

| Category     | Example Questions                                |
| ------------ | ------------------------------------------------ |
| Timings      | "What are your hours?" / "Are you open Sunday?"  |
| Location     | "Where are you located?" / "Send me directions"  |
| Services     | "Do you do blood tests?" / "What treatments?"    |
| Fees         | "How much for a consultation?" / "Payment modes?"|
| Doctors      | "Which doctors are available?" / "Specialities?" |
| General      | "Do I need to bring reports?" / "Parking?"       |

**Acceptance Criteria:**

* FAQs are configurable per clinic (each clinic can have its own answers)
* AI matches patient question to the correct FAQ category
* Responses are returned in the patient's language
* If no FAQ match is found, bot offers to connect with receptionist
* FAQ data is stored in the database, not hardcoded

---

### 3.7 Receptionist Handoff

**Description:** When the AI cannot handle a query or the patient explicitly requests, the conversation is handed off to a human receptionist.

**User Stories:**

* As a patient, I can request to speak to a real person at any time.
* As a receptionist, I receive a notification when a conversation is escalated to me.
* As a receptionist, I can see the conversation history so I have context.

**Handoff Triggers:**

* Patient explicitly requests ("I want to talk to someone")
* AI confidence is below threshold for intent classification
* AI fails to resolve the query after configurable number of attempts
* Sensitive topics detected (complaints, emergencies)

**Acceptance Criteria:**

* Receptionist sees the full conversation history up to the handoff point
* Patient is informed that they are being connected to a person
* Receptionist can respond via the dashboard (WhatsApp messages sent on behalf of clinic)
* Conversation can be handed back to AI once resolved
* Handoff events are logged for analytics

---

### 3.8 Patient Dashboard (Receptionist View)

**Description:** Web-based dashboard for receptionists and clinic staff to manage daily operations.

**User Stories:**

* As a receptionist, I can see today's appointment list at a glance.
* As a receptionist, I can view and search patient records.
* As a receptionist, I can manually book, reschedule, or cancel appointments.
* As a receptionist, I can view and respond to escalated WhatsApp conversations.

**Dashboard Pages:**

| Page                  | Key Elements                                          |
| --------------------- | ----------------------------------------------------- |
| Today's Appointments  | Time, patient name, doctor, status, actions            |
| Appointment Calendar  | Weekly/monthly view, drag-to-reschedule (future)       |
| Patient List          | Search, filter, patient details, appointment history   |
| WhatsApp Conversations| Active chats, escalated flag, reply interface          |
| Manual Booking        | Form: patient, doctor, date, time, notes               |

**Acceptance Criteria:**

* Dashboard loads within 2 seconds
* Today's appointments are sorted by time
* Appointments show status: SCHEDULED, COMPLETED, CANCELLED, NO_SHOW
* Patient search works by name, phone number, or ID
* Receptionist can manually create appointments (tracked as `created_by: manual-receptionist`)
* Real-time or near-real-time updates for new WhatsApp bookings

---

### 3.9 Analytics Dashboard (Clinic Owner View)

**Description:** Overview of clinic performance and operational metrics.

**User Stories:**

* As a clinic owner, I can see how many appointments were missed this week.
* As a clinic owner, I can track patient retention over time.
* As a clinic owner, I can see which doctors have the highest booking rates.

**Key Metrics:**

| Metric                     | Description                                       |
| -------------------------- | ------------------------------------------------- |
| Total Appointments         | Count for selected period (day/week/month)        |
| Missed Appointments        | No-show count and percentage                      |
| Cancellation Rate          | Cancelled vs total, with trends                   |
| Patient Retention Rate     | Returning patients vs new patients                |
| Appointments by Doctor     | Distribution across doctors                       |
| Appointments by Source     | WhatsApp AI vs manual receptionist bookings       |
| Peak Booking Hours         | Most popular appointment times                    |
| Reminder Effectiveness     | Confirmation rate after reminders sent             |

**Acceptance Criteria:**

* Dashboard shows data for configurable date ranges
* Metrics update daily (real-time not required for MVP)
* Data is always scoped to the logged-in clinic (tenant isolation)
* Charts/graphs for visual representation
* Export to CSV (future — not MVP)

---

### 3.10 Multilingual Support

**Description:** AI responses and system messages are available in multiple languages.

**User Stories:**

* As a patient, I can chat in Hindi and receive responses in Hindi.
* As a clinic owner, I can set the default language for my clinic.

**MVP Languages:**

* English
* Hindi
* Kannada

**Acceptance Criteria:**

* AI detects patient language from message content
* Responses are generated in the detected language
* System messages (confirmations, reminders) support language templates
* Language preference is stored per patient for future interactions
* New languages can be added without code changes (template-driven)

---

## 4. Business Rules

### 4.1 Appointment Rules

* A doctor can only have one appointment per time slot
* Appointment slots are defined by the clinic (e.g., 15 min, 30 min intervals)
* Appointments can only be booked during the doctor's working hours
* Past dates cannot be booked
* Maximum advance booking period is configurable per clinic (default: 30 days)
* Minimum notice for booking is configurable (default: 1 hour from now)
* Rescheduling and cancellation cutoff is configurable (default: 2 hours before appointment)

### 4.2 Patient Rules

* A patient is uniquely identified by phone number within a clinic
* New patients are auto-registered on first WhatsApp interaction
* Patient data is isolated per clinic (same phone number can exist in different clinics)
* Patient records store: name, phone, language preference, appointment history

### 4.3 Clinic Rules

* Each clinic operates independently (multi-tenant isolation)
* A clinic can have multiple doctors
* Each doctor belongs to one clinic (for MVP)
* Clinic settings (working hours, slot duration, reminder timing) are configurable
* Clinic data is never shared across tenants

### 4.4 AI Rules

* AI classifies intent and extracts data — it does NOT execute business logic directly
* All AI-suggested actions (book, reschedule, cancel) must go through validation
* AI responses are sanitized before sending to patients
* AI failures fall back to a generic response + receptionist handoff offer
* All prompts are externalized (stored in `/docs/prompts/`, not hardcoded)

### 4.5 Reminder Rules

* Reminders are only sent for SCHEDULED appointments
* Reminder timing is configurable per clinic
* Failed deliveries are retried up to 3 times with exponential backoff
* Patients can opt out of reminders (future)

---

## 5. Appointment Status Lifecycle

```
SCHEDULED → COMPLETED     (doctor marks after visit)
SCHEDULED → CANCELLED     (patient or receptionist cancels)
SCHEDULED → NO_SHOW       (patient didn't arrive, marked by receptionist)
SCHEDULED → RESCHEDULED   (patient moves to new slot → new appointment created as SCHEDULED)
```

**Status Definitions:**

| Status       | Meaning                                    |
| ------------ | ------------------------------------------ |
| SCHEDULED    | Confirmed and upcoming                     |
| COMPLETED    | Patient visited, appointment finished      |
| CANCELLED    | Cancelled by patient or receptionist       |
| NO_SHOW      | Patient did not show up                    |
| RESCHEDULED  | Moved to a new slot (original is archived) |

---

## 6. User Roles & Permissions

> For detailed permission matrix and authorization architecture, see **ARCHITECTURE.md §6**.

| Role           | Scope    | Capabilities                                                       |
| -------------- | -------- | ------------------------------------------------------------------ |
| SUPER_ADMIN    | Platform | Creates clinics, assigns clinic admins, views all clinic data for support |
| CLINIC_ADMIN   | Clinic   | Full access: clinic settings, doctors, receptionists, analytics, FAQs |
| RECEPTIONIST   | Clinic   | Appointments, patients, WhatsApp conversations                     |
| DOCTOR         | Clinic   | View own schedule, view patient details (future)                   |

**Data Isolation Rules:**

* SUPER_ADMIN is the only role that can create new clinics and assign clinic admins
* CLINIC_ADMIN, RECEPTIONIST, and DOCTOR can only see data from their own clinic
* A user of one clinic cannot see, access, or modify another clinic's data
* Patient is not a system user — they interact only via WhatsApp, identified by phone number

**MVP Notes:**

* SUPER_ADMIN is the platform operator — very few users (1-2)
* CLINIC_ADMIN is created by SUPER_ADMIN during clinic onboarding
* RECEPTIONIST and DOCTOR are invited by CLINIC_ADMIN, scoped to their clinic
* DOCTOR role is view-only for MVP

---

## 7. WhatsApp Integration Requirements

### Inbound (Patient → System)

* Receive messages via WhatsApp Business API webhook
* Parse message content and sender phone number
* Route to AI for intent classification
* Store message in conversation history

### Outbound (System → Patient)

* Send replies, confirmations, and reminders via WhatsApp Business API
* Use message templates for notifications (required by WhatsApp policy)
* Track delivery status (sent, delivered, read)

### WhatsApp Business API Constraints

* Template messages must be pre-approved by WhatsApp for notifications
* Session messages (replies within 24h of patient message) can be free-form
* Media messages (images, documents) are supported but not required for MVP
* One WhatsApp Business number per clinic

---

## 8. Non-Functional Requirements

| Requirement      | Target                                                  |
| ---------------- | ------------------------------------------------------- |
| Response Time    | Bot replies within 5 seconds of receiving a message     |
| Availability     | 99.5% uptime for webhook endpoint                       |
| Data Isolation   | Complete tenant isolation — no cross-clinic data leaks  |
| Security         | JWT auth, encrypted credentials, input validation       |
| Scalability      | Support 50 clinics with up to 500 appointments/day each |
| Language         | English, Hindi, and Kannada for MVP                     |
| Browser Support  | Chrome, Firefox, Safari, Edge (latest 2 versions)       |
| Mobile Dashboard | Responsive design — usable on tablet and mobile         |

---

## 9. Out of Scope (Not in MVP)

The following features are intentionally excluded from MVP. They may be considered for future releases:

* Online payment integration
* Voice AI receptionist
* Video consultations
* Prescription management
* Medical records / EMR
* Patient portal (web/mobile app)
* SMS as alternative to WhatsApp
* Insurance verification
* Multi-branch clinic management
* Advanced analytics with ML predictions
* Calendar sync (Google Calendar, Outlook)
* Waiting list management
* Custom branding per clinic
* Patient feedback / reviews
* Export / reporting (CSV, PDF)

---

## 10. Success Metrics

How we measure if Cliniqo AI is working:

| Metric                          | Target (6 months post-launch)         |
| ------------------------------- | ------------------------------------- |
| No-show rate reduction          | 30% reduction vs pre-Cliniqo      |
| Appointments booked via WhatsApp| 60% of total bookings                |
| Patient response to reminders   | 50% confirmation rate                |
| Receptionist time saved         | 2+ hours/day on repetitive tasks     |
| Clinic onboarding time          | Under 1 hour for full setup          |
