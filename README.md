# TechSupply Solutions — Sistema ERP

Sistema de Gestión Empresarial (ERP) que integra compras, ventas, inventario,
contabilidad y recursos humanos de la distribuidora **TechSupply Solutions**.
Arquitectura de **monolito modular** con frontend Angular, backend Spring Boot y
base de datos PostgreSQL.

> Repositorio: <https://github.com/OneEyeDevelopers/techsuply-erp> (rama `main`).

## Estado del proyecto

| Fase | Alcance | Estado |
|---|---|---|
| Fase 1 | Análisis y diseño arquitectónico (4+1 vistas, SRS, SAD, ER) | ✅ Completada |
| Fase 2 | Componentes reutilizables, seguridad (JWT), esquema de BD | ✅ Completada |
| Fase 3 | Gestión Maestra, Compras e Inventario | ✅ Completada |
| Fase 4 | Ventas, Contabilidad, Reportería, QA y manuales | ✅ Completada |

> La Fase 4 se entregó con un **recorte documentado** en el SRS §9.3 y en la
> matriz de trazabilidad: los requisitos de menor prioridad (portal de clientes,
> integración con transportista, presupuesto, reporte de IVA y la mayor parte de
> nómina/RR. HH.) quedaron fuera de alcance para priorizar el motor contable y
> los flujos de compra-a-pago y pedido-a-cobro.

## 🎯 Entregables — dónde encontrar cada cosa

### 1. Código fuente

| Entregable | Ruta |
|---|---|
| Repositorio (rama `main` estable) | <https://github.com/OneEyeDevelopers/techsuply-erp> |
| Backend (API REST) | `backend/` — Spring Boot 3.4, Java 21 |
| Frontend (SPA) | `frontend/` — Angular 22, TypeScript |
| CI | `.github/workflows/ci.yml` |

### 2. Base de datos (scripts SQL)

| Entregable | Ruta |
|---|---|
| Creación del esquema | `database/database_creation.sql` |
| Datos semilla / inicialización | `database/seeder.sql` |
| Migraciones versionadas (Flyway) | `backend/src/main/resources/db/migration/` (V1–V8) |

### 3. Documentación arquitectónica

| Entregable | Ruta |
|---|---|
| SRS (Especificación de Requisitos) | `docs/requirements/SRS.md` (+ `SRS.pdf`) |
| SAD (Arquitectura de Software, 4+1 vistas) | `docs/architecture/SAD.md` (+ `SAD.pdf`) |
| Diagramas UML (casos de uso, clases, secuencia, componentes, despliegue) | `docs/architecture/diagramas.md` (+ `diagramas.pdf`) · fuentes `diagrams/plantuml/` · exportaciones `diagrams/rendered/` |
| Matriz de componentes reutilizables (RD-006) | `docs/architecture/matriz-componentes.md` (+ `.pdf`) |
| Modelo Entidad-Relación | `docs/database/modelo-er.md` / `.dbml` (+ `.pdf`) |

### 4. Manual Técnico

| Entregable | Ruta |
|---|---|
| Manual Técnico (instalación, configuración, despliegue, API, mantenimiento) | `docs/manuales/Manual Tecnico - Sistema ERP TechSupply.pdf` |
| Documentación de la API REST (Swagger/OpenAPI) | Auto-generada en `http://localhost:8080/swagger-ui.html` (Springdoc) |

### 5. Manual de Usuario

| Entregable | Ruta |
|---|---|
| Manual de Usuario (guías por módulo, capturas, glosario) | `docs/manuales/Manual de Usuario - Sistema ERP TechSupply.pdf` |

### 6. Pruebas y validación

| Entregable | Ruta |
|---|---|
| Plan de pruebas y casos de prueba | `docs/testing/plan-pruebas.md` |
| Reporte de ejecución y defectos | `docs/testing/reporte-ejecucion-defectos.md` |
| Matriz de trazabilidad requisitos → pruebas | `docs/testing/matriz-trazabilidad.md` + `.csv` (+ `mapeo-ca.csv`) |
| Resultados de rendimiento y carga (k6) | `docs/testing/resultados-rendimiento.md` · script `scripts/carga-k6.js` |
| Guion y evidencia E2E | `docs/testing/guion-e2e.md` · `docs/testing/evidencia-e2e.log` · `scripts/e2e-flujos.sh` |

### 7. Presentación final

La **demostración en vivo** se realiza el día del examen; la justificación de
las decisiones arquitectónicas está en el SAD §2 y las lecciones aprendidas se
exponen en la presentación del equipo.

---

## Estructura del repositorio

```text
docs/
  requirements/    SRS
  architecture/    SAD, diagramas UML y matriz de componentes
  database/        Modelo Entidad-Relación
  manuales/        Manual Técnico y Manual de Usuario (PDF)
  testing/         Plan de pruebas, matriz de trazabilidad, reportes y k6
  integracion/     Contratos de integración entre módulos
diagrams/
  plantuml/        Fuentes .puml (casos de uso, clases, secuencia, arquitectura)
  rendered/        Exportaciones .png/.svg
backend/           API REST (Spring Boot + Flyway + JaCoCo)
frontend/          SPA (Angular + Angular Material)
database/          Scripts SQL de creación e inicialización
scripts/           Trazabilidad, E2E, carga k6 y render de PDFs
```

## Stack tecnológico

| Capa | Tecnología |
|---|---|
| Frontend | Angular 22 + Angular Material + TypeScript |
| Backend | Java 21 + Spring Boot 3.4 (Spring Security + JWT) |
| Base de datos | PostgreSQL 14+ (migraciones Flyway) |
| Reportes | OpenHTMLToPDF + Google ZXing (PDF, CSV, código de barras) |
| Documentación API | Springdoc OpenAPI (Swagger UI) |
| CI | GitHub Actions |

## Reparto de módulos

| Integrante | Responsabilidad |
|---|---|
| Alejandro Serrano | Análisis, SRS, SAD (4+1 vistas), modelo ER y diagramas UML |
| Víctor Eduardo Córdoba Bravo | Backend base, seguridad (JWT/roles), componentes reutilizables y esquema de BD |
| Verónica Hernández Francisco | Gestión Maestra, Compras e Inventario (Fase 3) |
| Andrés Marcelino Escobar | Ventas, Contabilidad, Reportería, QA y manuales (Fase 4) |

## Cómo ejecutar el sistema

### Opción 1 — Docker

```bash
cp .env.example .env   # edita .env y define tus contraseñas
docker compose up --build
```

Servicios: API `http://localhost:8080` · Swagger `http://localhost:8080/swagger-ui.html`
· PostgreSQL `5432` · Mailpit `http://localhost:8025`.

### Opción 2 — Manual (desarrollo)

Requisitos: **JDK 21+**, **Maven 3.9+**, **Node 20+**, **npm 10+**, **PostgreSQL 14+**.

```bash
# 1) Base de datos (una vez): crea la BD y el usuario techsupply/techsupply
createdb techsupply_erp

# 2) Backend (las migraciones Flyway crean y siembran el esquema)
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

- Cobertura (JaCoCo sobre la lógica de negocio de los módulos implementados): **81.7%**
  (Compras 90.3% · Inventario 83.3% · Maestra 89.4% · Ventas 70.8% · Contabilidad 75.2% · Reportería 83.7%).
  `jacoco:check` exige ≥ 70% y detiene la compilación por debajo de ese umbral
  (configuración en `backend/pom.xml`).
- Trazabilidad requisito → criterio de aceptación → prueba:
  `docs/testing/matriz-trazabilidad.md` (generada con `scripts/trazabilidad.py`).
- Pruebas de arquitectura (reglas de dependencia): 9/9 en verde.
- Reporte de cobertura: `backend/target/site/jacoco/index.html`.

## Equipo de desarrollo

- Alejandro Serrano
- Víctor Eduardo Córdoba Bravo
- Andrés Marcelino Escobar
- Verónica Hernández Francisco
