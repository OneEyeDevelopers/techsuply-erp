import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { API_URL } from '../core/config';
import { Cliente, ClienteInput, Pagina } from '../shared/modelos';
import { OpcionesListado } from './productos.service';

@Injectable({ providedIn: 'root' })
export class ClientesService {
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
    return this.http.get<Pagina<Cliente>>(`${API_URL}/clientes`, { params });
  }

  crear(dto: ClienteInput) {
    return this.http.post<Cliente>(`${API_URL}/clientes`, dto);
  }

  actualizar(id: number, dto: ClienteInput) {
    return this.http.put<Cliente>(`${API_URL}/clientes/${id}`, dto);
  }

  darDeBaja(id: number) {
    return this.http.delete<void>(`${API_URL}/clientes/${id}`);
  }
}
