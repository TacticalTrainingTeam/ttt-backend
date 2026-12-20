FROM maven:3.10-eclipse-temurin-25 AS builder
WORKDIR /workspace
COPY pom.xml ./pom.xml
COPY src ./src
RUN mvn -B package -DskipTests

FROM eclipse-temurin:25
WORKDIR /app
COPY --from=builder --chown=10001:10001 /workspace/target/backend-*.jar /app/app.jar
USER 10001:10001
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/app.jar"]