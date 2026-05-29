# syntax=docker/dockerfile:1

# Stage 1 — build the Spring Boot bootable jar
FROM gradle:8-jdk21 AS build
WORKDIR /app
COPY . .
RUN gradle bootJar --no-daemon \
    && cp build/libs/*-SNAPSHOT.jar /app/app.jar

# Stage 2 — minimal runtime (JRE only)
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY --from=build /app/app.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
