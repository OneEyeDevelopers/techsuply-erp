import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { API_URL } from '../core/config';
import { OrdenVenta, Pagina, RemisionVenta } from '../shared/modelos';
import { OpcionesListado } from '../maestra/productos.service';

@Injectable({ providedIn: 'root' })
export class OrdenesVentaService {
  private readonly http = inject(HttpClient);

  listar(opciones: OpcionesListado = {}) {
    let params = new HttpParams()
      .set('page', opciones.page ?? 0)
      .set('size', opciones.size ?? 10);
    if (opciones.sort) {
      params = params.set('sort', opciones.sort).set('direction', opciones.direction ?? 'desc');
    }
    return this.http.get<Pagina<OrdenVenta>>(`${API_URL}/ordenes-venta`, { params });
  }

  obtener(id: number) {
    return this.http.get<OrdenVenta>(`${API_URL}/ordenes-venta/${id}`);
  }

  confirmar(id: number) {
    return this.http.post<OrdenVenta>(`${API_URL}/ordenes-venta/${id}/confirmar`, {});
  }

  remitir(id: number) {
    return this.http.post<RemisionVenta>(`${API_URL}/ordenes-venta/${id}/remitir`, {});
  }
}
