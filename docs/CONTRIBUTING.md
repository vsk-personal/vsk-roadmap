# Contributing

1. Create a feature branch from `main`.
2. Keep controllers thin; add business logic to services and data access to repositories.
3. Add validation and tests for new API behavior.
4. Keep SQL changes in a new Flyway migration and a matching Supabase migration when required.
5. Never commit `.env`, database credentials, JWT signing secrets or service-role keys.
6. Run frontend tests/build and backend Maven tests before opening a pull request.
7. Preserve the original supplied curriculum order and source attribution.
