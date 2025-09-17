# =========================
# Stage 1: Build
# =========================
FROM eclipse-temurin:17-jdk AS build
WORKDIR /workspace

# Copia gradle wrapper y descriptores primero para cache de dependencias
COPY gradlew gradlew
COPY gradle gradle
COPY build.gradle.kts build.gradle.kts
COPY settings.gradle settings.gradle

# Descarga dependencias
RUN ./gradlew --no-daemon dependencies || true

# Copia el código
COPY src src
# (si tienes openapi yaml en resources, ya quedó copiado)

# Compila y empaqueta
RUN ./gradlew --no-daemon clean openApiGenerate bootJar

# =========================
# Stage 2: Run
# =========================
FROM eclipse-temurin:17-jre
WORKDIR /app

# Copia el jar
COPY --from=build /workspace/build/libs/*.jar app.jar

EXPOSE 8080
# Puedes habilitar access log de reactor netty para debug
ENTRYPOINT ["java","-Dreactor.netty.http.server.accessLogEnabled=true","-jar","/app/app.jar"]
