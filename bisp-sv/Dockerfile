FROM maven:3.8.6-openjdk-8 AS build
WORKDIR /build
COPY pom.xml .
COPY lib lib
COPY src src
RUN mvn -q package -Pdev -Dmaven.test.skip=true

FROM eclipse-temurin:8-jre-jammy
WORKDIR /app
COPY --from=build /build/target/gzrb-sv.jar /app/app.jar
EXPOSE 9090
ENTRYPOINT ["java", "-Dfile.encoding=UTF-8", "-jar", "/app/app.jar"]
