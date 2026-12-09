# The Spring Boot jar is built by CI before this image is assembled:
#   ./gradlew bootJar
#   docker build --build-arg APP_VERSION=0.0.1-SNAPSHOT -t control-device-app:latest .
#
# Published to Quay by .github/workflows/ci.yml:
#   quay.io/jorvacode/control-device-app:latest
#   quay.io/jorvacode/control-device-app:<git-sha>
#
# Run locally:
#   docker run --rm -p 8080:8080 -e MQTT_BROKERURL=tcp://host.docker.internal:1883 control-device-app:latest

ARG APP_VERSION=0.0.1-SNAPSHOT

FROM docker.io/library/eclipse-temurin:21-jre-alpine@sha256:5d7689f47d670aca766b9503a70bccc2d73b4eb9221ae8f714ae958313c4ce70 AS runtime

ARG APP_VERSION
ARG CI_REPOSITORY
ARG CI_SHA

LABEL org.opencontainers.image.title="control-device-app" \
      org.opencontainers.image.url="https://quay.io/repository/jorvacode/control-device-app" \
      org.opencontainers.image.version="${APP_VERSION}" \
      org.opencontainers.image.base.name="docker.io/library/eclipse-temurin:21-jre-alpine" \
      org.opencontainers.image.base.digest="sha256:5d7689f47d670aca766b9503a70bccc2d73b4eb9221ae8f714ae958313c4ce70" \
      org.opencontainers.image.description="Spring Boot control-device-app application" \
      org.opencontainers.image.source="${CI_REPOSITORY}" \
      org.opencontainers.image.revision="${CI_SHA}"

WORKDIR /app

RUN addgroup -S -g 10001 appuser \
    && adduser -S -u 10001 -G appuser -h /home/appuser appuser

COPY --chown=appuser:appuser build/libs/device-${APP_VERSION}.jar /app/control-device.jar

USER appuser

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "/app/control-device.jar"]
