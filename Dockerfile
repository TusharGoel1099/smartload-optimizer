# ─────────────────────────────────────────────
# Stage 1: Build — Maven + JDK 17
# ─────────────────────────────────────────────
FROM maven:3.9.6-eclipse-temurin-17 AS builder

WORKDIR /app

# Copy pom first — lets Docker cache the dependency layer
# Only re-downloads dependencies when pom.xml changes
COPY pom.xml .
RUN mvn dependency:go-offline -q

# Copy source and build the fat JAR (skip tests for faster image build)
COPY src ./src
RUN mvn clean package -DskipTests -q

# ─────────────────────────────────────────────
# Stage 2: Runtime — slim JRE 17 only
# ─────────────────────────────────────────────
FROM eclipse-temurin:17-jre-jammy

WORKDIR /app

# Create a non-root user for security best practice
RUN groupadd -r smartload && useradd -r -g smartload smartload
# Copy only the fat JAR from the builder stage
COPY --from=builder /app/target/smartload-optimizer-1.0.0.jar app.jar

# Set ownership
RUN chown smartload:smartload app.jar

USER smartload

# Port the service listens on
EXPOSE 9000

# JVM tuning for containers:
#   -XX:+UseContainerSupport         → respect Docker memory limits
#   -XX:MaxRAMPercentage=75.0        → use 75% of container RAM for heap
#   -XX:+UseG1GC                     → G1 GC, good for low-latency workloads
ENTRYPOINT ["java", \
  "-XX:+UseContainerSupport", \
  "-XX:MaxRAMPercentage=75.0", \
  "-XX:+UseG1GC", \
  "-jar", "app.jar"]
