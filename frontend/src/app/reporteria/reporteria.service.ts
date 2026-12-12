import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { API_URL } from '../core/config';
import { AnalisisAbc } from '../shared/modelos';

export interface KpiDashboard {
  clave: string;
  etiqueta: string;
  valor: number;
  unidad: string;
  categoria: string;
}

export interface DashboardRol {
  rol: string;
  desde: string;
  hasta: string;
  generadoEn: string;
  desdeCache: boolean;
  indicadores: KpiDashboard[];
}

export interface CatalogoReporte {
  clave: string;
  nombre: string;
  categoria: string;
  descripcion: string;
  prioritario: boolean;
}

export interface ReporteGenerado {
  clave: string;
  titulo: string;
  fechaGeneracion: string;
  usuario: string;
  parametros: Record<string, string>;
  columnas: string[];
  filas: string[][];
  leyenda: string;
}

export interface RentabilidadCliente {
  clienteId: number;
  cliente: string;
  facturas: number;
  ingresosNetos: number;
  costoVentas: number;
  utilidadBruta: number;
  margenPorcentaje: number;
}

export interface MargenOperativo {
  desde: string;
  hasta: string;
  ingresosOperativos: number;
  costoVentas: number;
  utilidadBruta: number;
  gastosOperativos: number;
  utilidadOperativa: number;
  margenOperativoPct: number;
}

export interface ResumenAbcReporte {
  consumoTotal: number;
  umbralParticipacionPct: number;
  totalProductos: number;
  productosClaseA: number;
  productosClaseB: number;
  productosClaseC: number;
  detalle: AnalisisAbc[];
}

@Injectable({ providedIn: 'root' })
export class ReporteriaService {
  private readonly http = inject(HttpClient);
  private readonly base = `${API_URL}/v1/reporteria`;

  consultarDashboard(desde: string, hasta: string, rol?: string): Observable<DashboardRol> {
    let params = new HttpParams().set('desde', desde).set('hasta', hasta);
    if (rol) params = params.set('rol', rol);
    return this.http.get<DashboardRol>(`${this.base}/dashboard`, { params });
  }

  listarCatalogoReportes(): Observable<CatalogoReporte[]> {
    return this.http.get<CatalogoReporte[]>(`${this.base}/reportes`);
  }

  generarReporte(clave: string, desde: string, hasta: string): Observable<ReporteGenerado> {
    const params = new HttpParams().set('desde', desde).set('hasta', hasta);
    return this.http.get<ReporteGenerado>(`${this.base}/reportes/${clave}`, { params });
  }

  descargarReporte(clave: string, formato: 'PDF' | 'CSV', desde: string, hasta: string): Observable<Blob> {
    const params = new HttpParams()
      .set('formato', formato)
      .set('desde', desde)
      .set('hasta', hasta);
    return this.http.get(`${this.base}/reportes/${clave}/exportar`, {
      params,
      responseType: 'blob',
    });
  }

  rentabilidadClientes(desde: string, hasta: string): Observable<RentabilidadCliente[]> {
    const params = new HttpParams().set('desde', desde).set('hasta', hasta);
    return this.http.get<RentabilidadCliente[]>(`${this.base}/analisis/rentabilidad-clientes`, {
      params,
    });
  }

  margenOperativo(desde: string, hasta: string): Observable<MargenOperativo> {
    const params = new HttpParams().set('desde', desde).set('hasta', hasta);
    return this.http.get<MargenOperativo>(`${this.base}/analisis/margen-operativo`, { params });
  }

  analisisAbc(): Observable<ResumenAbcReporte> {
    return this.http.get<ResumenAbcReporte>(`${this.base}/analisis/abc`);
  }
}
