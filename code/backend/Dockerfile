# Build
FROM maven:3.9-amazoncorretto-21 AS build

LABEL authors="habit-rabbit"
LABEL project="habit-rabbit"
LABEL tag="0.0.1"

WORKDIR /app

COPY pom.xml .
COPY src src

RUN mvn clean package

# Runtime
FROM amazoncorretto:21

WORKDIR /app

COPY --from=build /app/target/*.jar habit-rabbit.jar

ENTRYPOINT ["java", "-jar", "habit-rabbit.jar"]
