---
title: "Pendientes de pruebas por responsable"
date: "2026-12-16"
lang: es
---

Criterios de aceptación que **no** están cubiertos, ordenados por prioridad (Must primero).

## Vero / Marce (clientes)

4 criterios por cubrir.

| Pri. | RF | CA | Estado | Qué falta |
|---|---|---|---|---|
| Must | RF-001.1 | CA-001.1-2 | PENDIENTE | Dado un producto inactivo; cuando se captura en una cotización nueva; entonces el sistema lo rechaza; los doc… |
| Must | RF-002 | CA-002-3 | PENDIENTE | Dado un identificador fiscal ya registrado; cuando se captura en otro proveedor; entonces el sistema rechaza… |
| Must | RF-007 | CA-007-1 | PENDIENTE | Dado un producto asignado a una subfamilia; cuando se filtran los productos por esa subfamilia; entonces el p… |
| Must | RF-007 | CA-007-2 | PENDIENTE | Dado un producto con proveedor principal; cuando se filtran los productos por ese proveedor; entonces el prod… |

## Vero

4 criterios por cubrir.

| Pri. | RF | CA | Estado | Qué falta |
|---|---|---|---|---|
| Must | RF-013 | CA-013-2 | PENDIENTE | Dado una cuenta por pagar creada; cuando se consulta el asiento; entonces se puede navegar de la recepción a… |
| Must | RF-014 | CA-014-3 | PENDIENTE | Dado un movimiento ya registrado; cuando se intenta editarlo o borrarlo; entonces el sistema lo impide; solo… |
| Must | RF-014 | CA-014-4 | PENDIENTE | Dado dos salidas simultáneas de 30 sobre existencia 50; cuando se procesan al mismo tiempo; entonces solo una… |
| Should | RF-019 | CA-019-1 | PENDIENTE | Dado un lector de códigos de barras tipo teclado; cuando se escanea un SKU en la búsqueda de productos; enton… |

## Marce

6 criterios por cubrir.

| Pri. | RF | CA | Estado | Qué falta |
|---|---|---|---|---|
| Must | RF-021 | CA-021-3 | PENDIENTE | GET de la orden no incluye remisión, factura ni pagos: ampliar DTO y probar |
| Must | RF-022 | CA-022-1 | PARCIAL | Se rechaza al confirmar, pero no al capturar la línea indicando la disponibilidad real |
| Must | RF-023 | CA-023-1 | NO IMPLEMENTADO | No existe plantilla ni PDF de factura (solo orden-compra, etiqueta y reporte) |
| Must | RF-028 | CA-028-3 | PENDIENTE | Falta prueba: cuenta con movimientos no se puede eliminar |
| Must | RF-029 | CA-029-5 | PENDIENTE | Falta prueba de atomicidad: si falla el asiento, no queda registrada la recepción (prueba de integración con Testcontainers) |
| Could | RF-038 | CA-038-1 | NO IMPLEMENTADO | Nómina y RR. HH. sin implementar (los listeners de NominaAprobada y NominaPagada no generan asiento). Cambiar a RECORTADO si el equipo lo decide (SRS 9.3) |

## Victor

11 criterios por cubrir.

| Pri. | RF | CA | Estado | Qué falta |
|---|---|---|---|---|
| Must | RF-044 | CA-044-2 | PENDIENTE | Dado un usuario con rol de Almacén; cuando abre el menú; entonces no ve las opciones de Contabilidad |
| Must | RF-044.1 | CA-044.1-1 | PENDIENTE | Dado un almacenista que capturó un ajuste sobre el monto configurado; cuando intenta autorizarlo; entonces el… |
| Must | RF-044.1 | CA-044.1-2 | PENDIENTE | Dado un ajuste capturado por un almacenista; cuando lo autoriza Finanzas; entonces se aplica, queda registrad… |
| Must | RF-045 | CA-045-1 | PENDIENTE | Dado un cliente con límite de crédito 50 000; cuando ventas lo cambia a 60 000; entonces la bitácora guarda u… |
| Must | RF-045 | CA-045-2 | PENDIENTE | Dado la bitácora; cuando se busca una operación para modificar o borrar un registro; entonces la API no la of… |
| Must | RF-045 | CA-045-4 | PENDIENTE | Dado el rol Auditor; cuando filtra la bitácora por usuario y periodo; entonces obtiene los registros que coin… |
| Must | RF-046.1 | CA-046.1-2 | PENDIENTE | Dado cinco intentos fallidos consecutivos; cuando se hace un sexto intento correcto; entonces la cuenta está… |
| Must | RF-046.1 | CA-046.1-3 | PENDIENTE | Dado un token de acceso vencido; cuando se llama a un servicio; entonces el servidor responde sin autorización |
| Must | RF-046.1 | CA-046.1-4 | PENDIENTE | Dado un token de renovación; cuando se usa para renovar la sesión; entonces se emite un token nuevo y el ante… |
| Must | RF-046.1 | CA-046.1-5 | PENDIENTE | Dado una sesión activa; cuando el usuario cierra sesión; entonces el token de renovación se revoca |
| Must | RF-046.1 | CA-046.1-6 | PENDIENTE | Dado un usuario desactivado; cuando intenta iniciar sesión; entonces el sistema lo rechaza |

