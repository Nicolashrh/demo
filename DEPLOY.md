# Desplegar: Neon (base de datos) + Render (backend)

Las claves van SOLO en variables de entorno de Render. Nunca las subas a GitHub.

## 1. Neon (PostgreSQL)

1. Crea un proyecto en https://neon.com y entra a **Connect**.
2. Elige la conexión **directa** (el host NO lleva `-pooler`). Neon te da algo así:
   `postgresql://USUARIO:CLAVE@HOST/BASE?sslmode=require`
3. Conviértela para Java (JDBC) y sepárala en tres variables:

   | Variable | Valor |
   |---|---|
   | `DB_URL` | `jdbc:postgresql://HOST/BASE?sslmode=require` |
   | `DB_USER` | `USUARIO` |
   | `DB_PASSWORD` | `CLAVE` |

   Si el texto de Neon trae `&channel_binding=require`, bórralo del `DB_URL`.
   Las tablas se crean solas la primera vez que arranca la app.

## 2. Render (backend con Docker)

1. Sube este proyecto a GitHub (`render.yaml` está en la raíz del repositorio (este proyecto es un monorepo: `backend/` y `frontend/`)).
2. En Render: **New > Blueprint**, elige el repositorio y completa `DB_URL`, `DB_USER`,
   `DB_PASSWORD`, `ADMIN_EMAIL` y `ADMIN_PASSWORD`. `JWT_SECRET` se genera solo. Aplica.
3. Al terminar tendrás una URL como `https://nexus-games-api.onrender.com`:
   - Swagger: `https://nexus-games-api.onrender.com/swagger-ui.html`
   - Productos: `https://nexus-games-api.onrender.com/api/v1/products`

El plan gratis se duerme tras 15 minutos sin uso; la primera petición después tarda cerca de un minuto.

## 3. Conectar el frontend (Vercel)

En Vercel > Settings > Environment Variables agrega
`VITE_API_URL = https://nexus-games-api.onrender.com` (sin `/` al final) y vuelve a desplegar.
Si el frontend vive en otra URL distinta a las que ya permite el backend, agrega en Render la variable
`APP_CORS_ALLOWED_ORIGINS` con las URLs separadas por coma (incluye `http://localhost:5173`).

## Probar la base Neon desde tu PC (sin Docker)

```bash
export DB_URL="jdbc:postgresql://HOST/BASE?sslmode=require" DB_USER="USUARIO" DB_PASSWORD="CLAVE"
./mvnw spring-boot:run -Dspring-boot.run.profiles=neon
```
