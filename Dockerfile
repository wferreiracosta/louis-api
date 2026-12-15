FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /workspace

COPY pom.xml ./
RUN mvn -B -ntp dependency:go-offline

COPY src/ src/
RUN mvn -B -ntp package -DskipTests

FROM eclipse-temurin:17-jre-jammy
WORKDIR /app

RUN curl --version && addgroup --system louis && adduser --system --ingroup louis louis
COPY --from=build /workspace/target/*.jar app.jar
USER louis
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
