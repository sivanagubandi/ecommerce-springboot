# Building the application

Use JDK 11 and an installed Maven 3.9.x. The checked-in Maven wrapper is incomplete; use `mvn` rather than `./mvnw` until it is regenerated.

```sh
mvn clean package -DskipTests
jar tf target/JtSpringProject-0.0.1-SNAPSHOT.war
```

Verify that `views/index.jsp` and `views/userLogin.jsp` are present in the WAR. This packaging check skips tests, not test compilation. For full verification, configure a reachable MySQL database matching application.properties and run `mvn clean verify`.

Run the executable WAR with `java -jar target/JtSpringProject-0.0.1-SNAPSHOT.war`. Cloud database configuration is environment-driven; security hardening remains a follow-up task. Do not expose the application publicly before those fixes.

## Database setup

Create an empty MySQL 8 database named ecommjava (or use the database provisioned by your host). Set these environment variables in your shell, IDE or hosting service before running the application or integration tests:

| Variable | Default / requirement |
| --- | --- |
| DB_URL | jdbc:mysql://localhost:3306/ecommjava |
| DB_USERNAME | root (local only; use a dedicated account in cloud) |
| DB_PASSWORD | Required; never commit credentials |
| PORT | 8080 |
| DB_POOL_MAX_SIZE | 5 |
| DB_POOL_MIN_IDLE | 1 |
| DB_POOL_CONNECTION_TIMEOUT | 30000 milliseconds |
| HIBERNATE_DDL_AUTO | update (development; prefer validate with managed migrations in production) |

Use a JDBC URL with the TLS options required by your database provider. The database must already exist. The SQL seed file is not automatically executed; do not import its insecure default accounts into a public deployment. Rotate any previously committed database credentials if real; removing them from this branch does not erase Git history.

## Account security

Register a new account with a unique username and a password of at least 12 characters and at most 72 UTF-8 bytes. To provision an administrator, a trusted database operator must explicitly promote a verified account to ROLE_ADMIN using the database administration interface. Never expose database administration publicly. Existing plaintext-password accounts are rejected; reset them securely or recreate demo accounts. Removing seed credentials does not remove existing database rows or Git history. Profile usernames are immutable; logout uses POST with CSRF protection. Security and runtime tests remain required before public deployment.

## Docker Compose (local development)

Install Docker Desktop with Compose v2. Copy .env.example to .env (PowerShell: Copy-Item .env.example .env). Fill both password fields with distinct strong passwords. Then run:

```sh
docker compose config --quiet
docker compose up --build -d
docker compose ps
docker compose logs -f app
```

Open http://localhost:8080/login (or APP_PORT). Register a new account; no default accounts are seeded. Stop with docker compose down; do not use down -v unless you intend to erase the database. MySQL initialization credentials apply only to a fresh volume; changing .env does not rotate existing database users. Compose binds the app to loopback and disables database TLS only for local development. For cloud deployment build the Dockerfile and supply PORT, DB_URL (provider-required TLS), DB_USERNAME and DB_PASSWORD externally. The Docker build skips test execution; full verification remains pending. Checkout is review-only and the cart is session-scoped.
