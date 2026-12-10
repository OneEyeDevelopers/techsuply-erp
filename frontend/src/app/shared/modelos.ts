export interface Pagina<T> {
  contenido: T[];
  pagina: number;
  tamanio: number;
  totalElementos: number;
  totalPaginas: number;
}

export interface Producto {
  id: number;
  sku: string;
  descripcion: string;
  unidadMedida: string;
  precio: number;
  tasaIva: number;
  lineaProductoId: number;
  proveedorPrincipalId: number | null;
  umbralMinimo: number | null;
  cantidadReorden: number | null;
  stockSeguridad: number | null;
  codigoAnterior: string | null;
  activo: boolean;
}

export interface ProductoInput {
  sku?: string | null;
  descripcion: string;
  unidadMedida: string;
  precio: number;
  tasaIva: number;
  lineaProductoId: number;
  proveedorPrincipalId?: number | null;
  umbralMinimo?: number | null;
  cantidadReorden?: number | null;
  stockSeguridad?: number | null;
  codigoAnterior?: string | null;
}

export interface Proveedor {
  id: number;
  nombre: string;
  identificadorFiscal: string | null;
  contacto: string | null;
  telefono: string | null;
  correo: string | null;
  direccion: string | null;
  diasCredito: number;
  activo: boolean;
}

export interface ProveedorInput {
  nombre: string;
  identificadorFiscal?: string | null;
  contacto?: string | null;
  telefono?: string | null;
  correo?: string | null;
  direccion?: string | null;
  diasCredito: number;
}

export interface Almacen {
  id: number;
  codigo: string;
  nombre: string;
  ubicacion: string | null;
  capacidad: number;
  activo: boolean;
}

export interface AlmacenInput {
  codigo: string;
  nombre: string;
  ubicacion?: string | null;
  capacidad: number;
}

export interface LineaProducto {
  id: number;
  codigo: string;
  nombre: string;
  nivel: number;
  prefijoSku: string | null;
  lineaPadreId: number | null;
  departamentoId: number | null;
  activo: boolean;
}

export interface LineaProductoInput {
  codigo: string;
  nombre: string;
  nivel: number;
  prefijoSku?: string | null;
  lineaPadreId?: number | null;
  departamentoId?: number | null;
}

export interface HistorialPrecio {
  id: number;
  proveedorId: number;
  productoId: number;
  sku: string;
  precio: number;
  fecha: string;
}

export type EstadoRequisicion = 'PENDIENTE' | 'APROBADA' | 'RECHAZADA' | 'CONVERTIDA';

export interface DetalleRequisicion {
  productoId: number;
  sku: string;
  descripcion: string;
  cantidad: number;
}

export interface Requisicion {
  id: number;
  numero: string;
  fecha: string;
  estado: EstadoRequisicion;
  motivoRechazo: string | null;
  creadaPorUsuarioId: number;
  detalles: DetalleRequisicion[];
}

export interface OrdenCompra {
  id: number;
  numero: string;
  fecha: string;
  estado: string;
  total: number;
  proveedorId: number;
  detalles: DetalleOC[];
}

export interface DetalleOC {
  id: number;
  productoId: number;
  sku: string;
  descripcion: string;
  cantidad: number;
  cantidadPendiente: number;
  precioUnitario: number;
  subtotal: number;
  importeIva: number;
}

export interface Recepcion {
  id: number;
  numero: string;
  ordenCompraId: number;
  almacenId: number;
  fecha: string;
  estado: string;
  montoTotal: number;
  detalles: DetalleRecepcion[];
}

export interface DetalleRecepcion {
  detalleRecepcionId: number;
  productoId: number;
  sku: string;
  descripcion: string;
  cantidad: number;
  precioUnitarioRecibido: number;
  estadoCalidad: string;
  motivoRechazo: string | null;
}

export interface DevolucionProveedor {
  id: number;
  numero: string;
  fecha: string;
  recepcionId: number;
  recepcionNumero: string;
  productoId: number;
  sku: string;
  descripcion: string;
  almacenId: number;
  almacen: string;
  cantidad: number;
  costoUnitario: number;
  motivo: string;
  registradaPorUsuarioId: number;
}

export interface DevolucionInput {
  recepcionId: number;
  detalleRecepcionId: number;
  cantidad: number;
  motivo: string;
}

export interface Departamento {
  id: number;
  codigo: string;
  nombre: string;
}

// ===== Inventario =====

export type TipoMovimientoInventario = 'ENTRADA' | 'SALIDA';
export type MotivoMovimientoInventario =
  | 'COMPRA'
  | 'VENTA'
  | 'AJUSTE_POSITIVO'
  | 'AJUSTE_NEGATIVO'
  | 'DEVOLUCION_COMPRA';
export type TipoAjusteInventario = 'POSITIVO' | 'NEGATIVO';
export type EstadoAjusteInventario = 'PENDIENTE' | 'APLICADO' | 'RECHAZADO';
export type TipoAlertaInventario = 'STOCK_BAJO' | 'OBSOLETO';
export type EstadoAlertaInventario = 'ACTIVA' | 'RESUELTA';
export type EstadoConteoInventario = 'PROGRAMADO' | 'CAPTURADO' | 'CERRADO';

export interface ResumenInventario {
  productosConExistencia: number;
  unidadesFisicas: number;
  valorInventario: number;
  alertasActivas: number;
  ajustesPendientes: number;
}

export interface ExistenciaInventario {
  id: number;
  productoId: number;
  sku: string;
  descripcion: string;
  almacenId: number;
  almacen: string;
  cantidadFisica: number;
  cantidadReservada: number;
  disponible: number;
  costoPromedio: number;
  umbralMinimo: number | null;
  stockBajo: boolean;
}

export interface MovimientoInventario {
  id: number;
  productoId: number;
  sku: string;
  descripcion: string;
  almacenId: number;
  almacen: string;
  tipo: TipoMovimientoInventario;
  motivo: MotivoMovimientoInventario;
  cantidad: number;
  costoUnitario: number;
  fecha: string;
  usuarioId: number;
  referencia: string;
  saldoPosterior: number;
}

export interface AjusteInventario {
  id: number;
  numero: string;
  productoId: number;
  sku: string;
  descripcion: string;
  almacenId: number;
  almacen: string;
  tipo: TipoAjusteInventario;
  cantidad: number;
  motivo: string;
  estado: EstadoAjusteInventario;
  fecha: string;
  solicitadoPorUsuarioId: number;
  autorizadoPorUsuarioId: number | null;
}

export interface AjusteInventarioInput {
  productoId: number;
  almacenId: number;
  tipo: TipoAjusteInventario;
  cantidad: number;
  motivo: string;
}

export interface AlertaInventario {
  id: number;
  productoId: number;
  sku: string;
  descripcion: string;
  tipo: TipoAlertaInventario;
  estado: EstadoAlertaInventario;
  fechaGeneracion: string;
  fechaResolucion: string | null;
}

export interface DetalleConteoInventario {
  productoId: number;
  sku: string;
  descripcion: string;
  cantidadSistema: number;
  cantidadContada: number | null;
  diferencia: number | null;
}

export interface ConteoInventario {
  id: number;
  numero: string;
  almacenId: number;
  almacen: string;
  fecha: string;
  claseAbc: string;
  estado: EstadoConteoInventario;
  detalles: DetalleConteoInventario[];
}

export interface ConteoInventarioInput {
  almacenId: number;
  claseAbc: string;
  productoIds?: number[] | null;
}

export interface AnalisisAbc {
  productoId: number;
  sku: string;
  descripcion: string;
  valorConsumoAnual: number;
  porcentajeAcumulado: number;
  clase: 'A' | 'B' | 'C';
}

export interface RotacionInventario {
  productoId: number;
  sku: string;
  descripcion: string;
  costoVentas: number;
  inventarioPromedio: number;
  rotacion: number;
  diasInventario: number;
}

// ===== Clientes y Ventas =====

export interface Cliente {
  id: number;
  nombre: string;
  identificadorFiscal: string | null;
  contacto: string | null;
  telefono: string | null;
  correo: string | null;
  direccion: string | null;
  limiteCredito: number;
  plazoCreditoDias: number;
  activo: boolean;
}

export interface ClienteInput {
  nombre: string;
  identificadorFiscal?: string | null;
  contacto?: string | null;
  telefono?: string | null;
  correo?: string | null;
  direccion?: string | null;
  limiteCredito: number;
  plazoCreditoDias: number;
}

export type EstadoCotizacion = 'BORRADOR' | 'VIGENTE' | 'ACEPTADA' | 'VENCIDA' | 'CANCELADA';

export interface DetalleCotizacion {
  id: number;
  productoId: number;
  cantidad: number;
  precioUnitario: number;
  descuentoPct: number;
  tasaIva: number;
  subtotal: number;
  importeIva: number;
}

export interface Cotizacion {
  id: number;
  numero: string;
  fecha: string;
  fechaVigencia: string;
  estado: EstadoCotizacion;
  total: number;
  clienteId: number;
  vendedorId: number;
  detalles: DetalleCotizacion[];
}

export interface CotizacionInput {
  clienteId: number;
  vendedorId: number;
  fechaVigencia: string;
  detalles: { productoId: number; cantidad: number; descuentoPct: number }[];
}

export type CanalVenta = 'INTERNO' | 'PORTAL';
export type EstadoOrdenVenta = 'BORRADOR' | 'CONFIRMADA' | 'REMITIDA' | 'FACTURADA' | 'CANCELADA';

export interface DetalleOV {
  id: number;
  productoId: number;
  cantidad: number;
  precioUnitario: number;
  descuentoPct: number;
  tasaIva: number;
  subtotal: number;
  importeIva: number;
}

export interface OrdenVenta {
  id: number;
  numero: string;
  fecha: string;
  canal: CanalVenta;
  estado: EstadoOrdenVenta;
  total: number;
  clienteId: number;
  almacenId: number | null;
  vendedorId: number | null;
  cotizacionId: number | null;
  detalles: DetalleOV[];
}

export interface ConvertirCotizacionInput {
  almacenId: number;
  canal: CanalVenta;
}

export interface RemisionVenta {
  id: number;
  numero: string;
  fecha: string;
  ordenVentaId: number;
  almacenId: number;
}


export type EstadoFactura = 'PENDIENTE' | 'PARCIAL' | 'PAGADA' | 'VENCIDA' | 'CANCELADA';
export type MedioPago = 'TRANSFERENCIA' | 'CHEQUE' | 'EFECTIVO' | 'TARJETA';

export interface PagoFactura {
  id: number;
  facturaId: number;
  monto: number;
  fecha: string;
  medio: MedioPago;
  referencia: string | null;
  registradoPorUsuarioId: number;
}

export interface FacturaVenta {
  id: number;
  numero: string;
  remisionId: number;
  remisionNumero: string;
  ordenVentaId: number;
  ordenVentaNumero: string;
  clienteId: number;
  clienteNombre: string;
  fecha: string;
  fechaVencimiento: string;
  montoBase: number;
  impuestos: number;
  total: number;
  saldo: number;
  estado: EstadoFactura;
  pagos: PagoFactura[];
}

export interface RegistrarPagoInput {
  monto: number;
  medio: MedioPago;
  referencia?: string | null;
}
