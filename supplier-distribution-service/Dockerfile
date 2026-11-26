# Build the jar first with: mvn clean package -DskipTests
FROM eclipse-temurin:21-jre-alpine
RUN addgroup -S repone && adduser -S repone -G repone
WORKDIR /app
COPY target/supplier-distribution-service.jar app.jar
USER repone
EXPOSE 8084
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
