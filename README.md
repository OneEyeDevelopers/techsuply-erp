# TechSupply Solutions — Sistema ERP

Sistema de Gestión Empresarial (ERP) que integra compras, ventas, inventario,
contabilidad y recursos humanos de la distribuidora **TechSupply Solutions**.
Arquitectura de **monolito modular** con frontend Angular, backend Spring Boot y
base de datos PostgreSQL.

## Estado del proyecto

| Fase | Alcance | Estado |
|---|---|---|
| Fase 1 | Análisis y diseño arquitectónico (4+1 vistas, SRS, SAD, ER) | ✅ Completada |
| Fase 2 | Componentes reutilizables, seguridad (JWT), esquema de BD | ✅ Completada |
| Fase 3 | Gestión Maestra, Compras e Inventario | ✅ Completada |
| Fase 4 | Ventas, Contabilidad, Reportería, QA y manuales | ✅ Completada |

> La Fase 4 se entregó con un **recorte documentado** en el SRS §9.3 y en la
> matriz de trazabilidad (`docs/testing/matriz-trazabilidad.md`): los
> requisitos de menor prioridad (portal de clientes, integración con
> transportista, presupuesto, reporte de IVA y la mayor parte de nómina/RR. HH.)
> quedaron fuera de alcance para priorizar el motor contable y los flujos de
> compra-a-pago y pedido-a-cobro.

## Estructura del repositorio

```text
docs/
  requirements/   SRS (Especificación de Requisitos de Software)
  architecture/   SAD (Documento de Arquitectura de Software, 4+1 vistas)
  database/       Modelo Entidad-Relación (DBML + PDF)
  api/            Notas de la API REST (Swagger auto-generado)
  integracion/    Contratos de integración entre módulos (hand-off)
diagrams/
  plantuml/       Fuentes .puml de los diagramas UML
  rendered/       Exportaciones .png/.svg
backend/          API REST — Spring Boot 3.4, Java 21, PostgreSQL
frontend/         SPA — Angular 22, TypeScript
database/         Scripts SQL de creación e inicialización
scripts/          Utilidades (render de diagramas)
```

## Stack tecnológico

| Capa | Tecnología |
|---|---|
| Frontend | Angular 22 + Angular Material + TypeScript |
| Backend | Java 21 + Spring Boot 3.4 (Spring Security + JWT) |
| Base de datos | PostgreSQL 14+ (migraciones Flyway) |
| Reportes | OpenHTMLToPDF + Google ZXing (PDF, CSV, código de barras) |
| Documentación API | Springdoc OpenAPI (Swagger UI) |
| CI | GitHub Actions (`.github/workflows/ci.yml`) |

## Reparto de módulos

| Integrante | Responsabilidad |
|---|---|
| Alejandro Serrano | Análisis, SRS, SAD (4+1 vistas), modelo ER y diagramas UML |
| Víctor Eduardo Córdoba Bravo | Backend base, seguridad (JWT/roles), componentes reutilizables y esquema de BD |
| Verónica Hernández Francisco | Gestión Maestra, Compras e Inventario (Fase 3) |
| Andrés Marcelino Escobar | Ventas, Contabilidad, Reportería, QA y manuales (Fase 4) |

## Cómo ejecutar el sistema

### Opción 1 — Docker (todo en un comando)

```bash
cp .env.example .env
# edita .env y define tus contraseñas
docker compose up --build
```

Servicios:

- API: `http://localhost:8080`
- Swagger: `http://localhost:8080/swagger-ui.html`
- PostgreSQL: puerto `5432`
- Mailpit SMTP: puerto `1025` · UI: `http://localhost:8025`

### Opción 2 — Manual (desarrollo)

Requisitos: **JDK 21+**, **Maven 3.9+**, **Node 20+**, **npm 10+**, **PostgreSQL 14+**.

```bash
# 1) Base de datos (una vez): crea la BD y el usuario techsupply/techsupply
createdb techsupply_erp

# 2) Backend (perfil postgres; las migraciones Flyway crean y siembran el esquema)
cd backend
DB_URL=jdbc:postgresql://localhost:5432/techsupply_erp DB_USERNAME=techsupply \
DB_PASSWORD=techsupply SECURITY_JWT_SECRET=techsupply-dev-secret-key-2026-vero \
mvn spring-boot:run -Dspring-boot.run.profiles=postgres

# 3) Frontend (otra terminal)
cd frontend
npm install
npm start -- --host 127.0.0.1
# abrir http://localhost:4200  (NO 127.0.0.1: CORS rechaza ese origen)
```

### Usuarios de demostración (contraseña `password123`)

- `victor_admin` — Administrador
- `vero_logistica` — Compras + Logística + Almacén
- `laura_compras` — Compras
- `marce_comercial` — Ventas
- `direccion_gerencia` — Dirección

## Pruebas y calidad

```bash
cd backend && mvn -B test     # 260 pruebas unitarias, 0 fallos
cd frontend && npm run build   # compilación de producción
```

- Cobertura (JaCoCo, sobre la lógica de negocio de los módulos implementados): **81.7%**
  (Compras 90.3% · Inventario 83.3% · Maestra 89.4% · Ventas 70.8% · Contabilidad 75.2% · Reportería 83.7%).
  `jacoco:check` exige ≥ 70% y detiene la compilación por debajo de ese umbral; la
  configuración con `includes` está en `backend/pom.xml`.
- Trazabilidad requisito → criterio de aceptación → prueba: `docs/testing/matriz-trazabilidad.md`
  (generada con `scripts/trazabilidad.py`).
- Pruebas de arquitectura (reglas de dependencia entre módulos): 9/9 en verde.
- El reporte de cobertura se genera en `backend/target/site/jacoco/index.html`.

## Documentación

Los documentos principales (SRS, SAD y ER) tienen versión `.md` y `.pdf`:

- `docs/requirements/SRS.md` (+ `.pdf`)
- `docs/architecture/SAD.md` (+ `.pdf`)
- `docs/architecture/diagramas.md` (+ `.pdf`)
- `docs/architecture/matriz-componentes.md` — matriz RD-006 de componentes reutilizables
- `docs/database/modelo-er.md` (+ `.pdf`)
- `docs/integracion/HANDOFF-VERO-A-MARCE.md` — contratos de integración entre módulos

Para visualizar los diagramas `.puml` localmente se recomienda VS Code con la
extensión **PlantUML**; para exportar los `.md` a PDF, **Markdown Preview Enhanced**.

## Equipo de desarrollo

- Alejandro Serrano
- Víctor Eduardo Córdoba Bravo
- Andrés Marcelino Escobar
- Verónica Hernández Francisco
