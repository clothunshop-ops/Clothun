# Internal Dispatch Register

Needs Java 17+, Maven and PostgreSQL.

1. Create the database:  `psql -U postgres -c "CREATE DATABASE dispatchdb;"`
2. Set credentials if they are not postgres/postgres: `DB_USERNAME`, `DB_PASSWORD`
3. Run: `mvn spring-boot:run`
4. Open http://localhost:8080

The table is created automatically on first start.
This app has no login; keep it on your own machine, as it holds driver details.
