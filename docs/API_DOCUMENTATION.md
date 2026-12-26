# REST API

Base URL: `https://<render-service>/api/v1`

All `/api/v1/**` endpoints require a valid Supabase access token in the `Authorization: Bearer ...` header. The JWT subject is the user ID; the API does not accept a client-provided user ID for ownership decisions.

## Users
| Method | Path | Purpose |
|---|---|---|
| GET | `/users/me` | Get or initialize the current profile |
| PUT | `/users/me` | Update display name |

## Roadmaps
| Method | Path | Purpose |
|---|---|---|
| GET | `/roadmaps` | List tracks with progress totals |
| GET | `/roadmaps/{slug}` | Get one track, modules and topics |
| GET | `/roadmaps/{slug}/modules` | List modules and topics for a track |
| GET | `/modules/{moduleId}` | Get one module and its topics |
| GET | `/modules/{moduleId}/topics` | List module topics |
| GET | `/topics` | List topics |
| GET | `/topics/{topicId}` | Get topic details and record last accessed topic |
| GET | `/topics/search?keyword=...&status=...` | Search topic title/description/module |

## Progress
| Method | Path | Purpose |
|---|---|---|
| GET | `/progress/summary` | Overall and per-track totals plus recent activity |
| GET | `/progress/analysis/topics` | All topics with the linked learner's current status and saved progress dates |
| GET | `/progress/tracks/{trackId}` | Progress summary for one track |
| GET | `/progress/modules/{moduleId}` | Module counts and topics |
| GET | `/progress/topics/{topicId}` | Topic details including status |
| PUT | `/progress/topics/{topicId}` | Set topic status |

Example body for the progress update:

```json
{ "status": "COMPLETED" }
```

Allowed status values: `NOT_STARTED`, `IN_PROGRESS`, `COMPLETED`.

## Notes
| Method | Path | Purpose |
|---|---|---|
| GET | `/topics/{topicId}/notes` | Get the current user's note or 204 if absent |
| POST | `/topics/{topicId}/notes` | Create/update the current user's note |
| PUT | `/notes/{noteId}` | Update a note owned by the current user |
| DELETE | `/notes/{noteId}` | Delete a note owned by the current user |
| GET | `/notes` | List the current user's notes |

Example body:

```json
{ "content": "My notes for this topic..." }
```

## Health
- `GET /actuator/health`
- `GET /actuator/health/readiness`

Health endpoints are public; all application API endpoints require authentication. Request validation errors return a structured error payload. Missing resources return HTTP 404; invalid status/body values return HTTP 400.
