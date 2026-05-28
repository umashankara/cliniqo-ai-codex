# Cliniqo AI

Multi-tenant AI-powered clinic automation SaaS platform. Automates WhatsApp communication, appointment booking, reminders, and patient interaction for general clinics and small healthcare centers.

---

## Tech Stack

| Layer      | Technologies                                          |
| ---------- | ----------------------------------------------------- |
| Backend    | Java 21, Spring Boot 3, Spring Security, JPA/Hibernate |
| Frontend   | React, TypeScript, TailwindCSS                        |
| Database   | PostgreSQL                                            |
| AI         | OpenAI API                                            |
| Messaging  | WhatsApp Business API                                 |
| Deployment | Docker, Railway (backend), Vercel (frontend)          |

---

## Prerequisites

* Java 21+
* Node.js 18+
* PostgreSQL 15+
* Docker (for containerized deployment)

---

## Getting Started

### 1. Clone the repository

```bash
git clone <repo-url>
cd cliniqo-ai
```

### 2. Configure environment

```bash
cp .env.example .env
# Fill in your database, OpenAI, and WhatsApp API credentials
```

### 3. Start the backend

```bash
cd backend
./mvnw spring-boot:run -Dspring-boot.run.profiles=local
```

### 4. Start the frontend

```bash
cd frontend
npm install
npm run dev
```

### 5. Access the application

| URL                      | Purpose            |
| ------------------------ | ------------------ |
| `http://localhost:5173`   | Frontend (Vite)    |
| `/swagger-ui/index.html` | Swagger UI         |
| `/v3/api-docs`           | OpenAPI JSON spec  |

---

## Project Structure

```
cliniqo-ai/
├── backend/            # Spring Boot API server
├── frontend/           # React SPA
├── docs/
│   └── prompts/        # AI prompt templates (OpenAI system prompts)
└── .env.example        # Environment variable template
```

---

## Documentation Map

This project uses multiple focused documents. Here's where to find what:

### Core Documents

| Document                    | Purpose                                             |
| --------------------------- | --------------------------------------------------- |
| [AGENTS.md](AGENTS.md)     | Engineering constitution — all rules & standards    |
| [CLAUDE.md](CLAUDE.md)     | Quick-start commands, workflow, and priorities       |
| [ARCHITECTURE.md](ARCHITECTURE.md) | System architecture and module design         |
| [PRODUCT_REQUIREMENTS.md](PRODUCT_REQUIREMENTS.md) | Full product requirements     |
| [TASKS.md](TASKS.md)       | Current task backlog and status                     |

### Technical References

| Document                              | Purpose                              |
| ------------------------------------- | ------------------------------------ |
| [API_CONTRACTS.md](API_CONTRACTS.md)  | API endpoint contracts               |
| [DATABASE_SCHEMA.md](DATABASE_SCHEMA.md) | Database schema reference         |
| [TECH_STACK.md](TECH_STACK.md)       | Pinned dependencies & build recipe   |
| [PREREQUISITES.md](PREREQUISITES.md) | Tool installation & environment setup |
| [MANUAL_SETUP.md](MANUAL_SETUP.md)   | External accounts, API keys, credentials |
| [SECURITY_RULES.md](SECURITY_RULES.md)  | Security implementation details   |
| [DEPLOYMENT.md](DEPLOYMENT.md)       | Deployment guide and configuration   |
| [UI_UX_GUIDE.md](UI_UX_GUIDE.md)     | UI/UX design guidelines              |

---

## Build & Test

### Backend

```bash
./mvnw clean install    # Build
./mvnw test             # Run tests
```

### Frontend

```bash
npm run build           # Build
npm run test            # Run tests
```

---

## MVP Features

* WhatsApp chatbot with AI-powered responses
* Appointment booking, rescheduling, and cancellation
* Automated appointment reminders
* Patient & analytics dashboards
* FAQ automation with multilingual support
* Receptionist handoff for complex queries

---

## Architecture

Modular monolith with clean architecture principles and domain-driven module separation.

For full architecture details, see [ARCHITECTURE.md](ARCHITECTURE.md).

---

## License

Private — All rights reserved.
