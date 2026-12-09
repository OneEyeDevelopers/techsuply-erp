# Hand-off de Vero → Marce: Contratos de integración (Fase 3 → Fase 4)

> Preparado por **Vero (Veronicahf)** al cierre del Sprint 3. Rama de trabajo:
> `feature/compras-inventario`. Este documento reúne todo lo que Ventas,
> Contabilidad y QA necesitan para construir sobre los módulos de Maestra,
> Compras e Inventario sin duplicar lógica.

## 1. Estado de la rama

- Rama: `feature/compras-inventario` (pendiente de push al hacer merge a `develop`).
- Migraciones Flyway aplicadas: **V1 a V6**. Regla de equipo: **nunca editar una
  migración aplicada**; Marce crea **V7__ventas…** en adelante.
- API documentada automáticamente: Swagger UI en `http://localhost:8080/swagger-ui.html`.

## 2. Eventos de dominio (bus de integración)

Los módulos se integran con eventos de Spring (`comun/eventos`, publicados con
`PublicadorEventos` y serializados con `JsonCodec`).

### Publicados por Compras / Inventario (Vero)

| Evento | Cuándo | Quién lo consume |
|---|---|---|
| `StockBajoDetectado(productoId, existencia, minimo)` | Stock cae al umbral tras un movimiento o en el barrido diario (6 a.m.) | `EscuchaCompras`: genera requisición automática con la cantidad de reorden (RF-008) |
| `RecepcionConfirmada(recepcionId)` | Recepción autorizada y aplicada | `EscuchaContabilidad`: asiento de CxP |
| `DevolucionRegistrada(devolucionId)` | Devolución a proveedor registrada (RN-C08) | `EscuchaContabilidad`: cancelación proporcional de CxP |
| `OrdenCompraEmitida` | Emisión de OC | Contabilidad (compromiso) |
| `AjusteAutorizado(ajusteId)` | **Todo** ajuste aplicado al inventario (automático ≤ $5,000 o autorizado > $5,000, RN-S11) | Contabilidad |
| `EventoContable(origen, origenId, origenNumero, periodoId, usuarioId, partidas)` | Contrato genérico de asientos (mínimo 2 partidas) | Módulo de Contabilidad |

### Que Ventas debe publicar (ganchos ya listos)

| Evento | Cuándo | Ya implementado en Inventario |
|---|---|---|
| `OrdenConfirmada` | Cliente confirma una orden de venta | `EscuchaInventario.reservar(...)` (no-op documentado) + `InventarioApi.reservar(productoId, almacenId, cantidad)` |
| `RemisionEmitida` | Se genera la remisión de despacho | `EscuchaInventario.despachar(...)` (no-op) + `InventarioApi.registrarSalidaVenta(...)` |

> Importante: la recepción **ya aplica stock dentro de la transacción** de
> `OrdenCompraService`; `EscuchaInventario.recibir` es un no-op a propósito
> para no duplicar existencias. Marce debe decidir si las ventas aplican stock
> por evento o por API directa, pero nunca ambas.

## 3. InventarioApi (para Ventas)

Interfaz `com.techsupply.erp.inventario.api.InventarioApi` disponible por DI:

- `consultarDisponibilidad(productoId, almacenId)` y `consultarDisponibilidadTotal(productoId)`
- `reservar(productoId, almacenId, cantidad)` / `liberar(productoId, almacenId, cantidad)`
- `registrarSalidaVenta(productoId, almacenId, cantidad, remisionId, usuarioId)`
- `consultarAjuste(ajusteId)` → `AjusteContableDto` (tipo, cantidad, costo y monto) para el asiento.

La salida por venta usa el **costo promedio**, registra el movimiento con motivo
`VENTA` (alimenta ABC y rotación), evalúa stock bajo y publica `StockBajoDetectado`.

### ComprasApi (para Contabilidad)

Interfaz `com.techsupply.erp.compras.api.ComprasApi`, métodos de lectura que
devuelven **DTOs planos** (no entidades, para respetar AR-05):

- `consultarRecepcion(recepcionId)` → `RecepcionContableDto` (proveedor, base, IVA, total).
- `consultarDevolucion(devolucionId)` → `DevolucionContableDto` (proveedor, base, IVA, total).
- `consultarOrden(ordenId)` → `OrdenContableDto` (proveedor, base, IVA, total) para el compromiso.

`EscuchaContabilidad` puede leer estos datos con las APIs y llamar a un método
nuevo de `ContabilidadApi`; Contabilidad resuelve periodo y cuentas por código.
Los listeners son síncronos: un fallo revierte el documento origen (RN-F02).

## 4. Endpoints útiles para Ventas / Dashboards

- `GET /api/v1/inventario/existencias?q=&almacenId=&stockBajo=&page=&size=` → `disponible`, `cantidadReservada`, `costoPromedio`, `umbralMinimo`.
- `GET /api/v1/inventario/resumen` → indicadores KPI (unidades, valor, alertas).
- `GET /api/v1/inventario/movimientos`, `/kardex/{productoId}`, `/analisis-abc`, `/rotacion`.
- `GET /api/v1/productos`, `GET /api/v1/proveedores`, `GET /api/v1/almacenes` (catálogos).

## 5. Convenciones de código (mantener)

1. Paquetes por módulo: `api` (DTOs/contratos), `datos` (repos), `dominio`
   (entidades y reglas de invariante), `negocio` (servicios), `rest` (controladores).
2. DTOs como `record` con validación Bean Validation y anotaciones Swagger.
3. `@PreAuthorize("hasAnyRole('ADMIN','…')")` por endpoint.
4. Auditoría con `ServicioAuditoria`; **auditar DTOs planos, no entidades con
   grafos JPA** (el JSON recursivo rompe).
5. Folios con `GeneradorSecuenciasService.generarFolio(tipo, prefijo)`; no tocar
   secuencias sembradas.
6. Integración entre módulos: eventos (`PublicadorEventos`) o interfaces de
   módulo (`InventarioApi`, `GestionMaestraApi`, `ComprasApi`). Nunca repos
   ajenos.

## 6. Datos de demostración actuales (BD local)

- Usuarios (contraseña `password123`): `victor_admin` (ADMIN),
  `vero_logistica` (COMPRAS, LOGISTICA, ALMACEN), `laura_compras` (COMPRAS),
  `marce_comercial` (VENTAS), `direccion_gerencia` (DIRECCION).
- Inventario: 11 productos en 2 almacenes; `AJT-000013` aprobado (stock en 42
  para NET-000002); `CNT-000001` y `CNT-000002` cerrados.
- Alerta activa: **Stock bajo RED-000001** (Router, 3 unidades, umbral 5).
- `REQ-000002` PENDIENTE (generada automáticamente por RF-008 con cantidad de
  reorden 20). `OC-000001` PARCIALMENTE RECIBIDA; `REC-000001` CONFIRMADA con
  devolución `DEV-000001`.
- Estos datos permiten demostrar de punta a punta: requisición automática →
  aprobación → OC → recepción → devolución → kardex.

## 7. Requisitos y cómo correr el sistema

Necesitas: **JDK 17+** (se usa Java 25), **Maven 3.9+**, **Node 20+**, **npm 10+** y
**PostgreSQL 14+** con una base `techsupply_erp` y usuario `techsupply`/`techsupply`.
Las migraciones Flyway crean y siembran el esquema automáticamente al arrancar
el backend.

```bash
# 1) Base de datos (una vez): crea la BD y el usuario techsupply/techsupply

# 2) Backend (perfil postgres)
cd backend
DB_URL=jdbc:postgresql://localhost:5432/techsupply_erp DB_USERNAME=techsupply DB_PASSWORD=techsupply SECURITY_JWT_SECRET=techsupply-dev-secret-key-2026-vero mvn spring-boot:run -Dspring-boot.run.profiles=postgres

# 3) Frontend (otra terminal)
cd frontend
npm install
npm start -- --host 127.0.0.1
# abrir http://localhost:4200  (NO 127.0.0.1: CORS rechaza ese origen)
```

Swagger/OpenAPI: `http://localhost:8080/swagger-ui.html`

## 8. Calidad al cierre de Vero

- `mvn -B test`: **185 pruebas, 0 fallos** (incluye ArquitecturaTest 9/9).
- Cobertura reportada por JaCoCo (configurada en `backend/pom.xml` con
  `includes` sobre la lógica de negocio de los módulos de la Fase 3):
  **86.8%** — Compras 90.3%, Inventario 83.9%, Maestra 87.5%.
- Cuando Marce implemente Ventas, Contabilidad, Nómina y Reportería, deberá
  agregar sus paquetes `negocio` a los `includes` de jacoco y probarlos para
  mantener el promedio arriba del 70%.

## 9. Pendientes de Vero que Marce puede requerir

- `EscuchaInventario.reservar/despachar` se implementan cuando Ventas publique
  `OrdenConfirmada`/`RemisionEmitida` (las firmas ya están).
- Los asientos contables de recepción/devolución/emisión de OC los construye
  Marce en Contabilidad consumiendo los eventos de la sección 2.
- El listado global de devoluciones está en `GET /api/v1/devoluciones`.
