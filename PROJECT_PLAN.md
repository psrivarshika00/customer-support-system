# Problem
Need to build a customer support management system for my business where customer emails are managed in a better way.

# Solution
- Customer sends emails to the business's support email address.
- Incoming email is received via webhook and converted into a ticket in the app.
- Ticket is auto-categorized using AI.
- AI agent auto-responds using the knowledge base when it can confidently answer.
- If the email is not auto-resolved, the admin logs in to this application and responds.
- Replies (from AI or admin) and further customer emails are kept together as a thread on the ticket.

# System Overview
- Single-agent system: one admin user manages all tickets.
- Customers only ever interact via email — there is no customer-facing login or portal.
- Admin uses a secured dashboard/UI to view tickets, reply, and monitor metrics.

# Ticket Statuses
- **New** – ticket just created from an incoming email, not yet processed.
- **Auto-Resolved** – AI answered confidently; no admin action needed.
- **Escalated** – AI could not confidently answer; waiting on admin.
- **In Progress** – admin is actively working the ticket.
- **Waiting on Customer** – admin replied, awaiting customer response.
- **Resolved** – issue considered solved.
- **Closed** – ticket archived (manual or auto-closed after resolved + inactivity).
- **Reopened** – customer replies to a resolved/closed ticket, automatically reopening it.

# Dashboard & Metrics
- Average response time
- Total tickets received (daily)
- Tickets by category/bucket
- Tickets by status
- Deflection rate (% resolved by AI without human involvement)
- Trend charts over time

# Knowledge Base
- Admin uploads source documents (PDF or Word/doc files) as the knowledge base.
- Content from uploaded documents is extracted and used by the AI to answer customer tickets.
- Admin can add, replace, or remove documents to keep the knowledge base current.
- No manual article/FAQ authoring in the UI for MVP — knowledge only comes from uploaded documents.

# Security & Auth
- Admin authentication required to access tickets/dashboard.
- No customer accounts or customer-facing access of any kind.
- Secure storage/handling of email content (may contain PII).

# MVP Features
- Email-to-ticket conversion via webhook
- Threaded conversation view per ticket (all emails + replies in one place)
- AI-based ticket categorization
- AI auto-response using knowledge base for high-confidence cases
- Escalation to admin when AI confidence is low
- Admin login/authentication
- Admin ticket list/inbox view, filterable by status and category
- Admin can view a ticket thread and reply (reply sent to customer via email)
- Manual ticket status updates by admin
- Knowledge base built from admin-uploaded PDF/doc files, used as AI reference
- Metrics dashboard (as listed above) with charts
- Notification to admin when a ticket is escalated

# Out of Scope (for MVP)
- Customer-facing portal or login
- Multiple admins/agents, roles, or ticket assignment
- Support channels other than email (chat, phone, social)
- Multi-language support
- SLA timers / automated escalation rules
- AI taking actions on customer accounts (refunds, changes) — response only
- Third-party integrations (CRM, Zendesk, etc.)
- Mobile app
- Customer satisfaction survey / CSAT collection
- Self-service knowledge base editing UI
- Multi-tenancy (single business use only)
