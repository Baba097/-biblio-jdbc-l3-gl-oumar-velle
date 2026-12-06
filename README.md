### Database setup

The application connects to the PostgreSQL service in `docker-compose.yml` at
`localhost:5434/biblio` by default. Set `POSTGRES_USER` and `POSTGRES_PASSWORD`
to the database's actual credentials in both Docker Compose and the application
environment. For example, copy `.env.example` to `.env`, choose your own
credentials, and start the database with `docker compose up -d`. Compose reads
`.env` automatically, but Java does not: set the same two variables in your
shell or IntelliJ run configuration before starting `ConnectionTest`. Do not commit `.env`.

For a different server, set `DB_URL` to its JDBC URL. `db.properties` is not
read by the application.

An authentication error means the server rejected the supplied credentials.
PostgreSQL's Docker image applies `POSTGRES_USER` and `POSTGRES_PASSWORD` only
when initializing an empty data volume. Changing `.env` later does not change an
existing database user or password; use the existing credentials or have a
database administrator update them. Preserve your volume if it contains data.