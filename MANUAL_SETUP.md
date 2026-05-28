# MANUAL_SETUP.md

# Cliniqo AI — Manual Setup Checklist

> Things YOU must do manually — account creation, API keys, external services.
> These cannot be automated by an AI agent.
> Check off each item as you complete it.

---

## 1. GitHub Repository

- [ ] Create a GitHub repository (public or private)
- [ ] Push the project code to the repository
- [ ] Note the repo URL — needed for Vercel and Railway

**Details you'll get:**

| Detail       | Example                              | Used In       |
| ------------ | ------------------------------------ | ------------- |
| Repo URL     | `https://github.com/umashankara/cliniqo-ai-codex` | Vercel, Railway |

---

## 2. OpenAI Account & API Key

### Steps

1. [ ] Go to [platform.openai.com](https://platform.openai.com)
2. [ ] Sign up or log in
3. [ ] Go to **Settings → Billing** → add a payment method
4. [ ] Go to **API Keys** → click **Create new secret key**
5. [ ] Copy the key immediately (it won't be shown again)
6. [ ] Set a usage limit under **Settings → Limits** (recommended: $10–20/month for MVP)

**Details you'll get:**

| Detail         | Example                          | Goes Into              |
| -------------- | -------------------------------- | ---------------------- |
| `OPENAI_API_KEY` | `sk-proj-abc123...`            | `.env`, Railway env vars |
| Model choice   | `gpt-4` or `gpt-4o-mini`        | `.env` as `OPENAI_MODEL` |

**Cost note:** `gpt-4o-mini` is much cheaper than `gpt-4` and sufficient for intent classification. Consider starting with `gpt-4o-mini` for development.

---

## 3. WhatsApp Business API

This is the most involved manual setup. You need a Meta Business account and access to the WhatsApp Business Platform.

### Step 3.1 — Meta Business Account

1. [ ] Go to [business.facebook.com](https://business.facebook.com)
2. [ ] Create a Meta Business account (or use an existing one)
3. [ ] Complete business verification (may take 1–3 days)

### Step 3.2 — Meta Developer Account

1. [ ] Go to [developers.facebook.com](https://developers.facebook.com)
2. [ ] Create a developer account (link to your Meta Business account)
3. [ ] Click **Create App** → select **Business** type
4. [ ] App name: `Cliniqo AI` (or your choice)
5. [ ] Link it to your Meta Business account

### Step 3.3 — Add WhatsApp Product

1. [ ] In your Meta app dashboard, click **Add Product**
2. [ ] Select **WhatsApp** → click **Set Up**
3. [ ] You'll land on **WhatsApp → Getting Started**

### Step 3.4 — Get API Credentials

From the WhatsApp **Getting Started** page, collect:

| Detail                   | Where to Find                              | Goes Into              |
| ------------------------ | ------------------------------------------ | ---------------------- |
| `WHATSAPP_PHONE_NUMBER_ID` | WhatsApp → Getting Started → Phone Number ID | `.env`, Railway env vars |
| `WHATSAPP_API_TOKEN`     | WhatsApp → Getting Started → Temporary Token | `.env`, Railway env vars |
| `WHATSAPP_VERIFY_TOKEN`  | You create this yourself (any random string) | `.env`, Railway env vars |

**Generate your verify token:**

```bash
openssl rand -hex 16
# Example output: a3b7c9d1e5f2a8b4c6d0e1f3a5b7c9d1
# Use this as your WHATSAPP_VERIFY_TOKEN
```

### Step 3.5 — Register Webhook URL

1. [ ] In Meta app dashboard, go to **WhatsApp → Configuration**
2. [ ] Click **Edit** next to Webhook
3. [ ] Set Callback URL: `https://your-backend-url/api/v1/webhooks/whatsapp`
4. [ ] Set Verify Token: the same string you put in `WHATSAPP_VERIFY_TOKEN`
5. [ ] Click **Verify and Save**
6. [ ] Subscribe to: `messages` (required)

> **Important:** Your backend must be deployed and accessible before you can verify the webhook. Do this during Phase 7 (Cloud Deploy), not Phase 1.

### Step 3.6 — Test Phone Number (Development)

Meta provides a **test phone number** for development:

1. [ ] Go to WhatsApp → Getting Started
2. [ ] Use the provided test number to send/receive messages
3. [ ] Add your personal phone as a **test recipient** (up to 5 numbers)

### Step 3.7 — Production Phone Number (Later)

For production, you'll need:

1. [ ] A real business phone number (not currently used on WhatsApp)
2. [ ] Submit the number for verification in Meta Business Manager
3. [ ] Once approved, register it in the WhatsApp Business Platform
4. [ ] Replace test credentials with production ones

### Step 3.8 — WhatsApp Message Templates (Later)

For outbound messages (reminders, confirmations), you need pre-approved templates:

1. [ ] Go to WhatsApp → Message Templates
2. [ ] Create templates for:
   - [ ] `appointment_reminder` — "Hi {{1}}, reminder: you have an appointment with {{2}} on {{3}} at {{4}}."
   - [ ] `booking_confirmation` — "Hi {{1}}, your appointment with {{2}} is confirmed for {{3}} at {{4}}."
   - [ ] `cancellation_confirmation` — "Hi {{1}}, your appointment on {{2}} has been cancelled."
   - [ ] `reschedule_confirmation` — "Hi {{1}}, your appointment has been rescheduled to {{2}} at {{3}}."
3. [ ] Submit each template for Meta review (typically approved within minutes to hours)
4. [ ] Templates must be in each language you support (en, hi, kn)

---

## 4. Railway Account (Cloud Backend + Database)

### Steps

1. [ ] Go to [railway.app](https://railway.app)
2. [ ] Sign up with GitHub (recommended — auto-links your repos)
3. [ ] Create a new project
4. [ ] Add **PostgreSQL** plugin to the project (click **+ New** → **Database** → **PostgreSQL**)
5. [ ] Railway auto-generates `DATABASE_URL`, `DATABASE_USERNAME`, `DATABASE_PASSWORD`
6. [ ] Add your backend service (connect to your GitHub repo)
7. [ ] Set the following environment variables in Railway dashboard:

| Variable                   | Value                                    |
| -------------------------- | ---------------------------------------- |
| `SPRING_PROFILES_ACTIVE`   | `prod`                                   |
| `JWT_SECRET`               | (generate — see §6 below)               |
| `OPENAI_API_KEY`           | (from §2)                                |
| `OPENAI_MODEL`             | `gpt-4` or `gpt-4o-mini`                |
| `WHATSAPP_API_TOKEN`       | (from §3.4)                              |
| `WHATSAPP_VERIFY_TOKEN`    | (from §3.4)                              |
| `WHATSAPP_PHONE_NUMBER_ID` | (from §3.4)                              |
| `APP_BASE_URL`             | `https://your-railway-url.railway.app`   |
| `CORS_ALLOWED_ORIGINS`     | `https://your-vercel-url.vercel.app`     |

**Details you'll get:**

| Detail            | Example                                  |
| ----------------- | ---------------------------------------- |
| Backend URL       | `https://cliniqo-api.railway.app`     |
| Database URL      | Auto-provided by Railway                 |

---

## 5. Vercel Account (Cloud Frontend)

### Steps

1. [ ] Go to [vercel.com](https://vercel.com)
2. [ ] Sign up with GitHub (recommended)
3. [ ] Click **Add New Project** → import your GitHub repo
4. [ ] Set root directory: `frontend`
5. [ ] Framework preset: **Vite**
6. [ ] Set environment variable:

| Variable              | Value                                          |
| --------------------- | ---------------------------------------------- |
| `VITE_API_BASE_URL`   | `https://your-railway-url.railway.app/api/v1`  |

7. [ ] Click **Deploy**

**Details you'll get:**

| Detail          | Example                              |
| --------------- | ------------------------------------ |
| Frontend URL    | `https://cliniqo.vercel.app`      |

> After first deploy, go back to Railway and update `CORS_ALLOWED_ORIGINS` to match your Vercel URL.

---

## 6. Generate Secrets

These secrets are generated by you, not obtained from external services.

### JWT Secret

```bash
openssl rand -base64 32
# Example: K7xP2mN9qW4vB8tY5zR1cD3fG6hJ0kL
```

Use this as `JWT_SECRET` in `.env` and Railway.

### WhatsApp Verify Token

```bash
openssl rand -hex 16
# Example: a3b7c9d1e5f2a8b4c6d0e1f3a5b7c9d1
```

Use this as `WHATSAPP_VERIFY_TOKEN` in `.env`, Railway, and when registering the webhook in Meta dashboard.

### SUPER_ADMIN Password

```bash
# Generate a strong password for the initial admin account
openssl rand -base64 16
# Example: R4nD0mP@ssw0rd!
```

You'll need to BCrypt hash this and insert it into the database via the seed migration (`V10__seed_super_admin.sql`). You can use an online BCrypt generator or a small Java/CLI tool.

---

## 7. Domain & DNS (Optional for MVP)

If you want custom domains instead of `*.railway.app` and `*.vercel.app`:

1. [ ] Purchase a domain (e.g., `cliniqo.ai`) from any registrar (Namecheap, Cloudflare, GoDaddy)
2. [ ] In Vercel → Project Settings → Domains → add `cliniqo.ai`
3. [ ] In Railway → Settings → Custom Domain → add `api.cliniqo.ai`
4. [ ] Update DNS records as instructed by Vercel and Railway
5. [ ] Update `CORS_ALLOWED_ORIGINS` in Railway to `https://cliniqo.ai`
6. [ ] Update `APP_BASE_URL` in Railway to `https://api.cliniqo.ai`

> This is optional for MVP. Railway and Vercel provide free subdomains that work fine for testing.

---

## 8. Complete Credentials Checklist

Use this as your final checklist. Every value must be filled before production deploy.

### Local Development (.env)

| Variable                   | Got It? | Source    |
| -------------------------- | ------- | --------- |
| `DATABASE_URL`             | [ ]     | Local PostgreSQL |
| `DATABASE_USERNAME`        | [ ]     | Local PostgreSQL |
| `DATABASE_PASSWORD`        | [ ]     | Local PostgreSQL |
| `JWT_SECRET`               | [ ]     | Self-generated (§6) |
| `OPENAI_API_KEY`           | [ ]     | OpenAI (§2) |
| `WHATSAPP_API_TOKEN`       | [ ]     | Meta (§3.4) |
| `WHATSAPP_VERIFY_TOKEN`    | [ ]     | Self-generated (§6) |
| `WHATSAPP_PHONE_NUMBER_ID` | [ ]     | Meta (§3.4) |

### Production (Railway + Vercel)

| Variable                   | Got It? | Source    |
| -------------------------- | ------- | --------- |
| All local vars above       | [ ]     | Same sources |
| `SPRING_PROFILES_ACTIVE`   | [ ]     | Set to `prod` |
| `APP_BASE_URL`             | [ ]     | Railway URL |
| `CORS_ALLOWED_ORIGINS`     | [ ]     | Vercel URL |
| `VITE_API_BASE_URL`        | [ ]     | Railway URL + `/api/v1` |
| Railway PostgreSQL vars    | [ ]     | Auto-provided by Railway |

---

## 9. When to Do What

| Phase | Manual Action | When |
| ----- | ------------- | ---- |
| Before Phase 1 | GitHub repo, OpenAI API key | Before writing any code |
| Before Phase 4 | WhatsApp Business setup (§3.1–3.4), test phone | Before building WhatsApp module |
| During Phase 6 | Generate JWT secret, verify token, admin password | Before local testing |
| During Phase 7 | Railway account, Vercel account, deploy, register webhook | During cloud deploy |
| After Phase 7  | WhatsApp production number, message templates, custom domain | After MVP is working |
