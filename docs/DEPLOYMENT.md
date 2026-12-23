# Deployment guide

These templates do not contain production credentials. Deployment must be performed only after the repository and the intended provider projects have been connected.

## 1. Supabase

1. Create or select the intended project and organization.
2. Enable Supabase Auth and configure the intended sign-in methods and email-confirmation behavior.
3. Use the publishable key only in the Vite frontend.
4. Configure an asymmetric JWT signing key and confirm the issuer/JWKS URL in the Supabase project.
5. Apply `supabase/migrations/20261223000100_create_roadmap_schema.sql` and then `20261223000200_seed_complete_curriculum.sql`, or let Flyway apply the matching backend migrations.
6. Verify the seeded counts: 4 tracks, 45 modules and 681 topics (680 from the supplied topic lists plus one added EKS/Kubernetes awareness topic).
7. Verify RLS is enabled and browser roles do not have direct table grants.
8. Create a least-privilege database login for the application where possible; store its connection details only in Render.

Supabase database URLs vary by project and network. Check IPv4/IPv6 connectivity from the Render region before choosing direct connectivity. If using Supavisor, select session mode for the JDBC service where persistent session/prepared-statement behavior is needed.

## 2. Render backend

Create a Docker web service from the repository Blueprint. The Blueprint sets `rootDir: backend`, `dockerContext: .` and `dockerfilePath: ./Dockerfile`, meaning paths are relative to the backend directory. Configure:

- `SPRING_PROFILES_ACTIVE=prod`
- `SUPABASE_DB_URL`
- `SUPABASE_DB_USERNAME`
- `SUPABASE_DB_PASSWORD`
- `SUPABASE_JWT_ISSUER`
- `SUPABASE_JWKS_URI`
- `FRONTEND_ORIGIN` (exact deployed Vercel origin)
- `SUPABASE_JWT_AUDIENCE=authenticated` (optional; this is the default)

Set the health check to `/actuator/health`. Render supplies `PORT`; the application binds to `0.0.0.0`. The free plan may spin down while idle; expect a cold start after inactivity. Do not upgrade to a paid plan without reviewing and approving the cost.

## 3. Vercel frontend

Create/link a Vercel project with `frontend` as the Root Directory, Framework Preset Vite, build command `npm run build`, output directory `dist`, and install command `npm install`.

Set these environment variables for Production and Preview as appropriate:

- `VITE_API_BASE_URL=https://<render-service>.onrender.com/api/v1`
- `VITE_SUPABASE_URL=https://<project-ref>.supabase.co`
- `VITE_SUPABASE_PUBLISHABLE_KEY=<publishable-key>`

The `frontend/vercel.json` rewrite supports client-side React routes after refresh.

Only attach `vsk-roadmap.vercel.app` after confirming that the domain/project is owned by the intended account and that the existing production website can be safely replaced.

## 4. Verification checklist

- [ ] Supabase migrations applied and topic counts verified.
- [ ] RLS enabled and direct browser table access denied.
- [ ] Supabase Auth sign-up/login succeeds.
- [ ] Render health and readiness endpoints return healthy.
- [ ] Render connects to Supabase PostgreSQL over TLS.
- [ ] API rejects invalid/expired JWTs and wrong issuer/audience.
- [ ] CORS permits only the production Vercel origin and approved local origin.
- [ ] A topic update persists after refresh and a second device session.
- [ ] User A cannot fetch/update User B progress or notes.
- [ ] Notes CRUD succeeds.
- [ ] Vercel production build succeeds.
- [ ] Vercel frontend can call Render API over HTTPS.
- [ ] Nested SPA routes survive browser refresh.
- [ ] Production smoke tests are completed with actual URLs.
