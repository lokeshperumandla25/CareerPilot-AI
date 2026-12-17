# AI Resume Builder

An enterprise AI Resume Builder built with **Spring Boot 3**, **React**, **JWT authentication**,
the **Groq** (OpenAI-compatible) LLM API, **MySQL**, **Redis** (vector store) and **Ollama** (embeddings).
It generates ATS-friendly resumes, cover letters, ATS analysis and downloadable PDFs.

## Features

- AI-powered resume generation
- AI cover letter generation
- ATS score / analysis
- Resume "improve" endpoint
- JWT-based authentication (register / login)
- Resume CRUD (save, list, view, edit, delete) with pagination + search
- Resume PDF generation from Markdown
- RAG document indexing and similarity search (Redis vector store + Ollama embeddings)
- Swagger / OpenAPI documentation
- Resilience4j (retry, circuit breaker, rate limiter, time limiter)
- CORS configured for the local frontend

## Tech Stack

- Java 21
- Spring Boot 3.5
- Spring Security + JWT
- Spring AI (OpenAI-compatible chat via Groq, Ollama embeddings, Redis vector store)
- MySQL 8 (JPA / Hibernate)
- Redis (optional, for RAG)
- Ollama (optional, for RAG embeddings)
- Resilience4j
- Springdoc (Swagger UI)
- React 18 + Create React App, Bootstrap 5, Axios, React Markdown, React Router
- Maven, JUnit 5, Mockito, Testcontainers

## Project Structure

```
src/main/java/com/manoj/resumebuilder/
  controller      # REST controllers (auth, resume, ai, pdf, rag, home)
  service         # business logic (interfaces + impl)
  repository      # Spring Data JPA repositories
  entity          # JPA entities (User, Resume)
  dto             # request / response DTOs
  config          # security, request-logging filter
  exception       # custom exceptions + global handler
  jwt             # JWT filter + utilities
  pdf             # PDF generation service
  rag             # vector-store controller + service

resume-builder-ui/   # React frontend (Create React App)
```

## Architecture

- **Backend**: stateless REST API secured with JWT. Authentication under `/auth/*`.
  Resume, AI and PDF endpoints under `/api/resumes/*`, `/api/ai/*`, `/pdf/*`. Swagger at `/swagger-ui.html`.
- **Frontend**: React SPA in `resume-builder-ui/` that talks to the backend via Axios (`REACT_APP_API_URL`).
  CORS allows `localhost:3000`-`3002` and the Vercel domain.
- **AI**: chat requests go to an OpenAI-compatible endpoint (default the Groq API).
  RAG uses Ollama embeddings + a Redis vector store.

## Prerequisites

- Java 21 and Maven 3.9+
- MySQL 8 running locally (default localhost:3306)
- Node.js 18+ and npm (for the frontend)
- Optional: Redis (vector store, used by RAG) and Ollama (embeddings for RAG)
- Required for AI: a valid Groq API key (GROQ_API_KEY)

> Security: all secrets are supplied through environment variables. No API keys, passwords or
> JWT secrets are hardcoded. Treat any key previously committed to this repository as
> compromised and revoked/rotated before you start.

## Environment Variables

| Variable | Required | Default | Description |
|---|---|---|---|
| DB_URL | no | local MySQL 3306 | JDBC URL |
| DB_USERNAME | no | root | MySQL username |
| DB_PASSWORD | yes (local) | empty | MySQL password |
| GROQ_API_KEY | yes (for AI) | placeholder | Groq / OpenAI API key. Do not reuse a previously committed key |
| GROQ_BASE_URL | no | https://api.groq.com/openai | OpenAI-compatible base URL |
| GROQ_MODEL | no | openai/gpt-oss-120b | Chat model |
| JWT_SECRET | yes (prod) | dev placeholder | JWT signing secret, at least 32 characters |
| JWT_EXPIRATION | no | 86400000 | Token lifetime in ms |
| OLLAMA_BASE_URL | no | http://localhost:11434 | Ollama server (RAG embeddings) |
| REDIS_HOST / REDIS_PORT | no | localhost / 6379 | Redis (RAG vector store) |
| REACT_APP_API_URL | no | http://localhost:8080 | Frontend to backend base URL |

A template is provided in `.env.example`.

## Database Setup

1. Start MySQL 8 locally (or `docker-compose up mysql`).
2. Provide connection details via DB_URL, DB_USERNAME and DB_PASSWORD.
   The schema/tables are created automatically by Hibernate (ddl-auto=update).

### Redis / Ollama (optional, RAG)

- RAG endpoints (/api/rag/*) require Redis (vector store) and Ollama (embeddings).
- The application boots without them; only RAG features need them at runtime,
  and /actuator/health reports DOWN while Redis is unavailable.

### Groq Configuration

Set GROQ_API_KEY (and optionally GROQ_BASE_URL / GROQ_MODEL) to enable AI resume generation,
cover letters, ATS analysis and resume improvement. Without a valid key the app still starts,
but /api/ai/* returns a clean 502 error instead of crashing.

## Running the Backend

```bash
# Start MySQL and provide credentials (example for local dev)
export DB_PASSWORD=your-local-mysql-password   # PowerShell: $env:DB_PASSWORD="..."
export GROQ_API_KEY=your-groq-api-key          # only needed for AI features

mvn spring-boot:run
```

Server starts on http://localhost:8080.

## Running the Frontend

```bash
cd resume-builder-ui
npm install
npm start            # http://localhost:3000
```

## Running the Tests

```bash
mvn test            # backend unit + integration tests
npm test            # frontend tests (in resume-builder-ui)
npm run build       # frontend production build (in resume-builder-ui)
```

> The two Testcontainers tests (ResumeIntegrationTest, ResumeRepositoryTest) require a running
> Docker daemon. Without Docker they are skipped; with Docker they run against a real MySQL.

## API Documentation (Swagger)

- Swagger UI: http://localhost:8080/swagger-ui.html
- OpenAPI JSON: http://localhost:8080/v3/api-docs
- Health: http://localhost:8080/actuator/health

## Main Endpoints

| Method | Path | Purpose |
|---|---|---|
| POST | /auth/register | Register a user |
| POST | /auth/login | Log in, returns a JWT |
| POST | /api/ai/generate | Generate a resume |
| POST | /api/ai/cover-letter | Generate a cover letter |
| POST | /api/ai/analyze | ATS analysis |
| POST | /api/ai/improve | Improve a resume |
| GET/POST/PUT/DELETE | /api/resumes | Resume CRUD + pagination/search |
| POST | /pdf/download | Download resume as PDF |
| GET/POST | /api/rag/* | RAG documents / similarity search (needs Redis + Ollama) |

## Future Improvements

- Resume Templates
- AI Interview Questions
- Cover Letter Generator
- Cloud Deployment
- Email Resume Feature

## Author
Lokesh Perumandla
