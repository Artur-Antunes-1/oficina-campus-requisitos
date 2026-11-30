FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /src
COPY . .
RUN mvn --batch-mode -pl apresentacao-backend -am -DskipTests package

FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /src/apresentacao-backend/target/oficina-campus.jar ./oficina-campus.jar
USER 10001:10001
ENTRYPOINT ["java", "-jar", "/app/oficina-campus.jar"]
