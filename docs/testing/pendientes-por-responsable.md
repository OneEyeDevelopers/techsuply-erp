---
title: "Pendientes de pruebas por responsable"
date: "2026-12-12"
lang: es
---

Criterios de aceptación que **no** están cubiertos, ordenados por prioridad (Must primero).

## Vero / Marce (clientes)

18 criterios por cubrir.

| Pri. | RF | CA | Estado | Qué falta |
|---|---|---|---|---|
| Must | RF-001 | CA-001-1 | PENDIENTE | Dado un producto nuevo de la línea "Memorias" sin SKU; cuando se guarda; entonces el sistema asigna un SKU co… |
| Must | RF-001 | CA-001-2 | PENDIENTE | Dado un producto existente; cuando se intenta cambiar su SKU; entonces el sistema lo impide |
| Must | RF-001 | CA-001-3 | PENDIENTE | Dado un producto con precio negativo o descripción vacía; cuando se intenta guardar; entonces el sistema lo r… |
| Must | RF-001.1 | CA-001.1-1 | PENDIENTE | Dado un producto con movimientos de inventario; cuando se intenta eliminar; entonces el sistema lo impide y o… |
| Must | RF-001.1 | CA-001.1-2 | PENDIENTE | Dado un producto inactivo; cuando se crea una orden de venta nueva; entonces el producto no aparece entre los… |
| Must | RF-001.2 | CA-001.2-1 | PENDIENTE | Dado un umbral mínimo negativo; cuando se intenta guardar; entonces el sistema lo rechaza |
| Must | RF-002 | CA-002-1 | PENDIENTE | Dado un proveedor con todos los datos obligatorios; cuando se guarda; entonces queda en el catálogo con sus c… |
| Must | RF-002 | CA-002-2 | PENDIENTE | Dado una recepción confirmada de un producto a 120; cuando se consulta el histórico de precios; entonces apar… |
| Must | RF-002 | CA-002-3 | PENDIENTE | Dado un identificador fiscal ya registrado; cuando se captura en otro proveedor; entonces el sistema rechaza… |
| Must | RF-003 | CA-003-2 | PENDIENTE | Falta consulta de historial con crédito disponible (ValidadorCredito ya calcula el dato) y su prueba |
| Must | RF-004 | CA-004-1 | PENDIENTE | Dado un usuario con rol de ventas; cuando consulta la ficha de un empleado; entonces el salario no se muestra |
| Must | RF-004 | CA-004-2 | PENDIENTE | Dado un empleado cuyo puesto cambia; cuando se guarda el cambio; entonces el historial conserva el puesto ant… |
| Must | RF-005 | CA-005-1 | PENDIENTE | Dado un código de almacén ya existente; cuando se intenta repetir; entonces el sistema lo rechaza |
| Must | RF-005 | CA-005-2 | PENDIENTE | Dado un almacén con existencias; cuando se intenta desactivar; entonces el sistema lo impide |
| Must | RF-007 | CA-007-1 | PENDIENTE | Dado un producto; cuando se asigna a una subfamilia; entonces aparece al filtrar por su línea, su familia y s… |
| Must | RF-007 | CA-007-2 | PENDIENTE | Dado un producto con precio 100 y costo promedio 80; cuando se consulta su clasificación; entonces margen de… |
| Should | RF-006 | CA-006-1 | PENDIENTE | Dado una ruta y dos zonas de entrega; cuando se asocian; entonces los clientes de esas zonas quedan vinculado… |
| Should | RF-006 | CA-006-2 | PENDIENTE | Dado un cliente cuya zona no pertenece a ninguna ruta; cuando se crea un pedido; entonces el sistema muestra… |

## Vero

36 criterios por cubrir.

| Pri. | RF | CA | Estado | Qué falta |
|---|---|---|---|---|
| Must | RF-008 | CA-008-1 | PENDIENTE | Dado un producto con umbral 20 y existencia total 25, sin requisición abierta; cuando una salida deja la exis… |
| Must | RF-008 | CA-008-2 | PENDIENTE | Dado el mismo producto con una requisición PENDIENTE; cuando una nueva salida deja la existencia en 12; enton… |
| Must | RF-008 | CA-008-3 | PENDIENTE | Dado una requisición generada; cuando se genera; entonces gerente de compras recibe notificación en la aplica… |
| Must | RF-008.1 | CA-008.1-1 | PENDIENTE | Dado una requisición PENDIENTE; cuando el gerente la aprueba; entonces pasa a APROBADA y queda registrado usu… |
| Must | RF-008.1 | CA-008.1-2 | PENDIENTE | Dado una requisición PENDIENTE; cuando el gerente la rechaza sin motivo; entonces el sistema rechaza la acció… |
| Must | RF-009 | CA-009-1 | PENDIENTE | Dado una requisición APROBADA de un producto con proveedor principal; cuando el gerente genera la orden; ento… |
| Must | RF-009 | CA-009-2 | PENDIENTE | Dado una orden en BORRADOR; cuando el gerente la emite; entonces pasa a EMITIDA, se genera su documento PDF y… |
| Must | RF-009 | CA-009-3 | PENDIENTE | Dado una orden EMITIDA; cuando se intenta modificar una línea; entonces el sistema lo impide y muestra el mot… |
| Must | RF-010 | CA-010-1 | PENDIENTE | Dado una orden EMITIDA con 100 unidades pendientes; cuando se reciben 60 unidades aceptadas al precio de la o… |
| Must | RF-010 | CA-010-2 | PENDIENTE | Dado la misma orden; cuando se reciben 41 unidades con tolerancia 0 %; entonces el sistema rechaza el registr… |
| Must | RF-010 | CA-010-3 | PENDIENTE | Dado una línea con precio de recepción distinto del de la orden; cuando se registra la recepción; entonces el… |
| Must | RF-010 | CA-010-4 | PENDIENTE | Dado unidades marcadas RECHAZADA; cuando se confirma la recepción; entonces esas unidades no generan entrada… |
| Must | RF-010 | CA-010-5 | PENDIENTE | Dado la última línea pendiente se completa; cuando se confirma la recepción; entonces la orden pasa a RECIBIDA |
| Must | RF-013 | CA-013-1 | PENDIENTE | Dado una recepción aceptada por 10 000 más IVA; cuando se confirma; entonces se crea una cuenta por pagar con… |
| Must | RF-013 | CA-013-2 | PENDIENTE | Dado una cuenta por pagar creada; cuando se consulta el asiento; entonces se puede navegar de la recepción a… |
| Must | RF-014 | CA-014-1 | PENDIENTE | Dado un producto con existencia 50 en el almacén A; cuando se registra una salida de 10 por venta; entonces l… |
| Must | RF-014 | CA-014-2 | PENDIENTE | Dado existencia 5; cuando se intenta una salida de 8; entonces el sistema rechaza la operación y la existenci… |
| Must | RF-014 | CA-014-3 | PENDIENTE | Dado un movimiento ya registrado; cuando se intenta editarlo o borrarlo; entonces el sistema lo impide; solo… |
| Must | RF-014 | CA-014-4 | PENDIENTE | Dado dos salidas simultáneas de 30 sobre existencia 50; cuando se procesan al mismo tiempo; entonces solo una… |
| Must | RF-014.1 | CA-014.1-1 | PENDIENTE | Dado un producto con movimientos en dos almacenes; cuando se consulta su kardex; entonces se listan todos los… |
| Must | RF-014.2 | CA-014.2-1 | PENDIENTE | Dado existencia física 40 y reserva de 15; cuando se consulta la disponibilidad; entonces muestra existencia… |
| Must | RF-014.2 | CA-014.2-2 | PENDIENTE | Dado disponible 25; cuando se intenta confirmar una orden de venta por 30; entonces el sistema rechaza la con… |
| Must | RF-015 | CA-015-1 | PENDIENTE | Dado un ajuste sin motivo; cuando se intenta guardar; entonces el sistema exige el motivo |
| Must | RF-015 | CA-015-2 | PENDIENTE | El asiento lo cubre EscuchaContabilidadTest#contabilizaAjustesPositivoYNegativo; falta la mitad de inventario (salida AJUSTE_NEGATIVO). Vero: etiquetar su prueba |
| Must | RF-015 | CA-015-3 | PENDIENTE | Dado un ajuste que supera el monto configurado; cuando lo registra un almacenista; entonces queda pendiente h… |
| Must | RF-017 | CA-017-1 | PENDIENTE | Dado un producto con umbral 20; cuando la existencia llega a 20; entonces se genera una alerta de stock bajo,… |
| Should | RF-009.1 | CA-009.1-1 | PENDIENTE | Dado un proveedor y un producto válidos; cuando el gerente crea una orden manual; entonces la orden queda en… |
| Should | RF-011 | CA-011-1 | PENDIENTE | Dado unidades rechazadas de una recepción ya confirmada; cuando se registra la devolución; entonces se genera… |
| Should | RF-012 | CA-012-1 | PENDIENTE | Dado un proveedor con 10 recepciones registradas, 8 a tiempo; cuando se consulta su rendimiento; entonces mue… |
| Should | RF-016 | CA-016-1 | PENDIENTE | Dado productos clasificados A, B y C; cuando se programa el ciclo; entonces los productos de clase A reciben… |
| Should | RF-018 | CA-018-1 | PENDIENTE | Dado un conjunto de productos con consumo anual conocido; cuando se calcula la clasificación; entonces a acum… |
| Should | RF-018 | CA-018-2 | PENDIENTE | Dado costo de ventas de 120 000 e inventario promedio de 30 000; cuando se calcula la rotación; entonces el r… |
| Should | RF-019 | CA-019-1 | PENDIENTE | Dado un lector de códigos de barras tipo teclado; cuando se escanea un SKU en una recepción; entonces el prod… |
| Should | RF-019 | CA-019-2 | PENDIENTE | Dado un producto existente; cuando se solicitan etiquetas; entonces se genera un PDF imprimible con el código… |
| Could | RF-013.1 | CA-013.1-1 | PENDIENTE | Dado una cuenta por pagar de 11 600; cuando se registra un pago de 11 600; entonces el saldo queda en 0, la c… |
| Could | RF-013.1 | CA-013.1-2 | PENDIENTE | Dado la misma cuenta con saldo de 4 000; cuando se intenta registrar un pago de 5 000; entonces el sistema re… |

## Marce

46 criterios por cubrir.

| Pri. | RF | CA | Estado | Qué falta |
|---|---|---|---|---|
| Must | RF-021 | CA-021-3 | PENDIENTE | GET de la orden no incluye remisión, factura ni pagos: ampliar DTO y probar |
| Must | RF-021.1 | CA-021.1-1 | NO IMPLEMENTADO | No existe cancelación de órdenes de venta (solo de cotizaciones). Debe liberar la reserva con InventarioApi.liberar |
| Must | RF-021.1 | CA-021.1-2 | NO IMPLEMENTADO | Depende de la cancelación de órdenes: rechazar si está REMITIDA |
| Must | RF-022 | CA-022-1 | PARCIAL | Se rechaza al confirmar, pero no al capturar la línea indicando la disponibilidad real |
| Must | RF-022 | CA-022-2 | PENDIENTE | Falta prueba: el precio de la línea no cambia tras confirmar |
| Must | RF-023 | CA-023-1 | NO IMPLEMENTADO | No existe plantilla ni PDF de factura (solo orden-compra, etiqueta y reporte) |
| Must | RF-023 | CA-023-2 | PENDIENTE | Falta prueba con dos facturas seguidas (folios FAC- consecutivos) |
| Must | RF-024 | CA-024-1 | PARCIAL | Valida IVA 16 % sobre 100; el CA pide la línea 10 × 100 = 1 000 / 160 / 1 160 |
| Must | RF-024 | CA-024-2 | PENDIENTE | Falta caso con 5 % de descuento: base 950, IVA 152, total 1 102 |
| Must | RF-024 | CA-024-3 | NO IMPLEMENTADO | PoliticaDescuentoPorRol existe y se prueba, pero no se aplica al confirmar (exigir autorización de Dirección sobre el umbral) |
| Must | RF-025 | CA-025-2 | PARCIAL | Falta afirmar que el crédito disponible queda en 1 000 tras confirmar 9 000 |
| Must | RF-025 | CA-025-3 | NO IMPLEMENTADO | No existe autorización de Finanzas para pedidos bloqueados por crédito |
| Must | RF-025 | CA-025-4 | NO IMPLEMENTADO | No se bloquea la confirmación por factura vencida hace más de 45 días |
| Must | RF-028 | CA-028-1 | PARCIAL | Verificar que la prueba incluya el rechazo de código duplicado |
| Must | RF-028 | CA-028-2 | PENDIENTE | Falta prueba: cuenta que no es de detalle no admite movimientos |
| Must | RF-028 | CA-028-3 | PENDIENTE | Falta prueba: cuenta con movimientos no se puede eliminar |
| Must | RF-029 | CA-029-5 | PENDIENTE | Falta prueba de atomicidad: si falla el asiento, no queda registrada la recepción (prueba de integración con Testcontainers) |
| Must | RF-029.3 | CA-029.3-1 | PENDIENTE | Probable cobertura: ExistenciaTest#entradaCalculaElCostoPromedioPonderado (Vero); verificar 10 a 100 + 10 a 120 = 110 y etiquetar |
| Must | RF-029.3 | CA-029.3-2 | PENDIENTE | Falta prueba: costo promedio 110 × 5 piezas = 550 en la remisión (usa InventarioApi.consultarCostoPromedio) |
| Must | RF-034 | CA-034-1 | PARCIAL | Verificar que se navegue factura → asiento y asiento → factura |
| Must | RF-034 | CA-034-2 | PARCIAL | Verificar que el asiento automático muestre su documento origen |
| Should | RF-020 | CA-020-2 | PENDIENTE | Hoy se rechaza la conversión; confirmar si la cotización queda marcada VENCIDA y agregar prueba |
| Should | RF-026 | CA-026-1 | NO IMPLEMENTADO | ServicioEnvios no está conectado a ningún endpoint (adaptador de transportista sin implementar) |
| Should | RF-026 | CA-026-2 | NO IMPLEMENTADO | ServicioEnvios no está conectado a ningún endpoint (adaptador de transportista sin implementar) |
| Should | RF-027 | CA-027-1 | NO IMPLEMENTADO | Portal de clientes sin implementar (ventas/rest/portal solo tiene package-info) |
| Should | RF-027.1 | CA-027.1-1 | NO IMPLEMENTADO | Portal de clientes sin implementar (ventas/rest/portal solo tiene package-info) |
| Should | RF-027.2 | CA-027.2-1 | NO IMPLEMENTADO | Portal de clientes sin implementar (ventas/rest/portal solo tiene package-info) |
| Should | RF-027.3 | CA-027.3-1 | NO IMPLEMENTADO | Portal de clientes sin implementar (ventas/rest/portal solo tiene package-info) |
| Should | RF-027.3 | CA-027.3-2 | NO IMPLEMENTADO | Portal de clientes sin implementar (ventas/rest/portal solo tiene package-info) |
| Should | RF-027.4 | CA-027.4-1 | NO IMPLEMENTADO | Portal de clientes sin implementar (ventas/rest/portal solo tiene package-info) |
| Should | RF-029.1 | CA-029.1-1 | PENDIENTE | Falta prueba: asiento manual sin descripción se rechaza |
| Should | RF-029.1 | CA-029.1-2 | PENDIENTE | Falta prueba de seguridad: rol distinto de FINANZAS recibe 403 |
| Should | RF-033 | CA-033-1 | NO IMPLEMENTADO | RF-033 (presupuesto) no implementado; es Should |
| Should | RF-033 | CA-033-2 | NO IMPLEMENTADO | RF-033 (presupuesto) no implementado; es Should |
| Should | RF-035 | CA-035-1 | NO IMPLEMENTADO | RF-035 (reporte de IVA) no implementado; es Should |
| Should | RF-035 | CA-035-2 | NO IMPLEMENTADO | RF-035 (reporte de IVA) no implementado; es Should |
| Should | RF-036 | CA-036-1 | NO IMPLEMENTADO | Nómina y RR. HH. sin implementar (los listeners de NominaAprobada y NominaPagada no generan asiento). Cambiar a RECORTADO si el equipo lo decide (SRS 9.3) |
| Should | RF-036 | CA-036-2 | NO IMPLEMENTADO | Nómina y RR. HH. sin implementar (los listeners de NominaAprobada y NominaPagada no generan asiento). Cambiar a RECORTADO si el equipo lo decide (SRS 9.3) |
| Should | RF-036 | CA-036-3 | NO IMPLEMENTADO | Nómina y RR. HH. sin implementar (los listeners de NominaAprobada y NominaPagada no generan asiento). Cambiar a RECORTADO si el equipo lo decide (SRS 9.3) |
| Should | RF-036 | CA-036-4 | NO IMPLEMENTADO | Nómina y RR. HH. sin implementar (los listeners de NominaAprobada y NominaPagada no generan asiento). Cambiar a RECORTADO si el equipo lo decide (SRS 9.3) |
| Should | RF-036 | CA-036-5 | NO IMPLEMENTADO | Nómina y RR. HH. sin implementar (los listeners de NominaAprobada y NominaPagada no generan asiento). Cambiar a RECORTADO si el equipo lo decide (SRS 9.3) |
| Should | RF-036 | CA-036-6 | NO IMPLEMENTADO | Nómina y RR. HH. sin implementar (los listeners de NominaAprobada y NominaPagada no generan asiento). Cambiar a RECORTADO si el equipo lo decide (SRS 9.3) |
| Could | RF-024.1 | CA-024.1-1 | PARCIAL | Prueba con 3.5 % de 2 000; el CA pide 2 % de 50 000 = 1 000. RF-024.1 es Could |
| Could | RF-037 | CA-037-1 | NO IMPLEMENTADO | Nómina y RR. HH. sin implementar (los listeners de NominaAprobada y NominaPagada no generan asiento). Cambiar a RECORTADO si el equipo lo decide (SRS 9.3) |
| Could | RF-037 | CA-037-2 | NO IMPLEMENTADO | Nómina y RR. HH. sin implementar (los listeners de NominaAprobada y NominaPagada no generan asiento). Cambiar a RECORTADO si el equipo lo decide (SRS 9.3) |
| Could | RF-038 | CA-038-1 | NO IMPLEMENTADO | Nómina y RR. HH. sin implementar (los listeners de NominaAprobada y NominaPagada no generan asiento). Cambiar a RECORTADO si el equipo lo decide (SRS 9.3) |

## Victor

18 criterios por cubrir.

| Pri. | RF | CA | Estado | Qué falta |
|---|---|---|---|---|
| Must | RF-044 | CA-044-1 | PENDIENTE | Dado un usuario con rol de Ventas; cuando llama directamente al servicio de asientos manuales; entonces el se… |
| Must | RF-044 | CA-044-2 | PENDIENTE | Dado un usuario con rol de Almacén; cuando abre el menú; entonces no ve las opciones de Contabilidad ni Nómina |
| Must | RF-044.1 | CA-044.1-1 | PENDIENTE | Dado un almacenista que capturó un ajuste sobre el monto configurado; cuando intenta autorizarlo; entonces el… |
| Must | RF-044.1 | CA-044.1-2 | PENDIENTE | Dado un ajuste capturado por un almacenista; cuando lo autoriza Finanzas; entonces se aplica y queda registra… |
| Must | RF-045 | CA-045-1 | PENDIENTE | Dado un cliente con límite de crédito 50 000; cuando finanzas lo cambia a 60 000; entonces la bitácora guarda… |
| Must | RF-045 | CA-045-2 | PENDIENTE | Dado la bitácora; cuando la cuenta de la aplicación intenta modificar o borrar un registro; entonces la base… |
| Must | RF-045 | CA-045-3 | PENDIENTE | Dado un inicio de sesión fallido; cuando ocurre; entonces queda registrado con usuario y fecha |
| Must | RF-045 | CA-045-4 | PENDIENTE | Dado el rol Auditor; cuando filtra la bitácora por usuario y periodo; entonces obtiene los registros que coin… |
| Must | RF-046 | CA-046-1 | PENDIENTE | Dado un administrador; cuando crea un usuario y le asigna un rol; entonces el usuario inicia sesión con los p… |
| Must | RF-046 | CA-046-2 | PENDIENTE | Dado el último administrador activo; cuando se intenta desactivar; entonces el sistema lo impide |
| Must | RF-046 | CA-046-3 | PENDIENTE | Dado un usuario desactivado; cuando intenta iniciar sesión; entonces el sistema lo rechaza |
| Must | RF-046.1 | CA-046.1-1 | PENDIENTE | Dado credenciales válidas; cuando el usuario inicia sesión; entonces recibe un token de acceso de 15 minutos… |
| Must | RF-046.1 | CA-046.1-2 | PENDIENTE | Dado cinco intentos fallidos consecutivos; cuando se hace un sexto intento correcto; entonces la cuenta está… |
| Must | RF-046.1 | CA-046.1-3 | PENDIENTE | Dado un token de acceso vencido; cuando se llama a un servicio; entonces el servidor responde sin autorización |
| Must | RF-046.1 | CA-046.1-4 | PENDIENTE | Dado un token de renovación; cuando se usa para renovar la sesión; entonces se emite un token nuevo y el ante… |
| Must | RF-046.1 | CA-046.1-5 | PENDIENTE | Dado una sesión activa; cuando el usuario cierra sesión; entonces el token de renovación se revoca |
| Should | RF-046.2 | CA-046.2-1 | PENDIENTE | Dado una contraseña nueva de 6 caracteres; cuando se intenta guardar; entonces el sistema la rechaza por incu… |
| Should | RF-046.2 | CA-046.2-2 | PENDIENTE | Dado un enlace de recuperación; cuando se usa después de su vencimiento; entonces el sistema lo rechaza |

