FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /build
COPY . .
RUN mvn -f /build/pom.xml -pl weather-station -am clean package -DskipTests

FROM eclipse-temurin:17-jre-alpine
COPY --from=build /build/weather-station/target/app.jar /app.jar
ENTRYPOINT ["java", "-jar", "app.jar"]