# Ejecutar con Docker

Requisitos: Docker Desktop (o Docker Engine + Compose) encendido.

```bash
# (opcional) cambiar claves: copia .env.example a .env y edítalo
docker compose up --build
```

- API: http://localhost:8080
- Swagger: http://localhost:8080/swagger-ui.html
- MySQL desde tu PC: `localhost:3307` (usuario `root`, clave `DB_PASSWORD`, base `nexus_games`)

Usuario administrador inicial: `ADMIN_EMAIL` / `ADMIN_PASSWORD` (por defecto `admin@nexus.cl` / `Admin12345`).

Comandos útiles:

```bash
docker compose up -d --build   # levantar en segundo plano
docker compose logs -f api     # ver los logs de la API
docker compose down            # apagar (los datos se conservan)
docker compose down -v         # apagar y borrar también la base de datos
```

Sin Docker, el proyecto sigue funcionando con la base H2 en memoria: `./mvnw spring-boot:run`.
Para usar un MySQL instalado en tu PC: `./mvnw spring-boot:run -Dspring-boot.run.profiles=mysql`.
