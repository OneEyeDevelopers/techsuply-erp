import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { API_URL } from '../core/config';
import {
  ConvertirCotizacionInput,
  Cotizacion,
  CotizacionInput,
  OrdenVenta,
  Pagina,
} from '../shared/modelos';
import { OpcionesListado } from '../maestra/productos.service';

@Injectable({ providedIn: 'root' })
export class CotizacionesService {
  private readonly http = inject(HttpClient);

  listar(opciones: OpcionesListado = {}) {
    let params = new HttpParams()
      .set('page', opciones.page ?? 0)
      .set('size', opciones.size ?? 10);
    if (opciones.sort) {
      params = params.set('sort', opciones.sort).set('direction', opciones.direction ?? 'desc');
    }
    return this.http.get<Pagina<Cotizacion>>(`${API_URL}/cotizaciones`, { params });
  }

  obtener(id: number) {
    return this.http.get<Cotizacion>(`${API_URL}/cotizaciones/${id}`);
  }

  crear(dto: CotizacionInput) {
    return this.http.post<Cotizacion>(`${API_URL}/cotizaciones`, dto);
  }

  hacerVigente(id: number) {
    return this.http.post<Cotizacion>(`${API_URL}/cotizaciones/${id}/vigente`, {});
  }

  cancelar(id: number) {
    return this.http.post<Cotizacion>(`${API_URL}/cotizaciones/${id}/cancelar`, {});
  }

  vencer(id: number) {
    return this.http.post<Cotizacion>(`${API_URL}/cotizaciones/${id}/vencer`, {});
  }

  convertir(id: number, dto: ConvertirCotizacionInput) {
    return this.http.post<OrdenVenta>(`${API_URL}/cotizaciones/${id}/convertir`, dto);
  }
}
