# ==============================================================================
# STAGE 1: Build Application
# ==============================================================================
FROM maven:3.9.6-eclipse-temurin-21-alpine AS builder

WORKDIR /build

# Cache Maven dependencies by leveraging Docker layer caching
COPY pom.xml .
RUN mvn dependency:go-offline -B

# Copy source files and build
COPY src ./src
RUN mvn package -DskipTests -B

# ==============================================================================
# STAGE 2: Hardened Production Runtime
# ==============================================================================
FROM eclipse-temurin:21-jre-alpine AS runner

# Principal Security Practice: Install tini for Zombie Process Reaping and Signal Forwarding
# Also install curl for health checks (wget can be a fallback but curl is more flexible)
RUN apk add --no-cache tini curl

# Create a system user and group with specific UID/GID to run our application
# Principle: Least Privilege - never run process as root inside a container.
RUN addgroup -S appgroup -g 10001 && \
    adduser -S appuser -u 10001 -G appgroup

WORKDIR /app

# Copy the built fat JAR from build stage
COPY --from=builder --chown=appuser:appgroup /build/target/*.jar app.jar

# Principle: Create standard non-root tmp dir for Tomcat and ensure ownership
RUN mkdir -p /tmp && chown -R appuser:appgroup /tmp /app

# Switch context to the non-root user
USER appuser

# Expose standard application port
EXPOSE 8080

# Environment variables with sensible, secure production defaults
ENV JAVA_OPTS="-XX:MaxRAMPercentage=75.0 -XX:InitialRAMPercentage=50.0 -XX:+UseG1GC -XX:+ExitOnOutOfMemoryError" \
    SERVER_PORT="8080"

# Liveness/Readiness healthcheck using Spring Boot Actuator
HEALTHCHECK --interval=30s --timeout=5s --start-period=30s --retries=3 \
  CMD curl -f http://localhost:8080/actuator/health || exit 1

# Principle: Use tini as init process to correctly handle SIGTERM (for graceful shutdown) and reap child processes
ENTRYPOINT ["/sbin/tini", "--"]

# Execute application
CMD ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]
