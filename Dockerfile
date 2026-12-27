FROM eclipse-temurin:25-jre
WORKDIR /app
COPY plantcare-api/target/quarkus-app/ ./
EXPOSE 8080
USER 1001
ENTRYPOINT ["java", "-jar", "quarkus-run.jar"]