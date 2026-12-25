# 1. On fabrique le site Angular
FROM node:22 AS frontend
WORKDIR /app
COPY frontend/package.json frontend/package-lock.json ./
RUN npm ci
COPY frontend/ ./
RUN npm run build

# 2. On fabrique le backend, avec le site dedans
FROM maven:3.9-eclipse-temurin-21 AS backend
WORKDIR /app
COPY backend/ ./
COPY --from=frontend /app/dist/frontend/browser ./src/main/resources/static
RUN mvn --batch-mode package -DskipTests

# 3. On garde seulement le nécessaire
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=backend /app/target/backend-0.0.1-SNAPSHOT.jar app.jar
USER 1000
ENTRYPOINT ["java", "-XX:+UseSerialGC", "-XX:MaxRAMPercentage=50", "-jar", "app.jar"]