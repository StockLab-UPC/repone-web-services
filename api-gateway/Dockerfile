# Build the jar first with: mvn clean package -DskipTests
FROM eclipse-temurin:21-jre-alpine
RUN addgroup -S repone && adduser -S repone -G repone
WORKDIR /app
COPY target/api-gateway.jar app.jar
USER repone
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
