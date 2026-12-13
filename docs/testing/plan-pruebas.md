---
title: "Plan de Pruebas del Sistema — TechSupply ERP (RD-009)"
author: "Andrés Marcelino Escobar"
date: "2026-12-12"
lang: es
---

## 1. Alcance

Este Plan de Pruebas (`RD-009`) define la estrategia, criterios, entorno, casos y cronograma para verificar la calidad funcional, estructural, de seguridad y de rendimiento de **TechSupply ERP** (backend Spring Boot 3.4.5, PostgreSQL 16 y frontend React/TypeScript).

- **Dentro del alcance (MVP)**:
  - **66 Requisitos Funcionales (`RF-001` a `RF-066`)** y **152 Criterios de Aceptación (`CA-xxx-n`)** definidos en la sección 11.3 de la Especificación de Requisitos de Software (SRS).
  - Flujos transaccionales de extremo a extremo: Aprovisionamiento (`Compras -> Inventario -> CXP -> Contabilidad`), Ciclo Comercial (`Cotización -> Orden de Venta -> Reserva -> Remisión -> Factura -> Cobranza -> Asientos`), Ajustes con doble autorización, Cierre de periodo contable y Control de acceso basado en roles (`RBAC`) con bitácora inmutable.
  - Pruebas de arquitectura en capas (ArchUnit), cobertura de código (`JaCoCo`) y carga/concurrencia (`k6`).
- **Fuera del alcance (Recortado MVP conforme a SRS 9.3)**:
  - Criterios asociados a funcionalidades diferidas fuera del alcance MVP (`CA-026-*`, `CA-027`, `CA-033-*`, `CA-035-*`, `CA-036-*`, `CA-037-*`, `CA-038-*`), registrados explícitamente como `RECORTADO` en la matriz de trazabilidad.

## 2. Estrategia de Pruebas (Tabla 10.1)

| Nivel / Tipo de prueba | Objetivo | Herramientas | Métrica / Umbral objetivo | Responsable |
|---|---|---|---|---|
| **Pruebas Unitarias** | Validar reglas de negocio, cálculos financieros (IVA, CPP, comisiones, crédito) y validadores de dominio aislados | JUnit 5, Mockito | 100 % de pruebas en verde; 0 regresiones | Equipo Backend / QA |
| **Pruebas de Arquitectura** | Garantizar aislamiento entre módulos, dependencias permitidas y convenciones de capas | ArchUnit (`ArquitecturaTest`) | 9/9 reglas arquitectónicas aprobadas | Líder Técnico / QA |
| **Pruebas de Integración y Seguridad** | Verificar persistencia JPA/Flyway, publicación de eventos de dominio y restricciones `@PreAuthorize` por rol | Spring Boot Test, Spring Security Test | 100 % de endpoints protegidos bloquean acceso no autorizado (`403`) | Equipo Backend / QA |
| **Cobertura de Código** | Medir líneas ejecutadas en servicios de negocio (`*/negocio/*`) y escuchas de integración | JaCoCo (`mvn clean verify`) | **Cobertura de líneas ≥ 70 %** (`jacoco:check`) | QA / CI |
| **Pruebas End-to-End (E2E)** | Validar flujos completos multi-rol contra base de datos PostgreSQL real y migraciones Flyway | Docker Compose, Bash + `curl` (`scripts/e2e-flujos.sh`) | 5 escenarios (`E2E-01` a `E2E-05`) exitosos y balance cuadrado | QA |
| **Pruebas de Rendimiento** | Evaluar latencia bajo concurrencia en consultas operativas y reportes financieros | `k6` (`scripts/carga-k6.js`) | Consultas **p95 < 2 s**, Reportes **p95 < 5 s**, Errores **< 1 %** | QA |
| **Pruebas Manuales / UI** | Verificar usabilidad, flujos visuales en navegador y exportación de documentos (PDF/CSV) | Navegador web, Checklist manual por CA | 100 % de CA críticos sin defectos bloqueantes abiertos | QA / Equipo |

## 3. Entorno de Pruebas

- **Sistema Operativo / Host**: Fedora Linux (x86_64) con Docker Engine y Docker Compose.
- **Runtime Backend**: OpenJDK 21 (`Temurin 21`), Spring Boot `3.4.5`, Maven `3.9`.
- **Base de Datos**: PostgreSQL `16-alpine` inicializada con 8 migraciones idempotentes de Flyway (`V1` a `V8`), incluyendo catálogo contable, productos, almacenes y 6 usuarios de prueba por rol (`victor_admin`, `laura_compras`, `vero_logistica`, `marce_comercial`, `carlos_contabilidad`, `ana_auditoria`).
- **Servicios auxiliares**: Mailpit (`SMTP 1025` / UI `8025`) para verificación de notificaciones salientes.

## 4. Criterios de Entrada y Salida

### Criterios de Entrada
1. Código compilando sin errores (`mvn test-compile`) en la rama de integración.
2. Migraciones Flyway aplicadas limpiamente sobre una instancia nueva de PostgreSQL 16.
3. Matriz de trazabilidad sincronizada con los criterios de aceptación de la sección 11.3 del SRS.

### Criterios de Salida
1. Ejecución exitosa de `mvn clean verify` con **0 fallos y 0 errores** en JUnit/Surefire.
2. Cumplimiento del umbral de cobertura de código **≥ 70 %** verificado automáticamente por `jacoco:check`.
3. Ejecución satisfactoria de la suite E2E (`scripts/e2e-flujos.sh`) con evidencia registrada en `docs/testing/evidencia-e2e.log`.
4. Cumplimiento de los umbrales de rendimiento en consultas (`p95 < 2 s`) y reportes (`p95 < 5 s`).
5. **Cero (0) defectos de severidad Crítica o Alta** abiertos al momento del cierre.

## 5. Casos de Prueba y Trazabilidad

- **Pruebas automatizadas por CA**: vinculadas mediante anotaciones `@DisplayName("CA-0xx-n: ...")` y consolidadas automáticamente en `docs/testing/matriz-trazabilidad.md` mediante `scripts/trazabilidad.py`.
- **Escenarios E2E (`docs/testing/guion-e2e.md`)**:
  - `E2E-01`: Ciclo completo de aprovisionamiento (`Requisición -> OC -> Recepción -> Existencias -> Asiento contable`).
  - `E2E-02`: Ciclo comercial completo (`Cotización -> Orden de venta -> Reserva -> Remisión -> Factura -> Cobranza`).
  - `E2E-03`: Ajuste de inventario con segregación de funciones y autorización financiera (`403` ante autoautorización).
  - `E2E-04`: Asiento manual, contraasiento y bloqueo en periodo contable cerrado.
  - `E2E-05`: Control RBAC entre roles, consulta de auditoría y revocación de `refreshToken` en logout.

## 6. Calendario de Ejecución

| Fase | Actividades principales | Entregables | Estado |
|---|---|---|---|
| **Fase 1 (Semanas 1-2)** | Estructura QA, script de auditoría `trazabilidad.py`, etiquetado `@DisplayName` y Matriz v0.1 | `scripts/trazabilidad.py`, `matriz-trazabilidad.md` | Completado |
| **Fase 2 (Semana 3)** | Ampliación de pruebas unitarias/seguridad, umbral `jacoco:check` (70 %) y suite E2E Docker | `jacoco/`, `scripts/e2e-flujos.sh`, `evidencia-e2e.log` | Completado |
| **Fase 3 (Semana 4)** | Pruebas de carga (`k6`), formalización de Plan (`RD-009`), checklist manual y cierre de defectos | `plan-pruebas.md`, `resultados-rendimiento.md`, `reporte-ejecucion-defectos.md` | Completado |
