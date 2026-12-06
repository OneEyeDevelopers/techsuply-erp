import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { API_URL } from '../core/config';
import { Almacen, AlmacenInput, Pagina } from '../shared/modelos';
import { OpcionesListado } from './productos.service';

@Injectable({ providedIn: 'root' })
export class AlmacenesService {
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
    return this.http.get<Pagina<Almacen>>(`${API_URL}/almacenes`, { params });
  }

  crear(dto: AlmacenInput) {
    return this.http.post<Almacen>(`${API_URL}/almacenes`, dto);
  }

  actualizar(id: number, dto: AlmacenInput) {
    return this.http.put<Almacen>(`${API_URL}/almacenes/${id}`, dto);
  }

  darDeBaja(id: number) {
    return this.http.delete<void>(`${API_URL}/almacenes/${id}`);
  }
}
