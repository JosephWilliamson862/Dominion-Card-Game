# Build from repository root:
#   docker build -f automation/server/Dockerfile -t group-k-server:latest .

ARG MAVEN_IMAGE=maven:3-eclipse-temurin-24

FROM ${MAVEN_IMAGE} AS build
WORKDIR /app

COPY pom.xml .
COPY automation/pom.xml automation/
COPY automation/core/pom.xml automation/core/
COPY automation/server/pom.xml automation/server/

COPY automation/core/src automation/core/src
COPY automation/server/src automation/server/src

RUN mvn -B -pl automation/server -am package -DskipTests

FROM eclipse-temurin:24-jre-alpine
WORKDIR /app

ARG JAR_FILE=automation/server/target/server-1.0-SNAPSHOT.jar
COPY --from=build /app/${JAR_FILE} /app/server.jar

EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/server.jar"]
