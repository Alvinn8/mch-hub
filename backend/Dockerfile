# The jar is platform independent, so always build on the native platform.
FROM --platform=$BUILDPLATFORM eclipse-temurin:25-jdk AS build
WORKDIR /app
COPY gradlew .
COPY gradle ./gradle
COPY build.gradle.kts gradle.properties ./
COPY settings.gradle* .
COPY src ./src
# Only bootJar, since "build" also creates a second -plain.jar
RUN ./gradlew bootJar

FROM eclipse-temurin:25-jre
WORKDIR /app
COPY --from=build /app/build/libs/*.jar app.jar
ARG APP_VERSION=dev
ENV APP_VERSION=$APP_VERSION
EXPOSE 8080 25565
ENTRYPOINT ["java","-jar","/app/app.jar"]
