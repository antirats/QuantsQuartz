#FROM openjdk:8-jdk-alpine
FROM amazoncorretto:17.0.16-alpine
#RUN addgroup -S spring && adduser -S spring -G spring
#LABEL authors="johnsonxu"
#USER spring:spring

ARG JAR_FILE=target/*.jar
COPY ${JAR_FILE} app.jar
ENTRYPOINT ["java","-jar","/app.jar"]
EXPOSE 8085
