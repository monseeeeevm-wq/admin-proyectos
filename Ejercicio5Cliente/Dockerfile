# Imagen del microservicio Cliente (interfaz web, puerto 9080).
# Antes de construirla hay que generar el jar: mvn -B clean package -DskipTests
FROM eclipse-temurin:21-jre-alpine

WORKDIR /app
RUN addgroup -S app && adduser -S app -G app

COPY target/Ejercicio5Cliente-0.0.1-SNAPSHOT.jar app.jar

USER app
EXPOSE 9080
ENTRYPOINT ["java", "-jar", "app.jar"]
