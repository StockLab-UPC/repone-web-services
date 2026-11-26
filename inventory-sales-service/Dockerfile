# Build the jar first with: mvn clean package -DskipTests
FROM eclipse-temurin:21-jre-alpine
RUN addgroup -S repone && adduser -S repone -G repone
WORKDIR /app
COPY target/inventory-sales-service.jar app.jar
USER repone
EXPOSE 8082
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
