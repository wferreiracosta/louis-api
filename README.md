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

## Environment Variables

At startup, the API reads database credentials from AWS Secrets Manager. The defaults in [application.properties](src/main/resources/application.properties) target a developer machine running Ministack on port 9090. The names below match [AwsProperties](src/main/java/br/com/wferreiracosta/louis/configs/properties/AwsProperties.java).

| Variable | Required override | Local default | Purpose |
|---|---|---|---|
| `SPRING_PROFILES_ACTIVE` | Optional | `lcl` with the default Maven build | Selects the runtime profile (`lcl`, `qa` or `prd`). |
| `AWS_REGION` | Optional | `us-east-1` | Binds to the region property. The Secrets Manager client currently uses a fixed `us-east-1` region. |
| `AWS_SECRETS_MANAGER_NAME` | For a different secret | `secret-rds-postgres-louis-use1-lcl` | Identifies the database secret. |
| `AWS_URL` | For containers or AWS | `http://localhost:9090` | Use `http://ministack:4566` inside the Compose network. Set an empty value for AWS. |
| `AWS_ACCESS_KEYID` | Optional | `access_key_id` | Static access key ID for the custom endpoint. |
| `AWS_SECRET_ACCESS_KEYID` | Optional | `access_key_id` | Static secret key for the custom endpoint. |

The [client configuration](src/main/java/br/com/wferreiracosta/louis/configs/SecretsManagerConfig.java) uses a custom endpoint only when the URL and both static values are nonempty. For AWS, explicitly set `AWS_URL=` and supply the deployed secret name. The SDK then uses its default credential chain, including IAM roles, shared profiles and the standard SDK variables `AWS_ACCESS_KEY_ID` and `AWS_SECRET_ACCESS_KEY`. Changing the Spring profile alone keeps the local URL.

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

## Getting Started

1. **Clone the Repository**:
    ```bash
    git clone https://github.com/wferreiracosta/louis-api.git
    ```

2. **Build and Run with Docker**:
    ```bash
    docker-compose up --build
    ```

3. **Initialize AWS resources in the Ministack container**:

    Enter the running Ministack container:
    ```bash
    docker exec -it louis-api-ministack sh
    ```

    Then run the initialization script:
    ```bash
    sh /etc/ministack/init/ready.d/init-aws.sh
    ```

    Or run it directly in a single command:
    ```bash
    docker exec -it louis-api-ministack sh /etc/ministack/init/ready.d/init-aws.sh
    ```

4. **Access the API**:
   ```
   http://localhost:8080/swagger-ui/index.html
   ```
