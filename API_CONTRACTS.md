# API_CONTRACTS.md

# Cliniqo AI — API Contracts

> Complete REST API endpoint definitions, request/response schemas, and access control.
> For API design rules and standards, see **AGENTS.md §10–11**.
> For role permissions, see **ARCHITECTURE.md §6**.
> For database schema backing these APIs, see **DATABASE_SCHEMA.md**.

---

## 1. API Conventions

### Base URL

```
/api/v1
```

### Standard Response Envelope

Every API response uses a consistent envelope:

**Success Response:**

```json
{
  "success": true,
  "data": { },
  "message": "Operation completed successfully"
}
```

**Error Response:**

```json
{
  "success": false,
  "data": null,
  "message": "Validation failed",
  "errors": [
    { "field": "email", "message": "Email is required" },
    { "field": "phone", "message": "Invalid phone format" }
  ]
}
```

### Paginated Response

All list endpoints return paginated results:

```json
{
  "success": true,
  "data": {
    "content": [ ],
    "page": 0,
    "size": 20,
    "totalElements": 150,
    "totalPages": 8,
    "last": false
  },
  "message": ""
}
```

**Standard query params:** `page` (0-based), `size` (default 20), `sort` (e.g., `createdAt,desc`)

### Authentication

All endpoints except public ones require a JWT Bearer token:

```
Authorization: Bearer <accessToken>
```

### Role Abbreviations Used in This Document

| Abbreviation | Role         |
| ------------ | ------------ |
| SA           | SUPER_ADMIN  |
| CA           | CLINIC_ADMIN |
| RC           | RECEPTIONIST |
| DR           | DOCTOR       |

### HTTP Status Codes

| Code | Meaning                            |
| ---- | ---------------------------------- |
| 200  | Success                            |
| 201  | Created                            |
| 400  | Bad request / validation error     |
| 401  | Unauthorized (missing/invalid JWT) |
| 403  | Forbidden (insufficient role)      |
| 404  | Resource not found                 |
| 409  | Conflict (duplicate, slot taken)   |
| 422  | Validation error (invalid input)   |
| 500  | Internal server error              |

---

## 2. API Endpoint Summary

### Auth Module

| Method | Endpoint                    | Access     | Description                 |
| ------ | --------------------------- | ---------- | --------------------------- |
| POST   | `/api/v1/auth/login`        | Public     | User login                  |
| POST   | `/api/v1/auth/register`     | SA, CA     | Register a new user         |
| POST   | `/api/v1/auth/refresh`      | Public     | Refresh access token        |
| POST   | `/api/v1/auth/logout`       | All roles  | Revoke refresh token        |
| GET    | `/api/v1/auth/me`           | All roles  | Get current user profile    |
| PUT    | `/api/v1/auth/me/password`  | All roles  | Change own password         |

### Clinic Module

| Method | Endpoint                         | Access | Description                    |
| ------ | -------------------------------- | ------ | ------------------------------ |
| POST   | `/api/v1/clinics`                | SA     | Create a new clinic            |
| GET    | `/api/v1/clinics`                | SA     | List all clinics               |
| GET    | `/api/v1/clinics/{id}`           | SA, CA | Get clinic details             |
| PUT    | `/api/v1/clinics/{id}`           | SA, CA | Update clinic details          |
| PUT    | `/api/v1/clinics/{id}/settings`  | CA     | Update clinic settings         |
| PATCH  | `/api/v1/clinics/{id}/status`    | SA     | Activate/deactivate clinic     |

### User Management (within Clinic)

| Method | Endpoint                              | Access | Description                   |
| ------ | ------------------------------------- | ------ | ----------------------------- |
| GET    | `/api/v1/clinics/{id}/users`          | SA, CA | List users in a clinic        |
| POST   | `/api/v1/clinics/{id}/users`          | SA, CA | Add user to a clinic          |
| DELETE | `/api/v1/clinics/{id}/users/{userId}` | SA, CA | Remove user from a clinic     |

### Doctor Module

| Method | Endpoint                                   | Access       | Description                     |
| ------ | ------------------------------------------ | ------------ | ------------------------------- |
| POST   | `/api/v1/doctors`                          | SA, CA       | Create a doctor                 |
| GET    | `/api/v1/doctors`                          | SA, CA, RC, DR | List doctors in clinic        |
| GET    | `/api/v1/doctors/{id}`                     | SA, CA, RC, DR | Get doctor details            |
| PUT    | `/api/v1/doctors/{id}`                     | SA, CA       | Update doctor profile           |
| PATCH  | `/api/v1/doctors/{id}/status`              | SA, CA       | Activate/deactivate doctor      |
| GET    | `/api/v1/doctors/{id}/schedules`           | SA, CA, RC, DR | Get doctor weekly schedule    |
| PUT    | `/api/v1/doctors/{id}/schedules`           | SA, CA       | Update doctor weekly schedule   |
| GET    | `/api/v1/doctors/{id}/availability`        | SA, CA, RC   | Check availability for a date   |

### Patient Module

| Method | Endpoint                              | Access       | Description                     |
| ------ | ------------------------------------- | ------------ | ------------------------------- |
| POST   | `/api/v1/patients`                    | CA, RC       | Create patient (manual)         |
| GET    | `/api/v1/patients`                    | CA, RC, DR   | List/search patients            |
| GET    | `/api/v1/patients/{id}`               | CA, RC, DR   | Get patient details             |
| PUT    | `/api/v1/patients/{id}`               | CA, RC       | Update patient info             |
| GET    | `/api/v1/patients/{id}/appointments`  | CA, RC, DR   | Patient appointment history     |

### Appointment Module

| Method | Endpoint                                    | Access     | Description                    |
| ------ | ------------------------------------------- | ---------- | ------------------------------ |
| POST   | `/api/v1/appointments`                      | CA, RC     | Create appointment (manual)    |
| GET    | `/api/v1/appointments`                      | CA, RC, DR | List appointments (filtered)   |
| GET    | `/api/v1/appointments/{id}`                 | CA, RC, DR | Get appointment details        |
| PUT    | `/api/v1/appointments/{id}/reschedule`      | CA, RC     | Reschedule appointment         |
| PUT    | `/api/v1/appointments/{id}/cancel`          | CA, RC     | Cancel appointment             |
| PATCH  | `/api/v1/appointments/{id}/status`          | CA, RC     | Update status (complete/no-show)|
| GET    | `/api/v1/appointments/today`                | CA, RC, DR | Today's appointments           |
| GET    | `/api/v1/appointments/availability`         | CA, RC     | Available slots for a doctor/date |

### Conversation Module

| Method | Endpoint                                    | Access     | Description                     |
| ------ | ------------------------------------------- | ---------- | ------------------------------- |
| GET    | `/api/v1/conversations`                     | CA, RC     | List conversations              |
| GET    | `/api/v1/conversations/{id}`                | CA, RC     | Get conversation with messages  |
| POST   | `/api/v1/conversations/{id}/messages`       | CA, RC     | Send reply (receptionist)       |
| PUT    | `/api/v1/conversations/{id}/resolve`        | CA, RC     | Resolve escalated conversation  |

### FAQ Module

| Method | Endpoint                 | Access | Description              |
| ------ | ------------------------ | ------ | ------------------------ |
| GET    | `/api/v1/faqs`           | CA     | List FAQs for clinic     |
| POST   | `/api/v1/faqs`           | CA     | Create FAQ entry         |
| PUT    | `/api/v1/faqs/{id}`      | CA     | Update FAQ entry         |
| DELETE | `/api/v1/faqs/{id}`      | CA     | Delete FAQ entry         |

### Notification Module

| Method | Endpoint                              | Access | Description                     |
| ------ | ------------------------------------- | ------ | ------------------------------- |
| GET    | `/api/v1/notifications`               | CA     | List notifications for clinic   |
| POST   | `/api/v1/notifications/{id}/retry`    | CA     | Retry a failed notification     |

### Analytics Module

| Method | Endpoint                           | Access | Description                          |
| ------ | ---------------------------------- | ------ | ------------------------------------ |
| GET    | `/api/v1/analytics/dashboard`      | SA, CA | Dashboard summary metrics            |
| GET    | `/api/v1/analytics/appointments`   | SA, CA | Appointment analytics                |
| GET    | `/api/v1/analytics/patients`       | SA, CA | Patient analytics                    |
| GET    | `/api/v1/analytics/reminders`      | SA, CA | Reminder effectiveness               |

### WhatsApp Webhook

| Method | Endpoint                       | Access                  | Description                |
| ------ | ------------------------------ | ----------------------- | -------------------------- |
| POST   | `/api/v1/webhooks/whatsapp`    | Public (signature-verified) | Receive WhatsApp messages |
| GET    | `/api/v1/webhooks/whatsapp`    | Public                  | Webhook verification       |

---

## 3. Auth Module — Detailed Contracts

---

### 3.1 POST `/api/v1/auth/login`

**Access:** Public

**Request:**

```json
{
  "email": "admin@cityclinic.com",
  "password": "SecureP@ss123"
}
```

| Field    | Type   | Required | Validation                |
| -------- | ------ | -------- | ------------------------- |
| email    | String | Yes      | Valid email format        |
| password | String | Yes      | Min 8 characters          |

**Response (200):**

```json
{
  "success": true,
  "data": {
    "accessToken": "eyJhbGciOiJIUzI1NiIs...",
    "refreshToken": "dGhpcyBpcyBhIHJlZnJlc2g...",
    "tokenType": "Bearer",
    "expiresIn": 86400,
    "user": {
      "id": "550e8400-e29b-41d4-a716-446655440000",
      "email": "admin@cityclinic.com",
      "fullName": "Dr. Ramesh Kumar",
      "role": "CLINIC_ADMIN",
      "clinicId": "660e8400-e29b-41d4-a716-446655440001"
    }
  },
  "message": "Login successful"
}
```

**Error (401):**

```json
{
  "success": false,
  "data": null,
  "message": "Invalid email or password"
}
```

---

### 3.2 POST `/api/v1/auth/register`

**Access:** SUPER_ADMIN (creates CLINIC_ADMIN), CLINIC_ADMIN (creates RECEPTIONIST, DOCTOR)

**Request:**

```json
{
  "email": "receptionist@cityclinic.com",
  "password": "SecureP@ss123",
  "fullName": "Priya Sharma",
  "phone": "+919876543210",
  "role": "RECEPTIONIST",
  "clinicId": "660e8400-e29b-41d4-a716-446655440001"
}
```

| Field    | Type   | Required | Validation                                      |
| -------- | ------ | -------- | ----------------------------------------------- |
| email    | String | Yes      | Valid email, unique in system                   |
| password | String | Yes      | Min 8 chars, 1 uppercase, 1 lowercase, 1 number  |
| fullName | String | Yes      | Min 2, max 255 characters                       |
| phone    | String | No       | Valid phone format                              |
| role     | Enum   | Yes      | CLINIC_ADMIN, RECEPTIONIST, or DOCTOR           |
| clinicId | UUID   | Yes*     | Required for non-SUPER_ADMIN roles              |

**Role creation rules:**
- SUPER_ADMIN can create CLINIC_ADMIN (with clinicId)
- CLINIC_ADMIN can create RECEPTIONIST and DOCTOR (within own clinic)
- RECEPTIONIST and DOCTOR cannot create users

**Response (201):**

```json
{
  "success": true,
  "data": {
    "id": "770e8400-e29b-41d4-a716-446655440002",
    "email": "receptionist@cityclinic.com",
    "fullName": "Priya Sharma",
    "role": "RECEPTIONIST",
    "clinicId": "660e8400-e29b-41d4-a716-446655440001"
  },
  "message": "User registered successfully"
}
```

---

### 3.3 POST `/api/v1/auth/refresh`

**Access:** Public (requires valid refresh token)

**Request:**

```json
{
  "refreshToken": "dGhpcyBpcyBhIHJlZnJlc2g..."
}
```

**Response (200):**

```json
{
  "success": true,
  "data": {
    "accessToken": "eyJhbGciOiJIUzI1NiIs...",
    "refreshToken": "bmV3IHJlZnJlc2ggdG9rZW4...",
    "tokenType": "Bearer",
    "expiresIn": 86400
  },
  "message": "Token refreshed successfully"
}
```

---

### 3.4 POST `/api/v1/auth/logout`

**Access:** All authenticated roles

**Request:**

```json
{
  "refreshToken": "dGhpcyBpcyBhIHJlZnJlc2g..."
}
```

**Response (200):**

```json
{
  "success": true,
  "data": null,
  "message": "Logged out successfully"
}
```

---

### 3.5 GET `/api/v1/auth/me`

**Access:** All authenticated roles

**Response (200):**

```json
{
  "success": true,
  "data": {
    "id": "550e8400-e29b-41d4-a716-446655440000",
    "email": "admin@cityclinic.com",
    "fullName": "Dr. Ramesh Kumar",
    "phone": "+919876543210",
    "role": "CLINIC_ADMIN",
    "clinicId": "660e8400-e29b-41d4-a716-446655440001",
    "clinicName": "City Health Clinic",
    "isActive": true,
    "createdAt": "2026-05-01T10:00:00Z"
  },
  "message": ""
}
```

---

### 3.6 PUT `/api/v1/auth/me/password`

**Access:** All authenticated roles

**Request:**

```json
{
  "currentPassword": "OldP@ss123",
  "newPassword": "NewSecureP@ss456"
}
```

| Field           | Type   | Required | Validation                                     |
| --------------- | ------ | -------- | ---------------------------------------------- |
| currentPassword | String | Yes      | Must match existing password                   |
| newPassword     | String | Yes      | Min 8 chars, 1 uppercase, 1 lowercase, 1 number  |

**Response (200):**

```json
{
  "success": true,
  "data": null,
  "message": "Password changed successfully"
}
```

---

## 4. Clinic Module — Detailed Contracts

---

### 4.1 POST `/api/v1/clinics`

**Access:** SUPER_ADMIN only

**Request:**

```json
{
  "name": "City Health Clinic",
  "slug": "city-health-clinic",
  "phone": "+918012345678",
  "email": "info@cityhealthclinic.com",
  "address": "123 MG Road, Indiranagar",
  "city": "Bangalore",
  "state": "Karnataka",
  "pincode": "560038",
  "defaultLanguage": "en",
  "slotDurationMinutes": 30,
  "whatsappBusinessNumber": "+918012345678"
}
```

| Field                  | Type    | Required | Validation                    |
| ---------------------- | ------- | -------- | ----------------------------- |
| name                   | String  | Yes      | Max 255 chars                 |
| slug                   | String  | Yes      | Lowercase, alphanumeric + hyphens, unique |
| phone                  | String  | No       | Valid phone format            |
| email                  | String  | No       | Valid email format            |
| address                | String  | No       | Full street address           |
| city                   | String  | No       | Max 100 chars                 |
| state                  | String  | No       | Max 100 chars                 |
| pincode                | String  | No       | Max 10 chars                  |
| defaultLanguage        | String  | No       | Default: "en"                 |
| slotDurationMinutes    | Integer | No       | Default: 30. Values: 15, 30, 45, 60 |
| whatsappBusinessNumber | String  | No       | WhatsApp Business number      |

**Response (201):**

```json
{
  "success": true,
  "data": {
    "id": "660e8400-e29b-41d4-a716-446655440001",
    "name": "City Health Clinic",
    "slug": "city-health-clinic",
    "phone": "+918012345678",
    "email": "info@cityhealthclinic.com",
    "address": "123 MG Road, Indiranagar",
    "city": "Bangalore",
    "state": "Karnataka",
    "pincode": "560038",
    "defaultLanguage": "en",
    "slotDurationMinutes": 30,
    "isActive": true,
    "createdAt": "2026-05-28T10:00:00Z"
  },
  "message": "Clinic created successfully"
}
```

---

### 4.2 GET `/api/v1/clinics`

**Access:** SUPER_ADMIN only

**Query params:** `page`, `size`, `sort`, `search` (name or city), `isActive`

**Response (200):**

```json
{
  "success": true,
  "data": {
    "content": [
      {
        "id": "660e8400-e29b-41d4-a716-446655440001",
        "name": "City Health Clinic",
        "slug": "city-health-clinic",
        "city": "Bangalore",
        "phone": "+918012345678",
        "isActive": true,
        "doctorCount": 3,
        "patientCount": 245,
        "createdAt": "2026-05-01T10:00:00Z"
      }
    ],
    "page": 0,
    "size": 20,
    "totalElements": 12,
    "totalPages": 1,
    "last": true
  },
  "message": ""
}
```

---

### 4.3 GET `/api/v1/clinics/{id}`

**Access:** SUPER_ADMIN (any clinic), CLINIC_ADMIN (own clinic only)

**Response (200):**

```json
{
  "success": true,
  "data": {
    "id": "660e8400-e29b-41d4-a716-446655440001",
    "name": "City Health Clinic",
    "slug": "city-health-clinic",
    "phone": "+918012345678",
    "email": "info@cityhealthclinic.com",
    "address": "123 MG Road, Indiranagar",
    "city": "Bangalore",
    "state": "Karnataka",
    "pincode": "560038",
    "whatsappBusinessNumber": "+918012345678",
    "defaultLanguage": "en",
    "slotDurationMinutes": 30,
    "maxAdvanceBookingDays": 30,
    "minBookingNoticeHours": 1,
    "cancellationCutoffHours": 2,
    "reminderAdvanceHours": 24,
    "reminderFinalHours": 2,
    "isActive": true,
    "createdAt": "2026-05-01T10:00:00Z",
    "updatedAt": "2026-05-20T14:30:00Z"
  },
  "message": ""
}
```

---

### 4.4 PUT `/api/v1/clinics/{id}/settings`

**Access:** CLINIC_ADMIN (own clinic only)

Updates configurable clinic settings (slot duration, booking rules, reminder timing).

**Request:**

```json
{
  "slotDurationMinutes": 15,
  "maxAdvanceBookingDays": 60,
  "minBookingNoticeHours": 2,
  "cancellationCutoffHours": 4,
  "reminderAdvanceHours": 48,
  "reminderFinalHours": 3,
  "defaultLanguage": "hi"
}
```

| Field                   | Type    | Required | Validation       |
| ----------------------- | ------- | -------- | ---------------- |
| slotDurationMinutes     | Integer | No       | 15, 30, 45, or 60 |
| maxAdvanceBookingDays   | Integer | No       | 1–365            |
| minBookingNoticeHours   | Integer | No       | 0–72             |
| cancellationCutoffHours | Integer | No       | 0–48             |
| reminderAdvanceHours    | Integer | No       | 1–72             |
| reminderFinalHours      | Integer | No       | 1–24             |
| defaultLanguage         | String  | No       | en, hi, kn       |

**Response (200):**

```json
{
  "success": true,
  "data": { "...updated clinic object..." },
  "message": "Clinic settings updated successfully"
}
```

---

## 5. Doctor Module — Detailed Contracts

---

### 5.1 POST `/api/v1/doctors`

**Access:** SUPER_ADMIN, CLINIC_ADMIN

**Request:**

```json
{
  "fullName": "Dr. Anita Sharma",
  "specialization": "General Physician",
  "qualification": "MBBS, MD",
  "phone": "+919876543210",
  "email": "anita@cityclinic.com",
  "consultationFee": 500.00
}
```

| Field           | Type    | Required | Validation        |
| --------------- | ------- | -------- | ----------------- |
| fullName        | String  | Yes      | Max 255 chars     |
| specialization  | String  | No       | Max 255 chars     |
| qualification   | String  | No       | Max 255 chars     |
| phone           | String  | No       | Valid phone format |
| email           | String  | No       | Valid email format |
| consultationFee | Decimal | No       | >= 0              |

**Response (201):**

```json
{
  "success": true,
  "data": {
    "id": "880e8400-e29b-41d4-a716-446655440003",
    "clinicId": "660e8400-e29b-41d4-a716-446655440001",
    "fullName": "Dr. Anita Sharma",
    "specialization": "General Physician",
    "qualification": "MBBS, MD",
    "phone": "+919876543210",
    "email": "anita@cityclinic.com",
    "consultationFee": 500.00,
    "isActive": true,
    "createdAt": "2026-05-28T10:00:00Z"
  },
  "message": "Doctor created successfully"
}
```

---

### 5.2 GET `/api/v1/doctors`

**Access:** SUPER_ADMIN, CLINIC_ADMIN, RECEPTIONIST, DOCTOR

**Query params:** `page`, `size`, `sort`, `search` (name), `isActive`, `specialization`

**Response (200):**

```json
{
  "success": true,
  "data": {
    "content": [
      {
        "id": "880e8400-e29b-41d4-a716-446655440003",
        "fullName": "Dr. Anita Sharma",
        "specialization": "General Physician",
        "consultationFee": 500.00,
        "isActive": true
      }
    ],
    "page": 0,
    "size": 20,
    "totalElements": 3,
    "totalPages": 1,
    "last": true
  },
  "message": ""
}
```

---

### 5.3 PUT `/api/v1/doctors/{id}/schedules`

**Access:** SUPER_ADMIN, CLINIC_ADMIN

Sets the full weekly schedule for a doctor. Replaces all existing schedule entries.

**Request:**

```json
{
  "schedules": [
    { "dayOfWeek": "MONDAY",    "startTime": "09:00", "endTime": "13:00", "isAvailable": true },
    { "dayOfWeek": "MONDAY",    "startTime": "17:00", "endTime": "20:00", "isAvailable": true },
    { "dayOfWeek": "TUESDAY",   "startTime": "09:00", "endTime": "17:00", "isAvailable": true },
    { "dayOfWeek": "WEDNESDAY", "startTime": "09:00", "endTime": "17:00", "isAvailable": true },
    { "dayOfWeek": "THURSDAY",  "startTime": "09:00", "endTime": "13:00", "isAvailable": true },
    { "dayOfWeek": "FRIDAY",    "startTime": "09:00", "endTime": "17:00", "isAvailable": true },
    { "dayOfWeek": "SATURDAY",  "startTime": "10:00", "endTime": "14:00", "isAvailable": true },
    { "dayOfWeek": "SUNDAY",    "startTime": "00:00", "endTime": "00:00", "isAvailable": false }
  ]
}
```

| Field       | Type   | Required | Validation                         |
| ----------- | ------ | -------- | ---------------------------------- |
| dayOfWeek   | Enum   | Yes      | MONDAY–SUNDAY                      |
| startTime   | String | Yes      | HH:mm format                       |
| endTime     | String | Yes      | HH:mm format, must be > startTime  |
| isAvailable | Boolean| Yes      | false = day off                    |

**Response (200):**

```json
{
  "success": true,
  "data": {
    "doctorId": "880e8400-e29b-41d4-a716-446655440003",
    "doctorName": "Dr. Anita Sharma",
    "schedules": [ "...schedule array..." ]
  },
  "message": "Schedule updated successfully"
}
```

---

### 5.4 GET `/api/v1/doctors/{id}/availability`

**Access:** SUPER_ADMIN, CLINIC_ADMIN, RECEPTIONIST

Returns available time slots for a specific doctor on a given date.

**Query params:**

| Param | Type   | Required | Example      |
| ----- | ------ | -------- | ------------ |
| date  | String | Yes      | `2026-05-29` |

**Response (200):**

```json
{
  "success": true,
  "data": {
    "doctorId": "880e8400-e29b-41d4-a716-446655440003",
    "doctorName": "Dr. Anita Sharma",
    "date": "2026-05-29",
    "slotDurationMinutes": 30,
    "availableSlots": [
      { "startTime": "09:00", "endTime": "09:30" },
      { "startTime": "09:30", "endTime": "10:00" },
      { "startTime": "10:30", "endTime": "11:00" },
      { "startTime": "11:00", "endTime": "11:30" }
    ],
    "bookedSlots": [
      { "startTime": "10:00", "endTime": "10:30", "status": "SCHEDULED" }
    ]
  },
  "message": ""
}
```

---

## 6. Patient Module — Detailed Contracts

---

### 6.1 POST `/api/v1/patients`

**Access:** CLINIC_ADMIN, RECEPTIONIST

Manually create a patient (walk-in or phone registration). Patients are also auto-created on first WhatsApp interaction.

**Request:**

```json
{
  "phone": "+919876543210",
  "fullName": "Rahul Verma",
  "dateOfBirth": "1990-05-15",
  "gender": "Male",
  "email": "rahul@email.com",
  "address": "456 Park Street, Bangalore",
  "languagePreference": "en"
}
```

| Field              | Type   | Required | Validation                                    |
| ------------------ | ------ | -------- | --------------------------------------------- |
| phone              | String | Yes      | Valid phone format, unique within clinic       |
| fullName           | String | No       | Max 255 chars (may be unknown for WhatsApp)    |
| dateOfBirth        | String | No       | ISO date (YYYY-MM-DD)                         |
| gender             | String | No       | Male, Female, Other                           |
| email              | String | No       | Valid email format                            |
| address            | String | No       | Free text                                     |
| languagePreference | String | No       | Default: "en". Values: en, hi, kn             |

**Response (201):**

```json
{
  "success": true,
  "data": {
    "id": "990e8400-e29b-41d4-a716-446655440004",
    "clinicId": "660e8400-e29b-41d4-a716-446655440001",
    "phone": "+919876543210",
    "fullName": "Rahul Verma",
    "dateOfBirth": "1990-05-15",
    "gender": "Male",
    "languagePreference": "en",
    "isActive": true,
    "createdAt": "2026-05-28T10:00:00Z",
    "createdBy": "manual-receptionist"
  },
  "message": "Patient created successfully"
}
```

**Error (409):**

```json
{
  "success": false,
  "data": null,
  "message": "Patient with this phone number already exists in this clinic"
}
```

---

### 6.2 GET `/api/v1/patients`

**Access:** CLINIC_ADMIN, RECEPTIONIST, DOCTOR (own patients only)

**Query params:** `page`, `size`, `sort`, `search` (name or phone), `isActive`

**Response (200):**

```json
{
  "success": true,
  "data": {
    "content": [
      {
        "id": "990e8400-e29b-41d4-a716-446655440004",
        "phone": "+919876543210",
        "fullName": "Rahul Verma",
        "languagePreference": "en",
        "totalAppointments": 5,
        "lastVisitDate": "2026-05-20",
        "isActive": true,
        "createdAt": "2026-03-15T10:00:00Z",
        "createdBy": "whatsapp-ai"
      }
    ],
    "page": 0,
    "size": 20,
    "totalElements": 245,
    "totalPages": 13,
    "last": false
  },
  "message": ""
}
```

---

### 6.3 GET `/api/v1/patients/{id}/appointments`

**Access:** CLINIC_ADMIN, RECEPTIONIST, DOCTOR

Returns appointment history for a specific patient.

**Query params:** `page`, `size`, `sort`, `status`

**Response (200):**

```json
{
  "success": true,
  "data": {
    "content": [
      {
        "id": "aa0e8400-e29b-41d4-a716-446655440005",
        "doctorName": "Dr. Anita Sharma",
        "appointmentDate": "2026-05-20",
        "startTime": "10:00",
        "endTime": "10:30",
        "status": "COMPLETED",
        "createdBy": "whatsapp-ai",
        "createdAt": "2026-05-18T14:00:00Z"
      }
    ],
    "page": 0,
    "size": 20,
    "totalElements": 5,
    "totalPages": 1,
    "last": true
  },
  "message": ""
}
```

---

## 7. Appointment Module — Detailed Contracts

---

### 7.1 POST `/api/v1/appointments`

**Access:** CLINIC_ADMIN, RECEPTIONIST

Manually create an appointment (receptionist booking via dashboard).

**Request:**

```json
{
  "doctorId": "880e8400-e29b-41d4-a716-446655440003",
  "patientId": "990e8400-e29b-41d4-a716-446655440004",
  "appointmentDate": "2026-05-29",
  "startTime": "10:00",
  "notes": "Follow-up for blood pressure check"
}
```

| Field           | Type   | Required | Validation                                          |
| --------------- | ------ | -------- | --------------------------------------------------- |
| doctorId        | UUID   | Yes      | Must exist, must belong to same clinic              |
| patientId       | UUID   | Yes      | Must exist, must belong to same clinic              |
| appointmentDate | String | Yes      | ISO date, must be today or future, within max advance days |
| startTime       | String | Yes      | HH:mm format, must be within doctor's schedule      |
| notes           | String | No       | Max 1000 chars                                      |

**Business rules enforced:**
- Slot must be available (no double-booking)
- Date must be within `maxAdvanceBookingDays`
- Must respect `minBookingNoticeHours`
- Doctor must be active and have a schedule for that day
- `endTime` is auto-calculated from `startTime + slotDurationMinutes`

**Response (201):**

```json
{
  "success": true,
  "data": {
    "id": "aa0e8400-e29b-41d4-a716-446655440005",
    "clinicId": "660e8400-e29b-41d4-a716-446655440001",
    "doctor": {
      "id": "880e8400-e29b-41d4-a716-446655440003",
      "fullName": "Dr. Anita Sharma",
      "specialization": "General Physician"
    },
    "patient": {
      "id": "990e8400-e29b-41d4-a716-446655440004",
      "fullName": "Rahul Verma",
      "phone": "+919876543210"
    },
    "appointmentDate": "2026-05-29",
    "startTime": "10:00",
    "endTime": "10:30",
    "status": "SCHEDULED",
    "notes": "Follow-up for blood pressure check",
    "createdBy": "manual-receptionist",
    "createdAt": "2026-05-28T14:00:00Z"
  },
  "message": "Appointment booked successfully"
}
```

**Error (409):**

```json
{
  "success": false,
  "data": null,
  "message": "This time slot is already booked for Dr. Anita Sharma"
}
```

---

### 7.2 GET `/api/v1/appointments`

**Access:** CLINIC_ADMIN, RECEPTIONIST, DOCTOR (own appointments only)

**Query params:**

| Param    | Type   | Required | Description                                    |
| -------- | ------ | -------- | ---------------------------------------------- |
| page     | Int    | No       | Default: 0                                     |
| size     | Int    | No       | Default: 20                                    |
| sort     | String | No       | e.g., `appointmentDate,asc`                    |
| date     | String | No       | Filter by specific date (YYYY-MM-DD)           |
| dateFrom | String | No       | Filter from date                               |
| dateTo   | String | No       | Filter to date                                 |
| status   | String | No       | SCHEDULED, COMPLETED, CANCELLED, NO_SHOW       |
| doctorId | UUID   | No       | Filter by doctor                               |
| patientId| UUID   | No       | Filter by patient                              |

**Response (200):**

```json
{
  "success": true,
  "data": {
    "content": [
      {
        "id": "aa0e8400-e29b-41d4-a716-446655440005",
        "doctor": {
          "id": "880e8400-e29b-41d4-a716-446655440003",
          "fullName": "Dr. Anita Sharma"
        },
        "patient": {
          "id": "990e8400-e29b-41d4-a716-446655440004",
          "fullName": "Rahul Verma",
          "phone": "+919876543210"
        },
        "appointmentDate": "2026-05-29",
        "startTime": "10:00",
        "endTime": "10:30",
        "status": "SCHEDULED",
        "createdBy": "manual-receptionist",
        "createdAt": "2026-05-28T14:00:00Z"
      }
    ],
    "page": 0,
    "size": 20,
    "totalElements": 18,
    "totalPages": 1,
    "last": true
  },
  "message": ""
}
```

---

### 7.3 GET `/api/v1/appointments/today`

**Access:** CLINIC_ADMIN, RECEPTIONIST, DOCTOR (own appointments only)

Returns today's appointments sorted by time. Primary view for the receptionist dashboard.

**Query params:** `doctorId` (optional), `status` (optional)

**Response (200):**

```json
{
  "success": true,
  "data": [
    {
      "id": "aa0e8400-e29b-41d4-a716-446655440005",
      "doctor": { "id": "...", "fullName": "Dr. Anita Sharma" },
      "patient": { "id": "...", "fullName": "Rahul Verma", "phone": "+919876543210" },
      "startTime": "09:00",
      "endTime": "09:30",
      "status": "COMPLETED",
      "createdBy": "whatsapp-ai"
    },
    {
      "id": "aa0e8400-e29b-41d4-a716-446655440006",
      "doctor": { "id": "...", "fullName": "Dr. Anita Sharma" },
      "patient": { "id": "...", "fullName": "Sneha Rao", "phone": "+919876543211" },
      "startTime": "10:00",
      "endTime": "10:30",
      "status": "SCHEDULED",
      "createdBy": "manual-receptionist"
    }
  ],
  "message": ""
}
```

---

### 7.4 GET `/api/v1/appointments/availability`

**Access:** CLINIC_ADMIN, RECEPTIONIST

Returns available slots across doctors for a given date, or for a specific doctor.

**Query params:**

| Param    | Type   | Required | Description                  |
| -------- | ------ | -------- | ---------------------------- |
| date     | String | Yes      | YYYY-MM-DD                   |
| doctorId | UUID   | No       | Specific doctor (optional)   |

**Response (200):**

```json
{
  "success": true,
  "data": [
    {
      "doctor": {
        "id": "880e8400-e29b-41d4-a716-446655440003",
        "fullName": "Dr. Anita Sharma",
        "specialization": "General Physician"
      },
      "date": "2026-05-29",
      "availableSlots": [
        { "startTime": "09:00", "endTime": "09:30" },
        { "startTime": "09:30", "endTime": "10:00" },
        { "startTime": "11:00", "endTime": "11:30" }
      ]
    }
  ],
  "message": ""
}
```

---

### 7.5 PUT `/api/v1/appointments/{id}/reschedule`

**Access:** CLINIC_ADMIN, RECEPTIONIST

**Request:**

```json
{
  "newDate": "2026-05-30",
  "newStartTime": "14:00"
}
```

| Field        | Type   | Required | Validation                                   |
| ------------ | ------ | -------- | -------------------------------------------- |
| newDate      | String | Yes      | ISO date, must be today or future            |
| newStartTime | String | Yes      | HH:mm, must be an available slot             |

**Business rules enforced:**
- Original appointment must be SCHEDULED
- Must be within `cancellationCutoffHours` of original appointment
- New slot must be available
- Original appointment status → RESCHEDULED
- New appointment created with status SCHEDULED, `rescheduledFromId` linking to original

**Response (200):**

```json
{
  "success": true,
  "data": {
    "originalAppointmentId": "aa0e8400-e29b-41d4-a716-446655440005",
    "originalStatus": "RESCHEDULED",
    "newAppointment": {
      "id": "bb0e8400-e29b-41d4-a716-446655440007",
      "appointmentDate": "2026-05-30",
      "startTime": "14:00",
      "endTime": "14:30",
      "status": "SCHEDULED",
      "rescheduledFromId": "aa0e8400-e29b-41d4-a716-446655440005"
    }
  },
  "message": "Appointment rescheduled successfully"
}
```

---

### 7.6 PUT `/api/v1/appointments/{id}/cancel`

**Access:** CLINIC_ADMIN, RECEPTIONIST

**Request:**

```json
{
  "reason": "Patient requested cancellation"
}
```

| Field  | Type   | Required | Validation    |
| ------ | ------ | -------- | ------------- |
| reason | String | No       | Max 500 chars |

**Business rules enforced:**
- Appointment must be SCHEDULED
- Must be within `cancellationCutoffHours`
- Slot becomes available for rebooking

**Response (200):**

```json
{
  "success": true,
  "data": {
    "id": "aa0e8400-e29b-41d4-a716-446655440005",
    "status": "CANCELLED",
    "cancellationReason": "Patient requested cancellation",
    "cancelledAt": "2026-05-28T15:00:00Z"
  },
  "message": "Appointment cancelled successfully"
}
```

---

### 7.7 PATCH `/api/v1/appointments/{id}/status`

**Access:** CLINIC_ADMIN, RECEPTIONIST

Updates appointment status after the visit (COMPLETED or NO_SHOW).

**Request:**

```json
{
  "status": "COMPLETED"
}
```

| Field  | Type | Required | Validation                     |
| ------ | ---- | -------- | ------------------------------ |
| status | Enum | Yes      | Only COMPLETED or NO_SHOW allowed via this endpoint |

**Response (200):**

```json
{
  "success": true,
  "data": {
    "id": "aa0e8400-e29b-41d4-a716-446655440005",
    "status": "COMPLETED",
    "updatedAt": "2026-05-29T10:35:00Z"
  },
  "message": "Appointment marked as completed"
}
```

---

## 8. Conversation Module — Detailed Contracts

---

### 8.1 GET `/api/v1/conversations`

**Access:** CLINIC_ADMIN, RECEPTIONIST

**Query params:** `page`, `size`, `status` (ACTIVE, ESCALATED, RESOLVED, CLOSED), `search` (patient name or phone)

**Response (200):**

```json
{
  "success": true,
  "data": {
    "content": [
      {
        "id": "cc0e8400-e29b-41d4-a716-446655440008",
        "patient": {
          "id": "990e8400-e29b-41d4-a716-446655440004",
          "fullName": "Rahul Verma",
          "phone": "+919876543210"
        },
        "status": "ESCALATED",
        "lastMessage": "I want to speak to someone",
        "lastMessageAt": "2026-05-28T14:30:00Z",
        "messageCount": 8,
        "escalatedAt": "2026-05-28T14:30:00Z",
        "createdAt": "2026-05-28T14:25:00Z"
      }
    ],
    "page": 0,
    "size": 20,
    "totalElements": 5,
    "totalPages": 1,
    "last": true
  },
  "message": ""
}
```

---

### 8.2 GET `/api/v1/conversations/{id}`

**Access:** CLINIC_ADMIN, RECEPTIONIST

Returns the full conversation with all messages (chat history).

**Response (200):**

```json
{
  "success": true,
  "data": {
    "id": "cc0e8400-e29b-41d4-a716-446655440008",
    "patient": {
      "id": "990e8400-e29b-41d4-a716-446655440004",
      "fullName": "Rahul Verma",
      "phone": "+919876543210"
    },
    "status": "ESCALATED",
    "escalatedAt": "2026-05-28T14:30:00Z",
    "messages": [
      {
        "id": "dd0e8400-e29b-41d4-a716-446655440009",
        "direction": "INBOUND",
        "senderType": "PATIENT",
        "content": "Hi, I want to book an appointment",
        "detectedIntent": "BOOK_APPOINTMENT",
        "aiConfidence": 0.95,
        "detectedLanguage": "en",
        "createdAt": "2026-05-28T14:25:00Z"
      },
      {
        "id": "dd0e8400-e29b-41d4-a716-44665544000a",
        "direction": "OUTBOUND",
        "senderType": "AI",
        "content": "Sure! Which doctor would you like to see?",
        "deliveryStatus": "read",
        "createdAt": "2026-05-28T14:25:03Z"
      },
      {
        "id": "dd0e8400-e29b-41d4-a716-44665544000b",
        "direction": "INBOUND",
        "senderType": "PATIENT",
        "content": "I want to speak to someone",
        "detectedIntent": "TALK_TO_RECEPTIONIST",
        "aiConfidence": 0.98,
        "createdAt": "2026-05-28T14:30:00Z"
      }
    ]
  },
  "message": ""
}
```

---

### 8.3 POST `/api/v1/conversations/{id}/messages`

**Access:** CLINIC_ADMIN, RECEPTIONIST

Receptionist sends a reply to the patient via WhatsApp (through the dashboard).

**Request:**

```json
{
  "content": "Hi Rahul! This is Priya from the front desk. How can I help you?"
}
```

| Field   | Type   | Required | Validation     |
| ------- | ------ | -------- | -------------- |
| content | String | Yes      | Max 4096 chars |

**Response (201):**

```json
{
  "success": true,
  "data": {
    "id": "dd0e8400-e29b-41d4-a716-44665544000c",
    "direction": "OUTBOUND",
    "senderType": "RECEPTIONIST",
    "content": "Hi Rahul! This is Priya from the front desk. How can I help you?",
    "deliveryStatus": "sent",
    "createdAt": "2026-05-28T14:35:00Z"
  },
  "message": "Message sent successfully"
}
```

---

### 8.4 PUT `/api/v1/conversations/{id}/resolve`

**Access:** CLINIC_ADMIN, RECEPTIONIST

Marks an escalated conversation as resolved. Can be handed back to AI for future messages.

**Response (200):**

```json
{
  "success": true,
  "data": {
    "id": "cc0e8400-e29b-41d4-a716-446655440008",
    "status": "RESOLVED",
    "resolvedAt": "2026-05-28T14:45:00Z"
  },
  "message": "Conversation resolved"
}
```

---

## 9. FAQ Module — Detailed Contracts

---

### 9.1 GET `/api/v1/faqs`

**Access:** CLINIC_ADMIN

**Query params:** `category`, `language`, `isActive`

**Response (200):**

```json
{
  "success": true,
  "data": [
    {
      "id": "ee0e8400-e29b-41d4-a716-44665544000d",
      "category": "TIMINGS",
      "question": "What are your clinic hours?",
      "answer": "We are open Monday to Saturday, 9 AM to 8 PM. Closed on Sundays.",
      "language": "en",
      "isActive": true,
      "sortOrder": 1
    },
    {
      "id": "ee0e8400-e29b-41d4-a716-44665544000e",
      "category": "FEES",
      "question": "How much does a consultation cost?",
      "answer": "General consultation is ₹500. Specialist consultation is ₹800.",
      "language": "en",
      "isActive": true,
      "sortOrder": 1
    }
  ],
  "message": ""
}
```

---

### 9.2 POST `/api/v1/faqs`

**Access:** CLINIC_ADMIN

**Request:**

```json
{
  "category": "LOCATION",
  "question": "Where is the clinic located?",
  "answer": "We are at 123 MG Road, Indiranagar, Bangalore. Near Metro Station.",
  "language": "en",
  "sortOrder": 1
}
```

| Field     | Type    | Required | Validation                                         |
| --------- | ------- | -------- | -------------------------------------------------- |
| category  | Enum    | Yes      | TIMINGS, LOCATION, SERVICES, FEES, DOCTORS, GENERAL |
| question  | String  | Yes      | Max 1000 chars                                     |
| answer    | String  | Yes      | Max 2000 chars                                     |
| language  | String  | No       | Default: "en"                                      |
| sortOrder | Integer | No       | Default: 0                                         |

**Response (201):**

```json
{
  "success": true,
  "data": {
    "id": "ee0e8400-e29b-41d4-a716-44665544000f",
    "category": "LOCATION",
    "question": "Where is the clinic located?",
    "answer": "We are at 123 MG Road, Indiranagar, Bangalore. Near Metro Station.",
    "language": "en",
    "isActive": true,
    "sortOrder": 1,
    "createdAt": "2026-05-28T10:00:00Z"
  },
  "message": "FAQ created successfully"
}
```

---

## 10. Analytics Module — Detailed Contracts

---

### 10.1 GET `/api/v1/analytics/dashboard`

**Access:** SUPER_ADMIN (all clinics), CLINIC_ADMIN (own clinic)

Returns summary metrics for the analytics dashboard.

**Query params:**

| Param    | Type   | Required | Description                          |
| -------- | ------ | -------- | ------------------------------------ |
| dateFrom | String | No       | Start date (default: 30 days ago)    |
| dateTo   | String | No       | End date (default: today)            |
| clinicId | UUID   | No       | SUPER_ADMIN only: filter by clinic   |

**Response (200):**

```json
{
  "success": true,
  "data": {
    "period": { "from": "2026-04-28", "to": "2026-05-28" },
    "totalAppointments": 420,
    "completedAppointments": 350,
    "cancelledAppointments": 40,
    "noShowAppointments": 30,
    "noShowRate": 7.14,
    "cancellationRate": 9.52,
    "totalPatients": 245,
    "newPatients": 38,
    "returningPatients": 207,
    "patientRetentionRate": 84.49,
    "appointmentsBySource": {
      "whatsappAi": 280,
      "manualReceptionist": 140
    },
    "remindersSent": 780,
    "remindersConfirmed": 410,
    "reminderEffectivenessRate": 52.56
  },
  "message": ""
}
```

---

### 10.2 GET `/api/v1/analytics/appointments`

**Access:** SUPER_ADMIN, CLINIC_ADMIN

Detailed appointment analytics with breakdowns by doctor, status, and time.

**Query params:** `dateFrom`, `dateTo`, `clinicId` (SA only)

**Response (200):**

```json
{
  "success": true,
  "data": {
    "period": { "from": "2026-04-28", "to": "2026-05-28" },
    "byDoctor": [
      { "doctorId": "...", "doctorName": "Dr. Anita Sharma", "total": 180, "completed": 155, "noShow": 12, "cancelled": 13 },
      { "doctorId": "...", "doctorName": "Dr. Rajesh Patel", "total": 240, "completed": 195, "noShow": 18, "cancelled": 27 }
    ],
    "byStatus": {
      "SCHEDULED": 45,
      "COMPLETED": 350,
      "CANCELLED": 40,
      "NO_SHOW": 30,
      "RESCHEDULED": 15
    },
    "byDayOfWeek": {
      "MONDAY": 72, "TUESDAY": 68, "WEDNESDAY": 75,
      "THURSDAY": 65, "FRIDAY": 70, "SATURDAY": 50, "SUNDAY": 20
    },
    "peakHours": [
      { "hour": 10, "count": 85 },
      { "hour": 11, "count": 78 },
      { "hour": 14, "count": 72 }
    ]
  },
  "message": ""
}
```

---

## 11. WhatsApp Webhook — Detailed Contracts

---

### 11.1 GET `/api/v1/webhooks/whatsapp`

**Access:** Public (used by WhatsApp for webhook verification during setup)

**Query params (sent by WhatsApp):**

| Param              | Description                        |
| ------------------ | ---------------------------------- |
| hub.mode           | Always "subscribe"                 |
| hub.verify_token   | Must match configured verify token |
| hub.challenge      | Echo back to confirm               |

**Response (200):** Returns the `hub.challenge` string as plain text.

**Response (403):** If verify_token doesn't match.

---

### 11.2 POST `/api/v1/webhooks/whatsapp`

**Access:** Public (signature-verified via `X-Hub-Signature-256` header)

Receives incoming WhatsApp messages. This is the main entry point for all patient interactions.

**Request (sent by WhatsApp Business API):**

```json
{
  "object": "whatsapp_business_account",
  "entry": [
    {
      "id": "WHATSAPP_BUSINESS_ACCOUNT_ID",
      "changes": [
        {
          "value": {
            "messaging_product": "whatsapp",
            "metadata": {
              "display_phone_number": "918012345678",
              "phone_number_id": "PHONE_NUMBER_ID"
            },
            "messages": [
              {
                "from": "919876543210",
                "id": "wamid.ABCdef123",
                "timestamp": "1716883200",
                "text": { "body": "I want to book an appointment for tomorrow" },
                "type": "text"
              }
            ]
          },
          "field": "messages"
        }
      ]
    }
  ]
}
```

**Processing flow:**
1. Validate webhook signature
2. Extract sender phone number and message
3. Identify clinic by WhatsApp business number
4. Lookup or auto-create patient by phone + clinic
5. Create/continue conversation
6. Store inbound message
7. Send to AI for intent classification
8. Route by intent → appointment, FAQ, or handoff service
9. Send reply via WhatsApp API
10. Store outbound message

**Response (200):**

```text
EVENT_RECEIVED
```

> Must always return 200 quickly — WhatsApp will retry if response is delayed or non-200.

---

## 12. Notification Module — Detailed Contracts

---

### 12.1 GET `/api/v1/notifications`

**Access:** CLINIC_ADMIN

**Query params:** `page`, `size`, `status` (PENDING, SENT, DELIVERED, READ, FAILED), `type`, `dateFrom`, `dateTo`

**Response (200):**

```json
{
  "success": true,
  "data": {
    "content": [
      {
        "id": "ff0e8400-e29b-41d4-a716-446655440010",
        "appointmentId": "aa0e8400-e29b-41d4-a716-446655440005",
        "patientName": "Rahul Verma",
        "patientPhone": "+919876543210",
        "type": "ADVANCE_REMINDER",
        "status": "DELIVERED",
        "scheduledAt": "2026-05-28T10:00:00Z",
        "sentAt": "2026-05-28T10:00:05Z",
        "deliveredAt": "2026-05-28T10:00:08Z",
        "retryCount": 0
      }
    ],
    "page": 0,
    "size": 20,
    "totalElements": 45,
    "totalPages": 3,
    "last": false
  },
  "message": ""
}
```

---

### 12.2 POST `/api/v1/notifications/{id}/retry`

**Access:** CLINIC_ADMIN

Manually retry a failed notification.

**Response (200):**

```json
{
  "success": true,
  "data": {
    "id": "ff0e8400-e29b-41d4-a716-446655440010",
    "status": "PENDING",
    "retryCount": 3,
    "message": "Notification queued for retry"
  },
  "message": "Retry scheduled"
}
```

---

## 13. Common Error Responses

### 401 Unauthorized

```json
{
  "success": false,
  "data": null,
  "message": "Access token is missing or invalid"
}
```

### 403 Forbidden

```json
{
  "success": false,
  "data": null,
  "message": "You do not have permission to perform this action"
}
```

### 404 Not Found

```json
{
  "success": false,
  "data": null,
  "message": "Appointment not found with id: aa0e8400-..."
}
```

### 409 Conflict

```json
{
  "success": false,
  "data": null,
  "message": "This time slot is already booked"
}
```

### 422 Validation Error

```json
{
  "success": false,
  "data": null,
  "message": "Validation failed",
  "errors": [
    { "field": "appointmentDate", "message": "Cannot book appointments in the past" },
    { "field": "startTime", "message": "This slot falls outside doctor's working hours" }
  ]
}
```

### 500 Internal Server Error

```json
{
  "success": false,
  "data": null,
  "message": "An unexpected error occurred. Please try again later."
}
```
