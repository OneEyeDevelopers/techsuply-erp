import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { API_URL } from '../core/config';
import { OrdenCompra, Pagina } from '../shared/modelos';
import { OpcionesListado } from '../maestra/productos.service';

export interface OrdenCompraInput {
  proveedorId: number;
  detalles: { productoId: number; cantidad: number; precioUnitario: number }[];
}

@Injectable({ providedIn: 'root' })
export class OrdenesService {
  private readonly http = inject(HttpClient);

  listar(opciones: OpcionesListado & { estado?: string; proveedorId?: number } = {}) {    let params = new HttpParams()
      .set('page', opciones.page ?? 0)
      .set('size', opciones.size ?? 10);
    if (opciones.q) {
      params = params.set('q', opciones.q);
    }
    if (opciones.estado) {
      params = params.set('estado', opciones.estado);
    }
    if (opciones.proveedorId) {
      params = params.set('proveedorId', opciones.proveedorId);
    }
    if (opciones.sort) {
      params = params.set('sort', opciones.sort).set('direction', opciones.direction ?? 'asc');
    }
    return this.http.get<Pagina<OrdenCompra>>(`${API_URL}/ordenes-compra`, { params });
  }

  crear(dto: OrdenCompraInput) {
    return this.http.post<OrdenCompra>(`${API_URL}/ordenes-compra`, dto);
  }

  obtener(id: number) {
    return this.http.get<OrdenCompra>(`${API_URL}/ordenes-compra/${id}`);
  }

  actualizarBorrador(id: number, dto: OrdenCompraInput) {
    return this.http.put<OrdenCompra>(`${API_URL}/ordenes-compra/${id}`, dto);
  }

  emitir(id: number) {
    return this.http.post<OrdenCompra>(`${API_URL}/ordenes-compra/${id}/emitir`, {});
  }

  cancelar(id: number) {
    return this.http.post<OrdenCompra>(`${API_URL}/ordenes-compra/${id}/cancelar`, {});
  }

  pdf(id: number): Observable<Blob> {
    return this.http.get(`${API_URL}/ordenes-compra/${id}/pdf`, { responseType: 'blob' });
  }
}
