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
