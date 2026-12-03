
# ==========================================
# Stage 1: Build application with Maven
# ==========================================

FROM maven:3.10.2-eclipse-temurin-25 AS build

WORKDIR /app

COPY pom.xml .

COPY src ./src

RUN mvn -B -DskipTests package

# ==========================================
# Stage 2: Production runtime
# ==========================================

FROM eclipse-temurin:25-jre-jammy

WORKDIR /app

COPY --from=build /app/target/ecom-0.0.1-SNAPSHOT.jar app.jar

ENV SPRING_PROFILES_ACTIVE=prod
ENV PORT=10000

EXPOSE 10000

ENTRYPOINT ["sh", "-c", "java -Dserver.port=${PORT} -jar app.jar"]
