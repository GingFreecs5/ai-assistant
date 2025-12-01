# Repository Guidelines

## Project Purpose
- Goal: AI assistant RAG multi-tenant SaaS backend on Spring Boot 3.5.x using Spring AI, pgvector-backed PostgreSQL, JWT security, file upload + text extraction, and OpenAI embeddings.
- Focus on tenant isolation (data + auth), reproducible vector pipelines, and traceable retrieval responses.

## Project Structure & Module Organization
- Spring Boot app lives in `src/main/java/ma/bros/askwassagi` with entrypoint `AiCustomerSupportApplication`.
- Config and static/templates assets sit under `src/main/resources` alongside `application.properties`.
- Tests mirror packages in `src/test/java/ma/bros/askwassagi`; add new suites next to the code they cover.
- Gradle wrapper files and settings (`build.gradle`, `settings.gradle`, `gradlew*`) are at the repo root.

## Build, Test, and Development Commands
- `./gradlew bootRun` (or `gradlew.bat bootRun` on Windows): start the app locally with the default profile.
- `./gradlew test`: run the JUnit 5 suite using the Spring Boot test starters.
- `./gradlew build`: compile, run tests, and produce the runnable jar in `build/libs`.
- `./gradlew clean`: drop build outputs if you hit stale-state issues.

## Coding Style & Naming Conventions
- Java 17 + Spring Boot 3.5.x; prefer 4-space indentation and Lombok for boilerplate where appropriate.
- Packages stay lowercase (`ma.bros.askwassagi.<feature>`); classes use PascalCase; methods and fields use camelCase.
- Keep controller/service/repository separation; co-locate DTOs and helpers within their feature package.
- Use Spring annotations for configuration; keep settings in `application.properties` or profile-specific overrides.

## Testing Guidelines
- Use JUnit 5 with Spring Boot test starters; default to `@SpringBootTest` unless a slice test is sufficient.
- Name test classes `*Tests` mirroring the class under test; method names should describe behavior (`does...`, `returns...`).
- Cover happy paths plus security and data edge cases; prefer mocks to hitting external services.

## Commit & Pull Request Guidelines
- No history yet; use Conventional Commits (`feat:`, `fix:`, `chore:`...) with short imperative messages.
- Keep changes small and reviewable; include or update tests with behavior changes.
- PRs should explain intent, key changes, how to run/verify, and link an issue/ticket when available; include screenshots for UI changes.

## Security & Configuration Tips
- Never commit secrets; use environment variables or local `application.properties` overrides.
- Prefer PostgreSQL credentials from env vars; document any defaults you change in PR notes.
- Require JWT for user/tenant scoped APIs; ensure PG roles/pgvector tables enforce tenant boundaries.
- When adding RAG features, document embedding models, chunking choices, and upsert paths into pgvector.
