# Customer Support System

An email-based customer support ticketing system for a single business. Customer emails become tickets; AI auto-categorizes each one and, when confident, auto-responds using a document-based knowledge base. Anything AI can't confidently handle is escalated to a single admin, who works everything through a dashboard.

There are no customer accounts or a customer-facing portal — customers only ever interact via email. See [`PROJECT_PLAN.md`](PROJECT_PLAN.md) for full product scope (ticket statuses, MVP feature list, explicit out-of-scope items) and [`tech-stack.md`](tech-stack.md) for the stack rationale.

> **Status**: in progress. Admin authentication, email-to-ticket ingestion, AI categorization, the ticket dashboard/inbox, and the metrics dashboard are implemented. AI auto-response using a document-based knowledge base is not yet built. See [MVP Features](PROJECT_PLAN.md#mvp-features) for the full target scope.

## How it works (target flow)

1. A customer emails the business's support address.
2. The inbound email arrives via a webhook and becomes a ticket.
3. AI categorizes the ticket and, if it can answer confidently using the knowledge base, auto-responds.
4. Low-confidence tickets escalate to the admin, who is notified and responds from the dashboard.
5. All emails and replies (AI or admin) are kept together as a single thread on the ticket.

## Screenshots

### Login

The admin dashboard has no public/customer-facing pages — everything requires a session login first.

![Admin login page](docs/screenshots/login.png)

### Dashboard

After logging in, the dashboard is the landing page. It shows top-line ticket counts (total, open, escalated, resolved) plus charts breaking tickets down by status and by category. Use the **Dashboard** / **Tickets** links in the top nav to switch views.

![Dashboard with ticket metrics and charts](docs/screenshots/dashboard.png)

### Tickets list

The **Tickets** tab lists every ticket with its status, category, and creation time, filterable by status and category via the dropdowns in the top right. Click any subject to open that ticket's detail/thread view.

![Tickets list with status/category filters](docs/screenshots/tickets-list.png)

### Ticket detail

Opening a ticket shows the full message thread and lets the admin change **status** and **category** directly from the dropdowns in the top right (new tickets from email are auto-categorized by AI, but the admin can always override), and reply to the customer from the box at the bottom.

![Ticket detail view with status/category controls and reply box](docs/screenshots/ticket-detail.png)

## Repo layout

```
backend/     Spring Boot (Java 21, Maven) REST API
frontend/    React + Vite admin dashboard (plain JavaScript, no TypeScript)
```

There's no monorepo tooling tying them together — each is built and run independently. See `backend/` and [`frontend/README.md`](frontend/README.md) for component-specific details.

## Tech stack

| Layer | Technology |
| --- | --- |
| Backend | Spring Boot 4.1.0 (Java 21, Maven) |
| Frontend | React 19 + Vite (plain JavaScript/JSX) |
| Styling | Tailwind CSS v4 |
| Database | MySQL (local instance) |
| Auth | Spring Security, session-based, admin credentials hashed with BCrypt |
| AI | Spring AI — Google Gemini for chat/categorization, local ONNX embeddings (no external embedding API key needed), Apache Tika for parsing uploaded PDF/Word documents |
| Email | SendGrid — inbound webhook parses customer emails into tickets, outbound sends AI/admin replies |
| Backend tests | JUnit + Mockito (unit), `@WebMvcTest` + MockMvc (integration) |
| Frontend tests | Vitest + React Testing Library (unit), Playwright (e2e) |

## Prerequisites

- Java 21
- Maven (or use the checked-in `./mvnw` wrapper)
- Node.js (for `npm`)
- A local MySQL instance running on port 3306
- A Gemini API key (for AI ticket categorization to work)

## Getting started

### 1. Database

Make sure MySQL is running locally before starting the backend. The schema/database (`customer_support`) is created automatically on first run (`createDatabaseIfNotExist=true`) — no manual migration step is needed.

### 2. Backend

```bash
cd backend
./mvnw spring-boot:run
```

Runs on `http://localhost:8080`. Key environment variables (all optional, with dev defaults):

| Variable | Default | Purpose |
| --- | --- | --- |
| `DB_USERNAME` / `DB_PASSWORD` | `root` / `password` | Local MySQL credentials |
| `ADMIN_USERNAME` / `ADMIN_PASSWORD` | `admin` / `admin123` | Seeded admin login (only takes effect on first run, when the `admins` table is empty) |
| `GEMINI_API_KEY` | *(empty)* | Required for AI ticket categorization to work; falls back to the `GENERAL` category if unset |
| `SENDGRID_INBOUND_WEBHOOK_TOKEN` | *(empty)* | Required token in the inbound-email webhook URL path (`/api/webhooks/inbound-email/{token}`); the webhook rejects all requests until this is set |
| `MAIL_PROVIDER` | `logging` | Outbound reply delivery. `logging` (default) only logs a stub line and never sends real email — admin replies won't reach customers. Set to `smtp` (uses `MAIL_USERNAME`/`MAIL_APP_PASSWORD`/`MAIL_SMTP_HOST`/`MAIL_SMTP_PORT`) or `sendgrid` (uses `SENDGRID_API_KEY`) to actually send |
| `MAIL_USERNAME` / `MAIL_APP_PASSWORD` | *(empty)* | SMTP auth credentials, used when `MAIL_PROVIDER=smtp`. For Gmail, use an [App Password](https://myaccount.google.com/apppasswords), not your normal password |
| `MAIL_SMTP_HOST` / `MAIL_SMTP_PORT` | `smtp.gmail.com` / `587` | SMTP server, used when `MAIL_PROVIDER=smtp` |
| `SUPPORT_EMAIL_ADDRESS` | `support@yourdomain.com` | From-address for outbound replies (ticket id is appended as `+<id>` for thread matching on inbound reply-to); set to your real mailbox address |

These can also be set permanently for local dev via a `.env` file in `backend/` (loaded automatically, gitignored) instead of exporting them in your shell each time.

Other useful commands (run from `backend/`):

```bash
./mvnw compile        # compile only
./mvnw -q compile     # quiet compile, useful for a quick correctness check
./mvnw test           # run all tests
./mvnw test -Dtest=ClassName#methodName   # run a single test
```

### 3. Frontend

```bash
cd frontend
npm install
npm run dev
```

Runs on `http://localhost:5173`. The dev server proxies `/api/*` to `http://localhost:8080`, so the backend must already be running for API calls to succeed. See [`frontend/README.md`](frontend/README.md) for the full command list, project structure, and testing setup.

### 4. Log in

Visit `http://localhost:5173` and log in with the seeded admin credentials (`admin` / `admin123` by default, or your overridden `ADMIN_USERNAME`/`ADMIN_PASSWORD`).

### 5. Simulate an inbound email

There's no real mailbox wired up for local dev, so the easiest way to create a ticket is to hit the inbound-email webhook directly with `curl`, using whatever token you set as `SENDGRID_INBOUND_WEBHOOK_TOKEN`:

```bash
curl -X POST http://localhost:8080/api/webhooks/inbound-email/<SENDGRID_INBOUND_WEBHOOK_TOKEN> \
  -F "from=customer@example.com" \
  -F "subject=App crashed on checkout" \
  -F "text=While working on the application it crashed and I lost my cart."
```

A `200 OK` means it was accepted — the ticket is created (or, if `from` matches an existing ticket's customer email and the payload includes a matching reply-address `to`, appended to that ticket's thread), AI-categorized, and visible on the **Tickets** page. A `401` means the token in the URL doesn't match `SENDGRID_INBOUND_WEBHOOK_TOKEN` (or that env var isn't set at all).

## Building for production

```bash
cd backend && ./mvnw package     # produces an executable jar
cd frontend && npm run build     # produces a static build in frontend/dist
```

## Testing

- **Backend**: `./mvnw test` from `backend/` — unit tests (plain Mockito, no Spring context/DB) and integration tests (`@WebMvcTest` + MockMvc, with the `AdminRepository` mocked instead of a real test database).
- **Frontend unit tests**: `npm run test` from `frontend/` — Vitest + React Testing Library.
- **Frontend e2e tests**: `npm run test:e2e` from `frontend/` — Playwright. Requires the backend and MySQL to already be running (Playwright only manages the frontend dev server).

Full details on each project's test setup live in `CLAUDE.md` and `frontend/README.md`.

## Documentation

- [`PROJECT_PLAN.md`](PROJECT_PLAN.md) — product scope, ticket lifecycle, MVP feature list, out-of-scope items
- [`tech-stack.md`](tech-stack.md) — stack choices and rationale
- [`frontend/README.md`](frontend/README.md) — frontend-specific setup, scripts, and structure
- `CLAUDE.md` — detailed guidance for working in this codebase (build commands, config, testing conventions)
