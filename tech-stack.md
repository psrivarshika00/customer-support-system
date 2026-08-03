# Tech Stack

## Backend
Spring Boot (Java). Exposes the REST API for the admin UI, the SendGrid inbound email webhook endpoint, and handles admin authentication.

## Frontend
React + Vite for the admin dashboard/UI.

## Styling
Tailwind CSS.

## Database
MySQL, local instance.

## Email
SendGrid — handles both inbound (webhook parses incoming customer emails into tickets) and outbound (sending AI/admin replies back to customers).

## AI
Spring AI, used from the backend to call an LLM for ticket categorization and knowledge-base-grounded auto-responses. Underlying LLM provider stays swappable.

## Knowledge Base
Uploaded PDF/Word documents are parsed on the backend and made available for Spring AI to reference when generating responses.
