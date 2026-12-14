---
title: "Matriz de trazabilidad y resultados de pruebas"
subtitle: "TechSupply ERP — RD-012 / RD-009"
author: "Andres Marcelino Escobar"
date: "2026-12-12"
lang: es
toc: true
---

## Control de versiones

| Versión | Fecha | Autor | Cambio |
|---|---|---|---|
| 0.1 | 2026-12-12 | Andres Marcelino Escobar | Generada con `scripts/trazabilidad.py` |

## 1. Resumen

Fuente de verdad: sección 11.3 del SRS (requisitos y criterios de aceptación), pruebas automatizadas etiquetadas con el ID del CA (SRS 10.1) y `docs/testing/mapeo-ca.csv` para estados, componentes y notas. Los resultados provienen de los reportes de Surefire.

- Requisitos funcionales: **66**; criterios de aceptación: **152**.
- RF con todos sus CA cubiertos: **15 de 66 (22.7 %)** (meta SRS 10.2: ≥ 90 %).
- Solo Must + Should: 15 de 62 (24.2 %); solo Must: 10 de 40 (25.0 %).
- CA cubiertos (aprobados, ejecución pendiente o verificación manual): 58 de 152 (38.2 %).

| Módulo | RF | RF completos | CA | Aprobados | Etiquetados* | Manual | Parcial | Falla | Pendiente | No impl. |
|---|--:|--:|--:|--:|--:|--:|--:|--:|--:|--:|
| Gestión Maestra | 9 | 0 | 20 | 5 | 0 | 0 | 0 | 0 | 15 | 0 |
| Compras | 9 | 0 | 20 | 0 | 0 | 0 | 0 | 0 | 20 | 0 |
| Inventario | 8 | 1 | 19 | 6 | 0 | 0 | 0 | 0 | 13 | 0 |
| Ventas | 15 | 2 | 29 | 12 | 0 | 0 | 2 | 0 | 1 | 14 |
| Contabilidad | 11 | 7 | 27 | 21 | 0 | 0 | 0 | 0 | 2 | 4 |
| Nómina y RR. HH. | 3 | 0 | 9 | 0 | 0 | 0 | 0 | 0 | 0 | 9 |
| Reportería | 5 | 5 | 10 | 10 | 0 | 0 | 0 | 0 | 0 | 0 |
| Seguridad | 6 | 0 | 18 | 4 | 0 | 0 | 0 | 0 | 14 | 0 |

\* Etiquetado: tiene prueba automatizada, pero no se encontró su resultado de ejecución.

## 2. Leyenda de estados

| Estado | Significado |
|---|---|
| APROBADO | Existe prueba automatizada con el ID del CA y pasó en la última ejecución |
| ETIQUETADA | Existe prueba con el ID, sin resultado de ejecución disponible |
| MANUAL | Verificado a mano, con evidencia (captura o documento) |
| PARCIAL | Hay una prueba relacionada, pero no reproduce el escenario del SRS |
| FALLA | La prueba asociada falló |
| PENDIENTE | Implementado o por implementar, sin prueba |
| NO IMPLEMENTADO | La funcionalidad no existe (se documenta el motivo) |
| RECORTADO | Recortado formalmente (SRS 9.3) |

## 3. Matriz maestra

### 3.1 Gestión Maestra

Responsable: Vero / Marce (clientes)

| Requisito | Pri. | Sprint | CU | Componente / endpoint | CA | Escenario | Prueba automatizada | Estado |
|---|---|---|---|---|---|---|---|---|
| RF-001 | Must | Sprint 1 | CU-01 |  | CA-001-1 | Dado un producto nuevo de la línea "Memorias" sin SKU; cuando se guarda; entonces el sistema asigna un SKU con el prefijo de la línea y el siguiente consecutivo | ProductoServiceTest#crearGeneraSkuAutomaticoConPrefijoDeLineaRaiz | APROBADO |
|  |  |  |  |  | CA-001-2 | Dado un producto existente; cuando se intenta cambiar su SKU; entonces el sistema lo impide | — | PENDIENTE |
|  |  |  |  |  | CA-001-3 | Dado un producto con precio negativo o descripción vacía; cuando se intenta guardar; entonces el sistema lo rechaza e indica el campo con error | — | PENDIENTE |
| RF-001.1 | Must | Sprint 1 | CU-01 |  | CA-001.1-1 | Dado un producto con movimientos de inventario; cuando se intenta eliminar; entonces el sistema lo impide y ofrece darlo de baja | — | PENDIENTE |
|  |  |  |  |  | CA-001.1-2 | Dado un producto inactivo; cuando se crea una orden de venta nueva; entonces el producto no aparece entre los seleccionables, pero sigue visible en documentos anteriores | — | PENDIENTE |
| RF-001.2 | Must | Sprint 1 | CU-01 |  | CA-001.2-1 | Dado un umbral mínimo negativo; cuando se intenta guardar; entonces el sistema lo rechaza | — | PENDIENTE |
|  |  |  |  |  | CA-001.2-2 | Dado un producto sin umbral definido; cuando se evalúa el stock bajo; entonces no se genera requisición y se muestra una advertencia de configuración incompleta | EscuchaComprasTest#sinCantidadDeReordenNoGenera | APROBADO |
| RF-002 | Must | Sprint 1 | CU-02 |  | CA-002-1 | Dado un proveedor con todos los datos obligatorios; cuando se guarda; entonces queda en el catálogo con sus condiciones de pago | ProveedorServiceTest#crearGuardaYAudita | APROBADO |
|  |  |  |  |  | CA-002-2 | Dado una recepción confirmada de un producto a 120; cuando se consulta el histórico de precios; entonces aparece un registro con fecha, precio 120 y referencia a la orden | — | PENDIENTE |
|  |  |  |  |  | CA-002-3 | Dado un identificador fiscal ya registrado; cuando se captura en otro proveedor; entonces el sistema rechaza el duplicado | — | PENDIENTE |
| RF-003 | Must | Sprint 1 | CU-03 | POST /api/v1/clientes; GET /api/v1/clientes/{id} | CA-003-1 | Dado un cliente con límite de crédito negativo; cuando se intenta guardar; entonces el sistema lo rechaza | ClienteServiceTest#crearConDatosInvalidosLanza | APROBADO |
|  |  |  |  |  | CA-003-2 | Dado un cliente con límite 50 000 y saldo 40 000; cuando se consulta su historial; entonces muestra crédito disponible de 10 000, junto con sus pedidos y pagos | — | PENDIENTE |
| RF-004 | Must | Sprint 1 | CU-04 |  | CA-004-1 | Dado un usuario con rol de ventas; cuando consulta la ficha de un empleado; entonces el salario no se muestra | — | PENDIENTE |
|  |  |  |  |  | CA-004-2 | Dado un empleado cuyo puesto cambia; cuando se guarda el cambio; entonces el historial conserva el puesto anterior con su fecha de vigencia | — | PENDIENTE |
| RF-005 | Must | Sprint 1 | CU-05 |  | CA-005-1 | Dado un código de almacén ya existente; cuando se intenta repetir; entonces el sistema lo rechaza | AlmacenServiceTest#crearAlmacenGuardaYAudita | APROBADO |
|  |  |  |  |  | CA-005-2 | Dado un almacén con existencias; cuando se intenta desactivar; entonces el sistema lo impide | — | PENDIENTE |
| RF-006 | Should | Sprint 3 | CU-05 |  | CA-006-1 | Dado una ruta y dos zonas de entrega; cuando se asocian; entonces los clientes de esas zonas quedan vinculados a la ruta | — | PENDIENTE |
|  |  |  |  |  | CA-006-2 | Dado un cliente cuya zona no pertenece a ninguna ruta; cuando se crea un pedido; entonces el sistema muestra una advertencia de ruta no asignada | — | PENDIENTE |
| RF-007 | Must | Sprint 1 | CU-01 |  | CA-007-1 | Dado un producto; cuando se asigna a una subfamilia; entonces aparece al filtrar por su línea, su familia y su subfamilia | — | PENDIENTE |
|  |  |  |  |  | CA-007-2 | Dado un producto con precio 100 y costo promedio 80; cuando se consulta su clasificación; entonces margen de 20 %, rango medio | — | PENDIENTE |

### 3.2 Compras

Responsable: Vero

| Requisito | Pri. | Sprint | CU | Componente / endpoint | CA | Escenario | Prueba automatizada | Estado |
|---|---|---|---|---|---|---|---|---|
| RF-008 | Must | Sprint 2 | CU-06 |  | CA-008-1 | Dado un producto con umbral 20 y existencia total 25, sin requisición abierta; cuando una salida deja la existencia en 18; entonces se crea una requisición PENDIENTE con… | — | PENDIENTE |
|  |  |  |  |  | CA-008-2 | Dado el mismo producto con una requisición PENDIENTE; cuando una nueva salida deja la existencia en 12; entonces no se crea una segunda requisición | — | PENDIENTE |
|  |  |  |  |  | CA-008-3 | Dado una requisición generada; cuando se genera; entonces gerente de compras recibe notificación en la aplicación | — | PENDIENTE |
| RF-008.1 | Must | Sprint 2 | CU-06 |  | CA-008.1-1 | Dado una requisición PENDIENTE; cuando el gerente la aprueba; entonces pasa a APROBADA y queda registrado usuario y fecha en auditoría | — | PENDIENTE |
|  |  |  |  |  | CA-008.1-2 | Dado una requisición PENDIENTE; cuando el gerente la rechaza sin motivo; entonces el sistema rechaza la acción y exige un motivo | — | PENDIENTE |
| RF-009 | Must | Sprint 2 | CU-07 |  | CA-009-1 | Dado una requisición APROBADA de un producto con proveedor principal; cuando el gerente genera la orden; entonces se crea una orden en BORRADOR con el proveedor principa… | — | PENDIENTE |
|  |  |  |  |  | CA-009-2 | Dado una orden en BORRADOR; cuando el gerente la emite; entonces pasa a EMITIDA, se genera su documento PDF y se notifica al proveedor por correo | — | PENDIENTE |
|  |  |  |  |  | CA-009-3 | Dado una orden EMITIDA; cuando se intenta modificar una línea; entonces el sistema lo impide y muestra el motivo | — | PENDIENTE |
| RF-009.1 | Should | Sprint 4 | CU-07 |  | CA-009.1-1 | Dado un proveedor y un producto válidos; cuando el gerente crea una orden manual; entonces la orden queda en BORRADOR sin requisición asociada | — | PENDIENTE |
| RF-010 | Must | Sprint 2 | CU-08 |  | CA-010-1 | Dado una orden EMITIDA con 100 unidades pendientes; cuando se reciben 60 unidades aceptadas al precio de la orden; entonces la línea queda con 40 pendientes, la orden pa… | — | PENDIENTE |
|  |  |  |  |  | CA-010-2 | Dado la misma orden; cuando se reciben 41 unidades con tolerancia 0 %; entonces el sistema rechaza el registro por exceder lo pendiente | — | PENDIENTE |
|  |  |  |  |  | CA-010-3 | Dado una línea con precio de recepción distinto del de la orden; cuando se registra la recepción; entonces el sistema exige autorización del gerente antes de confirmarla | — | PENDIENTE |
|  |  |  |  |  | CA-010-4 | Dado unidades marcadas RECHAZADA; cuando se confirma la recepción; entonces esas unidades no generan entrada de inventario y requieren motivo | — | PENDIENTE |
|  |  |  |  |  | CA-010-5 | Dado la última línea pendiente se completa; cuando se confirma la recepción; entonces la orden pasa a RECIBIDA | — | PENDIENTE |
| RF-011 | Should | Sprint 4 | CU-09 |  | CA-011-1 | Dado unidades rechazadas de una recepción ya confirmada; cuando se registra la devolución; entonces se genera una salida de inventario por devolución y se reduce la cuen… | — | PENDIENTE |
| RF-012 | Should | Sprint 4 | CU-10 |  | CA-012-1 | Dado un proveedor con 10 recepciones registradas, 8 a tiempo; cuando se consulta su rendimiento; entonces muestra 80 % de entregas a tiempo, porcentaje de cumplimiento d… | — | PENDIENTE |
| RF-013 | Must | Sprint 2 | CU-11 |  | CA-013-1 | Dado una recepción aceptada por 10 000 más IVA; cuando se confirma; entonces se crea una cuenta por pagar con vencimiento según las condiciones del proveedor y un asient… | — | PENDIENTE |
|  |  |  |  |  | CA-013-2 | Dado una cuenta por pagar creada; cuando se consulta el asiento; entonces se puede navegar de la recepción a la orden de compra, la requisición y el asiento | — | PENDIENTE |
| RF-013.1 | Could | Semana final | CU-11 |  | CA-013.1-1 | Dado una cuenta por pagar de 11 600; cuando se registra un pago de 11 600; entonces el saldo queda en 0, la cuenta pasa a PAGADA y se genera un asiento con cargo a Prove… | — | PENDIENTE |
|  |  |  |  |  | CA-013.1-2 | Dado la misma cuenta con saldo de 4 000; cuando se intenta registrar un pago de 5 000; entonces el sistema rechaza el pago por exceder el saldo | — | PENDIENTE |

### 3.3 Inventario

Responsable: Vero

| Requisito | Pri. | Sprint | CU | Componente / endpoint | CA | Escenario | Prueba automatizada | Estado |
|---|---|---|---|---|---|---|---|---|
| RF-014 | Must | Sprint 2 | CU-13 |  | CA-014-1 | Dado un producto con existencia 50 en el almacén A; cuando se registra una salida de 10 por venta; entonces la existencia queda en 40 y el movimiento guarda producto, al… | — | PENDIENTE |
|  |  |  |  |  | CA-014-2 | Dado existencia 5; cuando se intenta una salida de 8; entonces el sistema rechaza la operación y la existencia no cambia | ExistenciaTest#salidaNoPuedeConsumirUnidadesReservadas | APROBADO |
|  |  |  |  |  | CA-014-3 | Dado un movimiento ya registrado; cuando se intenta editarlo o borrarlo; entonces el sistema lo impide; solo es posible un movimiento contrario | — | PENDIENTE |
|  |  |  |  |  | CA-014-4 | Dado dos salidas simultáneas de 30 sobre existencia 50; cuando se procesan al mismo tiempo; entonces solo una se confirma; la otra se rechaza por existencia insuficiente | — | PENDIENTE |
| RF-014.1 | Must | Sprint 2 | CU-12 |  | CA-014.1-1 | Dado un producto con movimientos en dos almacenes; cuando se consulta su kardex; entonces se listan todos los movimientos en orden cronológico, con saldo acumulado y su… | — | PENDIENTE |
| RF-014.2 | Must | Sprint 2 | CU-12 |  | CA-014.2-1 | Dado existencia física 40 y reserva de 15; cuando se consulta la disponibilidad; entonces muestra existencia disponible 25 | ExistenciaTest#disponibilidadRestaLasUnidadesReservadas | APROBADO |
|  |  |  |  |  | CA-014.2-2 | Dado disponible 25; cuando se intenta confirmar una orden de venta por 30; entonces el sistema rechaza la confirmación por disponibilidad insuficiente | ExistenciaTest#reservaNoPuedeSuperarLaDisponibilidad | APROBADO |
| RF-015 | Must | Sprint 2 | CU-14 |  | CA-015-1 | Dado un ajuste sin motivo; cuando se intenta guardar; entonces el sistema exige el motivo | — | PENDIENTE |
|  |  |  |  |  | CA-015-2 | Dado un ajuste negativo válido; cuando se confirma; entonces se registra una salida con motivo AJUSTE_NEGATIVO y se genera el asiento correspondiente | — | PENDIENTE |
|  |  |  |  |  | CA-015-3 | Dado un ajuste que supera el monto configurado; cuando lo registra un almacenista; entonces queda pendiente hasta que un rol superior lo autorice | — | PENDIENTE |
| RF-016 | Should | Sprint 4 | CU-15 |  | CA-016-1 | Dado productos clasificados A, B y C; cuando se programa el ciclo; entonces los productos de clase A reciben conteos con mayor frecuencia que los de clase C | — | PENDIENTE |
|  |  |  |  |  | CA-016-2 | Dado un conteo capturado con diferencia; cuando se compara con el sistema; entonces se muestra la diferencia por producto y se propone el ajuste, sin aplicarlo hasta ser… | InventarioServiceTest#cerrarConteoGeneraAjustesPendientes | APROBADO |
| RF-017 | Must | Sprint 2 | CU-16 |  | CA-017-1 | Dado un producto con umbral 20; cuando la existencia llega a 20; entonces se genera una alerta de stock bajo, visible en la aplicación y enviada por correo al gerente de… | — | PENDIENTE |
|  |  |  |  |  | CA-017-2 | Dado la alerta activa; cuando baja a 15; entonces no se genera una segunda alerta | InventarioServiceTest#alertaStockBajoNoSeDuplica | APROBADO |
|  |  |  |  |  | CA-017-3 | Dado un producto sin salidas hace 181 días; cuando corre la evaluación de obsolescencia; entonces el producto aparece en la lista de stock obsoleto | InventarioServiceTest#evaluarObsolescenciaMarcaProducto | APROBADO |
| RF-018 | Should | Sprint 4 | CU-17 |  | CA-018-1 | Dado un conjunto de productos con consumo anual conocido; cuando se calcula la clasificación; entonces a acumula 80 % del valor, B el siguiente 15 % y C el 5 % restante | — | PENDIENTE |
|  |  |  |  |  | CA-018-2 | Dado costo de ventas de 120 000 e inventario promedio de 30 000; cuando se calcula la rotación; entonces el resultado es 4 y 91.25 días de inventario | — | PENDIENTE |
| RF-019 | Should | Sprint 4 | CU-18 |  | CA-019-1 | Dado un lector de códigos de barras tipo teclado; cuando se escanea un SKU en una recepción; entonces el producto se identifica y se agrega a la línea | — | PENDIENTE |
|  |  |  |  |  | CA-019-2 | Dado un producto existente; cuando se solicitan etiquetas; entonces se genera un PDF imprimible con el código de barras del SKU | — | PENDIENTE |

### 3.4 Ventas

Responsable: Marce

| Requisito | Pri. | Sprint | CU | Componente / endpoint | CA | Escenario | Prueba automatizada | Estado |
|---|---|---|---|---|---|---|---|---|
| RF-020 | Should | Sprint 3 | CU-19 | POST /api/v1/cotizaciones/{id}/convertir | CA-020-1 | Dado una cotización vigente; cuando el ejecutivo la convierte; entonces se crea una orden de venta en BORRADOR con las mismas líneas y la cotización pasa a ACEPTADA | OrdenVentaServiceTest#convierteCotizacionVigenteEnOrden | APROBADO |
|  |  |  |  |  | CA-020-2 | Dado una cotización con más de 15 días; cuando se intenta convertir; entonces el sistema la marca VENCIDA y exige recotizar | OrdenVentaServiceTest#rechazaConvertirCotizacionVencida | APROBADO |
| RF-021 | Must | Sprint 3 | CU-20 | POST /api/v1/ordenes-venta/{id}/confirmar; POST /api/v1/ordenes-venta/{id}/remitir; GET /api/v1/ordenes-venta/{id} | CA-021-1 | Dado una orden en BORRADOR con disponibilidad y crédito suficientes; cuando se confirma; entonces pasa a CONFIRMADA y reserva las existencias | OrdenVentaServiceTest#confirmarOrdenValidaCreditoReservaStockYPublicaEvento | APROBADO |
|  |  |  |  |  | CA-021-2 | Dado una orden CONFIRMADA; cuando se registra su remisión; entonces pasa a REMITIDA y se registra la salida de inventario | RemisionServiceTest#emiteRemisionYPublicaEvento | APROBADO |
|  |  |  |  |  | CA-021-3 | Dado una orden confirmada; cuando se consulta su trazabilidad; entonces muestra cotización, canal, vendedor, remisión, factura y pagos | — | PENDIENTE |
| RF-021.1 | Must | Sprint 3 | CU-20 | POST /api/v1/ordenes-venta/{id}/cancelar | CA-021.1-1 | Dado una orden CONFIRMADA; cuando se cancela antes de la remisión; entonces pasa a CANCELADA y la reserva se libera | — | NO IMPLEMENTADO |
|  |  |  |  |  | CA-021.1-2 | Dado una orden REMITIDA; cuando se intenta cancelar; entonces el sistema lo impide | — | NO IMPLEMENTADO |
| RF-022 | Must | Sprint 3 | CU-20 | POST /api/v1/ordenes-venta/{id}/confirmar | CA-022-1 | Dado un producto con disponible 25; cuando se captura una línea de 30; entonces el sistema rechaza la línea e indica la disponibilidad real | OrdenVentaServiceTest#confirmarFallaSiInventarioSinStock | PARCIAL |
|  |  |  |  |  | CA-022-2 | Dado un producto cuyo precio cambia después de confirmar el pedido; cuando se consulta el pedido; entonces el precio de la línea no cambia | OrdenVentaServiceTest#confirmarOrdenConservaPrecioYValidaCreditoDisponibleMil | APROBADO |
| RF-023 | Must | Sprint 3 | CU-21 | GET /api/v1/facturas/{id}/pdf; POST /api/v1/facturas/desde-remision/{id} | CA-023-1 | Dado una remisión emitida; cuando se genera la factura; entonces se crea un PDF con numeración consecutiva y la leyenda de documento interno | — | NO IMPLEMENTADO |
|  |  |  |  |  | CA-023-2 | Dado dos facturas generadas seguidas; cuando se comparan sus números; entonces son consecutivos y no se repiten | FacturaYPagoServiceTest#emiteDosFacturasConFoliosConsecutivos | APROBADO |
| RF-024 | Must | Sprint 3 | CU-20 |  | CA-024-1 | Dado 10 piezas a 100 con IVA 16 %; cuando se calcula la línea; entonces subtotal 1 000, IVA 160, total 1 160 | CalculadoraIvaTest#calculaIvaConRedondeoHalfUp | APROBADO |
|  |  |  |  |  | CA-024-2 | Dado la misma línea con 5 % de descuento; cuando se calcula; entonces base 950, IVA 152, total 1 102 | CalculadoraIvaTest#calculaLineaConDescuentoCincoPorCiento | APROBADO |
|  |  |  |  |  | CA-024-3 | Dado un ejecutivo de ventas captura 8 % de descuento; cuando se intenta confirmar; entonces el sistema exige autorización de Dirección | — | NO IMPLEMENTADO |
| RF-024.1 | Could | Semana final | CU-24 |  | CA-024.1-1 | Dado un vendedor con 2 % de comisión y facturas pagadas por 50 000 netos; cuando se calcula la comisión; entonces el resultado es 1 000 | ComisionPorPorcentajeTest#calculaComisionSobreVentasCobradas | PARCIAL |
| RF-025 | Must | Sprint 3 | CU-22 | POST /api/v1/ordenes-venta/{id}/confirmar | CA-025-1 | Dado un cliente con límite 50 000 y saldo 40 000; cuando se intenta confirmar un pedido de 12 000; entonces el sistema bloquea la confirmación por exceder el crédito | OrdenVentaServiceTest#confirmarFallaSiCreditoInsuficiente; ValidadorCreditoTest#rechazaMontoExcedido | APROBADO |
|  |  |  |  |  | CA-025-2 | Dado el mismo cliente; cuando se confirma un pedido de 9 000; entonces se confirma y el crédito disponible queda en 1 000 | OrdenVentaServiceTest#confirmarOrdenConservaPrecioYValidaCreditoDisponibleMil; ValidadorCreditoTest#calculaCreditoDisponible | APROBADO |
|  |  |  |  |  | CA-025-3 | Dado un pedido bloqueado por crédito; cuando finanzas lo autoriza con motivo; entonces se confirma y la autorización queda en auditoría | — | NO IMPLEMENTADO |
|  |  |  |  |  | CA-025-4 | Dado un cliente con una factura vencida hace 45 días; cuando se intenta confirmar un pedido; entonces el sistema lo bloquea hasta autorización de Finanzas | — | NO IMPLEMENTADO |
| RF-025.1 | Must | Sprint 3 | CU-23 | POST /api/v1/facturas/{id}/pagos | CA-025.1-1 | Dado una factura de 11 600; cuando se registra un pago de 5 000 por transferencia; entonces la factura pasa a PARCIAL con saldo 6 600 y se genera el asiento del cobro | FacturaYPagoServiceTest#registraPagoYValidaSaldo | APROBADO |
|  |  |  |  |  | CA-025.1-2 | Dado la misma factura con saldo 6 600; cuando se registra un pago de 7 000; entonces el sistema rechaza el pago por exceder el saldo | FacturaYPagoServiceTest#registraPagoYValidaSaldo | APROBADO |
| RF-026 | Should | Sprint 3 | CU-25 |  | CA-026-1 | Dado un pedido remitido; cuando el adaptador simulado cambia el envío a EN_RUTA; entonces el estado se actualiza y el cliente recibe una notificación | — | NO IMPLEMENTADO |
|  |  |  |  |  | CA-026-2 | Dado un pedido; cuando se consulta su seguimiento; entonces muestra la línea de tiempo con fechas de cada estado | — | NO IMPLEMENTADO |
| RF-027 | Should | Sprint 3 | CU-26 | /api/v1/portal/* | CA-027-1 | Dado un usuario de cliente autenticado en el portal; cuando intenta consultar el pedido de otro cliente; entonces el sistema responde con acceso denegado | — | NO IMPLEMENTADO |
| RF-027.1 | Should | Sprint 3 | CU-26 | /api/v1/portal/* | CA-027.1-1 | Dado un cliente sin usuario; cuando un ejecutivo de ventas le crea el acceso; entonces el cliente puede iniciar sesión solo con el rol CLIENTE | — | NO IMPLEMENTADO |
| RF-027.2 | Should | Sprint 3 | CU-27 | /api/v1/portal/* | CA-027.2-1 | Dado un producto con existencia disponible 0; cuando se consulta en el portal; entonces se muestra como agotado y no se puede agregar al pedido | — | NO IMPLEMENTADO |
| RF-027.3 | Should | Sprint 3 | CU-27 | /api/v1/portal/* | CA-027.3-1 | Dado un pedido en el portal dentro del crédito; cuando el cliente lo envía; entonces se crea una orden CONFIRMADA con canal PORTAL | — | NO IMPLEMENTADO |
|  |  |  |  |  | CA-027.3-2 | Dado un pedido en el portal que excede el crédito; cuando el cliente lo envía; entonces se rechaza con un mensaje claro y no se crea la orden | — | NO IMPLEMENTADO |
| RF-027.4 | Should | Sprint 3 | CU-28 | /api/v1/portal/* | CA-027.4-1 | Dado un cliente con facturas; cuando consulta su cuenta en el portal; entonces ve sus facturas con PDF, su saldo y su crédito disponible | — | NO IMPLEMENTADO |

### 3.5 Contabilidad

Responsable: Marce

| Requisito | Pri. | Sprint | CU | Componente / endpoint | CA | Escenario | Prueba automatizada | Estado |
|---|---|---|---|---|---|---|---|---|
| RF-028 | Must | Sprint 2 | CU-29 | POST /api/v1/contabilidad/cuentas; POST /api/v1/contabilidad/asientos; DELETE /api/v1/contabilidad/cuentas/{id} | CA-028-1 | Dado un código de cuenta ya existente; cuando se intenta repetir; entonces el sistema lo rechaza | ConsultaContableServiceTest#altaYBajaDeCuentaContable | APROBADO |
|  |  |  |  |  | CA-028-2 | Dado una cuenta de nivel superior (no de detalle); cuando se intenta registrar un movimiento; entonces el sistema lo rechaza | AsientoManualYContraasientoTest#rechazaCuentaNoDetalleYAsientoSinDescripcion | APROBADO |
|  |  |  |  |  | CA-028-3 | Dado una cuenta con movimientos; cuando se intenta eliminar; entonces el sistema lo impide | — | PENDIENTE |
| RF-029 | Must | Sprint 2 | CU-30 | EscuchaContabilidad (RecepcionConfirmada); EscuchaContabilidad (FacturaEmitida); EscuchaContabilidad (RemisionEmitida); EscuchaContabilidad (PagoRegistrado); AsientoService.registrar | CA-029-1 | Dado una recepción aceptada de 10 000 más IVA de 1 600; cuando se confirma; entonces asiento con cargo a Inventarios 10 000 e IVA acreditable 1 600, y abono a Proveedore… | EscuchaContabilidadTest#contabilizaRecepcionConfirmada | APROBADO |
|  |  |  |  |  | CA-029-2 | Dado una factura de 1 160 (base 1 000, IVA 160); cuando se emite; entonces asiento con cargo a Clientes 1 160, y abono a Ventas 1 000 e IVA trasladado 160 | EscuchaContabilidadTest#contabilizaFacturaYPagoCliente | APROBADO |
|  |  |  |  |  | CA-029-3 | Dado una remisión cuyo costo es 700; cuando se emite; entonces asiento con cargo a Costo de ventas 700 y abono a Inventarios 700 | EscuchaContabilidadTest#contabilizaRemisionCostoVenta | APROBADO |
|  |  |  |  |  | CA-029-4 | Dado un pago de cliente de 5 000; cuando se registra; entonces asiento con cargo a Bancos y caja 5 000 y abono a Clientes 5 000 | EscuchaContabilidadTest#contabilizaFacturaYPagoCliente | APROBADO |
|  |  |  |  |  | CA-029-5 | Dado un fallo al generar el asiento de una recepción; cuando se confirma la recepción; entonces ni la recepción ni la entrada de inventario quedan registradas | — | PENDIENTE |
|  |  |  |  |  | CA-029-6 | Dado un asiento cuyo debe y haber no coinciden; cuando se intenta guardar; entonces el sistema lo rechaza | AsientoServiceTest#rechazaAsientoDesbalanceado | APROBADO |
| RF-029.1 | Should | Sprint 4 | CU-31 | POST /api/v1/contabilidad/asientos | CA-029.1-1 | Dado un asiento manual sin descripción; cuando se intenta guardar; entonces el sistema exige la descripción | AsientoManualYContraasientoTest#rechazaCuentaNoDetalleYAsientoSinDescripcion | APROBADO |
|  |  |  |  |  | CA-029.1-2 | Dado un usuario sin el rol de Finanzas; cuando intenta registrar un asiento manual; entonces el sistema responde con acceso denegado | AsientoControllerSecurityTest#asientoManualExigeRolFinanzasOAdmin | APROBADO |
| RF-029.2 | Must | Sprint 2 | CU-29 | AsientoService.registrar; POST /api/v1/contabilidad/periodos/{id}/reabrir | CA-029.2-1 | Dado un periodo cerrado; cuando se intenta registrar un asiento con fecha en ese periodo; entonces el sistema lo rechaza | AsientoServiceTest#rechazaAsientoEnPeriodoCerrado | APROBADO |
|  |  |  |  |  | CA-029.2-2 | Dado un periodo cerrado; cuando dirección lo reabre con motivo; entonces el periodo vuelve a estar abierto y la reapertura queda en auditoría | PeriodoServiceTest#reabrePeriodoConMotivoAuditado | APROBADO |
| RF-029.3 | Must | Sprint 2 | CU-30 |  | CA-029.3-1 | Dado existencia de 10 a costo 100; cuando se recibe una entrada de 10 a 120; entonces el costo promedio queda en 110 | ExistenciaTest#entradaCalculaElCostoPromedioPonderado | APROBADO |
|  |  |  |  |  | CA-029.3-2 | Dado costo promedio 110; cuando se remiten 5 piezas; entonces el costo de ventas es 550 | EscuchaContabilidadTest#contabilizaRemisionConCostoPromedioPonderado | APROBADO |
| RF-030 | Must | Sprint 4 | CU-32 | GET /api/v1/contabilidad/mayor-general | CA-030-1 | Dado una cuenta con movimientos en dos periodos; cuando se consulta el mayor del segundo periodo; entonces muestra saldo inicial, movimientos y saldo final del periodo | ConsultaContableServiceTest#mayorGeneralYTrazabilidadDocumento | APROBADO |
| RF-031 | Must | Sprint 4 | CU-32 | GET /api/v1/contabilidad/balance-prueba | CA-031-1 | Dado asientos registrados; cuando se consulta el balance de prueba; entonces la suma de saldos deudores es igual a la de saldos acreedores | ConsultaContableServiceTest#balanceDePruebaCuadradoEnMenosDeDosSegundos | APROBADO |
|  |  |  |  |  | CA-031-2 | Dado un asiento recién generado; cuando se consulta el balance de prueba; entonces el asiento ya está reflejado en menos de 2 segundos | ConsultaContableServiceTest#balanceDePruebaCuadradoEnMenosDeDosSegundos | APROBADO |
| RF-032 | Must | Sprint 4 | CU-33 | GET /api/v1/contabilidad/estado-resultados; GET /api/v1/contabilidad/balance-general; GET /api/v1/contabilidad/flujo-caja | CA-032-1 | Dado ventas 100 000, costo de ventas 70 000 y gastos 10 000; cuando se genera el Estado de Resultados; entonces utilidad del periodo de 20 000 | EstadosFinancierosServiceTest#generaEstadoDeResultados | APROBADO |
|  |  |  |  |  | CA-032-2 | Dado un ejercicio con asientos registrados; cuando se genera el Balance General; entonces activo = Pasivo + Capital | EstadosFinancierosServiceTest#generaBalanceGeneralCuadrado | APROBADO |
|  |  |  |  |  | CA-032-3 | Dado cobros de 60 000 y pagos de 25 000 en el periodo; cuando se genera el Flujo de Caja; entonces la variación neta es de 35 000 y coincide con el cambio del saldo de B… | EstadosFinancierosServiceTest#generaFlujoDeCajaDirecto | APROBADO |
| RF-033 | Should | Sprint 4 | CU-34 |  | CA-033-1 | Dado presupuesto de 100 000 y gasto real de 80 000; cuando se registra el movimiento que alcanza 80 %; entonces se genera una alerta | — | NO IMPLEMENTADO |
|  |  |  |  |  | CA-033-2 | Dado presupuesto agotado al 100 %; cuando se intenta emitir una orden de compra del departamento; entonces el sistema exige autorización | — | NO IMPLEMENTADO |
| RF-034 | Must | Sprint 4 | CU-30 | GET /api/v1/contabilidad/asientos | CA-034-1 | Dado una factura con asiento; cuando se consulta el asiento desde la factura y viceversa; entonces se navega en ambos sentidos | ConsultaContableServiceTest#mayorGeneralYTrazabilidadDocumento | APROBADO |
|  |  |  |  |  | CA-034-2 | Dado cualquier asiento automático; cuando se consulta; entonces muestra su referencia al documento origen | ConsultaContableServiceTest#mayorGeneralYTrazabilidadDocumento | APROBADO |
| RF-035 | Should | Sprint 4 | CU-35 |  | CA-035-1 | Dado iVA trasladado de 160 e IVA acreditable de 100 en el periodo; cuando se genera el reporte de IVA; entonces muestra IVA a cargo de 60 | — | NO IMPLEMENTADO |
|  |  |  |  |  | CA-035-2 | Dado un reporte fiscal exportado; cuando se abre; entonces incluye la leyenda "Documento interno sin validez fiscal" | — | NO IMPLEMENTADO |

### 3.6 Nómina y RR. HH.

Responsable: Marce

| Requisito | Pri. | Sprint | CU | Componente / endpoint | CA | Escenario | Prueba automatizada | Estado |
|---|---|---|---|---|---|---|---|---|
| RF-036 | Should | Sprint 4 | CU-36 |  | CA-036-1 | Dado un empleado con salario mensual de 12 000 y sin faltas; cuando se calcula la nómina quincenal; entonces percepciones de 6 000, retención de 600 y neto de 5 400 | — | NO IMPLEMENTADO |
|  |  |  |  |  | CA-036-2 | Dado el mismo empleado con una falta injustificada; cuando se calcula; entonces percepciones de 5 600, retención de 560 y neto de 5 040 | — | NO IMPLEMENTADO |
|  |  |  |  |  | CA-036-3 | Dado una nómina calculada por RR. HH.; cuando finanzas la aprueba; entonces pasa a APROBADA y se genera el asiento de nómina | — | NO IMPLEMENTADO |
|  |  |  |  |  | CA-036-4 | Dado una nómina APROBADA; cuando se registra su pago; entonces pasa a PAGADA y se genera el asiento del pago | — | NO IMPLEMENTADO |
|  |  |  |  |  | CA-036-5 | Dado la misma persona que calculó la nómina; cuando intenta aprobarla; entonces el sistema lo impide | — | NO IMPLEMENTADO |
|  |  |  |  |  | CA-036-6 | Dado una nómina APROBADA; cuando se intenta modificar; entonces el sistema lo impide | — | NO IMPLEMENTADO |
| RF-037 | Could | Sprint 4 | CU-37 |  | CA-037-1 | Dado un empleado con saldo de 6 días; cuando se solicita un periodo de 8 días; entonces el sistema rechaza la solicitud | — | NO IMPLEMENTADO |
|  |  |  |  |  | CA-037-2 | Dado una falta registrada; cuando se calcula la nómina del periodo; entonces el descuento se aplica | — | NO IMPLEMENTADO |
| RF-038 | Could | Sprint 4 | CU-38 |  | CA-038-1 | Dado nóminas aprobadas de dos departamentos; cuando se consulta el reporte; entonces muestra el costo de cada departamento y el total | — | NO IMPLEMENTADO |

### 3.7 Reportería

Responsable: Marce

| Requisito | Pri. | Sprint | CU | Componente / endpoint | CA | Escenario | Prueba automatizada | Estado |
|---|---|---|---|---|---|---|---|---|
| RF-039 | Must | Sprint 4 | CU-39 | GET /api/v1/reporteria/dashboard | CA-039-1 | Dado un usuario con rol de Compras; cuando abre su dashboard; entonces ve los indicadores de su rol y no los de Contabilidad | DashboardServiceTest#dashboardPorRolYConciliacionConBasesFacturadas | APROBADO |
|  |  |  |  |  | CA-039-2 | Dado facturas emitidas en el periodo; cuando se compara la cifra de ventas netas del dashboard con la suma de facturas; entonces coinciden | DashboardServiceTest#dashboardPorRolYConciliacionConBasesFacturadas | APROBADO |
|  |  |  |  |  | CA-039-3 | Dado un dashboard con datos de un mes; cuando se carga; entonces responde en menos de 5 segundos | DashboardServiceTest#cacheDeSesentaSegundosYDesempeno | APROBADO |
| RF-040 | Must | Sprint 4 | CU-40 | GET /api/v1/reporteria/reportes/{clave}; GET /api/v1/reporteria/reportes/{clave}/exportar | CA-040-1 | Dado un reporte con rango de fechas inválido (fin anterior al inicio); cuando se intenta generar; entonces el sistema lo rechaza con un mensaje claro | ReportesExportablesServiceTest#generaReportesRestantesYValidaEntradas | APROBADO |
|  |  |  |  |  | CA-040-2 | Dado un reporte generado; cuando se exporta; entonces se descarga en PDF y en CSV con las mismas cifras | ReportesExportablesServiceTest#exportaCsvConMetadatosYLeyenda; ReportesExportablesServiceTest#exportaPdfConMetadatosYLeyenda | APROBADO |
|  |  |  |  |  | CA-040-3 | Dado un usuario sin permiso sobre un reporte; cuando intenta generarlo; entonces el sistema responde con acceso denegado | ReportesExportablesServiceTest#permisosPorRolEnCatalogoYExportacion | APROBADO |
|  |  |  |  |  | CA-040-4 | Dado un reporte con parámetros; cuando se genera; entonces incluye fecha, parámetros y usuario | ReportesExportablesServiceTest#exportaCsvConMetadatosYLeyenda | APROBADO |
| RF-041 | Should | Sprint 4 | CU-17 | GET /api/v1/reporteria/analisis/abc | CA-041-1 | Dado los mismos datos que en RF-018; cuando se consulta el ABC en Reportería; entonces la clasificación coincide con la de Inventario | AnalisisFinancieroServiceTest#reutilizaAnalisisAbcDeInventario | APROBADO |
| RF-042 | Should | Sprint 4 | CU-40 | GET /api/v1/reporteria/analisis/rentabilidad-clientes | CA-042-1 | Dado un cliente con ingreso neto de 100 000 y costo de ventas de 80 000; cuando se consulta su rentabilidad; entonces rentabilidad de 20 000 y margen de 20 % | AnalisisFinancieroServiceTest#calculaRentabilidadPorCliente | APROBADO |
| RF-043 | Should | Sprint 4 | CU-33 | GET /api/v1/reporteria/analisis/margen-operativo | CA-043-1 | Dado ventas netas de 100 000 y utilidad operativa de 15 000; cuando se consulta el margen operativo; entonces el resultado es 15 % | AnalisisFinancieroServiceTest#calculaMargenOperativoQuincePorCiento | APROBADO |

### 3.8 Seguridad

Responsable: Victor

| Requisito | Pri. | Sprint | CU | Componente / endpoint | CA | Escenario | Prueba automatizada | Estado |
|---|---|---|---|---|---|---|---|---|
| RF-044 | Must | Sprint 1 | CU-41 |  | CA-044-1 | Dado un usuario con rol de Ventas; cuando llama directamente al servicio de asientos manuales; entonces el servidor responde con acceso denegado | AsientoControllerSecurityTest#asientoManualExigeRolFinanzasOAdmin | APROBADO |
|  |  |  |  |  | CA-044-2 | Dado un usuario con rol de Almacén; cuando abre el menú; entonces no ve las opciones de Contabilidad ni Nómina | — | PENDIENTE |
| RF-044.1 | Must | Sprint 1 | CU-42 |  | CA-044.1-1 | Dado un almacenista que capturó un ajuste sobre el monto configurado; cuando intenta autorizarlo; entonces el sistema lo impide | — | PENDIENTE |
|  |  |  |  |  | CA-044.1-2 | Dado un ajuste capturado por un almacenista; cuando lo autoriza Finanzas; entonces se aplica y queda registrada la autorización | — | PENDIENTE |
| RF-045 | Must | Sprint 1 | CU-44 |  | CA-045-1 | Dado un cliente con límite de crédito 50 000; cuando finanzas lo cambia a 60 000; entonces la bitácora guarda usuario, fecha, acción, valor anterior 50 000 y valor nuevo… | — | PENDIENTE |
|  |  |  |  |  | CA-045-2 | Dado la bitácora; cuando la cuenta de la aplicación intenta modificar o borrar un registro; entonces la base de datos lo rechaza | — | PENDIENTE |
|  |  |  |  |  | CA-045-3 | Dado un inicio de sesión fallido; cuando ocurre; entonces queda registrado con usuario y fecha | ServicioSesionesTest#rechazaPasswordIncorrecto | APROBADO |
|  |  |  |  |  | CA-045-4 | Dado el rol Auditor; cuando filtra la bitácora por usuario y periodo; entonces obtiene los registros que coinciden | — | PENDIENTE |
| RF-046 | Must | Sprint 1 | CU-41 |  | CA-046-1 | Dado un administrador; cuando crea un usuario y le asigna un rol; entonces el usuario inicia sesión con los permisos de ese rol | — | PENDIENTE |
|  |  |  |  |  | CA-046-2 | Dado el último administrador activo; cuando se intenta desactivar; entonces el sistema lo impide | — | PENDIENTE |
|  |  |  |  |  | CA-046-3 | Dado un usuario desactivado; cuando intenta iniciar sesión; entonces el sistema lo rechaza | ServicioSesionesTest#rechazaUsuarioInexistente | APROBADO |
| RF-046.1 | Must | Sprint 1 | CU-43 |  | CA-046.1-1 | Dado credenciales válidas; cuando el usuario inicia sesión; entonces recibe un token de acceso de 15 minutos y uno de renovación | ServicioSesionesTest#autenticaYGeneraTokens | APROBADO |
|  |  |  |  |  | CA-046.1-2 | Dado cinco intentos fallidos consecutivos; cuando se hace un sexto intento correcto; entonces la cuenta está bloqueada y el intento se rechaza | — | PENDIENTE |
|  |  |  |  |  | CA-046.1-3 | Dado un token de acceso vencido; cuando se llama a un servicio; entonces el servidor responde sin autorización | — | PENDIENTE |
|  |  |  |  |  | CA-046.1-4 | Dado un token de renovación; cuando se usa para renovar la sesión; entonces se emite un token nuevo y el anterior queda inválido | — | PENDIENTE |
|  |  |  |  |  | CA-046.1-5 | Dado una sesión activa; cuando el usuario cierra sesión; entonces el token de renovación se revoca | — | PENDIENTE |
| RF-046.2 | Should | Sprint 4 | CU-43 |  | CA-046.2-1 | Dado una contraseña nueva de 6 caracteres; cuando se intenta guardar; entonces el sistema la rechaza por incumplir la política | — | PENDIENTE |
|  |  |  |  |  | CA-046.2-2 | Dado un enlace de recuperación; cuando se usa después de su vencimiento; entonces el sistema lo rechaza | — | PENDIENTE |

## 4. Advertencias de calidad de la trazabilidad

**Etiquetas incompletas (falta el numero de criterio, p. ej. CA-017 en lugar de CA-017-1)**

- `InventarioServiceTest#alertaStockBajoSeGeneraUnaVez` usa `CA-017`
- `InventarioServiceTest#analisisAbcClasificaPorConsumo` usa `CA-018`
- `InventarioServiceTest#rotacionCalculaVecesYDias` usa `CA-018`

