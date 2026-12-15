
FROM eclipse-temurin:17-jre

WORKDIR /app

COPY target/student-manager-1.0.jar app.jar

EXPOSE 4567

ENTRYPOINT ["java", "-jar", "app.jar"]
