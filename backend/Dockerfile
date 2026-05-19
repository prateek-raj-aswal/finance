# =============================================================
# Stage 1 — Build
# =============================================================
FROM gradle:8.7-jdk21 AS builder

WORKDIR /app

# Copy dependency manifests first for layer caching
COPY build.gradle settings.gradle ./
COPY gradle/ gradle/

# Download dependencies before copying full source (cache layer)
RUN gradle dependencies --no-daemon --quiet

# Copy full source and build the fat JAR
COPY src/ src/
RUN gradle bootJar --no-daemon -x test

# =============================================================
# Stage 2 — Runtime
# =============================================================
FROM eclipse-temurin:21.0.3_9-jre-alpine AS runtime

# Create non-root user and group
RUN addgroup -S appgroup && adduser -S appuser -G appgroup

WORKDIR /app

# Copy the fat JAR from the builder stage
COPY --from=builder /app/build/libs/*.jar app.jar

# Fix ownership
RUN chown appuser:appgroup app.jar

USER appuser

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]
