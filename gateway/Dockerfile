FROM gradle:8.5-jdk21 AS builder
WORKDIR /app

COPY build.gradle settings.gradle /app/
COPY gradle /app/gradle

RUN gradle dependencies --no-daemon || true

COPY src /app/src
RUN gradle bootJar --no-daemon -x test

FROM eclipse-temurin:21-jre-alpine
WORKDIR /app

RUN addgroup -S junogroup && adduser -S junouser -G junogroup

COPY --from=builder /app/build/libs/*.jar app.jar

RUN chown -R junouser:junogroup /app
USER junouser

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]