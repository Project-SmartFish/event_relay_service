# syntax=docker/dockerfile:1.7

FROM maven:3.9.9-eclipse-temurin-21 AS build

WORKDIR /workspace

COPY pom.xml ./

RUN --mount=type=cache,target=/root/.m2 \
    mvn -B -q dependency:go-offline

COPY src ./src

RUN --mount=type=cache,target=/root/.m2 \
    mvn -B -q clean package -DskipTests


FROM eclipse-temurin:21-jre-jammy AS runtime

ENV TZ=UTC \
    LANG=C.UTF-8 \
    LC_ALL=C.UTF-8 \
    JAVA_TOOL_OPTIONS="-XX:InitialRAMPercentage=25.0 -XX:MaxRAMPercentage=75.0"

WORKDIR /app

RUN apt-get update \
    && apt-get install -y --no-install-recommends curl tzdata \
    && rm -rf /var/lib/apt/lists/* \
    && groupadd --system spring \
    && useradd \
        --system \
        --gid spring \
        --home-dir /app \
        --shell /usr/sbin/nologin \
        spring

COPY --from=build \
    --chown=spring:spring \
    /workspace/target/*.jar \
    app.jar

USER spring

EXPOSE 8082

HEALTHCHECK \
    --interval=30s \
    --timeout=5s \
    --start-period=30s \
    --retries=5 \
    CMD curl -fsS http://127.0.0.1:8082/actuator/health || exit 1

ENTRYPOINT ["java", "-jar", "app.jar"]