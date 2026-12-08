# =============================================================================
# RaceManager API — imagen reproducible (Java 21).
# Construir desde la RAÍZ del repositorio para incluir database/ (esquema y datos DEMO
# que el inicializador opcional copia al jar):
#   docker build -f backend/Dockerfile -t racemanager-api .
# =============================================================================
FROM eclipse-temurin:21-jdk AS build
WORKDIR /app
COPY backend/ backend/
COPY database/ database/
WORKDIR /app/backend
RUN chmod +x gradlew \
 && ./gradlew bootJar --no-daemon -x test \
 && find build/libs -name '*.jar' ! -name '*-plain.jar' -exec cp {} /app/app.jar \;

FROM eclipse-temurin:21-jre
WORKDIR /app
RUN useradd --system --uid 10001 racemanager
COPY --from=build /app/app.jar app.jar
USER racemanager
# La plataforma define PORT (server.port=${PORT:8080})
EXPOSE 8080
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75", "-jar", "/app/app.jar"]
