# Stage 1: Build the Spring Boot application
FROM maven:3.9-eclipse-temurin-26 AS build

WORKDIR /app

# Copy Maven configuration and source code
COPY pom.xml .
COPY src ./src

# Build the executable Spring Boot JAR
RUN mvn -B -DskipTests clean package \
    && JAR_FILE=$(find target -maxdepth 1 -type f -name "*.jar" ! -name "*.jar.original" | head -n 1) \
    && test -n "$JAR_FILE" \
    && cp "$JAR_FILE" /app/app.jar


# Stage 2: Run the application
FROM eclipse-temurin:26-jre

WORKDIR /app

COPY --from=build /app/app.jar app.jar

# Spring Boot application port
EXPOSE 8080

# Activate application-prod.properties
ENV SPRING_PROFILES_ACTIVE=prod

ENTRYPOINT ["java", "-jar", "app.jar"]