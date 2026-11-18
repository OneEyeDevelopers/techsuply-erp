# TechSupply ERP API

Guía para instalar, conectar y ejecutar la API de TechSupply ERP junto con su
base de datos PostgreSQL.

## 1. Requisitos

- Java 25.
- Maven 3.9 o superior.
- PostgreSQL 16 o compatible.
- `psql` y `createdb` disponibles en el `PATH`.
- Acceso de red a PostgreSQL si la base no está en la misma máquina.

Verifica las herramientas:

```bash
java -version
mvn -version
psql --version
createdb --version
```

## 2. Obtener el proyecto

Desde la raíz del repositorio:

```bash
git clone <url-del-repositorio>
cd techsupply-erp
```

La API está en `backend/` y los scripts de base de datos están en
`database/`.

## 3. Crear el usuario y la base de datos

Inicia PostgreSQL y crea un usuario para la aplicación. Sustituye los valores
por las credenciales de tu entorno:

```bash
createuser --createdb --pwprompt techsupply
createdb --owner=techsupply techsupply_erp
```

Si PostgreSQL usa otro host o puerto, agrega `-h` y `-p` a ambos comandos:

```bash
createuser -h localhost -p 5432 --createdb --pwprompt techsupply
createdb -h localhost -p 5432 --owner=techsupply techsupply_erp
```

También puedes usar un usuario PostgreSQL existente, por ejemplo `postgres`.
En ese caso no es necesario crear `techsupply`; solo asegúrate de que dicho
usuario tenga permisos sobre `techsupply_erp`.

## 4. Crear el esquema y cargar datos iniciales

Ejecuta los scripts desde la raíz del repositorio:

```bash
psql -h localhost -p 5432 -U techsupply -d techsupply_erp \
  -f database/database_creation.sql

psql -h localhost -p 5432 -U techsupply -d techsupply_erp \
  -f database/seeder.sql
```

`database_creation.sql` crea las tablas, índices, restricciones y relaciones.
`seeder.sql` carga datos iniciales para usuarios, roles, almacenes, parámetros
y catálogos.

Los scripts no crean la base de datos; la base debe existir antes de
ejecutarlos.

### Reiniciar una base local desde cero

Esta operación elimina todos los datos de la base indicada. Úsala únicamente
en desarrollo:

```bash
dropdb -h localhost -p 5432 techsupply_erp
createdb -h localhost -p 5432 --owner=techsupply techsupply_erp
psql -h localhost -p 5432 -U techsupply -d techsupply_erp \
  -f database/database_creation.sql
psql -h localhost -p 5432 -U techsupply -d techsupply_erp \
  -f database/seeder.sql
```

## 5. Configurar la conexión de la API

La aplicación lee estas variables de entorno:

| Variable | Descripción | Valor predeterminado |
|---|---|---|
| `DB_URL` | URL JDBC de PostgreSQL | `jdbc:postgresql://localhost:5432/techsupply_erp` |
| `DB_USERNAME` | Usuario de PostgreSQL | `techsupply` en el perfil predeterminado |
| `DB_PASSWORD` | Contraseña de PostgreSQL | Vacía en el perfil predeterminado |
| `DB_POOL_MAX_SIZE` | Máximo de conexiones Hikari | `10` en el perfil `postgres` |
| `DB_POOL_MIN_IDLE` | Conexiones inactivas mínimas | `2` en el perfil `postgres` |

Para una instalación local:

```bash
export DB_URL=jdbc:postgresql://localhost:5432/techsupply_erp
export DB_USERNAME=techsupply
export DB_PASSWORD='tu_password'
```

No guardes contraseñas reales en el repositorio. Usa variables de entorno,
secretos del sistema operativo o el gestor de secretos de la plataforma de
despliegue.

## 6. Ejecutar la API

Desde el directorio `backend/`:

```bash
cd backend
mvn spring-boot:run -Dspring-boot.run.profiles=postgres
```

También puedes iniciar desde la raíz:

```bash
mvn -f backend/pom.xml spring-boot:run \
  -Dspring-boot.run.profiles=postgres
```

La API queda disponible en:

- API: `http://localhost:8080`
- Health check: `http://localhost:8080/actuator/health`
- OpenAPI JSON: `http://localhost:8080/api-docs`
- Swagger UI: `http://localhost:8080/swagger-ui.html`

Ejemplo completo sin exportar variables:

```bash
cd backend
DB_URL=jdbc:postgresql://localhost:5432/techsupply_erp \
DB_USERNAME=techsupply \
DB_PASSWORD='tu_password' \
mvn spring-boot:run -Dspring-boot.run.profiles=postgres
```

## 7. Perfiles de Spring Boot

- `postgres`: conexión explícita a PostgreSQL, con `ddl-auto: validate`.
- `prod`: requiere `DB_URL`, `DB_USERNAME` y `DB_PASSWORD`; está pensado para
  despliegues donde no deben existir credenciales predeterminadas.
- `dev`: perfil predeterminado de la aplicación. Si necesitas una conexión
  reproducible a PostgreSQL, usa explícitamente el perfil `postgres`.
- `test`: configuración para la base de pruebas.

Ejecutar con producción:

```bash
cd backend
SPRING_PROFILES_ACTIVE=prod \
DB_URL=jdbc:postgresql://servidor:5432/techsupply_erp \
DB_USERNAME=usuario_api \
DB_PASSWORD='secreto' \
mvn spring-boot:run
```

## 8. Migraciones y validación del esquema

Flyway está habilitado. Al iniciar, valida y ejecuta las migraciones
disponibles. Además, Hibernate usa:

```yaml
spring.jpa.hibernate.ddl-auto: validate
```

Esto significa que Hibernate **no crea, modifica ni elimina tablas**. La base
debe coincidir con las entidades Java antes de arrancar la API.

Si aparece un error como:

```text
Schema-validation: missing column [...]
Schema-validation: wrong column type [...]
```

detén la aplicación y corrige el esquema mediante un script o migración
revisada. No cambies `ddl-auto` a `update` o `create` para ocultar el
problema, especialmente en producción.

## 9. Validar la instalación

Comprueba primero la conexión directamente:

```bash
psql -h localhost -p 5432 -U techsupply -d techsupply_erp \
  -c "select current_database(), current_user;"
```

Después compila la API:

```bash
cd backend
mvn clean verify
```

Finalmente inicia la aplicación y consulta el health check:

```bash
curl http://localhost:8080/actuator/health
```

Una instalación correcta debe devolver un estado `UP`.

## 9.1. Credenciales para iniciar sesión en la API

La migración `V2__seed.sql` crea los siguientes usuarios internos. Todos usan
la contraseña de desarrollo `password123`:

| Usuario | Rol principal | Contraseña |
|---|---|---|
| `victor_admin` | `ADMIN` | `password123` |
| `vero_logistica` | `LOGISTICA`, `ALMACEN` | `password123` |
| `marce_comercial` | `VENTAS` | `password123` |
| `laura_compras` | `COMPRAS` | `password123` |
| `carlos_contabilidad` | `CONTABILIDAD`, `FINANZAS` | `password123` |
| `ana_auditoria` | `AUDITOR` | `password123` |

Inicia sesión desde Swagger en `POST /api/v1/auth/login` con:

```json
{
  "username": "victor_admin",
  "password": "password123"
}
```

También puedes hacerlo por terminal:

```bash
curl -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"victor_admin","password":"password123"}'
```

La respuesta contiene `accessToken` y `refreshToken`. En Swagger usa
`Authorize` y escribe:

```text
Bearer <accessToken>
```

## 10. Menú de pruebas por terminal

Para ejecutar el menú interactivo con los datos del seeder:

```bash
cd backend
DB_URL=jdbc:postgresql://localhost:5432/techsupply_erp \
DB_USERNAME=techsupply \
DB_PASSWORD='tu_password' \
mvn spring-boot:run -Dspring-boot.run.profiles=postgres,cli
```

El menú permite verificar la conexión, listar usuarios, probar secuencias y
ejecutar operaciones controladas del dominio. La opción de intentos fallidos
modifica datos del usuario seleccionado.

## 11. Problemas frecuentes

### `password authentication failed`

Verifica `DB_USERNAME`, `DB_PASSWORD`, host, puerto y las reglas de
autenticación de PostgreSQL.

### `database "... " does not exist`

Crea la base con `createdb` y vuelve a ejecutar los dos scripts SQL.

### `connection refused`

Comprueba que PostgreSQL esté iniciado y que la URL use el puerto correcto.

### `missing column` o `wrong column type`

La base y las entidades no están alineadas. Revisa la columna indicada,
compara `database/database_creation.sql` con la entidad correspondiente y
aplica una migración controlada o corrige el mapeo. No uses `ddl-auto: update`.

### `No JTA platform available`

Es un mensaje informativo de Hibernate. No es un error mientras la aplicación
no requiera transacciones JTA distribuidas.
