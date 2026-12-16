# Matriz RD-006 de componentes reutilizables

| Componente | Interfaz/clase principal | Métodos y firmas principales | Entrada/salida | Excepciones o errores | Consumidores (codigo real) | Prueba unitaria |
|---|---|---|---|---|---|---|
| Autenticación JWT | `ProveedorJwt`, `ServicioSesiones`, `FiltroAutenticacionJwt` | `emitir(String, Map<String,Object>): String`; `validar(String): Claims`; `getExpiresInSeconds(): long`; `autenticar(String,String): SesionAutenticada`; `refrescar(String): SesionAutenticada`; `cerrarSesion(String): void` | Usuario/password o refresh token; JWT, refresh token, expiración y authorities | `IllegalArgumentException` para credenciales/tokens inválidos; `IllegalStateException` para usuario bloqueado/inactivo; HTTP 401 desde `AuthController` | `AuthController` (inicio de sesión, renovación y cierre); `ConfiguracionAutenticacion` registra `FiltroAutenticacionJwt` en la cadena de seguridad, que valida el token de todas las peticiones a `/api/v1` | `ProveedorJwtTest`, `ServicioSesionesTest` |
| CRUD Genérico | `CrudService<D,ID>`, `AbstractCrudService<E,D,ID>` | `crear(D): D`; `obtenerPorId(ID): D`; `actualizar(ID,D): D`; `bajaLogica(ID): void`; `eliminar(ID): void`; `buscar(FiltroBusqueda,String...): ResultadoPaginado<D>` | DTO de entrada; entidad persistida; DTO de salida; página paginada | `IllegalArgumentException` por DTO/ID inválido; `EntityNotFoundException` si no existe; `IllegalStateException` si el repositorio no admite especificaciones | `ProductoService`; `ProveedorService`; `AlmacenService`; `ClienteService`; `LineaProductoService` | `AbstractCrudServiceTest`, `ProveedorServiceTest` |
| Búsqueda y Filtrado | `FiltroBusqueda`, `ConstructorEspecificaciones<E>` | `construir(FiltroBusqueda,String...): Specification<E>`; `igual(String,Object): Constructor...`; `contiene(String,String): Constructor...`; `mayorQue(String,Comparable): Constructor...` | Página, tamaño, orden, dirección y mapa de filtros; `Specification<E>` JPA | `IllegalArgumentException` si página/tamaño son inválidos; `Path` JPA inválido puede producir error de metamodelo | Maestra: `ProductoService`, `ProveedorService`, `AlmacenService`, `ClienteService`, `LineaProductoService` (vía `AbstractCrudService`); Compras: `RequisicionService`, `OrdenCompraService`, `DevolucionService`; Inventario: `InventarioService`; Ventas: `CotizacionService`, `OrdenVentaService`, `RemisionService`; Contabilidad: `ConsultaContableService`; Seguridad: `AuditoriaService`; y los controladores de esos servicios, que construyen el `FiltroBusqueda` | `ConstructorEspecificacionesTest` |
| Auditoría | `ServicioAuditoria`, `RegistroAuditoriaPort`, `RegistroAuditoriaAdapter` | `registrar(Object,Object,Object,AccionAuditoria): void`; `registrar(String,Long,Object,Object,AccionAuditoria): void`; `guardar(String,Long,AccionAuditoria,String,String): void` | Entidad/tabla, ID, acción y valores anterior/nuevo JSON; devuelve persistencia de `RegistroAuditoria` | Reflexión sin ID válido puede devolver `null`; JSON inválido/puerto fallido propaga la excepción; usuario ausente registra `sistema` | Maestra: los 5 servicios CRUD (vía `AbstractCrudService`); Compras: `RequisicionService`, `DevolucionService`; Inventario: `InventarioService`; Ventas: `CotizacionService`, `OrdenVentaService`, `RemisionService`, `FacturaService`, `PagoService`; Contabilidad: `AsientoService`, `CuentaContableService`, `PeriodoService`; Autenticación: `ServicioSesiones` | `ServicioAuditoriaTest` |
| Notificaciones | `ServicioNotificaciones`, `ServicioNotificacionesAsync`, `NotificadorEmail/Sms/App` | `notificar(String,String): void`; `enviarEmail(String,String,String): void`; `enviarSms(String,String): void`; `procesar(EventoNotificacion): void`; `publicar(String,String): void` | Canal, destinatario, asunto y cuerpo; registra `EventoNotificacion`/`Notificacion` | `IllegalArgumentException` por destinatario/cuerpo vacío; SMTP no disponible se registra y no aborta; persistencia fallida propaga error | Compras: `RequisicionService`, `OrdenCompraService`, `DevolucionService`; escuchas de eventos: `EscuchaCompras`, `EscuchaNotificaciones` | `ServicioNotificacionesTest` |
| Validación de Negocio | `ValidadorNegocio`, `ExcepcionValidacion` | `exigir(boolean,String,String): void`; `validar(Map<String,BooleanSupplier>): void`; `getErroresPorCampo(): Map<String,String>` | Condiciones por campo o mapa de reglas; sin resultado exitoso; errores estructurados en fallo | `ExcepcionValidacion` con campos/mensajes; `IllegalArgumentException` si el DTO es nulo en servicios CRUD | Maestra: `AbstractCrudService` y los 5 servicios CRUD; Ventas: `CotizacionService`, `OrdenVentaService`, `RemisionService`, `PagoService`, `ValidadorCredito`; Contabilidad: `AsientoService`, `CuentaContableService`, `PeriodoService`, `ConsultaContableService`, `EstadosFinancierosService`; Reportería: `DashboardService`, `AnalisisFinancieroService`, `ReportesExportablesService` | `AbstractCrudServiceTest` y `ProveedorServiceTest` |
| Reportería PDF/CSV | `GeneradorPdf`, `GeneradorPdfHtml`, `GeneradorDocumentos`, `ExportadorPdf`, `ExportadorCsv`, `ExportadorReporte`, `ServicioReportes` | `generar(String,Object): byte[]`; `exportar(DatosReporte): byte[]` | Nombre de plantilla y modelo/datos; salida binaria PDF o CSV definida por `DatosReporte` | `IllegalArgumentException` por plantilla/modelo/datos nulos; `IllegalStateException("No se pudo generar el PDF")` ante errores de renderizado | `GeneradorPdf`: `OrdenCompraService` (PDF de la orden de compra), `InventarioService` (etiqueta Code128) y `ExportadorPdf`; `ExportadorPdf` y `ExportadorCsv`: `ReportesExportablesService` (reportes REP-01 a REP-16) | `ExportadorReportesTest` |

## Autenticación JWT

- **Responsabilidad:** emitir access/refresh tokens, validar autorización y cargar roles/permisos.
- **Contrato:** recibe nombres de usuario, credenciales y tokens; produce `SesionAutenticada` o `Claims`.
- **Errores:** credenciales inválidas, usuario bloqueado/inactivo y refresh token inválido.
- **Consumo confirmado:** `AuthController` y la cadena de seguridad, que aplica el filtro JWT a todas las peticiones de la API.

## CRUD genérico

- **Responsabilidad:** centralizar altas, consultas, modificaciones, baja lógica y búsqueda.
- **Contrato:** DTO genérico de entrada/salida y repositorio JPA.
- **Errores:** datos obligatorios faltantes, entidad inexistente y restricciones de persistencia.
- **Consumo confirmado:** servicios de productos, proveedores, almacenes, clientes y líneas de producto.

## Búsqueda y filtrado

- **Responsabilidad:** construir especificaciones JPA reutilizables.
- **Contrato:** `FiltroBusqueda` contiene paginación, ordenamiento y filtros; el resultado es `Specification<E>`.
- **Errores:** parámetros fuera de rango y campos inexistentes.
- **Consumo confirmado:** Gestión Maestra, Compras, Inventario, Ventas, Contabilidad y Seguridad (consulta de la bitácora).

## Auditoría

- **Responsabilidad:** registrar tabla, registro, usuario, acción y valores JSON.
- **Contrato:** recibe entidad o tabla/ID y genera una entrada persistente.
- **Errores:** JSON o puerto de persistencia inválidos.
- **Consumo confirmado:** Gestión Maestra, Compras, Inventario, Ventas, Contabilidad y el inicio de sesión.

## Notificaciones

- **Responsabilidad:** entregar y persistir notificaciones por email, SMS y app.
- **Contrato:** `EventoNotificacion(canal,destinatario,asunto,cuerpo)`.
- **Errores:** datos incompletos y fallo SMTP controlado.
- **Consumo confirmado:** servicios de requisiciones, órdenes de compra y devoluciones, y los escuchas de eventos de compras y de notificaciones.

## Validación de negocio

- **Responsabilidad:** validar reglas antes de mutar o persistir.
- **Contrato:** condiciones booleanas asociadas a campos.
- **Errores:** `ExcepcionValidacion` con mapa de errores.
- **Consumo confirmado:** Gestión Maestra, Ventas, Contabilidad y Reportería.

## Reportería PDF/CSV

- **Responsabilidad:** generar representaciones PDF/CSV y exportar datos.
- **Contrato:** plantilla/modelo o `DatosReporte`; salida `byte[]`.
- **Errores:** argumentos nulos y fallo de renderizado.
- **Consumo confirmado:** orden de compra en PDF, etiquetas de producto y exportación de reportes a PDF y CSV.
