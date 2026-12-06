import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { API_URL } from '../core/config';
import { OrdenCompra, Pagina, Requisicion } from '../shared/modelos';
import { OpcionesListado } from '../maestra/productos.service';

export interface RequisicionInput {
  detalles: { productoId: number; cantidad: number }[];
}

@Injectable({ providedIn: 'root' })
export class RequisicionesService {
  private readonly http = inject(HttpClient);

  listar(opciones: OpcionesListado & { estado?: string } = {}) {
    let params = new HttpParams()
      .set('page', opciones.page ?? 0)
      .set('size', opciones.size ?? 10);
    if (opciones.q) {
      params = params.set('q', opciones.q);
    }
    if (opciones.estado) {
      params = params.set('estado', opciones.estado);
    }
    if (opciones.sort) {
      params = params.set('sort', opciones.sort).set('direction', opciones.direction ?? 'asc');
    }
    return this.http.get<Pagina<Requisicion>>(`${API_URL}/requisiciones`, { params });
  }

  crear(dto: RequisicionInput) {
    return this.http.post<Requisicion>(`${API_URL}/requisiciones`, dto);
  }

  aprobar(id: number) {
    return this.http.post<Requisicion>(`${API_URL}/requisiciones/${id}/aprobar`, {});
  }

  rechazar(id: number, motivo: string) {
    return this.http.post<Requisicion>(`${API_URL}/requisiciones/${id}/rechazar`, { motivo });
  }

  convertirEnOrden(id: number) {
    return this.http.post<OrdenCompra>(`${API_URL}/requisiciones/${id}/orden`, {});
  }
}
