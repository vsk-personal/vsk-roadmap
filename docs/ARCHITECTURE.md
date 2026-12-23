# Architecture

## System boundary

The application is a modular monolith. The React SPA is hosted independently from the Spring Boot REST API. Supabase Auth is the identity provider and Supabase PostgreSQL is the persistent data store.

```mermaid
flowchart TB
  subgraph Client
    UI[React SPA]
    Q[TanStack Query cache]
    AUTH[Supabase JS Auth]
    UI --> Q
    UI --> AUTH
  end
  subgraph API[Spring Boot modular monolith]
    SEC[Spring Security JWT filter chain]
    C[REST controllers]
    S[Application services]
    R[Spring Data repositories]
    SEC --> C --> S --> R
  end
  subgraph Supabase
    IDP[Auth / JWKS]
    DB[(PostgreSQL)]
  end
  Q -->|HTTPS + Bearer access token| SEC
  SEC -->|JWKS signature, issuer, expiry, audience| IDP
  R -->|JDBC / HikariCP| DB
```

## Request and ownership flow

1. The user signs in or signs up with Supabase Auth in the browser.
2. The frontend obtains the current signed access token from the Supabase session.
3. Each API call sends `Authorization: Bearer <access-token>`.
4. Spring Security validates the token signature using Supabase's JWKS endpoint, the issuer, standard time claims and the configured `authenticated` audience.
5. The API reads the Supabase user UUID from the validated JWT subject.
6. User progress and notes services always query by that server-derived user UUID. User IDs from request bodies are not accepted as proof of ownership.
7. The API writes via PostgreSQL JDBC. The database has RLS enabled and direct browser-role access revoked; backend ownership checks remain mandatory because the JDBC database role is privileged.

## Layering

`Controller → Service → Repository → Database`

- Controllers validate HTTP input and resolve the verified JWT principal.
- Services own business rules, progress calculations, notes ownership and user profile synchronization.
- Repositories use Spring Data JPA.
- DTOs separate HTTP contracts from persistence entities.
- Flyway owns application schema evolution and initial curriculum seeding.

## Progress flow

```mermaid
sequenceDiagram
  participant U as User
  participant F as React UI
  participant A as Spring API
  participant D as PostgreSQL
  U->>F: Toggle topic completion
  F->>A: PUT /progress/topics/{topicId}
  A->>A: Validate JWT and derive user UUID
  A->>D: Upsert (user_id, topic_id) status
  D-->>A: Persisted status
  A-->>F: Progress DTO
  F->>A: GET summary / roadmap
  A->>D: Aggregate user's progress
  D-->>A: Status rows
  A-->>F: Recomputed module, track and overall totals
```

Progress is not stored in browser local storage. Rows absent from `user_topic_progress` are treated as `NOT_STARTED`. A unique constraint on `(user_id, topic_id)` prevents duplicate rows.

## Notes and last-accessed state

Notes are unique per user/topic. All create/read/update/delete operations are scoped by the authenticated UUID. Opening a topic persists the last-accessed topic on the user's profile to drive the dashboard's Continue Learning card.
