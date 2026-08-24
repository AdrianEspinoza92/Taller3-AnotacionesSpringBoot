# cuentas-service

Microservicio REST de cuentas bancarias construido en el **Taller práctico: Anotaciones de Spring Boot** (Maestría en Software · Desarrollo de Aplicaciones Empresariales · Prof. Christian Merchán Millán).

Stack: Spring Boot 4.1.1 · Spring Data JPA (Hibernate) · MySQL 8.4 · Flyway · Spring Security · Spring Boot Actuator · JUnit 5 + Mockito · Docker Compose · Bean Validation · Postman.

## Arquitectura

```
web/            -> Controllers REST (SaludoController, CuentaController) + DTOs + GlobalExceptionHandler
service/        -> Lógica de negocio (CuentaService)
repository/     -> Acceso a datos (CuentaRepository extends JpaRepository)
domain/         -> Entidad JPA (Cuenta) + excepciones de dominio (CuentaNotFoundException)
security/       -> Configuración de Spring Security (SecurityConfig)
```

Flujo por capas: `Controller -> Service -> Repository -> Entity`, con DTOs (`CrearCuentaRequest`, `CuentaResponse`) desacoplando el contrato público de la API del modelo de persistencia.

## Endpoints

| Método | Ruta                  | Auth | Descripción                          |
|--------|-----------------------|------|----------------------------------------|
| GET    | `/api/saludo`         | No   | Healthcheck simple                     |
| POST   | `/api/cuentas`        | Sí   | Crea una cuenta (valida con `@Valid`)  |
| GET    | `/api/cuentas`        | Sí   | Lista todas las cuentas                |
| GET    | `/api/cuentas/{id}`   | Sí   | Obtiene una cuenta por id (404 si no existe) |
| DELETE | `/api/cuentas/{id}`   | Sí   | Elimina una cuenta (404 si no existe)  |
| GET    | `/actuator/health`    | No   | Estado de la aplicación                |
| GET    | `/actuator/metrics`   | Sí   | Métricas de la aplicación              |

Credenciales por defecto (usuario en memoria, HTTP Basic): `admin` / `admin123`.

## Cómo correrlo

```bash
docker compose up --build
```

Levanta MySQL 8.4 (con healthcheck) y la app (espera a que MySQL esté sano antes de arrancar, y Flyway aplica las migraciones antes de que Hibernate valide el esquema). La app queda disponible en `http://localhost:8080`.

Colección de Postman: `Cuentas-Service.postman_collection.json` (con autenticación básica preconfigurada; importar directamente).

Capturas de cada paso del taller: carpeta [`capturas/`](./capturas).

## Pruebas automatizadas

```bash
./mvnw test
```

`CuentaServiceTest` (JUnit 5 + Mockito) cubre crear, listar, buscar por id (encontrada/no encontrada) y eliminar (existente/no existente), mockeando `CuentaRepository`.

## Checklist: buenas prácticas para producción

El taller simplifica intencionalmente varias decisiones para completarse en 60 minutos. Como parte de este proyecto se implementaron los próximos pasos sugeridos por el taller; el resto queda fuera del alcance de un entorno local:

| En el taller usamos… | En producción se recomienda… | Estado |
|---|---|---|
| `ddl-auto: update` | **Flyway** (migraciones versionadas) | ✅ Implementado |
| Sin autenticación en los endpoints | **Spring Security** (Basic Auth) | ✅ Implementado |
| Sin Actuator expuesto | Actuator con `/health` y `/metrics` protegidos | ✅ Implementado |
| Manejo de errores por defecto (404 inexistente → 500) | `@RestControllerAdvice` | ✅ Implementado |
| Sin pruebas automatizadas | **JUnit 5 + Mockito** | ✅ Implementado |
| Credenciales en `application.yml` / `.env` versionable | Variables de entorno vía gestor de secretos (Vault, Docker secret) | ⏳ Pendiente |
| Contenedor `app` sin límites de recursos | Límites de CPU/memoria, red interna restringida (usuario no root ya aplicado) | ⏳ Pendiente |
| MySQL en el mismo `docker-compose.yml` | Base de datos gestionada (RDS, Cloud SQL) | ⏳ Pendiente (fuera de alcance local) |
| Basic Auth | OAuth2/JWT | ⏳ Pendiente |

## Cierre

Se completó el ciclo completo del taller:

1. Generación del proyecto con Spring Initializr.
2. Exploración de la estructura y primer endpoint (`SaludoController`).
3. Modelado de la entidad `Cuenta` y conexión a MySQL vía Spring Data JPA.
4. Capa de servicio y CRUD completo (`CuentaService`, `CuentaController`) con validación (`@Valid`, Bean Validation).
5. Empaquetado en Docker (build multi-etapa, usuario no root) y orquestación con Docker Compose (healthcheck, `depends_on: condition: service_healthy`, variables de entorno sobreescribiendo `application.yml`).
6. Pruebas sistemáticas de la API con Postman.
7. Migraciones versionadas con Flyway, autenticación con Spring Security, observabilidad con Actuator, pruebas automatizadas con JUnit 5 + Mockito, y corrección del manejo de errores (404 en vez de 500).

### Pendientes fuera del alcance de este entorno local

- Reemplazar Basic Auth con **OAuth2/JWT**.
- Inyectar credenciales vía un **gestor de secretos** (Vault, Docker secret) en vez de `.env`.
- Aplicar límites de CPU/memoria al contenedor y aislar la red interna.
- Migrar a una **base de datos gestionada** (RDS, Cloud SQL) fuera del ciclo de vida del contenedor de la app.
