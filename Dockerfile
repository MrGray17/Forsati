FROM maven:3.9.9-eclipse-temurin-21 AS build
WORKDIR /build
COPY pom.xml ./
COPY contracts contracts
COPY ml-service ml-service
COPY scraper-service scraper-service
COPY backend-service backend-service
COPY admin-desktop admin-desktop
RUN --mount=type=cache,target=/root/.m2,sharing=locked mvn -B -ntp package -DskipTests
ARG SERVICE
RUN cp ${SERVICE}/target/${SERVICE}-1.0.0-SNAPSHOT.jar /app.jar
RUN mkdir /pdf && cd /pdf && jar xf /app.jar BOOT-INF/classes BOOT-INF/lib
FROM eclipse-temurin:21-jre-alpine
RUN addgroup -S forsati && adduser -S -G forsati forsati && mkdir -p /app/data/outbox && chown -R forsati:forsati /app
WORKDIR /app
COPY --from=build /app.jar app.jar
COPY --from=build /pdf /app/pdf
ENV PDF_WORKER_CLASSPATH=/app/pdf/BOOT-INF/classes:/app/pdf/BOOT-INF/lib/*
USER forsati
ENTRYPOINT ["java","-XX:MaxRAMPercentage=70","-jar","app.jar"]
