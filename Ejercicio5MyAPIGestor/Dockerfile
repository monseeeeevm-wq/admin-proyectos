# Imagen del microservicio Gestor (API REST, puerto 8081).
# Antes de construirla hay que generar el jar: mvn -B clean package -DskipTests
FROM eclipse-temurin:21-jre-alpine

WORKDIR /app
RUN addgroup -S app && adduser -S app -G app

COPY target/Ejercicio5MyAPIGestor-0.0.1-SNAPSHOT.jar app.jar

USER app
EXPOSE 8081
ENTRYPOINT ["java", "-jar", "app.jar"]
