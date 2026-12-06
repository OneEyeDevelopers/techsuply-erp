import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { API_URL } from '../core/config';
import { LineaProducto, LineaProductoInput, Pagina } from '../shared/modelos';
import { OpcionesListado } from './productos.service';

@Injectable({ providedIn: 'root' })
export class LineasService {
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
    return this.http.get<Pagina<LineaProducto>>(`${API_URL}/lineas-producto`, { params });
  }

  /** Catálogo completo para combos (hasta 500 registros). */
  todas() {
    return this.http.get<Pagina<LineaProducto>>(`${API_URL}/lineas-producto`, {
      params: new HttpParams().set('page', 0).set('size', 500).set('sort', 'nivel'),
    });
  }

  crear(dto: LineaProductoInput) {
    return this.http.post<LineaProducto>(`${API_URL}/lineas-producto`, dto);
  }

  actualizar(id: number, dto: LineaProductoInput) {
    return this.http.put<LineaProducto>(`${API_URL}/lineas-producto/${id}`, dto);
  }

  darDeBaja(id: number) {
    return this.http.delete<void>(`${API_URL}/lineas-producto/${id}`);
  }
}
