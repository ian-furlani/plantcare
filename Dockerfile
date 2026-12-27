FROM maven:3.9-eclipse-temurin-25 as build
WORKDIR /build

COPY openapi openapi
COPY pom.xml .
COPY plantcare-api/pom.xml plantcare-api/
COPY plantcare-services/pom.xml plantcare-services/
COPY plantcare-persistence/pom.xml plantcare-persistence/

COPY plantcare-api/src plantcare-api/src
COPY plantcare-services/src plantcare-services/src
COPY plantcare-persistence/src plantcare-persistence/src

# testi se izvajajo v CI, tu jih preskočimo
RUN mvn -B package -DskipTests

# samo JRE in zgrajena aplikacija
FROM eclipse-temurin:25-jre
WORKDIR /app

COPY --from=build /build/plantcare-api/target/quarkus-app/lib/ lib/
COPY --from=build /build/plantcare-api/target/quarkus-app/*.jar ./
COPY --from=build /build/plantcare-api/target/quarkus-app/app/ app/
COPY --from=build /build/plantcare-api/target/quarkus-app/quarkus/ quarkus/

USER 1000

EXPOSE 8080
ENTRYPOINT ["java", "-jar", "quarkus-run.jar"]