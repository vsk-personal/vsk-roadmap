# Database

## Entity relationship

```mermaid
erDiagram
  ROADMAP_TRACKS ||--o{ ROADMAP_MODULES : contains
  ROADMAP_MODULES ||--o{ ROADMAP_TOPICS : contains
  ROADMAP_TOPICS ||--o{ USER_TOPIC_PROGRESS : tracks
  ROADMAP_TOPICS ||--o{ USER_TOPIC_NOTES : documents
  USER_PROFILES ||--o{ USER_TOPIC_PROGRESS : owns
  USER_PROFILES ||--o{ USER_TOPIC_NOTES : owns
  USER_PROFILES }o--o| ROADMAP_TOPICS : last_accessed

  ROADMAP_TRACKS {
    uuid id PK
    text name
    text slug UK
    int display_order
  }
  ROADMAP_MODULES {
    uuid id PK
    uuid track_id FK
    text source
    int expected_topic_count
    int display_order
  }
  ROADMAP_TOPICS {
    uuid id PK
    uuid module_id FK
    text title
    text priority
    text difficulty
    boolean is_optional
    boolean is_legacy
    int display_order
  }
  USER_PROFILES {
    uuid id PK
    text email
    uuid last_accessed_topic_id FK
  }
  USER_TOPIC_PROGRESS {
    uuid id PK
    uuid user_id FK
    uuid topic_id FK
    text status
    timestamptz updated_at
  }
  USER_TOPIC_NOTES {
    uuid id PK
    uuid user_id FK
    uuid topic_id FK
    text content
    timestamptz updated_at
  }
```

## Important constraints

- `roadmap_tracks.slug` is unique.
- `(track_id, slug)` is unique for modules.
- `(module_id, slug)` is unique for topics.
- `user_topic_progress` has a unique `(user_id, topic_id)` key and status check.
- `user_topic_notes` has a unique `(user_id, topic_id)` key.
- User-owned rows cascade when the corresponding profile/topic is removed.
- `last_accessed_topic_id` is set null if its topic is removed.

## RLS and authorization

RLS is enabled for every table in `public`. Direct `anon` and `authenticated` Data API table grants are revoked in the migration. Browser access to progress and notes is through the Spring API only.

The Render API's database role is privileged and can bypass RLS; therefore the backend must not depend on RLS to provide user isolation. It derives the user's UUID from the verified Supabase JWT subject and includes it in every user-owned repository query. Database privileges should be kept server-side and restricted to the minimum needed for migrations/runtime.

## Connection guidance

Use TLS. Confirm whether the Render runtime supports IPv4 connectivity to the Supabase direct database endpoint. When required, use the Supavisor **session-mode** connection for a JDBC application rather than assuming transaction pooling is compatible with connection/session behavior. Keep HikariCP sized conservatively; the default pool is five connections.
