import { CurrencyPipe, DatePipe, DecimalPipe } from '@angular/common';
import {
  AfterViewInit,
  Component,
  ChangeDetectionStrategy,
  ElementRef,
  OnDestroy,
  OnInit,
  ViewChild,
  inject,
} from '@angular/core';
import { FormsModule } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatCardModule } from '@angular/material/card';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatIconModule } from '@angular/material/icon';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { MatSnackBar } from '@angular/material/snack-bar';
import { MatTabsModule } from '@angular/material/tabs';
import { Chart, registerables } from 'chart.js';
import { AuthService } from '../../core/auth.service';
import {
  CatalogoReporte,
  DashboardRol,
  MargenOperativo,
  RentabilidadCliente,
  ReporteGenerado,
  ReporteriaService,
  ResumenAbcReporte,
} from '../../reporteria/reporteria.service';

Chart.register(...registerables);

@Component({
  selector: 'app-dashboards-reporteria',
  changeDetection: ChangeDetectionStrategy.Eager,
  standalone: true,
  imports: [
    CurrencyPipe,
    DatePipe,
    DecimalPipe,
    FormsModule,
    MatButtonModule,
    MatCardModule,
    MatFormFieldModule,
    MatIconModule,
    MatInputModule,
    MatSelectModule,
    MatTabsModule,
  ],
  template: `
    <section class="cabecera">
      <div>
        <p class="eyebrow">Inteligencia de Negocio · Reportería</p>
        <h1>Dashboards Ejecutivos, Gráficas y Reportes</h1>
        <p class="bajada">
          Indicadores clave por rol, análisis de rentabilidad por cliente, margen operativo,
          rotación ABC de inventario y exportación oficial PDF / CSV (REP-01 a REP-16).
        </p>
      </div>
      <button mat-stroked-button (click)="cargarTodo()">
        <mat-icon>refresh</mat-icon> Actualizar indicadores
      </button>
    </section>

    <div class="filtros">
      <mat-form-field appearance="outline">
        <mat-label>Desde</mat-label>
        <input matInput type="date" [(ngModel)]="desde" />
      </mat-form-field>
      <mat-form-field appearance="outline">
        <mat-label>Hasta</mat-label>
        <input matInput type="date" [(ngModel)]="hasta" />
      </mat-form-field>
      @if (esDireccionOAdmin) {
        <mat-form-field appearance="outline">
          <mat-label>Vista de rol</mat-label>
          <mat-select [(ngModel)]="rolSeleccionado" (selectionChange)="cargarDashboard()">
            <mat-option value="">Mi rol principal</mat-option>
            <mat-option value="DIRECCION">Dirección</mat-option>
            <mat-option value="FINANZAS">Finanzas</mat-option>
            <mat-option value="VENTAS">Ventas</mat-option>
            <mat-option value="COMPRAS">Compras</mat-option>
            <mat-option value="ALMACEN">Almacén</mat-option>
            <mat-option value="AUDITOR">Auditoría</mat-option>
          </mat-select>
        </mat-form-field>
      }
      <button mat-flat-button color="primary" (click)="cargarTodo()">
        <mat-icon>analytics</mat-icon> Aplicar filtros
      </button>
    </div>

    <mat-tab-group animationDuration="150ms" (selectedTabChange)="alCambiarTab()">
      <!-- TAB 1: DASHBOARD Y GRÁFICAS -->
      <mat-tab label="Dashboard y gráficas">
        <div class="panel">
          @if (dashboard) {
            <div class="meta-dashboard">
              <span>Perfil activo: <strong>{{ dashboard.rol }}</strong></span>
              <span>Generado: {{ dashboard.generadoEn | date: 'dd/MM/yyyy HH:mm:ss' }}</span>
              <span class="chip-cache" [class.hit]="dashboard.desdeCache">
                {{ dashboard.desdeCache ? 'Caché 60s activo' : 'Consulta en vivo' }}
              </span>
            </div>

            <div class="grid-kpis">
              @for (kpi of dashboard.indicadores; track kpi.clave) {
                <article class="kpi-card">
                  <small>{{ kpi.etiqueta }}</small>
                  <strong>
                    @if (kpi.unidad === 'MXN') {
                      {{ kpi.valor | currency: 'MXN' : 'symbol' : '1.0-0' }}
                    } @else {
                      {{ kpi.valor | number }}
                    }
                  </strong>
                  <span class="categoria">{{ kpi.categoria }}</span>
                </article>
              }
            </div>
          }

          @if (margenOperativo) {
            <mat-card class="tarjeta-margen">
              <h3>Margen Operativo del Periodo (RF-043)</h3>
              <div class="grid-margen">
                <div><small>Ingresos operativos</small><strong>{{ margenOperativo.ingresosOperativos | currency: 'MXN' }}</strong></div>
                <div><small>Costo de ventas</small><strong>{{ margenOperativo.costoVentas | currency: 'MXN' }}</strong></div>
                <div><small>Utilidad bruta</small><strong>{{ margenOperativo.utilidadBruta | currency: 'MXN' }}</strong></div>
                <div><small>Gastos operativos</small><strong>{{ margenOperativo.gastosOperativos | currency: 'MXN' }}</strong></div>
                <div class="destacado"><small>Utilidad operativa</small><strong>{{ margenOperativo.utilidadOperativa | currency: 'MXN' }}</strong></div>
                <div class="destacado"><small>Margen operativo</small><strong>{{ margenOperativo.margenOperativoPct | number: '1.2-2' }} %</strong></div>
              </div>
            </mat-card>
          }

          <div class="grid-graficas">
            <mat-card class="tarjeta-grafica">
              <h3>Rentabilidad por cliente (Ingresos vs Utilidad Bruta)</h3>
              <p class="sub-grafica">Top clientes del periodo seleccionado (RF-042)</p>
              <div class="canvas-box">
                <canvas #graficaRentabilidad></canvas>
              </div>
            </mat-card>

            <mat-card class="tarjeta-grafica">
              <h3>Rotación de inventario por producto (REP-03)</h3>
              <p class="sub-grafica">Índice de rotación (Salidas / Existencia actual)</p>
              <div class="canvas-box">
                <canvas #graficaRotacion></canvas>
              </div>
            </mat-card>

            <mat-card class="tarjeta-grafica">
              <h3>Clasificación ABC de inventario (RF-041)</h3>
              <p class="sub-grafica">
                Distribución por clase A / B / C (Umbral referencia:
                {{ resumenAbc?.umbralParticipacionPct ?? 15 }} %)
              </p>
              <div class="canvas-box">
                <canvas #graficaAbc></canvas>
              </div>
            </mat-card>
          </div>
        </div>
      </mat-tab>

      <!-- TAB 2: REPORTES EXPORTABLES REP-01 A REP-16 -->
      <mat-tab label="Reportes exportables (REP-01 a REP-16)">
        <div class="panel">
          <div class="barra-reportes">
            <mat-form-field appearance="outline" class="selector-reporte">
              <mat-label>Seleccionar reporte</mat-label>
              <mat-select [(ngModel)]="claveReporte" (selectionChange)="consultarReporte()">
                @for (rep of catalogoReportes; track rep.clave) {
                  <mat-option [value]="rep.clave">
                    {{ rep.clave }} · {{ rep.nombre }} ({{ rep.categoria }})
                  </mat-option>
                }
              </mat-select>
            </mat-form-field>

            <button mat-stroked-button color="primary" (click)="consultarReporte()">
              <mat-icon>visibility</mat-icon> Vista previa
            </button>
            <button mat-flat-button color="primary" (click)="exportar('PDF')">
              <mat-icon>picture_as_pdf</mat-icon> Exportar PDF
            </button>
            <button mat-stroked-button (click)="exportar('CSV')">
              <mat-icon>table_view</mat-icon> Exportar CSV
            </button>
          </div>

          @if (reporteActual) {
            <mat-card class="tarjeta-reporte">
              <div class="meta-reporte">
                <div>
                  <h3>{{ reporteActual.clave }} · {{ reporteActual.titulo }}</h3>
                  <small>
                    Generado el {{ reporteActual.fechaGeneracion }} · Usuario: {{ reporteActual.usuario }}
                  </small>
                </div>
                <span class="leyenda-legal">{{ reporteActual.leyenda }}</span>
              </div>

              <div class="tabla-contenedor">
                <table class="tabla-erp">
                  <thead>
                    <tr>
                      @for (col of reporteActual.columnas; track col) {
                        <th>{{ col }}</th>
                      }
                    </tr>
                  </thead>
                  <tbody>
                    @for (fila of reporteActual.filas; track $index) {
                      <tr>
                        @for (celda of fila; track $index) {
                          <td>{{ celda }}</td>
                        }
                      </tr>
                    } @empty {
                      <tr>
                        <td [attr.colspan]="reporteActual.columnas.length">
                          Sin registros para los parámetros seleccionados.
                        </td>
                      </tr>
                    }
                  </tbody>
                </table>
              </div>
            </mat-card>
          }
        </div>
      </mat-tab>
    </mat-tab-group>
  `,
  styles: `
    .cabecera { display: flex; justify-content: space-between; align-items: flex-start; gap: 16px; margin-bottom: 18px; }
    .eyebrow { margin: 0; font-size: 12px; text-transform: uppercase; letter-spacing: 1px; color: #6d28d9; font-weight: 600; }
    h1 { margin: 4px 0; font-size: 26px; color: #1f1635; }
    .bajada { margin: 0; color: #6b667a; max-width: 760px; }
    .filtros { display: flex; gap: 12px; align-items: center; flex-wrap: wrap; margin-bottom: 14px; }
    .panel { padding: 18px 4px; display: flex; flex-direction: column; gap: 18px; }
    .meta-dashboard { display: flex; gap: 18px; align-items: center; font-size: 13px; color: #524c63; }
    .chip-cache { padding: 3px 10px; border-radius: 999px; background: #ede9fe; color: #5b21b6; font-size: 11px; font-weight: 600; }
    .chip-cache.hit { background: #dcfce7; color: #166534; }
    .grid-kpis { display: grid; grid-template-columns: repeat(auto-fit, minmax(210px, 1fr)); gap: 14px; }
    .kpi-card {
      background: #fff; border: 1px solid #ebe6f5; border-radius: 16px; padding: 16px;
      display: flex; flex-direction: column; gap: 6px;
    }
    .kpi-card small { color: #6b667a; font-size: 12px; }
    .kpi-card strong { font-size: 22px; color: #241a4f; }
    .kpi-card .categoria { font-size: 10px; color: #7c3aed; font-weight: 700; letter-spacing: 0.06em; }
    .tarjeta-margen, .tarjeta-grafica, .tarjeta-reporte { padding: 18px; border-radius: 16px; }
    .grid-margen { display: grid; grid-template-columns: repeat(auto-fit, minmax(160px, 1fr)); gap: 12px; margin-top: 10px; }
    .grid-margen small { display: block; color: #6b667a; font-size: 11px; }
    .grid-margen strong { font-size: 16px; color: #1f1635; }
    .grid-margen .destacado { background: #f5f1fc; padding: 10px; border-radius: 10px; }
    .grid-margen .destacado strong { color: #4c1d95; }
    .grid-graficas { display: grid; grid-template-columns: repeat(auto-fit, minmax(340px, 1fr)); gap: 16px; }
    .sub-grafica { margin: 0 0 12px; color: #6b667a; font-size: 12px; }
    .canvas-box { position: relative; height: 270px; width: 100%; }
    .barra-reportes { display: flex; gap: 12px; align-items: center; flex-wrap: wrap; }
    .selector-reporte { width: 420px; max-width: 100%; }
    .meta-reporte { display: flex; justify-content: space-between; align-items: center; margin-bottom: 12px; flex-wrap: wrap; gap: 8px; }
    .leyenda-legal {
      background: #fef3c7; color: #92400e; padding: 4px 12px; border-radius: 999px;
      font-size: 11px; font-weight: 700;
    }
    .tabla-contenedor { overflow-x: auto; border: 1px solid #ebe6f5; border-radius: 12px; }
    .tabla-erp { width: 100%; border-collapse: collapse; font-size: 13px; }
    .tabla-erp th { background: #f5f1fc; color: #4c1d95; padding: 9px 12px; text-align: left; font-size: 11px; text-transform: uppercase; }
    .tabla-erp td { padding: 8px 12px; border-bottom: 1px solid #f0ecf8; }
  `,
})
export class DashboardsReporteriaComponent implements OnInit, AfterViewInit, OnDestroy {
  private readonly api = inject(ReporteriaService);
  private readonly auth = inject(AuthService);
  private readonly snack = inject(MatSnackBar);

  @ViewChild('graficaRentabilidad') canvasRentabilidad?: ElementRef<HTMLCanvasElement>;
  @ViewChild('graficaRotacion') canvasRotacion?: ElementRef<HTMLCanvasElement>;
  @ViewChild('graficaAbc') canvasAbc?: ElementRef<HTMLCanvasElement>;

  private chartRentabilidad: Chart | null = null;
  private chartRotacion: Chart | null = null;
  private chartAbc: Chart | null = null;

  desde = `${new Date().toISOString().slice(0, 7)}-01`;
  hasta = new Date().toISOString().slice(0, 10);
  rolSeleccionado = '';

  dashboard: DashboardRol | null = null;
  margenOperativo: MargenOperativo | null = null;
  rentabilidad: RentabilidadCliente[] = [];
  resumenAbc: ResumenAbcReporte | null = null;
  rotacionFilas: string[][] = [];

  catalogoReportes: CatalogoReporte[] = [];
  claveReporte = 'REP-01';
  reporteActual: ReporteGenerado | null = null;

  get esDireccionOAdmin(): boolean {
    return this.auth.tieneAlgunRol(['ADMIN', 'DIRECCION']);
  }

  ngOnInit(): void {
    this.api.listarCatalogoReportes().subscribe((cat) => {
      this.catalogoReportes = cat;
      this.consultarReporte();
    });
    this.cargarTodo();
  }

  ngAfterViewInit(): void {
    this.renderizarGraficas();
  }

  ngOnDestroy(): void {
    this.destruirGraficas();
  }

  alCambiarTab(): void {
    setTimeout(() => this.renderizarGraficas(), 50);
  }

  cargarTodo(): void {
    this.cargarDashboard();
    this.api.margenOperativo(this.desde, this.hasta).subscribe((m) => (this.margenOperativo = m));
    this.api.rentabilidadClientes(this.desde, this.hasta).subscribe((r) => {
      this.rentabilidad = r;
      this.renderizarGraficaRentabilidad();
    });
    this.api.generarReporte('REP-03', this.desde, this.hasta).subscribe((rep) => {
      this.rotacionFilas = rep.filas;
      this.renderizarGraficaRotacion();
    });
    this.api.analisisAbc().subscribe((abc) => {
      this.resumenAbc = abc;
      this.renderizarGraficaAbc();
    });
  }

  cargarDashboard(): void {
    this.api
      .consultarDashboard(this.desde, this.hasta, this.rolSeleccionado || undefined)
      .subscribe((d) => (this.dashboard = d));
  }

  consultarReporte(): void {
    if (!this.claveReporte) return;
    this.api
      .generarReporte(this.claveReporte, this.desde, this.hasta)
      .subscribe((r) => (this.reporteActual = r));
  }

  exportar(formato: 'PDF' | 'CSV'): void {
    this.api.descargarReporte(this.claveReporte, formato, this.desde, this.hasta).subscribe({
      next: (blob) => {
        const url = URL.createObjectURL(blob);
        const enlace = document.createElement('a');
        enlace.href = url;
        enlace.download = `${this.claveReporte}.${formato.toLowerCase()}`;
        enlace.click();
        URL.revokeObjectURL(url);
        this.snack.open(`Reporte ${this.claveReporte} exportado en ${formato}`, 'OK', {
          duration: 3000,
        });
      },
    });
  }

  private renderizarGraficas(): void {
    this.renderizarGraficaRentabilidad();
    this.renderizarGraficaRotacion();
    this.renderizarGraficaAbc();
  }

  private renderizarGraficaRentabilidad(): void {
    const canvas = this.canvasRentabilidad?.nativeElement;
    if (!canvas) return;
    this.chartRentabilidad?.destroy();

    const top = this.rentabilidad.slice(0, 6);
    this.chartRentabilidad = new Chart(canvas, {
      type: 'bar',
      data: {
        labels: top.length ? top.map((c) => c.cliente) : ['Sin datos'],
        datasets: [
          {
            label: 'Ingresos netos (MXN)',
            data: top.length ? top.map((c) => c.ingresosNetos) : [0],
            backgroundColor: '#7c3aed',
            borderRadius: 6,
          },
          {
            label: 'Utilidad bruta (MXN)',
            data: top.length ? top.map((c) => c.utilidadBruta) : [0],
            backgroundColor: '#f59e0b',
            borderRadius: 6,
          },
        ],
      },
      options: {
        responsive: true,
        maintainAspectRatio: false,
      },
    });
  }

  private renderizarGraficaRotacion(): void {
    const canvas = this.canvasRotacion?.nativeElement;
    if (!canvas) return;
    this.chartRotacion?.destroy();

    const top = this.rotacionFilas.slice(0, 8);
    this.chartRotacion = new Chart(canvas, {
      type: 'bar',
      data: {
        labels: top.length ? top.map((f) => f[0]) : ['Sin datos'],
        datasets: [
          {
            label: 'Índice de rotación (x)',
            data: top.length
              ? top.map((f) => Number.parseFloat((f[5] ?? '0').replace('x', '')) || 0)
              : [0],
            backgroundColor: '#4c1d95',
            borderRadius: 6,
          },
        ],
      },
      options: {
        responsive: true,
        maintainAspectRatio: false,
      },
    });
  }

  private renderizarGraficaAbc(): void {
    const canvas = this.canvasAbc?.nativeElement;
    if (!canvas) return;
    this.chartAbc?.destroy();

    const a = this.resumenAbc?.productosClaseA ?? 0;
    const b = this.resumenAbc?.productosClaseB ?? 0;
    const c = this.resumenAbc?.productosClaseC ?? 0;

    this.chartAbc = new Chart(canvas, {
      type: 'doughnut',
      data: {
        labels: ['Clase A (80% valor)', 'Clase B (15% valor)', 'Clase C (5% valor)'],
        datasets: [
          {
            data: a + b + c > 0 ? [a, b, c] : [1, 0, 0],
            backgroundColor: ['#4c1d95', '#f59e0b', '#94a3b8'],
          },
        ],
      },
      options: {
        responsive: true,
        maintainAspectRatio: false,
      },
    });
  }

  private destruirGraficas(): void {
    this.chartRentabilidad?.destroy();
    this.chartRotacion?.destroy();
    this.chartAbc?.destroy();
  }
}
