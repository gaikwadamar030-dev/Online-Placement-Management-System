FROM maven:3.9.9-eclipse-temurin-17 AS build
WORKDIR /app
COPY pom.xml .
COPY src src
RUN mvn -B -ntp -DskipTests package
FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /app/target/placement-management-1.0.0.jar app.jar
RUN mkdir /app/uploads && chown -R 10001:10001 /app
USER 10001
EXPOSE 8080
ENTRYPOINT ["java","-jar","app.jar"]
