# Backend

## PostgreSQL

La base de datos del proyecto se define en:

- `../database/database_creation.sql`
- `../database/seeder.sql`

El perfil `postgres` usa PostgreSQL y valida que el esquema existente sea compatible
con las entidades JPA. No crea ni modifica tablas automáticamente.

```bash
cd backend

# Crear el esquema y cargar datos iniciales desde psql
createdb techsupply_erp
psql -d techsupply_erp -f ../database/database_creation.sql
psql -d techsupply_erp -f ../database/seeder.sql

# Iniciar usando PostgreSQL
DB_USERNAME=postgres \
DB_PASSWORD=tu_password \
DB_URL=jdbc:postgresql://localhost:5432/techsupply_erp \
mvn spring-boot:run -Dspring-boot.run.profiles=postgres
```

## Menú interactivo de terminal

Para probar el sistema con los datos del seeder:

```bash
DB_USERNAME=postgres \
DB_PASSWORD=tu_password \
DB_URL=jdbc:postgresql://localhost:5432/techsupply_erp \
mvn spring-boot:run -Dspring-boot.run.profiles=postgres,cli
```

El menú permite:

1. Verificar la conexión y mostrar un resumen.
2. Listar usuarios.
3. Generar y persistir el siguiente número de una secuencia.
4. Probar una autorización con segregación de funciones.
5. Registrar un intento fallido de un usuario.
0. Salir.

El perfil `cli` no se activa por defecto y no modifica el arranque normal de la
API. La opción de intento fallido cambia el registro del usuario en la base de
datos; las demás operaciones de prueba respetan las transacciones y reglas del
dominio.

También se puede configurar `SPRING_PROFILES_ACTIVE=postgres` y las variables
`DB_URL`, `DB_USERNAME` y `DB_PASSWORD`. El perfil `dev` continúa usando H2 para
pruebas y desarrollo aislado.
