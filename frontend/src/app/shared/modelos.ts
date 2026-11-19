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
  productoId: number;
  sku: string;
  descripcion: string;
  cantidad: number;
  precioUnitarioRecibido: number;
  estadoCalidad: string;
  motivoRechazo: string | null;
}

export interface Departamento {
  id: number;
  codigo: string;
  nombre: string;
}
