import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { API_URL } from '../../core/config';
import {
  AjusteInventario,
  AjusteInventarioInput,
  AlertaInventario,
  AnalisisAbc,
  ConteoInventario,
  ExistenciaInventario,
  MovimientoInventario,
  Pagina,
  ResumenInventario,
  RotacionInventario,
} from '../../shared/modelos';

export interface FiltrosExistencias {
  q?: string;
  almacenId?: number | null;
  stockBajo?: boolean;
}

export interface FiltrosMovimientos {
  q?: string;
  tipo?: string;
  motivo?: string;
  almacenId?: number | null;
}

@Injectable({ providedIn: 'root' })
export class InventarioService {
  private readonly http = inject(HttpClient);

  resumen() {
    return this.http.get<ResumenInventario>(`${API_URL}/inventario/resumen`);
  }

  existencias(filtros: FiltrosExistencias = {}) {
    let params = new HttpParams().set('page', 0).set('size', 200);
    if (filtros.q) {
      params = params.set('q', filtros.q);
    }
    if (filtros.almacenId) {
      params = params.set('almacenId', filtros.almacenId);
    }
    if (filtros.stockBajo) {
      params = params.set('stockBajo', true);
    }
    return this.http.get<Pagina<ExistenciaInventario>>(`${API_URL}/inventario/existencias`, {
      params,
    });
  }

  kardex(productoId: number, almacenId?: number | null) {
    let params = new HttpParams();
    if (almacenId) {
      params = params.set('almacenId', almacenId);
    }
    return this.http.get<MovimientoInventario[]>(
      `${API_URL}/inventario/productos/${productoId}/kardex`,
      { params },
    );
  }

  movimientos(filtros: FiltrosMovimientos = {}) {
    let params = new HttpParams().set('page', 0).set('size', 200);
    if (filtros.q) {
      params = params.set('q', filtros.q);
    }
    if (filtros.tipo) {
      params = params.set('tipo', filtros.tipo);
    }
    if (filtros.motivo) {
      params = params.set('motivo', filtros.motivo);
    }
    if (filtros.almacenId) {
      params = params.set('almacenId', filtros.almacenId);
    }
    return this.http.get<Pagina<MovimientoInventario>>(`${API_URL}/inventario/movimientos`, {
      params,
    });
  }

  ajustes(estado?: string) {
    let params = new HttpParams().set('page', 0).set('size', 200);
    if (estado) {
      params = params.set('estado', estado);
    }
    return this.http.get<Pagina<AjusteInventario>>(`${API_URL}/inventario/ajustes`, { params });
  }

  crearAjuste(dto: AjusteInventarioInput) {
    return this.http.post<AjusteInventario>(`${API_URL}/inventario/ajustes`, dto);
  }

  aprobarAjuste(id: number) {
    return this.http.post<AjusteInventario>(`${API_URL}/inventario/ajustes/${id}/aprobar`, {});
  }

  rechazarAjuste(id: number, motivo: string) {
    return this.http.post<AjusteInventario>(`${API_URL}/inventario/ajustes/${id}/rechazar`, {
      motivo,
    });
  }

  alertas(estado?: string) {
    let params = new HttpParams().set('page', 0).set('size', 200);
    if (estado) {
      params = params.set('estado', estado);
    }
    return this.http.get<Pagina<AlertaInventario>>(`${API_URL}/inventario/alertas`, { params });
  }

  resolverAlerta(id: number) {
    return this.http.post<AlertaInventario>(`${API_URL}/inventario/alertas/${id}/resolver`, {});
  }

  conteos(estado?: string) {
    let params = new HttpParams().set('page', 0).set('size', 200);
    if (estado) {
      params = params.set('estado', estado);
    }
    return this.http.get<Pagina<ConteoInventario>>(`${API_URL}/inventario/conteos`, { params });
  }

  crearConteo(dto: { almacenId: number; claseAbc: string; productoIds?: number[] }) {
    return this.http.post<ConteoInventario>(`${API_URL}/inventario/conteos`, dto);
  }

  capturarConteo(id: number, detalles: { productoId: number; cantidadContada: number }[]) {
    return this.http.post<ConteoInventario>(
      `${API_URL}/inventario/conteos/${id}/captura`,
      { detalles },
    );
  }

  cerrarConteo(id: number) {
    return this.http.post<ConteoInventario>(`${API_URL}/inventario/conteos/${id}/cerrar`, {});
  }

  analisisAbc() {
    return this.http.get<AnalisisAbc[]>(`${API_URL}/inventario/analisis-abc`);
  }

  rotacion() {
    return this.http.get<RotacionInventario[]>(`${API_URL}/inventario/rotacion`);
  }

  etiqueta(productoId: number) {
    return this.http.get(`${API_URL}/inventario/productos/${productoId}/etiqueta`, {
      responseType: 'blob',
    });
  }
}
