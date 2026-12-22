# TODO: Generate the complete Dockerfile.

FROM gradle:8.14.3-jdk21 AS build

WORKDIR /workspace

COPY settings.gradle.kts build.gradle.kts ./
COPY src ./src

RUN gradle --no-daemon clean bootJar

FROM eclipse-temurin:21-jre-alpine

RUN addgroup -S aifleet && \
    adduser -S -G aifleet aifleet

WORKDIR /app

COPY --from=build /workspace/build/libs/*.jar /app/fleet.jar

RUN chown -R aifleet:aifleet /app

USER aifleet

EXPOSE 8082

ENV JAVA_OPTS="-XX:MaxRAMPercentage=75.0 -XX:+ExitOnOutOfMemoryError"

HEALTHCHECK --interval=30s --timeout=5s --start-period=30s --retries=3 \
  CMD wget --no-verbose --tries=1 --spider \
  http://127.0.0.1:8082/actuator/health || exit 1

ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar /app/fleet.jar"]