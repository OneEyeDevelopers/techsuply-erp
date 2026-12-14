---
title: "Guion de Pruebas End-to-End (E2E-01 a E2E-05)"
author: "Andres Marcelino Escobar"
date: "2026-12-12"
lang: es
---

## 1. Preparacion del entorno

```bash
docker compose up -d --build
curl -fsS http://localhost:8080/actuator/health
```

Credenciales de prueba (migraciones Flyway, contraseña `password123`):
- **Administrador (`ADMIN`)**: `victor_admin`
- **Compras (`COMPRAS`)**: `laura_compras`
- **Logistica / Almacen (`LOGISTICA`)**: `vero_logistica`
- **Comercial / Ventas (`VENTAS`)**: `marce_comercial`
- **Contabilidad / Finanzas (`FINANZAS`)**: `carlos_contabilidad`
- **Auditoria (`AUDITOR`)**: `ana_auditoria`

## 2. Escenarios E2E

### E2E-01 — Flujo A: Aprovisionamiento completo (Requisicion -> OC -> Recepcion -> Inventario -> CXP -> Asiento)
1. Autenticacion (`POST /api/v1/auth/login`) como `laura_compras`.
2. Requisicion (`RF-008`, `RF-008.1`): crear (`POST /api/v1/requisiciones`) y aprobar (`POST /api/v1/requisiciones/{id}/aprobar`).
3. Orden de compra (`RF-009`): crear (`POST /api/v1/ordenes-compra`) y emitir (`POST /api/v1/ordenes-compra/{id}/emitir`).
4. Recepcion (`RF-010`): `POST /api/v1/recepciones` como `vero_logistica`.
5. Verificacion en Inventario (`GET /api/v1/inventario/existencias`) y Contabilidad (`GET /api/v1/contabilidad/asientos`: asiento `RECEPCION` `1103` + `1104` vs `2101`).

### E2E-02 — Flujo B: Ciclo comercial completo (Cotizacion -> OV -> Reserva -> Remision -> Factura -> Pago -> Asientos)
1. Cotizacion (`RF-020`): `POST /api/v1/cotizaciones` con `marce_comercial` y marcar vigente (`POST /api/v1/cotizaciones/{id}/vigente`).
2. Orden de venta y reserva (`RF-020`, `RF-021`, `RF-025`): convertir (`POST /api/v1/cotizaciones/{id}/convertir`) y confirmar (`POST /api/v1/ordenes-venta/{id}/confirmar`).
3. Remision (`RF-022`): `POST /api/v1/ordenes-venta/{id}/remitir` (descuenta inventario y contabiliza costo de ventas `5101` vs `1103`).
4. Facturacion (`RF-023`): `POST /api/v1/remisiones/{id}/facturar` (folio `FAC-` y asiento `1102` vs `4101` + `2102`).
5. Cobranza (`RF-025.1`): `POST /api/v1/facturas/{id}/pagos` (saldo `0.00`, estado `PAGADA` y asiento `1101` vs `1102`).

### E2E-03 — Ajuste de inventario y autorizacion financiera (`RF-015`, `RF-044.1`)
1. `vero_logistica` registra ajuste sobre el umbral (`POST /api/v1/inventario/ajustes`) -> estado `PENDIENTE_AUTORIZACION`.
2. Autoautorizacion por `vero_logistica` devuelve `403 Forbidden` (`CA-044.1-1`).
3. `carlos_contabilidad` autoriza (`CA-044.1-2`), actualiza stock, deja bitacora (`RF-045`) y contabiliza (`5102` vs `1103`).

### E2E-04 — Cierre de periodo y contraasiento (`RF-029.1`, `RF-032`)
1. `carlos_contabilidad` registra asiento manual (`POST /api/v1/contabilidad/asientos`) y contraasiento (`POST /api/v1/contabilidad/asientos/{id}/contraasiento`).
2. Cierra el periodo (`POST /api/v1/contabilidad/periodos/{id}/cerrar`); nuevos asientos en ese periodo son rechazados (`CA-032-1`).

### E2E-05 — Control RBAC y auditoria inmutable (`RF-044`, `RF-045`, `RF-046.1`)
1. `marce_comercial` recibe `403 Forbidden` al intentar registrar un asiento contable (`CA-044-1`).
2. `ana_auditoria` consulta `GET /api/v1/auditoria` filtrando por usuario y periodo (`CA-045-4`).
3. `POST /api/v1/auth/logout` revoca el `refreshToken` e impide renovacion posterior (`CA-046.1-5`).
