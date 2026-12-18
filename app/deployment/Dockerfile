# syntax=docker/dockerfile:1
#
# Imagen de la API (Spring Boot, Java 21) en dos etapas.
# Contexto de build: app/  (desde la raíz del repo: docker build -f app/deployment/Dockerfile app)
#
# Etapa 1 (build): compila con el wrapper de Gradle del proyecto; el JDK y Gradle no llegan a la imagen final.
# Etapa 2 (runtime): Docker Hardened Image de Eclipse Temurin 21 (JRE), sin shell ni gestor de paquetes,
# usuario no root. Menos paquetes en la imagen = menos hallazgos en Grype.
#
# Las dos imágenes base van fijadas por digest (índice multiplataforma): el build es reproducible y una
# imagen base no cambia sin un commit que lo muestre. dhi.io exige autenticación: docker login dhi.io
# en local y en el pipeline (secretos DOCKERHUB_USERNAME y DOCKERHUB_TOKEN).

# ---------- Etapa 1: build ----------
FROM eclipse-temurin:21-jdk@sha256:a23dfdaf46f0fed2a5332565fe504fc02cfe0149ca68f6a58722ab96020cf68d AS build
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
    && mkdir -p /out/tmp \
    && cp "$(find applications -path '*/build/libs/*.jar' ! -name '*-plain.jar' | head -n 1)" /out/app.jar

# ---------- Etapa 2: runtime ----------
FROM dhi.io/eclipse-temurin:21-debian13@sha256:940d52bfd2320ff4c8e4c1281e929afdb7640f15a8851c4ec65047c011aacaa9

LABEL org.opencontainers.image.title="franchises-api"

WORKDIR /app
COPY --from=build --chown=65532:65532 /out/app.jar /app/app.jar
# /tmp con dueño 65532: en Fargate el volumen de la task se crea como root 0755 y Tomcat no podría crear
# su directorio temporal. La imagen no trae shell, así que se copia un directorio vacío ya con el dueño.
COPY --from=build --chown=65532:65532 /out/tmp /tmp

# 65532 es el usuario nonroot de las imágenes DHI y coincide con container_user de la task definition
# (modules/ecs). Con el filesystem raíz de solo lectura, lo único escribible es /tmp (volumen de la task).
USER 65532:65532

# Con el mismo path que el containerPath de la task definition, ECS copia /tmp de la imagen (con su
# dueño) al volumen al arrancar la tarea. Debe ir después de USER.
VOLUME ["/tmp"]

# Ajustes de JVM para contenedores. JAVA_TOOL_OPTIONS lo lee la propia JVM, así que se puede
# sobrescribir desde la task definition sin shell ni script de arranque.
ENV JAVA_TOOL_OPTIONS="-XX:MaxRAMPercentage=75 -XX:+ExitOnOutOfMemoryError -Djava.io.tmpdir=/tmp"

# El puerto real lo fija SERVER_PORT (la task definition lo inyecta); 8080 es el valor por defecto.
EXPOSE 8080

# Sin HEALTHCHECK: el chequeo lo hace el target group del NLB (/actuator/health) y la imagen
# no trae curl ni shell.
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
