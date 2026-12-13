---
title: "Reporte de Ejecución de Pruebas, Checklist Manual y Registro de Defectos (RD-009)"
author: "Andrés Marcelino Escobar"
date: "2026-12-12"
lang: es
---

## 1. Resumen Ejecutivo de Ejecución (`mvn clean verify` + E2E + Carga)

| Suite / Verificación | Comando ejecutado | Ejecutadas | Exitosas | Fallidas | Estado |
|---|---|---:|---:|---:|---|
| **Pruebas Unitarias, Arquitectura e Integración** | `cd backend && mvn clean verify` | 260 | 260 | 0 | **APROBADO** |
| **Verificación de Cobertura de Código** | `jacoco:check` (umbral mínimo 70 % líneas) | 55 clases | 55 | 0 | **APROBADO (≥ 70 %)** |
| **Pruebas End-to-End API (Docker Compose)** | `./scripts/e2e-flujos.sh` | 4 bloques (`E2E-01..05`) | 4 | 0 | **APROBADO** |
| **Pruebas de Rendimiento y Carga** | `scripts/carga-k6.js` (runner concurrente) | 400 peticiones | 400 | 0 | **APROBADO (0 % error)** |

### Estado de Cobertura de Criterios de Aceptación (Matriz de Trazabilidad)

- **Criterios de Aceptación verificados automáticamente (`APROBADO`)**: **58 / 152 (38.2 %)**
- **Requisitos Funcionales cubiertos al 100 %**: **15 / 66 (22.7 %)**
- **Criterios fuera de alcance MVP (`RECORTADO`, SRS 9.3)**: **25 / 152**
- **Criterios pendientes de automatización UI / validación manual (`NO IMPLEMENTADO` / `PENDIENTE`)**: **69 / 152** (detallados en `docs/testing/pendientes-por-responsable.md` y verificables mediante el checklist de la sección 2).

---

## 2. Checklist Manual de Verificación por Módulo y CA

Este checklist guía la validación manual en interfaz web y pruebas exploratorias para los criterios que involucran interacción de usuario, generación de archivos o flujos multi-paso:

### Módulo 1: Seguridad, Autenticación y Auditoría (`RF-044` a `RF-046.1`)
- [x] **CA-044-1**: Verificar que un usuario con rol `VENTAS` recibe `403 Forbidden` al intentar registrar un asiento contable manual (verificado en `AsientoControllerSecurityTest` y `e2e-flujos.sh`).
- [x] **CA-045-3**: Verificar que el inicio de sesión con contraseña incorrecta incrementa `intentos_fallidos` y registra evento en auditoría (`ServicioSesionesTest`).
- [x] **CA-046.1-1 / CA-046.1-5**: Confirmar emisión de `accessToken` (15 min) + `refreshToken` y revocación efectiva tras `POST /api/v1/auth/logout`.
- [ ] **CA-045-4**: Validar en la vista de Auditoría el filtrado combinado por usuario, módulo y rango de fechas y su exportación.

### Módulo 2: Catálogos Maestros (`RF-001` a `RF-006`)
- [x] **CA-001-1**: Confirmar generación automática de SKU con prefijo de línea raíz al crear un producto sin SKU (`ProductoServiceTest`).
- [x] **CA-002-1 / CA-005-1**: Confirmar alta de proveedores y almacenes con validación de unicidad y bitácora de creación.
- [ ] **CA-003-1 / CA-004-1**: Validar en formulario frontend el alta y edición de clientes con límite de crédito y condiciones de pago.

### Módulo 3: Compras e Inventario (`RF-008` a `RF-017`)
- [x] **CA-014-2 / CA-014.2-1 / CA-014.2-2**: Verificar cálculo de disponibilidad (`física - reservada`) y bloqueo de salidas o reservas que excedan el disponible (`ExistenciaTest`).
- [ ] **CA-008-1 / CA-009-1 / CA-010-1**: Ejecutar flujo completo en UI: crear requisición -> aprobar -> generar orden de compra -> registrar recepción parcial y confirmar incremento de existencias.
- [ ] **CA-015-1 / CA-044.1-2**: Registrar ajuste de inventario superior al umbral como `vero_logistica` y aprobarlo como `carlos_contabilidad`.

### Módulo 4: Ventas, Facturación y Cobranza (`RF-020` a `RF-025.1`)
- [x] **CA-020-1 / CA-021-1 / CA-023-1**: Verificar cálculo de IVA, conversión de cotización a orden de venta y generación de factura con saldo inicial (`CalculadoraIvaTest`, `OrdenVentaServiceTest`, `FacturaYPagoServiceTest`).
- [ ] **CA-022-1 / CA-025.1-1**: Validar en UI la emisión de remisión con descuento de stock y el registro de abonos hasta liquidar factura (`saldo = 0.00`, estado `PAGADA`).

### Módulo 5: Contabilidad y Reportería (`RF-028` a `RF-043`)
- [x] **CA-029.1-2 / CA-029.3-1 / CA-032-1**: Verificar partida doble en asientos manuales, cálculo de costo promedio ponderado (`10x100 + 10x120 = 110`) y bloqueo de asientos en periodos cerrados.
- [x] **CA-030-1 / CA-031-1**: Confirmar que el Balance de Prueba responde cuadrado (`"cuadrado": true`) en el periodo fiscal activo.
- [ ] **CA-039-1 / CA-041-1**: Descargar reporte exportable en formato CSV y PDF desde `/api/v1/reporteria/reportes/{clave}/exportar` y validar formato legible.

---

## 3. Registro de Defectos Encontrados y Resueltos

| ID | Severidad | Módulo / Componente | Descripción del defecto | Solución aplicada | Commit | Estado |
|---|---|---|---|---|---|---|
| **DEF-001** | **Alta** | `reporteria` / `DashboardService` | Al desplegar el backend en contenedor Docker (`java -jar app.jar`), Spring Boot fallaba al iniciar con `BeanCreationException: No default constructor found` debido a que `DashboardService` tenía dos constructores (producción y pruebas con `Clock`) sin anotación `@Autowired`. | Se añadió `@Autowired` en el constructor público de 3 parámetros de `DashboardService` (y servicios auxiliares de reportería) para desambiguar la inyección de dependencias. | `6013cb6` | **Resuelto** |
| **DEF-002** | **Media** | `qa` / Suite JUnit (`@DisplayName`) | 12 métodos de prueba en Ventas, Contabilidad, Reportería y Clientes tenían etiquetas `@DisplayName` sin prefijo `CA-0xx-n:` o con formato inconsistente (`CA-017` sin número de criterio), impidiendo el cruce automático en la matriz de trazabilidad. | Se estandarizaron las anotaciones `@DisplayName("CA-0xx-n: ...")` mediante `scripts/trazabilidad.py` y actualización directa de las clases de prueba, logrando trazabilidad automática con Surefire. | `019c1f8` | **Resuelto** |
| **DEF-003** | **Baja** | `qa` / `scripts/e2e-flujos.sh` | En la primera versión del script E2E, las rutas de consulta usaban prefijos de módulo (`/api/v1/maestra/productos`, `/api/v1/compras/ordenes`) y credenciales de ejemplo desactualizadas respecto a las semillas de Flyway (`V2__seed.sql`). | Se actualizaron las rutas reales de los controladores REST (`/api/v1/productos`, `/api/v1/ordenes-compra`, `/api/v1/cotizaciones`, `/api/v1/auditoria`) y la contraseña semilla `password123`, dejando los 4 bloques E2E en verde. | `6013cb6` | **Resuelto** |
