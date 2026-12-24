# Live-Demo in einem einzigen Container: Quarkus liefert Webseite und API aus, MongoDB läuft daneben.
# Für die Entwicklung gibt es docker-compose.yml.

FROM node:22-alpine AS frontend
WORKDIR /app
COPY frontend/package.json frontend/package-lock.json ./
RUN npm ci --no-audit --no-fund
COPY frontend/ ./
RUN npm run build

FROM maven:3.9-eclipse-temurin-17 AS backend
WORKDIR /app
COPY pom.xml ./
COPY src ./src
COPY --from=frontend /app/dist ./src/main/resources/META-INF/resources
# Die Tests laufen in der CI, nicht bei jedem Deploy
RUN mvn -B -q package -DskipTests

FROM eclipse-temurin:17-jre AS java

FROM mongo:7
COPY --from=java /opt/java/openjdk /opt/java
COPY --from=backend /app/target/quarkus-app /app
COPY demo/start.sh /start.sh
ENV SAMPLE_MOVIES=true
USER mongodb
EXPOSE 8081
ENTRYPOINT ["bash", "/start.sh"]
