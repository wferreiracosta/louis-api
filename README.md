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
