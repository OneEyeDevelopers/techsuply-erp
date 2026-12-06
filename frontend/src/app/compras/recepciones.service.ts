import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { API_URL } from '../core/config';
import { DevolucionInput, DevolucionProveedor, Pagina, Recepcion } from '../shared/modelos';
import { OpcionesListado } from '../maestra/productos.service';

export interface RecepcionInput {
  almacenId: number;
  detalles: {
    detalleOcId: number;
    cantidadRecibida: number;
    precioUnitarioRecibido?: number;
    estadoCalidad?: string;
    motivoRechazo?: string;
  }[];
}

@Injectable({ providedIn: 'root' })
export class RecepcionesService {
  private readonly http = inject(HttpClient);

  listar(opciones: OpcionesListado = {}) {
    let params = new HttpParams()
      .set('page', opciones.page ?? 0)
      .set('size', opciones.size ?? 10);
    if (opciones.q) {
      params = params.set('q', opciones.q);
    }
    if (opciones.sort) {
      params = params.set('sort', opciones.sort).set('direction', opciones.direction ?? 'asc');
    }
    return this.http.get<Pagina<Recepcion>>(`${API_URL}/recepciones`, { params });
  }

  obtener(id: number) {
    return this.http.get<Recepcion>(`${API_URL}/recepciones/${id}`);
  }

  autorizar(id: number) {
    return this.http.post<Recepcion>(`${API_URL}/recepciones/${id}/autorizar`, {});
  }

  registrar(ordenId: number, dto: RecepcionInput) {
    return this.http.post<Recepcion>(`${API_URL}/ordenes-compra/${ordenId}/recepciones`, dto);
  }

  crearDevolucion(dto: DevolucionInput) {
    return this.http.post<DevolucionProveedor>(`${API_URL}/devoluciones`, dto);
  }

  listarDevoluciones(recepcionId: number) {
    return this.http.get<DevolucionProveedor[]>(`${API_URL}/devoluciones/recepciones/${recepcionId}`);
  }
}
