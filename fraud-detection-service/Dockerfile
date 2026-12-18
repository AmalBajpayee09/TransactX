# Build with the repository root as Docker context: docker build -f fraud-detection-service/Dockerfile .
FROM maven:3.9-eclipse-temurin-25 AS builder
WORKDIR /build
COPY . .
RUN mvn -B -pl fraud-detection-service -am package -Dmaven.test.skip=true --no-transfer-progress \
    && cp fraud-detection-service/target/*.jar /tmp/app.jar

FROM eclipse-temurin:25-jre AS runtime
WORKDIR /app
RUN groupadd --system transactx && useradd --system --gid transactx transactx
COPY --from=builder --chown=transactx:transactx /tmp/app.jar app.jar
USER transactx
ARG SERVICE_PORT=8083
ENV SERVER_PORT=${SERVICE_PORT}
ENV JAVA_TOOL_OPTIONS="-XX:MaxRAMPercentage=75.0 -XX:+ExitOnOutOfMemoryError"
EXPOSE ${SERVICE_PORT}
ENTRYPOINT ["java", "-jar", "app.jar"]
