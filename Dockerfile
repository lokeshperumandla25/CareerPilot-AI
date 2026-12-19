# Stage 1: Build Spring Boot application
FROM maven:3.9-eclipse-temurin-21 AS build

WORKDIR /app

COPY pom.xml .
COPY src ./src

RUN mvn -B -DskipTests package

# Stage 2: Run application
FROM eclipse-temurin:21-jre

WORKDIR /app

RUN groupadd --system app && \
    useradd --system --gid app --create-home app && \
    mkdir -p /app/uploads && \
    chown -R app:app /app

COPY --from=build --chown=app:app \
    /app/target/ai-resume-builder-1.0.0.jar \
    /app/app.jar

USER app

EXPOSE 8080

ENTRYPOINT ["java", "-Xms128m", "-Xmx256m", "-XX:MaxMetaspaceSize=128m", "-jar", "/app/app.jar"]
