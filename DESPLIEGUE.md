# Despliegue con Docker

La aplicacion se despliega con tres contenedores: PostgreSQL 17, el microservicio Gestor (API, puerto 8081)
y el microservicio Cliente (web, puerto 9080).

## Requisitos
- Docker Desktop
- JDK 21 y Maven 3.9 (para generar los jar)
- Un archivo `.env` en la raiz con `DB_PASSWORD=...` (ver `.env.example`)

## Pasos
1. Generar los jar de los dos microservicios:
   `mvn -B clean package -DskipTests` dentro de `Ejercicio5MyAPIGestor` y de `Ejercicio5Cliente`.
2. Construir las imagenes y levantar todo desde la raiz del repositorio:
   `docker compose up -d --build`
3. Abrir la aplicacion en http://localhost:9080 (el Gestor responde en http://localhost:8081).
4. Apagar: `docker compose down` (agregar `-v` para borrar tambien los datos de PostgreSQL).

## Imagenes
- `ejercicio5/gestor:1.0` y `ejercicio5/cliente:1.0`, basadas en `eclipse-temurin:21-jre-alpine`.
- El Cliente toma la direccion del Gestor de la variable `GESTOR_URL` (por defecto `http://localhost:8081`).
- Los datos de conexion del Gestor se pasan por variables de entorno; no hay contrasenas en las imagenes.
