# Multi-stage build for Java Spring Boot application
FROM eclipse-temurin:21-jdk-jammy as builder

WORKDIR /app

# Copy Maven files
COPY pom.xml mvnw ./
COPY .mvn .mvn

# Download dependencies (this layer will be cached if pom.xml doesn't change)
RUN ./mvnw dependency:go-offline -B

# Copy source code
COPY src ./src

# Build the application
RUN ./mvnw clean package -DskipTests

# Production stage
FROM eclipse-temurin:21-jre-jammy

WORKDIR /app

# Create non-root user for security
RUN groupadd -r loanuser && useradd -r -g loanuser loanuser

# Copy the jar file from builder stage
COPY --from=builder /app/target/*.jar app.jar

# Create directories for uploads and logs
RUN mkdir -p uploads logs && chown -R loanuser:loanuser /app

# Switch to non-root user
USER loanuser

# Health check
HEALTHCHECK --interval=30s --timeout=3s --start-period=60s --retries=3 \
  CMD curl -f http://localhost:9090/actuator/health || exit 1

# Port expose karo (jo aapka Spring Boot app use karta hai)
EXPOSE 9090

# Container start hone par ye command chalegi
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
