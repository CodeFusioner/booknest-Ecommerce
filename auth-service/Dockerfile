# =============================================================
# Dockerfile - Spring Boot Microservice
# =============================================================
#
# Multi-stage build:
# Stage 1 (builder): Compile the Java code using Maven
# Stage 2 (runtime): Run only the compiled JAR (smaller image)
#
# This keeps the final Docker image small (~200MB vs ~600MB)
# =============================================================

# ── Stage 1: Build ────────────────────────────────────────────
FROM maven:3.9.6-eclipse-temurin-17 AS builder

# Set working directory inside the container
WORKDIR /app

# Copy pom.xml first (Docker caches this layer if pom doesn't change)
# This means dependencies are only re-downloaded when pom.xml changes
COPY pom.xml .
RUN mvn dependency:go-offline -B

# Copy source code
COPY src ./src

# Build the JAR, skipping tests for faster builds
RUN mvn package -DskipTests -B

# ── Stage 2: Runtime ──────────────────────────────────────────
# Use a smaller JRE image (not full JDK) for running
FROM eclipse-temurin:17-jre-jammy

WORKDIR /app

# Copy only the compiled JAR from the build stage
COPY --from=builder /app/target/*.jar app.jar

# Expose the service port (overridden by docker-compose environment)
EXPOSE 8080

# Start the Spring Boot app
# spring.profiles.active=docker can be used for docker-specific config
ENTRYPOINT ["java", "-jar", "app.jar", "--spring.profiles.active=docker"]
