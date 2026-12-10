import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { API_URL } from '../core/config';

export type TipoCuenta = 'ACTIVO' | 'PASIVO' | 'CAPITAL' | 'INGRESOS' | 'COSTOS' | 'GASTOS';
export type Naturaleza = 'DEUDORA' | 'ACREEDORA';
export type EstadoPeriodo = 'ABIERTO' | 'CERRADO';

export interface CuentaContable {
  id: number;
  codigo: string;
  nombre: string;
  tipo: TipoCuenta;
  naturaleza: Naturaleza;
  nivel: number;
  aceptaMovimientos: boolean;
  activa: boolean;
  padreId: number | null;
  padreCodigo: string | null;
}

export interface CuentaContableInput {
  codigo: string;
  nombre: string;
  tipo: TipoCuenta;
  naturaleza: Naturaleza;
  nivel: number;
  aceptaMovimientos: boolean;
  padreId?: number | null;
}

export interface PeriodoContable {
  id: number;
  anio: number;
  mes: number;
  etiqueta: string;
  estado: EstadoPeriodo;
  cerradoPorUsuarioId: number | null;
  fechaCierre: string | null;
}

export interface Partida {
  linea: number;
  cuentaId: number;
  codigoCuenta: string;
  nombreCuenta: string;
  debe: number;
  haber: number;
}

export interface Asiento {
  id: number;
  numero: string;
  fecha: string;
  periodoId: number;
  periodoEtiqueta: string;
  descripcion: string;
  origenTipo: string;
  origenId: number | null;
  origenNumero: string | null;
  usuarioId: number;
  partidas: Partida[];
}

export interface PartidaInput {
  codigoCuenta: string;
  debe: number;
  haber: number;
}

export interface AsientoManualInput {
  fecha: string;
  descripcion: string;
  partidas: PartidaInput[];
}

export interface MovimientoMayor {
  asientoId: number;
  asientoNumero: string;
  fecha: string;
  descripcion: string;
  origenTipo: string;
  origenId: number | null;
  origenNumero: string | null;
  debe: number;
  haber: number;
  saldoAcumulado: number;
}

export interface MayorGeneral {
  cuentaId: number;
  codigoCuenta: string;
  nombreCuenta: string;
  tipo: TipoCuenta;
  naturaleza: Naturaleza;
  desde: string;
  hasta: string;
  saldoInicial: number;
  totalDebe: number;
  totalHaber: number;
  saldoFinal: number;
  movimientos: MovimientoMayor[];
}

export interface RenglonBalancePrueba {
  cuentaId: number;
  codigo: string;
  nombre: string;
  tipo: TipoCuenta;
  naturaleza: Naturaleza;
  saldoInicialDeudor: number;
  saldoInicialAcreedor: number;
  movimientosDebe: number;
  movimientosHaber: number;
  saldoFinalDeudor: number;
  saldoFinalAcreedor: number;
}

export interface BalancePrueba {
  desde: string;
  hasta: string;
  cuentas: RenglonBalancePrueba[];
  totalInicialDeudor: number;
  totalInicialAcreedor: number;
  totalMovimientosDebe: number;
  totalMovimientosHaber: number;
  totalFinalDeudor: number;
  totalFinalAcreedor: number;
  cuadrado: boolean;
}

export interface LineaEstadoFinanciero {
  cuentaId: number;
  codigo: string;
  nombre: string;
  saldo: number;
}

export interface EstadoResultados {
  desde: string;
  hasta: string;
  ingresos: LineaEstadoFinanciero[];
  totalIngresos: number;
  costos: LineaEstadoFinanciero[];
  totalCostos: number;
  utilidadBruta: number;
  gastos: LineaEstadoFinanciero[];
  totalGastos: number;
  utilidadNeta: number;
}

export interface BalanceGeneral {
  fechaCorte: string;
  activos: LineaEstadoFinanciero[];
  totalActivos: number;
  pasivos: LineaEstadoFinanciero[];
  totalPasivos: number;
  capital: LineaEstadoFinanciero[];
  resultadoEjercicio: number;
  totalCapital: number;
  totalPasivoMasCapital: number;
  cuadrado: boolean;
}

export interface RenglonFlujoCaja {
  concepto: string;
  tipoFlujo: string;
  entradas: number;
  salidas: number;
  neto: number;
}

export interface FlujoCaja {
  desde: string;
  hasta: string;
  saldoInicialEfectivo: number;
  conceptos: RenglonFlujoCaja[];
  totalEntradas: number;
  totalSalidas: number;
  flujoNetoPeriodo: number;
  saldoFinalEfectivo: number;
}

@Injectable({ providedIn: 'root' })
export class ContabilidadService {
  private readonly http = inject(HttpClient);
  private readonly base = `${API_URL}/v1/contabilidad`;

  listarCuentas(): Observable<CuentaContable[]> {
    return this.http.get<CuentaContable[]>(`${this.base}/cuentas`);
  }

  crearCuenta(entrada: CuentaContableInput): Observable<CuentaContable> {
    return this.http.post<CuentaContable>(`${this.base}/cuentas`, entrada);
  }

  listarPeriodos(): Observable<PeriodoContable[]> {
    return this.http.get<PeriodoContable[]>(`${this.base}/periodos`);
  }

  cerrarPeriodo(id: number): Observable<PeriodoContable> {
    return this.http.post<PeriodoContable>(`${this.base}/periodos/${id}/cerrar`, {});
  }

  reabrirPeriodo(id: number, motivo: string): Observable<PeriodoContable> {
    return this.http.post<PeriodoContable>(`${this.base}/periodos/${id}/reabrir`, { motivo });
  }

  listarAsientos(desde?: string, hasta?: string): Observable<Asiento[]> {
    let params = new HttpParams();
    if (desde) params = params.set('desde', desde);
    if (hasta) params = params.set('hasta', hasta);
    return this.http.get<Asiento[]>(`${this.base}/asientos`, { params });
  }

  registrarAsientoManual(entrada: AsientoManualInput): Observable<Asiento> {
    return this.http.post<Asiento>(`${this.base}/asientos`, entrada);
  }

  generarContraasiento(asientoId: number, motivo?: string): Observable<Asiento> {
    return this.http.post<Asiento>(`${this.base}/asientos/${asientoId}/contraasiento`, {
      motivo: motivo?.trim() || null,
    });
  }

  consultarMayorGeneral(codigoCuenta: string, desde: string, hasta: string): Observable<MayorGeneral> {
    const params = new HttpParams()
      .set('codigoCuenta', codigoCuenta)
      .set('desde', desde)
      .set('hasta', hasta);
    return this.http.get<MayorGeneral>(`${this.base}/mayor-general`, { params });
  }

  consultarBalancePrueba(desde: string, hasta: string): Observable<BalancePrueba> {
    const params = new HttpParams().set('desde', desde).set('hasta', hasta);
    return this.http.get<BalancePrueba>(`${this.base}/balance-prueba`, { params });
  }

  consultarEstadoResultados(desde: string, hasta: string): Observable<EstadoResultados> {
    const params = new HttpParams().set('desde', desde).set('hasta', hasta);
    return this.http.get<EstadoResultados>(`${this.base}/estado-resultados`, { params });
  }

  consultarBalanceGeneral(fechaCorte: string): Observable<BalanceGeneral> {
    const params = new HttpParams().set('fechaCorte', fechaCorte);
    return this.http.get<BalanceGeneral>(`${this.base}/balance-general`, { params });
  }

  consultarFlujoCaja(desde: string, hasta: string): Observable<FlujoCaja> {
    const params = new HttpParams().set('desde', desde).set('hasta', hasta);
    return this.http.get<FlujoCaja>(`${this.base}/flujo-caja`, { params });
  }
}
