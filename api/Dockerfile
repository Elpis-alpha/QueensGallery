# Queensgallery API. Built on the VPS by docker compose (see docs/DEPLOYMENT.md).

# --- build: compile the Spring Boot jar ---
FROM eclipse-temurin:21-jdk AS build
WORKDIR /src
# Dependencies first, so code changes don't re-download them.
COPY gradlew settings.gradle.kts build.gradle.kts ./
COPY gradle gradle
RUN sh ./gradlew --no-daemon --quiet dependencies > /dev/null
COPY src src
# gradlew isn't executable in git, hence sh. Tests run in development, not here.
RUN sh ./gradlew --no-daemon --quiet bootJar -x test \
 && find build/libs -name '*.jar' ! -name '*-plain.jar' -exec cp {} /app.jar \;

# --- run: a small JRE image, as a non-root user ---
FROM eclipse-temurin:21-jre-alpine
RUN addgroup -S app && adduser -S app -G app
WORKDIR /app
COPY --from=build /app.jar app.jar
USER app
# The heap follows the container's memory limit (mem_limit in docker-compose.yml).
ENV JAVA_TOOL_OPTIONS="-XX:MaxRAMPercentage=70 -XX:+ExitOnOutOfMemoryError -Duser.timezone=Africa/Lagos"
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
