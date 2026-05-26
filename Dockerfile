# =========================================================================
# Stage 1: Build Phase
# =========================================================================
FROM maven:3.8.5-openjdk-17-slim AS build
WORKDIR /app

# Copy the project configuration files
COPY pom.xml .

# Download and cache dependencies to optimize build times
RUN mvn dependency:go-offline -B

# Copy the complete source directory
COPY src ./src

# Compile and package the executable JAR file (skipping tests during build)
RUN mvn clean package -DskipTests -B

# =========================================================================
# Stage 2: Production Runtime Phase
# =========================================================================
FROM eclipse-temurin:17-jre-alpine
WORKDIR /app

# Add a non-root system user for security purposes
RUN addgroup -S appgroup && adduser -S appuser -G appgroup
USER appuser

# Copy the packaged executable JAR from the build stage
COPY --from=build /app/target/airline-management-system-0.0.1-SNAPSHOT.jar app.jar

# Document that the service listens on port 8080 (standard Spring Boot)
EXPOSE 8080

# Configure execution parameters
ENTRYPOINT ["java", "-jar", "app.jar"]
