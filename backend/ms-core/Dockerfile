FROM maven:3.9.9-eclipse-temurin-21-alpine AS builder
WORKDIR /app
COPY pom.xml .
COPY src ./src
RUN --mount=type=cache,target=/root/.m2 mvn -B -q package -DskipTests

FROM eclipse-temurin:21-jre-alpine
RUN addgroup -S quantia && adduser -S quantia -G quantia
WORKDIR /app
COPY --from=builder /app/target/*.jar app.jar
USER quantia
EXPOSE 8080
CMD ["java", "-jar", "app.jar"]
