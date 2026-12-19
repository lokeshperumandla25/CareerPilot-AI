# CareerPilot – AI Resume Builder

CareerPilot is an AI-powered resume-building application built with Java 21, Spring Boot, React, and MySQL. It helps users create, manage, improve, and analyze resumes using AI.

## Features

- JWT-based user registration and authentication
- Resume creation, editing, viewing, and deletion
- PDF and DOCX resume upload and text extraction
- Job description management
- Resume-to-job-description matching with ATS scoring
- AI-powered resume generation and improvement
- AI-generated cover letters
- Resume analysis and ATS feedback
- PDF resume downloads
- Owner-based data access and authorization
- API resilience using Resilience4j
- Dockerized backend and frontend

## Tech Stack

**Backend**
- Java 21
- Spring Boot 3.5
- Spring Security and JWT
- Spring Data JPA / Hibernate
- Spring AI with Groq API
- MySQL 8
- Resilience4j
- Apache PDFBox and Apache POI
- Maven
- JUnit 5, Mockito, Testcontainers

**Frontend**
- React 18
- React Router
- Axios
- Bootstrap 5
- Create React App

**Deployment and Infrastructure**
- Docker
- Docker Compose
- Nginx
- Docker Hub

**Optional RAG components**
- Redis vector store
- Ollama embeddings

RAG is disabled in the current Docker Compose configuration. The main resume-building workflows do not require Redis or Ollama.

## Project Structure

```text
CareerPilot/
├── src/
│   ├── main/
│   │   ├── java/com/resumebuilder/
│   │   │   ├── config/
│   │   │   ├── controller/
│   │   │   ├── dto/
│   │   │   ├── entity/
│   │   │   ├── exception/
│   │   │   ├── jwt/
│   │   │   ├── pdf/
│   │   │   ├── rag/
│   │   │   ├── repository/
│   │   │   ├── service/
│   │   │   └── util/
│   │   └── resources/
│   └── test/
├── resume-builder-ui/
│   ├── public/
│   ├── src/
│   │   ├── components/
│   │   ├── pages/
│   │   └── services/
│   ├── Dockerfile
│   └── nginx.conf
├── .dockerignore
├── .env.example
├── Dockerfile
├── docker-compose.yml
└── pom.xml
```

## Prerequisites

For local development:

- Java 21
- Maven 3.9+
- Node.js and npm
- MySQL 8
- Groq API key for AI features

For Docker:

- Docker Desktop or Docker Engine
- Docker Compose v2
- A MySQL database reachable by the backend

## Environment Configuration

Create a local `.env` file using `.env.example` as a template.

Configure the following variables:

| Variable | Purpose |
|---|---|
| DB_URL | MySQL JDBC connection URL |
| DB_USERNAME | MySQL username |
| DB_PASSWORD | MySQL password |
| JWT_SECRET | JWT signing secret (use a strong secret of at least 32 characters) |
| JWT_EXPIRATION | JWT lifetime in milliseconds |
| GROQ_API_KEY | Groq API key |
| GROQ_BASE_URL | Groq OpenAI-compatible API URL |
| GROQ_MODEL | AI chat model |
| UPLOAD_DIR | Uploaded resume storage directory |

Never commit `.env` or actual API keys, database passwords, or JWT secrets.

## Running Locally

### Backend

1. Start MySQL.
2. Configure the database environment variables.
3. Configure `GROQ_API_KEY` for AI functionality.
4. Run:

```bash
mvn spring-boot:run
```

Backend:

`http://localhost:8080`

### Frontend

Open another terminal:

```bash
cd resume-builder-ui
npm install
npm start
```

Frontend:

`http://localhost:3000`

The frontend development proxy forwards API requests to `http://localhost:8080`.

## Docker Configuration

CareerPilot provides separate Docker images for its backend and frontend.

### Published Docker Hub Images

**Backend**

`lokeshperumandla/careerpilot-backend:1.0.0`

https://hub.docker.com/r/lokeshperumandla/careerpilot-backend

**Frontend**

`lokeshperumandla/careerpilot-frontend:1.0.0`

https://hub.docker.com/r/lokeshperumandla/careerpilot-frontend

### Current Docker Compose Setup

The current Compose configuration expects:

- An existing Docker network named `ai-resume-builder_default`.
- An existing MySQL container reachable as `resume_mysql:3306` on that network.
- A configured `.env` file containing the required database, JWT, and Groq credentials.
- For this Compose setup, set `DB_URL=jdbc:mysql://resume_mysql:3306/resume_db` because MySQL is reached through the existing Docker network.

The frontend is exposed at:

`http://localhost:3001`

Nginx serves the React application and proxies backend requests to the Spring Boot service.

Start the application:

```bash
docker compose up -d --build
```

Check container status:

```bash
docker compose ps
```

View backend logs:

```bash
docker compose logs -f app
```

View frontend logs:

```bash
docker compose logs -f frontend
```

Stop the CareerPilot application containers:

```bash
docker compose down
```

This Compose configuration does not create or manage the MySQL database container. It is designed around the existing external database setup. Do not use `docker compose down -v` when working with persistent database data.

## Running Tests

Backend:

```bash
mvn clean test
```

Frontend production build:

```bash
cd resume-builder-ui
npm run build
```

Backend integration tests use Testcontainers and require Docker.

## API Documentation

When the backend is running:

- Swagger UI: `http://localhost:8080/swagger-ui.html`
- OpenAPI JSON: `http://localhost:8080/v3/api-docs`
- Health: `http://localhost:8080/actuator/health`

## Main API Endpoints

| Method | Endpoint | Purpose |
|---|---|---|
| POST | `/auth/register` | Register a user |
| POST | `/auth/login` | Authenticate a user |
| POST | `/api/ai/generate` | Generate a resume |
| POST | `/api/ai/improve` | Improve resume content |
| POST | `/api/ai/analyze` | Analyze resume |
| POST | `/api/ai/cover-letter` | Generate a cover letter |
| GET/POST/PUT/DELETE | `/api/resumes` | Manage resumes |
| GET/POST/PUT/DELETE | `/api/uploaded-resumes` | Manage uploaded resumes |
| GET/POST/PUT/DELETE | `/api/job-descriptions` | Manage job descriptions |
| GET/POST | `/api/resume-matches` | Resume matching |
| POST | `/pdf/download` | Download resume as PDF |

## Deployment Status

- Backend Docker image: published to Docker Hub.
- Frontend Docker image: published to Docker Hub.
- Local Docker containers: tested.
- Cloud deployment: pending.

A cloud deployment requires a separately configured database, persistent upload storage, secure environment variables, and an appropriate public networking configuration.

## Acknowledgements

This project was initially based on [AI Resume Builder](https://github.com/manojpandadev-stack/ai-resume-builder).

CareerPilot has since been further developed and extended with additional functionality, testing, and deployment configuration.

## Author

Lokesh Perumandla
