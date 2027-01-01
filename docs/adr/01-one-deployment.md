# ADR 01 · One deployment

One Spring Boot process and PostgreSQL instance. Give each module its own Java package, migrations, tables and public API. Separate Gradle projects where that improves build isolation. Keep domain types internal. Use synchronous facades for commands that must complete in one transaction. Use durable events for secondary effects such as summaries, with a unique event ID and idempotent handlers. Keep files on a mounted volume behind a storage interface. Back up files and database together.

Check ApplicationModules.of(Application.class).verify() in CI. Reject cycles, internal imports and direct queries against another module's tables. Use Testcontainers for PostgreSQL, JUnit for domain tests and Playwright for workflow checks. A small shared kernel holds IDs, clock abstractions and event envelopes. Each module owns its own validation rules. Cross-module activity summaries are projections that can be rebuilt and filtered by the current permissions.
