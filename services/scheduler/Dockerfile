# TODO: Generate the complete Dockerfile.


FROM gradle:8.13-jdk21 AS build

WORKDIR /workspace
COPY . .

RUN gradle clean bootJar --no-daemon

FROM eclipse-temurin:21-jre

RUN groupadd --system app && useradd --system --gid app app

WORKDIR /app

COPY --from=build /workspace/build/libs/*.jar /app/scheduler.jar

RUN chown -R app:app /app

USER app

ENV JAVA_OPTS="-XX:MaxRAMPercentage=75 -XX:+UseG1GC -XX:+ExitOnOutOfMemoryError"

EXPOSE 8080

ENTRYPOINT ["sh", "-c", "exec java $JAVA_OPTS -jar /app/scheduler.jar"]