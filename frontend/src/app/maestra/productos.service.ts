import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { API_URL } from '../core/config';
import { Pagina, Producto, ProductoInput } from '../shared/modelos';

export interface OpcionesListado {
  q?: string;
  page?: number;
  size?: number;
  sort?: string;
  direction?: 'asc' | 'desc';
}

@Injectable({ providedIn: 'root' })
export class ProductosService {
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
    return this.http.get<Pagina<Producto>>(`${API_URL}/productos`, { params });
  }

  crear(dto: ProductoInput) {
    return this.http.post<Producto>(`${API_URL}/productos`, dto);
  }

  actualizar(id: number, dto: ProductoInput) {
    return this.http.put<Producto>(`${API_URL}/productos/${id}`, dto);
  }

  darDeBaja(id: number) {
    return this.http.delete<void>(`${API_URL}/productos/${id}`);
  }
}
