# Pruebas del backend

Ejecutar todas (usan la base H2 en memoria, no necesitan MySQL ni Docker):

```bash
./mvnw test
```

| Tipo | Clase | Qué verifica |
|---|---|---|
| Unitaria | `service/ProductServiceTest` | Lógica de productos (buscar, crear, editar, borrar, error 404) con el repositorio simulado (Mockito) |
| Unitaria | `service/AuthServiceTest` | Registro (rol USER, contraseña encriptada, correo repetido), login correcto/incorrecto y renovación de token |
| Unitaria | `security/JwtServiceTest` | Generación y verificación de JWT: token válido, alterado, expirado, de otra clave y tipo access/refresh |
| Integración | `integration/ApiIntegrationTest` | La app completa con seguridad real: catálogo público con HATEOAS, CRUD solo ADMIN (401/403), login, registro, refresh, `/me` y contacto |
| Contexto | `DemoApplicationTests` | La aplicación arranca correctamente |

Informe de resultados: `target/surefire-reports/`.
