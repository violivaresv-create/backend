# Imagen del MS de seguridad. Requiere haber generado el .jar antes: mvnw clean package -DskipTests
FROM eclipse-temurin:17-jre
WORKDIR /app
COPY target/*.jar app.jar
EXPOSE 8085
ENTRYPOINT ["java", "-jar", "app.jar"]
