# VSK Career Roadmap

A personal learning platform for a Java Full Stack Developer, AI Application Developer and SDE preparation journey.

The repository is organized as a React/Vite frontend, a Spring Boot modular-monolith API, and PostgreSQL migrations/seed data. Supabase Auth supplies signed access tokens; the API verifies each token and derives ownership from the verified `sub` claim.

## Learning coverage

- **4 learning tracks**
- **45 supplied modules**
- **680 original supplied topics** with original module/topic titles and ordering preserved
- **1 additional optional awareness topic** for Kubernetes/Amazon EKS, as requested
- Telusko attribution retained for the Spring Boot, Docker, Cloud Deployment, Jenkins, Log4j, Spring AI and Microservices source modules represented in the brief

The platform includes topic status tracking, module/track progress calculations, topic notes, global topic search, track filters, analytics, last-accessed topic, protected routes and light/dark theme preference.

Learning explanations, objectives and practice prompts are supporting material authored for this roadmap; they are not represented as verbatim Telusko course content. Exercises in the system-design practice section are roadmap-authored.

## Technology

- React, TypeScript, Vite, Tailwind CSS, React Router
- TanStack Query, Supabase Auth client, React Hook Form, Zod, Recharts/Lucide dependencies
- Java 25, Spring Boot 4.2.0, Spring MVC, Spring Security OAuth2 Resource Server, Spring Data JPA, Hibernate, Flyway
- PostgreSQL (Supabase in production), HikariCP
- Docker, Docker Compose, GitHub Actions
- Vercel frontend, Render backend

## Architecture

```mermaid
flowchart LR
  B[Browser] --> V[Vercel React app]
  V -->|Supabase Auth access token| A[Supabase Auth]
  V -->|HTTPS REST + Bearer JWT| R[Render Spring Boot API]
  R -->|JWK/JWT validation| A
  R -->|JDBC via TLS| P[(Supabase PostgreSQL)]
  P --> T[Roadmap and module data]
  P --> U[User progress and notes]
```

See [ARCHITECTURE.md](docs/ARCHITECTURE.md), [DATABASE.md](docs/DATABASE.md), [API_DOCUMENTATION.md](docs/API_DOCUMENTATION.md), and [DEPLOYMENT.md](docs/DEPLOYMENT.md).

## Local setup

### Requirements

- Node.js 22+
- Java 25
- Maven 3.9+
- Docker / Docker Compose (optional for local PostgreSQL)
- A Supabase project with Auth enabled for end-to-end sign-in

### Frontend

```bash
cd frontend
cp .env.example .env.local
# Fill in the Supabase project URL, publishable key, and local API URL.
npm install
npm run dev
```

The Vite server runs at `http://localhost:5173`.

### Backend

Set the following environment variables before starting the API:

```bash
export SUPABASE_DB_URL='jdbc:postgresql://<host>:5432/postgres?sslmode=require'
export SUPABASE_DB_USERNAME='<database-user>'
export SUPABASE_DB_PASSWORD='<database-password>'
export SUPABASE_JWT_ISSUER='https://<project-ref>.supabase.co/auth/v1'
export SUPABASE_JWKS_URI='https://<project-ref>.supabase.co/auth/v1/.well-known/jwks.json'
export FRONTEND_ORIGIN='http://localhost:5173'
cd backend
mvn spring-boot:run
```

Use an asymmetric Supabase JWT signing key and the matching JWKS endpoint. Do not paste secrets into source files or commit `.env` files.

### Docker Compose

```bash
docker compose up -d postgres
# To start the API container as well, export the JWT issuer/JWKS variables first:
docker compose --profile app up --build
```

The default Compose profile only starts a disposable local PostgreSQL service. The application profile also needs Supabase JWT issuer and JWKS configuration. Never use the sample local database password in a public environment.

## Database

Flyway migrations are in `backend/src/main/resources/db/migration`. Matching Supabase CLI migrations are in `supabase/migrations`. V1 creates the schema and restrictive RLS defaults; V2 seeds the full roadmap idempotently.

The API uses the privileged server-side JDBC role. RLS is a separate defence-in-depth layer: the API additionally scopes every progress and notes query by the verified Supabase subject. Do not grant browser roles direct access to private user tables.

## Environment variables

| Variable | Used by | Purpose |
|---|---|---|
| `VITE_API_BASE_URL` | Vercel frontend | Public HTTPS base URL ending in `/api/v1` |
| `VITE_SUPABASE_URL` | Vercel frontend | Supabase project URL |
| `VITE_SUPABASE_PUBLISHABLE_KEY` | Vercel frontend | Supabase publishable key only |
| `SUPABASE_DB_URL` | Render API | JDBC URL; use the appropriate direct or Supavisor session-mode connection |
| `SUPABASE_DB_USERNAME` | Render API | Database username |
| `SUPABASE_DB_PASSWORD` | Render API | Database password |
| `SUPABASE_JWT_ISSUER` | Render API | Exact Supabase Auth issuer |
| `SUPABASE_JWKS_URI` | Render API | Supabase signing-key JWKS endpoint |
| `SUPABASE_JWT_AUDIENCE` | Render API | Defaults to `authenticated` |
| `FRONTEND_ORIGIN` | Render API | Exact Vercel production origin; comma-separated values may be configured |
| `PORT` | Render API | Runtime port supplied by Render |
| `DB_POOL_SIZE` | Render API | HikariCP maximum pool size; defaults to 5 |

All `VITE_` values are browser-visible. Never put the database password, service-role key, secret API key or signing secret in frontend variables.

## Test and build commands

```bash
# Frontend
cd frontend
npm install
npm test
npm run build

# Backend
cd backend
mvn test
mvn verify
```

The included backend tests cover progress-status validation/update and user-owned note lookup. The frontend includes pure progress-calculation tests. A full browser E2E suite, PostgreSQL Testcontainers suite, production-auth test and production database verification still need to be run against configured services.

## Deployment status

Deployment templates and CI workflows are included, but a deployment is not claimed until connected accounts, production environment variables, database migrations and public URL checks have been completed. See [DEPLOYMENT.md](docs/DEPLOYMENT.md).

## License

MIT. See [LICENSE](LICENSE).
