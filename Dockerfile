FROM node:26-slim AS frontend
WORKDIR /frontend
COPY frontend/package.json frontend/package-lock.json ./
RUN npm ci
COPY frontend/ ./
RUN npm run build

FROM eclipse-temurin:25-jdk AS backend
WORKDIR /app
COPY gradlew *.gradle.kts gradle.lockfile ./
COPY gradle/ gradle/
RUN ./gradlew --no-daemon --quiet dependencies > /dev/null
COPY src/ src/
COPY --from=frontend /frontend/dist/ src/main/resources/static/
RUN ./gradlew --no-daemon --quiet bootJar

FROM eclipse-temurin:25-jre
RUN useradd --system --uid 10001 app && install -d -o app /data/files
ENV FILES_PATH=/data/files
COPY --from=backend /app/build/libs/app.jar /app.jar
USER app
EXPOSE 8080
# The image has no curl, so bash asks for the health page itself.
HEALTHCHECK --interval=5s --timeout=5s --start-period=60s --retries=3 CMD ["bash", "-c", \
  "exec 3<>/dev/tcp/localhost/8080 && printf 'GET /actuator/health HTTP/1.0\\r\\n\\r\\n' >&3 && grep -q '\"status\":\"UP\"' <&3"]
ENTRYPOINT ["java", "-jar", "/app.jar"]
