import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { API_URL } from '../core/config';
import {
  HistorialPrecio,
  Pagina,
  Proveedor,
  ProveedorInput,
} from '../shared/modelos';
import { OpcionesListado } from './productos.service';

@Injectable({ providedIn: 'root' })
export class ProveedoresService {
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
    return this.http.get<Pagina<Proveedor>>(`${API_URL}/proveedores`, { params });
  }

  crear(dto: ProveedorInput) {
    return this.http.post<Proveedor>(`${API_URL}/proveedores`, dto);
  }

  actualizar(id: number, dto: ProveedorInput) {
    return this.http.put<Proveedor>(`${API_URL}/proveedores/${id}`, dto);
  }

  darDeBaja(id: number) {
    return this.http.delete<void>(`${API_URL}/proveedores/${id}`);
  }

  historialPrecios(id: number) {
    return this.http.get<HistorialPrecio[]>(`${API_URL}/proveedores/${id}/historial-precios`);
  }
}
