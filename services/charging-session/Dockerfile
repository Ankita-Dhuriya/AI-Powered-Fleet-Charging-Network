FROM gradle:8.14.3-jdk21 AS build

WORKDIR /workspace

COPY settings.gradle.kts build.gradle.kts ./
COPY src ./src

RUN gradle --no-daemon clean bootJar

FROM eclipse-temurin:21-jre-alpine

RUN addgroup -S aifleet && \
    adduser -S -G aifleet aifleet

WORKDIR /app

COPY --from=build /workspace/build/libs/*.jar /app/charging-session.jar

RUN chown -R aifleet:aifleet /app

USER aifleet

EXPOSE 8084

ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75.0", "-XX:+ExitOnOutOfMemoryError", "-jar", "/app/charging-session.jar"]