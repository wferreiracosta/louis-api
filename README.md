# louis-api

> _The project name pays tribute to the character Louis Litt from the television series [Suits](https://en.wikipedia.org/wiki/Suits_(American_TV_series))._

## About

This project is an API for a simple banking correspondent, handling the registration of users and retailers, as well as processing transactions.

👥 *User & Retailer Registration*: Our API simplifies the process, making user and retailer registration a breeze. Seamlessly connect with the banking ecosystem!

💸 *Transaction Processing*: Witness the power of efficient transaction processing. This API is designed to enhance the banking experience for users and retailers.

🌐 **Cutting-Edge Technology in Action!**: This project is powered by leading-edge technologies such as Java, Docker, TDD (Test-Driven Development), Spring Boot, and Postgresql. Every line of code reflects technical excellence to create a robust and innovative banking solution.

🚀 *Java and Spring Boot*: The solid foundation of this project is built with Java and Spring Boot, ensuring efficiency, scalability, and security.

🐳 *Docker*: Efficient implementation in Docker containers provides portability and rapid deployment, enhancing development agility.

🧪 **TDD (Test-Driven Development)**: Prioritizing quality from the outset, we've adopted TDD to ensure system stability and a seamless experience for users.

🔍 *PostgreSQL*: The strategic choice of Postgresql ensures data integrity, enabling reliable management of sensitive information.

📋 *OpenSpec with Antigravity & Codex*: The project utilizes the **OpenSpec** framework for spec-driven development, proposal planning, and requirements traceability, integrated into AI-assisted workflows using **Antigravity** and **Codex**.

## Tech Stack

| Technology | Version | Role |
|---|---|---|
| Java | 17 | Application runtime |
| Maven | 3.9 in Docker | Build and test automation |
| Spring Boot | 3.5.16 | Application configuration and startup |
| Spring Web MVC | Boot-managed | REST endpoints |
| Spring Security | Boot-managed | Request security and BCrypt password hashing |
| Spring Security OAuth2 Resource Server | Boot-managed | Validates HS256-signed JWTs on protected routes |
| Spring Boot Actuator | Boot-managed | Reports application and database health at `/actuator/health` |
| Spring Validation | Boot-managed | Request validation |
| Spring Data JPA | Boot-managed | Entity mapping and repositories |
| PostgreSQL | `latest` in Compose | Stores users, wallets and transactions |
| Flyway | Boot-managed | Database schema migrations |
| AWS Secrets Manager | AWS SDK for Java 2.20.140 | Supplies database credentials at startup |
| Ministack | `latest` in Compose | Emulates AWS Secrets Manager locally |
| Docker | Unpinned | Runs containers |
| Docker Compose | Unpinned | Starts and connects local services |
| springdoc-openapi | 2.8.17 | Generates the OpenAPI specification and serves Swagger UI |
| Lombok | Boot-managed | Generates Java boilerplate at compile time |
| Spring Boot Test and H2 | Boot-managed | Test infrastructure and in-memory database |

Boot-managed versions come from the Spring Boot parent in [pom.xml](pom.xml). For local development, the database secret must exist in Ministack before the API starts. See the [initialization script](aws/init-aws.sh).

## Spec-Driven Development (OpenSpec)

This project adopts the [OpenSpec](openspec/) framework for requirements management, technical design proposals, and change tracking in collaboration with **Antigravity** and **Codex**:

- **Specifications**: Core requirements and capabilities are version-controlled in [`openspec/specs/`](openspec/specs/).
- **Change Proposals**: Planning artifacts, delta specifications, and task breakdowns are managed under [`openspec/changes/`](openspec/changes/).

## Environment Variables

At startup, the API reads database credentials from AWS Secrets Manager. The defaults in [application-lcl.properties](src/main/resources/application-lcl.properties) target a developer machine running Ministack on port 9090. The names below match [AwsProperties](src/main/java/br/com/wferreiracosta/louis/configs/properties/AwsProperties.java).

| Variable | Required override | Local default | Purpose |
|---|---|---|---|
| `SPRING_PROFILES_ACTIVE` | Optional | `lcl` with the default Maven build | Selects the runtime profile (`lcl`, `qa` or `prd`). |
| `AWS_REGION` | Required in qa and prd | `us-east-1` | Selects the Secrets Manager region. |
| `AWS_SECRETS_MANAGER_NAME` | Required in qa and prd | `secret-rds-postgres-louis-use1-lcl` | Identifies the database secret. |
| `AWS_URL` | Local containers only | `http://localhost:9090` | Use `http://ministack:4566` inside the Compose network. |
| `AWS_ACCESS_KEYID` | Optional | `access_key_id` | Static access key ID for the custom endpoint. |
| `AWS_SECRET_ACCESS_KEYID` | Optional | `access_key_id` | Static secret key for the custom endpoint. |

Only the standalone `lcl` profile uses the simulator and static keys. Remote profiles use the AWS SDK default credential chain.

With JWT authentication enabled, supply `JWT_SECRET` as a Base64-encoded key containing at least 32 random bytes. Generate a local key with `openssl rand -base64 32` and store it privately.

### Local .env example for an API running on the host

```env
SPRING_PROFILES_ACTIVE=lcl
AWS_REGION=us-east-1
AWS_SECRETS_MANAGER_NAME=secret-rds-postgres-louis-use1-lcl
AWS_URL=http://localhost:9090
AWS_ACCESS_KEYID=access_key_id
AWS_SECRET_ACCESS_KEYID=secret_access_key
```

Export the values in your shell or load them through your IDE before starting the JVM. Spring Boot does not automatically read `.env`. Git ignores `.env`. Keep real credentials and signing keys out of version control.

## Production and staging

Use [compose.prd.yaml](compose.prd.yaml) independently on a host where the container can access the workload IAM role. Set LOUIS_IMAGE to the approved image digest, export AWS_REGION and AWS_SECRETS_MANAGER_NAME, and inject JWT_SECRET through the deployment secret store. Use separate resources per environment. Omit static AWS keys, shared profiles and endpoint overrides. Grant the role secretsmanager:GetSecretValue on the intended secret and KMS decrypt if required.

Set PG_CA_FILE to the absolute path of the trusted PostgreSQL CA bundle, readable by the container user. The template mounts it read-only and passes sslrootcert and sslmode=verify-full through Hikari. Use the DNS name on the certificate. Test rejection of an untrusted CA and mismatched hostname before release.

    docker compose -f compose.prd.yaml config --quiet
    docker compose -f compose.prd.yaml up -d
    curl --fail http://127.0.0.1:8080/actuator/health/readiness

Keep rendered configuration private. Verify prd at startup, the regional GetSecretValue caller in CloudTrail and no outbound connections to loopback. SQL output, Swagger UI and OpenAPI are disabled in prd. In isolated staging, repeat with JWT_SECRET unset and with a nonexistent secret. Require failure without sensitive output. Record the image digest, exit codes and sanitized results before promotion.

## Upgrading an existing database from main

Fresh databases use Flyway V1–V3 automatically. For a non-empty database without Flyway history,
prd refuses automatic baseline. Before starting the new API:

1. Stop all writers and take a restorable backup. Compare the existing schema with
   [V1–V3](src/main/resources/db/migration). Resolve differences before baselining.
2. If missing, add the nullable credential marker with
   `ALTER TABLE users ADD COLUMN IF NOT EXISTS password_encoding VARCHAR(16);`.
   Confirm that unmarked credentials are legacy plaintext. Never rehash existing hashes.
3. Run `br.com.wferreiracosta.migration.PasswordMigrationMain` on the application classpath
   with the target environment's database configuration. Run `--check` first, resolve any
   invalid records, then run `--migrate` and repeat `--check`. Require successful exits and
   zero pending credentials before enabling login.
4. For an existing schema without history in prd, configure the Flyway CLI for the verified target schema with TLS and externally injected credentials. Confirm the version represented by the schema against the migrations. Run `flyway -baselineVersion="$VERIFIED_VERSION" baseline` only after approval, then inspect `flyway info` and verify the history row. Never assume version 3 or baseline an empty database.
5. Start the new API and verify readiness and login before restoring traffic.
   The old API cannot authenticate converted passwords. Restore the backup if rolling back
   before traffic resumes.

## Getting Started

1. **Clone the Repository**:
    ```bash
    git clone https://github.com/wferreiracosta/louis-api.git
    ```

2. **Start the local stack** from the repository directory:
    ```bash
    cd louis-api
    docker compose up --build
    ```

    Compose starts PostgreSQL and Ministack, creates separate database secrets for host and container connections, then starts the API. The local signing key is generated on each API startup unless you supply `JWT_SECRET`. Set it to a Base64 encoding of at least 32 random bytes to keep tokens valid across restarts.

3. **Open [Swagger UI](http://localhost:8080/swagger-ui/index.html)** once the API starts. To run the API from your IDE instead, start only the dependencies with `docker compose up -d postgres ministack` and wait for both services to become healthy.

4. **Stop the stack** with `docker compose down`. The PostgreSQL volume persists.

## Authenticate a request

With the stack running, register a user through `POST /users/common` or `POST /users/merchants` in Swagger UI. Send the registered email and password to `POST /auth/login`.

```http
POST /auth/login HTTP/1.1
Host: localhost:8080
Content-Type: application/json

{"email":"user@example.com","password":"<your password>"}
```

The response contains `token` and `expiresIn` (3600 seconds). Replace both placeholders below with the wallet ID from registration and the token from login.

```http
GET /wallets/<wallet-id> HTTP/1.1
Host: localhost:8080
Authorization: Bearer <token>
```

If the token expires, log in again. A missing or invalid token returns `401 Unauthorized`. Requesting another user's wallet with a valid token returns `403 Forbidden`.
