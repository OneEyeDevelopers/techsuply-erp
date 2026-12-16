---
title: "Matriz de trazabilidad y resultados de pruebas"
subtitle: "TechSupply ERP — RD-012 / RD-009"
author: "Equipo TechSupply ERP"
date: "2026-12-16"
lang: es
toc: true
---

## Control de versiones

| Versión | Fecha | Autor | Cambio |
|---|---|---|---|
| 0.1 | 2026-12-16 | Equipo TechSupply ERP | Generada con `scripts/trazabilidad.py` |

## 1. Resumen

Fuente de verdad: sección 11.3 del SRS (requisitos y criterios de aceptación), pruebas automatizadas etiquetadas con el ID del CA (SRS 10.1) y `docs/testing/mapeo-ca.csv` para estados, componentes y notas. Los resultados provienen de los reportes de Surefire.

- Requisitos funcionales: **48**; criterios de aceptación: **113**.
- RF con todos sus CA cubiertos: **32 de 48 (66.7 %)** (meta SRS 10.2: ≥ 90 %).
- Solo Must + Should: 32 de 47 (68.1 %); solo Must: 23 de 37 (62.2 %).
- CA cubiertos (aprobados, ejecución pendiente o verificación manual): 88 de 113 (77.9 %).

| Módulo | RF | RF completos | CA | Aprobados | Etiquetados* | Manual | Parcial | Falla | Pendiente | No impl. |
|---|--:|--:|--:|--:|--:|--:|--:|--:|--:|--:|
| Gestión Maestra | 7 | 4 | 14 | 10 | 0 | 0 | 0 | 0 | 4 | 0 |
| Compras | 7 | 6 | 17 | 16 | 0 | 0 | 0 | 0 | 1 | 0 |
| Inventario | 8 | 6 | 19 | 16 | 0 | 0 | 0 | 0 | 3 | 0 |
| Ventas | 7 | 4 | 15 | 12 | 0 | 0 | 1 | 0 | 1 | 1 |
| Contabilidad | 9 | 7 | 23 | 21 | 0 | 0 | 0 | 0 | 2 | 0 |
| Nómina y RR. HH. | 1 | 0 | 1 | 0 | 0 | 0 | 0 | 0 | 0 | 1 |
| Reportería | 5 | 5 | 10 | 10 | 0 | 0 | 0 | 0 | 0 | 0 |
| Seguridad | 4 | 0 | 14 | 3 | 0 | 0 | 0 | 0 | 11 | 0 |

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
|  |  |  |  |  | CA-001-2 | Dado un producto existente; cuando se intenta cambiar su SKU; entonces el sistema lo impide | ProductoServiceTest#actualizarConservaSkuYValidaDependencias | APROBADO |
|  |  |  |  |  | CA-001-3 | Dado un producto con precio negativo o descripción vacía; cuando se intenta guardar; entonces el sistema lo rechaza e indica el campo con error | ProductoServiceTest#crearConDescripcionEnBlancoLanza; ProductoServiceTest#crearConPrecioNegativoLanza | APROBADO |
| RF-001.1 | Must | Sprint 1 | CU-01 |  | CA-001.1-1 | Dado un producto con movimientos de inventario; cuando se elimina; entonces el sistema lo da de baja de forma lógica y lo conserva en el historial | ProductoServiceTest#darDeBajaDesactivaProducto | APROBADO |
|  |  |  |  |  | CA-001.1-2 | Dado un producto inactivo; cuando se captura en una cotización nueva; entonces el sistema lo rechaza; los documentos anteriores lo conservan | — | PENDIENTE |
| RF-001.2 | Must | Sprint 1 | CU-01 |  | CA-001.2-1 | Dado un umbral mínimo negativo; cuando se intenta guardar; entonces el sistema lo rechaza | ProductoServiceTest#crearConUmbralNegativoLanza | APROBADO |
|  |  |  |  |  | CA-001.2-2 | Dado un producto sin umbral definido; cuando se evalúa el stock bajo; entonces no se genera alerta ni requisición | EscuchaComprasTest#sinCantidadDeReordenNoGenera | APROBADO |
| RF-002 | Must | Sprint 1 | CU-02 |  | CA-002-1 | Dado un proveedor con todos los datos obligatorios; cuando se guarda; entonces queda en el catálogo con sus condiciones de pago | ProveedorServiceTest#crearGuardaYAudita | APROBADO |
|  |  |  |  |  | CA-002-2 | Dado una orden de compra emitida con un producto a 120; cuando se consulta el histórico de precios del proveedor; entonces aparece un registro con fecha, precio 120 y re… | GestionMaestraFacadeTest#registrarPrecioGuardaHistorial | APROBADO |
|  |  |  |  |  | CA-002-3 | Dado un identificador fiscal ya registrado; cuando se captura en otro proveedor; entonces el sistema rechaza el duplicado | — | PENDIENTE |
| RF-003 | Must | Sprint 1 | CU-03 | POST /api/v1/clientes | CA-003-1 | Dado un cliente con límite de crédito negativo; cuando se intenta guardar; entonces el sistema lo rechaza | ClienteServiceTest#crearConDatosInvalidosLanza | APROBADO |
| RF-005 | Must | Sprint 1 | CU-05 |  | CA-005-1 | Dado un código de almacén ya existente; cuando se intenta repetir; entonces el sistema lo rechaza | AlmacenServiceTest#crearAlmacenGuardaYAudita | APROBADO |
| RF-007 | Must | Sprint 1 | CU-01 |  | CA-007-1 | Dado un producto asignado a una subfamilia; cuando se filtran los productos por esa subfamilia; entonces el producto aparece en el resultado | — | PENDIENTE |
|  |  |  |  |  | CA-007-2 | Dado un producto con proveedor principal; cuando se filtran los productos por ese proveedor; entonces el producto aparece en el resultado | — | PENDIENTE |

### 3.2 Compras

Responsable: Vero

| Requisito | Pri. | Sprint | CU | Componente / endpoint | CA | Escenario | Prueba automatizada | Estado |
|---|---|---|---|---|---|---|---|---|
| RF-008 | Must | Sprint 2 | CU-06 |  | CA-008-1 | Dado un producto con umbral 20 y existencia total 25, sin requisición abierta; cuando una salida deja la existencia en 18; entonces se crea una requisición PENDIENTE con… | EscuchaComprasTest#generaRequisicionConCantidadDeReorden | APROBADO |
|  |  |  |  |  | CA-008-2 | Dado el mismo producto con una requisición PENDIENTE; cuando una nueva salida deja la existencia en 12; entonces no se crea una segunda requisición | EscuchaComprasTest#noDuplicaRequisicionAbierta | APROBADO |
|  |  |  |  |  | CA-008-3 | Dado una requisición generada; cuando se genera; entonces el rol de Compras recibe una notificación en la aplicación | EscuchaComprasTest#generaRequisicionConCantidadDeReorden | APROBADO |
| RF-008.1 | Must | Sprint 2 | CU-06 |  | CA-008.1-1 | Dado una requisición PENDIENTE; cuando el gerente la aprueba; entonces pasa a APROBADA y queda registrado usuario y fecha en auditoría | RequisicionServiceTest#aprobarApruebaYAudita | APROBADO |
|  |  |  |  |  | CA-008.1-2 | Dado una requisición PENDIENTE; cuando el gerente la rechaza sin motivo; entonces el sistema rechaza la acción y exige un motivo | RequisicionServiceTest#rechazarSinMotivoLanza | APROBADO |
| RF-009 | Must | Sprint 2 | CU-07 |  | CA-009-1 | Dado una requisición APROBADA de un producto con proveedor principal; cuando el gerente genera la orden; entonces se crea una orden en BORRADOR con el proveedor principa… | OrdenCompraServiceTest#crearDesdeRequisicionAprobadaGeneraOrden | APROBADO |
|  |  |  |  |  | CA-009-2 | Dado una orden en BORRADOR; cuando el gerente la emite; entonces pasa a EMITIDA, se envía el correo al proveedor y su PDF queda disponible | OrdenCompraServiceTest#emitirOrdenValidaRegistraPrecioYPublicaEvento | APROBADO |
|  |  |  |  |  | CA-009-3 | Dado una orden EMITIDA; cuando se intenta modificar una línea; entonces el sistema lo impide y muestra el motivo | OrdenCompraServiceTest#actualizarBorradorOrdenEmitidaLanza | APROBADO |
| RF-009.1 | Should | Sprint 4 | CU-07 |  | CA-009.1-1 | Dado un proveedor y un producto válidos; cuando el gerente crea una orden manual; entonces la orden queda en BORRADOR sin requisición asociada | OrdenCompraServiceTest#crearGeneraFolioYQuedaEnBorrador | APROBADO |
| RF-010 | Must | Sprint 2 | CU-08 |  | CA-010-1 | Dado una orden EMITIDA con 100 unidades pendientes; cuando se reciben 60 unidades aceptadas al precio de la orden; entonces la línea queda con 40 pendientes, la orden pa… | OrdenCompraServiceTest#recibirValidaConfirmaYAplica | APROBADO |
|  |  |  |  |  | CA-010-2 | Dado la misma orden; cuando se reciben 41 unidades con tolerancia 0 %; entonces el sistema rechaza el registro por exceder lo pendiente | OrdenCompraServiceTest#recibirCantidadMayorAPendienteLanza | APROBADO |
|  |  |  |  |  | CA-010-3 | Dado una línea con precio de recepción distinto del de la orden; cuando se registra la recepción; entonces la recepción queda EN_REVISION y no se aplica hasta que otro u… | OrdenCompraServiceTest#recibirConDiferenciaDePrecioQuedaEnRevision | APROBADO |
|  |  |  |  |  | CA-010-4 | Dado unidades marcadas RECHAZADA; cuando se confirma la recepción; entonces esas unidades no generan entrada de inventario y requieren motivo | OrdenCompraServiceTest#recibirLineaRechazadaNoGeneraEntrada | APROBADO |
|  |  |  |  |  | CA-010-5 | Dado la última línea pendiente se completa; cuando se confirma la recepción; entonces la orden pasa a RECIBIDA | OrdenCompraServiceTest#recibirValidaConfirmaYAplica | APROBADO |
| RF-011 | Should | Sprint 4 | CU-09 |  | CA-011-1 | Dado unidades aceptadas de una recepción ya confirmada; cuando se registra la devolución; entonces se genera una salida de inventario por devolución y un asiento con car… | DevolucionServiceTest#crearDevolucionCompleta | APROBADO |
| RF-013 | Must | Sprint 2 | CU-11 |  | CA-013-1 | Dado una recepción aceptada por 10 000 más IVA; cuando se confirma; entonces se crea una cuenta por pagar con vencimiento según las condiciones del proveedor y un asient… | OrdenCompraServiceTest#autorizarRecepcionValidaConfirmaYAplica | APROBADO |
|  |  |  |  |  | CA-013-2 | Dado una cuenta por pagar creada; cuando se consulta el asiento; entonces se puede navegar de la recepción a la orden de compra, la requisición y el asiento | — | PENDIENTE |

### 3.3 Inventario

Responsable: Vero

| Requisito | Pri. | Sprint | CU | Componente / endpoint | CA | Escenario | Prueba automatizada | Estado |
|---|---|---|---|---|---|---|---|---|
| RF-014 | Must | Sprint 2 | CU-13 |  | CA-014-1 | Dado un producto con existencia 50 en el almacén A; cuando se registra una salida de 10 por venta; entonces la existencia queda en 40 y el movimiento guarda producto, al… | InventarioServiceTest#salidaVentaLiberaReserva | APROBADO |
|  |  |  |  |  | CA-014-2 | Dado existencia 5; cuando se intenta una salida de 8; entonces el sistema rechaza la operación y la existencia no cambia | ExistenciaTest#salidaNoPuedeConsumirUnidadesReservadas | APROBADO |
|  |  |  |  |  | CA-014-3 | Dado un movimiento ya registrado; cuando se intenta editarlo o borrarlo; entonces el sistema lo impide; solo es posible un movimiento contrario | — | PENDIENTE |
|  |  |  |  |  | CA-014-4 | Dado dos salidas simultáneas de 30 sobre existencia 50; cuando se procesan al mismo tiempo; entonces solo una se confirma; la otra se rechaza por existencia insuficiente | — | PENDIENTE |
| RF-014.1 | Must | Sprint 2 | CU-12 |  | CA-014.1-1 | Dado un producto con movimientos en dos almacenes; cuando se consulta su kardex; entonces se listan todos los movimientos en orden cronológico, con saldo acumulado y su… | InventarioServiceTest#kardexCalculaSaldoCronologico | APROBADO |
| RF-014.2 | Must | Sprint 2 | CU-12 |  | CA-014.2-1 | Dado existencia física 40 y reserva de 15; cuando se consulta la disponibilidad; entonces muestra existencia disponible 25 | ExistenciaTest#disponibilidadRestaLasUnidadesReservadas | APROBADO |
|  |  |  |  |  | CA-014.2-2 | Dado disponible 25; cuando se intenta confirmar una orden de venta por 30; entonces el sistema rechaza la confirmación por disponibilidad insuficiente | ExistenciaTest#reservaNoPuedeSuperarLaDisponibilidad | APROBADO |
| RF-015 | Must | Sprint 2 | CU-14 | EscuchaContabilidad (AjusteAutorizado) | CA-015-1 | Dado un ajuste sin motivo; cuando se intenta guardar; entonces el sistema exige el motivo | InventarioServiceTest#ajusteSinMotivoSeRechaza | APROBADO |
|  |  |  |  |  | CA-015-2 | Dado un ajuste negativo válido; cuando se confirma; entonces se registra una salida con motivo AJUSTE_NEGATIVO y se genera el asiento correspondiente | EscuchaContabilidadTest#contabilizaAjustesPositivoYNegativo | APROBADO |
|  |  |  |  |  | CA-015-3 | Dado un ajuste que supera el monto configurado; cuando lo registra un almacenista; entonces queda pendiente hasta que un rol superior lo autorice | InventarioServiceTest#ajusteAltoMontoQuedaPendiente | APROBADO |
| RF-016 | Should | Sprint 4 | CU-15 |  | CA-016-1 | Dado un almacén con existencias; cuando se crea un conteo de clase A; entonces el conteo incluye los productos indicados con la existencia del sistema de cada uno | InventarioServiceTest#conteoTomaSnapshotDelSistema | APROBADO |
|  |  |  |  |  | CA-016-2 | Dado un conteo capturado con diferencia; cuando se cierra; entonces se genera un ajuste por cada diferencia, que no se aplica hasta ser autorizado | InventarioServiceTest#cerrarConteoGeneraAjustesPendientes | APROBADO |
| RF-017 | Must | Sprint 2 | CU-16 |  | CA-017-1 | Dado un producto con umbral 20; cuando la existencia llega a 20; entonces se genera una alerta de stock bajo y una notificación en la aplicación | InventarioServiceTest#alertaStockBajoSeGeneraUnaVez | APROBADO |
|  |  |  |  |  | CA-017-2 | Dado la alerta activa; cuando baja a 15; entonces no se genera una segunda alerta | InventarioServiceTest#alertaStockBajoNoSeDuplica | APROBADO |
|  |  |  |  |  | CA-017-3 | Dado un producto sin salidas hace 181 días; cuando corre la evaluación de obsolescencia; entonces el producto aparece en la lista de stock obsoleto | InventarioServiceTest#evaluarObsolescenciaMarcaProducto | APROBADO |
| RF-018 | Should | Sprint 4 | CU-17 |  | CA-018-1 | Dado un conjunto de productos con consumo anual conocido; cuando se calcula la clasificación; entonces a acumula 80 % del valor, B el siguiente 15 % y C el 5 % restante | InventarioServiceTest#analisisAbcClasificaPorConsumo | APROBADO |
|  |  |  |  |  | CA-018-2 | Dado costo de ventas de 120 000 e inventario promedio de 30 000; cuando se calcula la rotación; entonces el resultado es 4 y 91.25 días de inventario | InventarioServiceTest#rotacionCalculaVecesYDias | APROBADO |
| RF-019 | Should | Sprint 4 | CU-18 |  | CA-019-1 | Dado un lector de códigos de barras tipo teclado; cuando se escanea un SKU en la búsqueda de productos; entonces el producto se identifica por su SKU | — | PENDIENTE |
|  |  |  |  |  | CA-019-2 | Dado un producto existente; cuando se solicita su etiqueta; entonces se genera un PDF imprimible con el código de barras Code128 del SKU | InventarioServiceTest#etiquetaUsaPlantillaPdf | APROBADO |

### 3.4 Ventas

Responsable: Marce

| Requisito | Pri. | Sprint | CU | Componente / endpoint | CA | Escenario | Prueba automatizada | Estado |
|---|---|---|---|---|---|---|---|---|
| RF-020 | Should | Sprint 3 | CU-19 | POST /api/v1/cotizaciones/{id}/convertir | CA-020-1 | Dado una cotización vigente; cuando el ejecutivo la convierte; entonces se crea una orden de venta en BORRADOR con las mismas líneas y la cotización pasa a ACEPTADA | OrdenVentaServiceTest#convierteCotizacionVigenteEnOrden | APROBADO |
|  |  |  |  |  | CA-020-2 | Dado una cotización cuya fecha de vigencia ya pasó; cuando se intenta convertir; entonces el sistema lo rechaza; la cotización puede marcarse VENCIDA | OrdenVentaServiceTest#rechazaConvertirCotizacionVencida | APROBADO |
| RF-021 | Must | Sprint 3 | CU-20 | POST /api/v1/ordenes-venta/{id}/confirmar; POST /api/v1/ordenes-venta/{id}/remitir; GET /api/v1/ordenes-venta/{id} | CA-021-1 | Dado una orden en BORRADOR con disponibilidad y crédito suficientes; cuando se confirma; entonces pasa a CONFIRMADA y reserva las existencias | OrdenVentaServiceTest#confirmarOrdenValidaCreditoReservaStockYPublicaEvento | APROBADO |
|  |  |  |  |  | CA-021-2 | Dado una orden CONFIRMADA; cuando se registra su remisión; entonces pasa a REMITIDA y se registra la salida de inventario | RemisionServiceTest#emiteRemisionYPublicaEvento | APROBADO |
|  |  |  |  |  | CA-021-3 | Dado una orden confirmada; cuando se consulta; entonces muestra la cotización de origen, el canal y el vendedor | — | PENDIENTE |
| RF-022 | Must | Sprint 3 | CU-20 | POST /api/v1/ordenes-venta/{id}/confirmar | CA-022-1 | Dado un producto con disponible 25; cuando se confirma una orden con una línea de 30; entonces el sistema rechaza la confirmación por disponibilidad insuficiente | OrdenVentaServiceTest#confirmarFallaSiInventarioSinStock | PARCIAL |
|  |  |  |  |  | CA-022-2 | Dado un producto cuyo precio cambia después de confirmar el pedido; cuando se consulta el pedido; entonces el precio de la línea no cambia | OrdenVentaServiceTest#confirmarOrdenConservaPrecioYValidaCreditoDisponibleMil | APROBADO |
| RF-023 | Must | Sprint 3 | CU-21 | GET /api/v1/facturas/{id}/pdf; POST /api/v1/facturas/desde-remision/{id} | CA-023-1 | Dado una orden CONFIRMADA; cuando se emite la remisión; entonces se genera automáticamente una factura con numeración consecutiva, una por remisión | — | NO IMPLEMENTADO |
|  |  |  |  |  | CA-023-2 | Dado dos facturas generadas seguidas; cuando se comparan sus números; entonces son consecutivos y no se repiten | FacturaYPagoServiceTest#emiteDosFacturasConFoliosConsecutivos | APROBADO |
| RF-024 | Must | Sprint 3 | CU-20 |  | CA-024-1 | Dado 10 piezas a 100 con IVA 16 %; cuando se calcula la línea; entonces subtotal 1 000, IVA 160, total 1 160 | CalculadoraIvaTest#calculaIvaConRedondeoHalfUp | APROBADO |
|  |  |  |  |  | CA-024-2 | Dado la misma línea con 5 % de descuento; cuando se calcula; entonces base 950, IVA 152, total 1 102 | CalculadoraIvaTest#calculaLineaConDescuentoCincoPorCiento | APROBADO |
| RF-025 | Must | Sprint 3 | CU-22 | POST /api/v1/ordenes-venta/{id}/confirmar | CA-025-1 | Dado un cliente con límite 50 000 y saldo 40 000; cuando se intenta confirmar una orden de 12 000; entonces el sistema rechaza la confirmación por exceder el crédito | OrdenVentaServiceTest#confirmarFallaSiCreditoInsuficiente; ValidadorCreditoTest#rechazaMontoExcedido | APROBADO |
|  |  |  |  |  | CA-025-2 | Dado el mismo cliente; cuando se confirma una orden de 9 000; entonces se confirma y el crédito disponible queda en 1 000 | OrdenVentaServiceTest#confirmarOrdenConservaPrecioYValidaCreditoDisponibleMil; ValidadorCreditoTest#calculaCreditoDisponible | APROBADO |
| RF-025.1 | Must | Sprint 3 | CU-23 | POST /api/v1/facturas/{id}/pagos | CA-025.1-1 | Dado una factura de 11 600; cuando se registra un pago de 5 000 por transferencia; entonces la factura pasa a PARCIAL con saldo 6 600 y se genera el asiento del cobro | FacturaYPagoServiceTest#registraPagoYValidaSaldo | APROBADO |
|  |  |  |  |  | CA-025.1-2 | Dado la misma factura con saldo 6 600; cuando se registra un pago de 7 000; entonces el sistema rechaza el pago por exceder el saldo | FacturaYPagoServiceTest#registraPagoYValidaSaldo | APROBADO |

### 3.5 Contabilidad

Responsable: Marce

| Requisito | Pri. | Sprint | CU | Componente / endpoint | CA | Escenario | Prueba automatizada | Estado |
|---|---|---|---|---|---|---|---|---|
| RF-028 | Must | Sprint 2 | CU-29 | POST /api/v1/contabilidad/cuentas; POST /api/v1/contabilidad/asientos; DELETE /api/v1/contabilidad/cuentas/{id} | CA-028-1 | Dado un código de cuenta ya existente; cuando se intenta repetir; entonces el sistema lo rechaza | ConsultaContableServiceTest#altaYBajaDeCuentaContable | APROBADO |
|  |  |  |  |  | CA-028-2 | Dado una cuenta de nivel superior (no de detalle); cuando se intenta registrar un movimiento; entonces el sistema lo rechaza | AsientoManualYContraasientoTest#rechazaCuentaNoDetalleYAsientoSinDescripcion | APROBADO |
|  |  |  |  |  | CA-028-3 | Dado una cuenta activa; cuando se da de baja; entonces queda inactiva y deja de aceptar movimientos | — | PENDIENTE |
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
| RF-034 | Must | Sprint 4 | CU-30 | GET /api/v1/contabilidad/asientos | CA-034-1 | Dado una factura con asiento; cuando se consulta el asiento desde la factura y viceversa; entonces se navega en ambos sentidos | ConsultaContableServiceTest#mayorGeneralYTrazabilidadDocumento | APROBADO |
|  |  |  |  |  | CA-034-2 | Dado cualquier asiento automático; cuando se consulta; entonces muestra su referencia al documento origen | ConsultaContableServiceTest#mayorGeneralYTrazabilidadDocumento | APROBADO |

### 3.6 Nómina y RR. HH.

Responsable: Marce

| Requisito | Pri. | Sprint | CU | Componente / endpoint | CA | Escenario | Prueba automatizada | Estado |
|---|---|---|---|---|---|---|---|---|
| RF-038 | Could | Sprint 4 | CU-40 |  | CA-038-1 | Dado recibos de nómina de dos departamentos en el periodo; cuando se consulta el reporte REP-15; entonces muestra el costo de cada departamento | — | NO IMPLEMENTADO |

### 3.7 Reportería

Responsable: Marce

| Requisito | Pri. | Sprint | CU | Componente / endpoint | CA | Escenario | Prueba automatizada | Estado |
|---|---|---|---|---|---|---|---|---|
| RF-039 | Must | Sprint 4 | CU-39 | GET /api/v1/reporteria/dashboard | CA-039-1 | Dado un usuario con rol de Compras; cuando abre su dashboard; entonces ve los indicadores de Compras y no los de Contabilidad | DashboardServiceTest#dashboardPorRolYConciliacionConBasesFacturadas | APROBADO |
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
| RF-044 | Must | Sprint 1 | CU-43 |  | CA-044-1 | Dado un usuario con rol de Ventas; cuando llama directamente al servicio de asientos manuales; entonces el servidor responde con acceso denegado | AsientoControllerSecurityTest#asientoManualExigeRolFinanzasOAdmin | APROBADO |
|  |  |  |  |  | CA-044-2 | Dado un usuario con rol de Almacén; cuando abre el menú; entonces no ve las opciones de Contabilidad | — | PENDIENTE |
| RF-044.1 | Must | Sprint 1 | CU-42 |  | CA-044.1-1 | Dado un almacenista que capturó un ajuste sobre el monto configurado; cuando intenta autorizarlo; entonces el sistema lo impide | — | PENDIENTE |
|  |  |  |  |  | CA-044.1-2 | Dado un ajuste capturado por un almacenista; cuando lo autoriza Finanzas; entonces se aplica, queda registrado quién lo autorizó y se genera su asiento | — | PENDIENTE |
| RF-045 | Must | Sprint 1 | CU-44 |  | CA-045-1 | Dado un cliente con límite de crédito 50 000; cuando ventas lo cambia a 60 000; entonces la bitácora guarda usuario, fecha, acción, valor anterior 50 000 y valor nuevo 6… | — | PENDIENTE |
|  |  |  |  |  | CA-045-2 | Dado la bitácora; cuando se busca una operación para modificar o borrar un registro; entonces la API no la ofrece; solo hay consulta | — | PENDIENTE |
|  |  |  |  |  | CA-045-3 | Dado un inicio de sesión fallido; cuando ocurre; entonces queda registrado con usuario y fecha | ServicioSesionesTest#rechazaPasswordIncorrecto | APROBADO |
|  |  |  |  |  | CA-045-4 | Dado el rol Auditor; cuando filtra la bitácora por usuario y periodo; entonces obtiene los registros que coinciden | — | PENDIENTE |
| RF-046.1 | Must | Sprint 1 | CU-43 |  | CA-046.1-1 | Dado credenciales válidas; cuando el usuario inicia sesión; entonces recibe un token de acceso de 15 minutos y uno de renovación | ServicioSesionesTest#autenticaYGeneraTokens | APROBADO |
|  |  |  |  |  | CA-046.1-2 | Dado cinco intentos fallidos consecutivos; cuando se hace un sexto intento correcto; entonces la cuenta está bloqueada y el intento se rechaza | — | PENDIENTE |
|  |  |  |  |  | CA-046.1-3 | Dado un token de acceso vencido; cuando se llama a un servicio; entonces el servidor responde sin autorización | — | PENDIENTE |
|  |  |  |  |  | CA-046.1-4 | Dado un token de renovación; cuando se usa para renovar la sesión; entonces se emite un token nuevo y el anterior queda inválido | — | PENDIENTE |
|  |  |  |  |  | CA-046.1-5 | Dado una sesión activa; cuando el usuario cierra sesión; entonces el token de renovación se revoca | — | PENDIENTE |
|  |  |  |  |  | CA-046.1-6 | Dado un usuario desactivado; cuando intenta iniciar sesión; entonces el sistema lo rechaza | — | PENDIENTE |

