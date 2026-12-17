# syntax=docker/dockerfile:1
#
# Imagen de la API (Spring Boot, Java 21) en dos etapas.
# Contexto de build: app/  (desde la raíz del repo: docker build -f app/deployment/Dockerfile app)
#
# Etapa 1 (build): compila con el wrapper de Gradle del proyecto; el JDK y Gradle no llegan a la imagen final.
# Etapa 2 (runtime): distroless, sin shell ni gestor de paquetes, usuario no root. Menos paquetes
# en la imagen = menos hallazgos en Grype.

# ---------- Etapa 1: build ----------
FROM eclipse-temurin:21-jdk AS build
# bash con pipefail: si falla un comando dentro de un pipe (por ejemplo el find del jar), falla el build.
SHELL ["/bin/bash", "-o", "pipefail", "-c"]
WORKDIR /workspace

# Primero lo que cambia poco (wrapper y descriptores de build) para aprovechar la caché de capas.
COPY gradlew settings.gradle build.gradle gradle.properties lombok.config ./
COPY gradle ./gradle
RUN chmod +x gradlew

# Después el código fuente de todos los módulos (ver .dockerignore para lo que se excluye).
COPY applications ./applications
COPY domain ./domain
COPY infrastructure ./infrastructure

# La caché de Gradle vive en un mount de BuildKit y no queda dentro de la imagen.
# Las pruebas ya las corre el pipeline (job build-test), por eso aquí se omiten.
RUN --mount=type=cache,target=/root/.gradle \
    ./gradlew bootJar -x test --no-daemon \
    && mkdir /out \
    && cp "$(find applications -path '*/build/libs/*.jar' ! -name '*-plain.jar' | head -n 1)" /out/app.jar

# ---------- Etapa 2: runtime ----------
FROM gcr.io/distroless/java21-debian12:nonroot

LABEL org.opencontainers.image.title="franchises-api"

WORKDIR /app
COPY --from=build --chown=10001:10001 /out/app.jar /app/app.jar

# 10001 coincide con container_user de la task definition (modules/ecs). Con el filesystem raíz
# de solo lectura, lo único escribible es /tmp (volumen de la task).
USER 10001:10001

# Ajustes de JVM para contenedores. JAVA_TOOL_OPTIONS lo lee la propia JVM, así que se puede
# sobrescribir desde la task definition sin shell ni script de arranque.
ENV JAVA_TOOL_OPTIONS="-XX:MaxRAMPercentage=75 -XX:+ExitOnOutOfMemoryError -Djava.io.tmpdir=/tmp"

# El puerto real lo fija SERVER_PORT (la task definition lo inyecta); 8080 es el valor por defecto.
EXPOSE 8080

# Sin HEALTHCHECK: el chequeo lo hace el target group del NLB (/actuator/health) y la imagen
# no trae curl ni shell.
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
