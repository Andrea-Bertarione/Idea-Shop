# Build stage
FROM eclipse-temurin:17-jdk-alpine as builder
WORKDIR /
COPY . .
RUN ./mvnw package

# Run stage
FROM eclipse-temurin:17-jdk-alpine
WORKDIR /build
COPY --from=builder /app/target/*.jar app.jar
CMD ["java", "-jar", "app.jar"]
