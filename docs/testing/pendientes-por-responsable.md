---
title: "Pendientes de pruebas por responsable"
date: "2026-12-16"
lang: es
---

Criterios de aceptación que **no** están cubiertos, ordenados por prioridad (Must primero).

## Vero / Marce (clientes)

9 criterios por cubrir.

| Pri. | RF | CA | Estado | Qué falta |
|---|---|---|---|---|
| Must | RF-001 | CA-001-2 | PENDIENTE | Dado un producto existente; cuando se intenta cambiar su SKU; entonces el sistema lo impide |
| Must | RF-001 | CA-001-3 | PENDIENTE | Dado un producto con precio negativo o descripción vacía; cuando se intenta guardar; entonces el sistema lo r… |
| Must | RF-001.1 | CA-001.1-1 | PENDIENTE | Dado un producto con movimientos de inventario; cuando se elimina; entonces el sistema lo da de baja de forma… |
| Must | RF-001.1 | CA-001.1-2 | PENDIENTE | Dado un producto inactivo; cuando se captura en una cotización nueva; entonces el sistema lo rechaza; los doc… |
| Must | RF-001.2 | CA-001.2-1 | PENDIENTE | Dado un umbral mínimo negativo; cuando se intenta guardar; entonces el sistema lo rechaza |
| Must | RF-002 | CA-002-2 | PENDIENTE | Dado una orden de compra emitida con un producto a 120; cuando se consulta el histórico de precios del provee… |
| Must | RF-002 | CA-002-3 | PENDIENTE | Dado un identificador fiscal ya registrado; cuando se captura en otro proveedor; entonces el sistema rechaza… |
| Must | RF-007 | CA-007-1 | PENDIENTE | Dado un producto asignado a una subfamilia; cuando se filtran los productos por esa subfamilia; entonces el p… |
| Must | RF-007 | CA-007-2 | PENDIENTE | Dado un producto con proveedor principal; cuando se filtran los productos por ese proveedor; entonces el prod… |

## Vero

30 criterios por cubrir.

| Pri. | RF | CA | Estado | Qué falta |
|---|---|---|---|---|
| Must | RF-008 | CA-008-1 | PENDIENTE | Dado un producto con umbral 20 y existencia total 25, sin requisición abierta; cuando una salida deja la exis… |
| Must | RF-008 | CA-008-2 | PENDIENTE | Dado el mismo producto con una requisición PENDIENTE; cuando una nueva salida deja la existencia en 12; enton… |
| Must | RF-008 | CA-008-3 | PENDIENTE | Dado una requisición generada; cuando se genera; entonces el rol de Compras recibe una notificación en la apl… |
| Must | RF-008.1 | CA-008.1-1 | PENDIENTE | Dado una requisición PENDIENTE; cuando el gerente la aprueba; entonces pasa a APROBADA y queda registrado usu… |
| Must | RF-008.1 | CA-008.1-2 | PENDIENTE | Dado una requisición PENDIENTE; cuando el gerente la rechaza sin motivo; entonces el sistema rechaza la acció… |
| Must | RF-009 | CA-009-1 | PENDIENTE | Dado una requisición APROBADA de un producto con proveedor principal; cuando el gerente genera la orden; ento… |
| Must | RF-009 | CA-009-2 | PENDIENTE | Dado una orden en BORRADOR; cuando el gerente la emite; entonces pasa a EMITIDA, se envía el correo al provee… |
| Must | RF-009 | CA-009-3 | PENDIENTE | Dado una orden EMITIDA; cuando se intenta modificar una línea; entonces el sistema lo impide y muestra el mot… |
| Must | RF-010 | CA-010-1 | PENDIENTE | Dado una orden EMITIDA con 100 unidades pendientes; cuando se reciben 60 unidades aceptadas al precio de la o… |
| Must | RF-010 | CA-010-2 | PENDIENTE | Dado la misma orden; cuando se reciben 41 unidades con tolerancia 0 %; entonces el sistema rechaza el registr… |
| Must | RF-010 | CA-010-3 | PENDIENTE | Dado una línea con precio de recepción distinto del de la orden; cuando se registra la recepción; entonces la… |
| Must | RF-010 | CA-010-4 | PENDIENTE | Dado unidades marcadas RECHAZADA; cuando se confirma la recepción; entonces esas unidades no generan entrada… |
| Must | RF-010 | CA-010-5 | PENDIENTE | Dado la última línea pendiente se completa; cuando se confirma la recepción; entonces la orden pasa a RECIBIDA |
| Must | RF-013 | CA-013-1 | PENDIENTE | Dado una recepción aceptada por 10 000 más IVA; cuando se confirma; entonces se crea una cuenta por pagar con… |
| Must | RF-013 | CA-013-2 | PENDIENTE | Dado una cuenta por pagar creada; cuando se consulta el asiento; entonces se puede navegar de la recepción a… |
| Must | RF-014 | CA-014-1 | PENDIENTE | Dado un producto con existencia 50 en el almacén A; cuando se registra una salida de 10 por venta; entonces l… |
| Must | RF-014 | CA-014-3 | PENDIENTE | Dado un movimiento ya registrado; cuando se intenta editarlo o borrarlo; entonces el sistema lo impide; solo… |
| Must | RF-014 | CA-014-4 | PENDIENTE | Dado dos salidas simultáneas de 30 sobre existencia 50; cuando se procesan al mismo tiempo; entonces solo una… |
| Must | RF-014.1 | CA-014.1-1 | PENDIENTE | Dado un producto con movimientos en dos almacenes; cuando se consulta su kardex; entonces se listan todos los… |
| Must | RF-015 | CA-015-1 | PENDIENTE | Dado un ajuste sin motivo; cuando se intenta guardar; entonces el sistema exige el motivo |
| Must | RF-015 | CA-015-2 | PENDIENTE | El asiento lo cubre EscuchaContabilidadTest#contabilizaAjustesPositivoYNegativo; falta la mitad de inventario (salida AJUSTE_NEGATIVO). Vero: etiquetar su prueba |
| Must | RF-015 | CA-015-3 | PENDIENTE | Dado un ajuste que supera el monto configurado; cuando lo registra un almacenista; entonces queda pendiente h… |
| Must | RF-017 | CA-017-1 | PENDIENTE | Dado un producto con umbral 20; cuando la existencia llega a 20; entonces se genera una alerta de stock bajo… |
| Should | RF-009.1 | CA-009.1-1 | PENDIENTE | Dado un proveedor y un producto válidos; cuando el gerente crea una orden manual; entonces la orden queda en… |
| Should | RF-011 | CA-011-1 | PENDIENTE | Dado unidades aceptadas de una recepción ya confirmada; cuando se registra la devolución; entonces se genera… |
| Should | RF-016 | CA-016-1 | PENDIENTE | Dado un almacén con existencias; cuando se crea un conteo de clase A; entonces el conteo incluye los producto… |
| Should | RF-018 | CA-018-1 | PENDIENTE | Dado un conjunto de productos con consumo anual conocido; cuando se calcula la clasificación; entonces a acum… |
| Should | RF-018 | CA-018-2 | PENDIENTE | Dado costo de ventas de 120 000 e inventario promedio de 30 000; cuando se calcula la rotación; entonces el r… |
| Should | RF-019 | CA-019-1 | PENDIENTE | Dado un lector de códigos de barras tipo teclado; cuando se escanea un SKU en la búsqueda de productos; enton… |
| Should | RF-019 | CA-019-2 | PENDIENTE | Dado un producto existente; cuando se solicita su etiqueta; entonces se genera un PDF imprimible con el códig… |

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

