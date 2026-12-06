import { CurrencyPipe, DecimalPipe } from '@angular/common';
import { Component, ChangeDetectionStrategy, OnInit, inject } from '@angular/core';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatSnackBar } from '@angular/material/snack-bar';
import { MatTabsModule } from '@angular/material/tabs';
import { AuthService } from '../../core/auth.service';
import { ResumenInventario } from '../../shared/modelos';
import { AjustesComponent } from './ajustes.component';
import { AlertasComponent } from './alertas.component';
import { AnalisisComponent } from './analisis.component';
import { ConteosComponent } from './conteos.component';
import { ExistenciasComponent } from './existencias.component';
import { InventarioService } from './inventario.service';
import { MovimientosComponent } from './movimientos.component';

@Component({
  selector: 'app-inventario',
  changeDetection: ChangeDetectionStrategy.Eager,
  standalone: true,
  imports: [
    CurrencyPipe,
    DecimalPipe,
    MatButtonModule,
    MatIconModule,
    MatTabsModule,
    ExistenciasComponent,
    MovimientosComponent,
    AjustesComponent,
    ConteosComponent,
    AlertasComponent,
    AnalisisComponent,
  ],
  template: `
    <section class="cabecera">
      <div class="texto">
        <p class="eyebrow">Operación · Inventario</p>
        <h1>Control de existencias</h1>
        <p class="bajada">
          Existencias por almacén, kardex inmutable, ajustes autorizados, conteos
          cíclicos y alertas de reposición en un solo lugar.
        </p>
      </div>
      <button mat-stroked-button class="refrescar" (click)="cargarResumen()">
        <mat-icon>refresh</mat-icon> Actualizar indicadores
      </button>
    </section>

    <section class="indicadores">
      <article class="kpi">
        <span class="icono violeta"><mat-icon>inventory_2</mat-icon></span>
        <div>
          <small>Productos con existencia</small>
          <strong>{{ resumen.productosConExistencia | number }}</strong>
        </div>
      </article>
      <article class="kpi">
        <span class="icono ambar"><mat-icon>stacks</mat-icon></span>
        <div>
          <small>Unidades físicas</small>
          <strong>{{ resumen.unidadesFisicas | number }}</strong>
        </div>
      </article>
      <article class="kpi">
        <span class="icono verde"><mat-icon>paid</mat-icon></span>
        <div>
          <small>Valor del inventario</small>
          <strong>{{ resumen.valorInventario | currency: 'MXN' : 'symbol' : '1.0-0' }}</strong>
        </div>
      </article>
      <article class="kpi alerta" [class.activa]="resumen.alertasActivas > 0">
        <span class="icono rojo"><mat-icon>notification_important</mat-icon></span>
        <div>
          <small>Alertas activas</small>
          <strong>{{ resumen.alertasActivas | number }}</strong>
        </div>
      </article>
      <article class="kpi">
        <span class="icono gris"><mat-icon>pending_actions</mat-icon></span>
        <div>
          <small>Ajustes pendientes</small>
          <strong>{{ resumen.ajustesPendientes | number }}</strong>
        </div>
      </article>
    </section>

    <mat-tab-group
      class="pestanias"
      animationDuration="160ms"
      (selectedIndexChange)="cargarResumen()"
    >
      <mat-tab>
        <ng-template mat-tab-label>
          <mat-icon>inventory_2</mat-icon> Existencias
        </ng-template>
        <ng-template matTabContent>
          <div class="contenido-tab"><app-inv-existencias /></div>
        </ng-template>
      </mat-tab>

      <mat-tab>
        <ng-template mat-tab-label>
          <mat-icon>swap_vert</mat-icon> Movimientos
        </ng-template>
        <ng-template matTabContent>
          <div class="contenido-tab"><app-inv-movimientos /></div>
        </ng-template>
      </mat-tab>

      @if (verAjustes) {
        <mat-tab>
          <ng-template mat-tab-label>
            <mat-icon>tune</mat-icon> Ajustes
          </ng-template>
          <ng-template matTabContent>
            <div class="contenido-tab"><app-inv-ajustes /></div>
          </ng-template>
        </mat-tab>
      }

      @if (verConteos) {
        <mat-tab>
          <ng-template mat-tab-label>
            <mat-icon>fact_check</mat-icon> Conteos
          </ng-template>
          <ng-template matTabContent>
            <div class="contenido-tab"><app-inv-conteos /></div>
          </ng-template>
        </mat-tab>
      }

      @if (verAlertas) {
        <mat-tab>
          <ng-template mat-tab-label>
            <mat-icon>notification_important</mat-icon> Alertas
          </ng-template>
          <ng-template matTabContent>
            <div class="contenido-tab"><app-inv-alertas /></div>
          </ng-template>
        </mat-tab>
      }

      @if (verAnalisis) {
        <mat-tab>
          <ng-template mat-tab-label>
            <mat-icon>insights</mat-icon> Análisis ABC
          </ng-template>
          <ng-template matTabContent>
            <div class="contenido-tab"><app-inv-analisis /></div>
          </ng-template>
        </mat-tab>
      }
    </mat-tab-group>
  `,
  styles: `
    .cabecera {
      position: relative;
      display: flex; align-items: flex-end; justify-content: space-between; gap: 20px;
      padding: 26px 28px;
      margin-bottom: 18px;
      border-radius: 20px;
      overflow: hidden;
      color: #f5f3ff;
      background:
        radial-gradient(600px 280px at 100% 0%, rgba(245, 158, 11, 0.30), transparent 65%),
        linear-gradient(135deg, #241a4f, #4c1d95);
      box-shadow: 0 18px 40px rgba(41, 20, 88, 0.18);
    }
    .eyebrow {
      margin: 0 0 8px;
      color: #fcd34d;
      font-size: 11px; font-weight: 700;
      letter-spacing: 1.4px; text-transform: uppercase;
    }
    .texto h1 { margin: 0; font-size: 27px; letter-spacing: -0.6px; }
    .bajada { margin: 6px 0 0; max-width: 660px; color: #cfc4f2; font-size: 13px; line-height: 1.55; }
    .refrescar { flex: 0 0 auto; color: #ffffff; border-color: rgba(255, 255, 255, 0.35); }
    .refrescar mat-icon { vertical-align: -5px; }

    .indicadores {
      display: grid;
      grid-template-columns: repeat(5, minmax(0, 1fr));
      gap: 12px;
      margin-bottom: 18px;
    }
    .kpi {
      display: flex; align-items: center; gap: 12px;
      padding: 14px 16px;
      border: 1px solid var(--borde-suave);
      border-radius: 14px;
      background: #ffffff;
      transition: transform 0.15s ease, box-shadow 0.15s ease;
    }
    .kpi:hover { transform: translateY(-1px); box-shadow: 0 10px 24px rgba(41, 20, 88, 0.08); }
    .kpi .icono {
      width: 40px; height: 40px; border-radius: 12px;
      display: grid; place-items: center; flex: 0 0 auto;
    }
    .kpi .icono mat-icon { font-size: 21px; width: 21px; height: 21px; }
    .kpi .violeta { background: #f3e8ff; color: #7c3aed; }
    .kpi .ambar { background: #fef3c7; color: #b45309; }
    .kpi .verde { background: #dcfce7; color: #15803d; }
    .kpi .rojo { background: #fee2e2; color: #b91c1c; }
    .kpi .gris { background: #f1f0f6; color: #5f5b6d; }
    .kpi div { display: flex; flex-direction: column; line-height: 1.2; min-width: 0; }
    .kpi small { color: #8a8798; font-size: 10.5px; text-transform: uppercase; letter-spacing: 0.5px; }
    .kpi strong { color: #241a4f; font-size: 18px; letter-spacing: -0.3px; }
    .kpi.alerta.activa { border-color: #fecaca; background: #fff7f7; }

    .pestanias { background: transparent; }
    .contenido-tab { padding-top: 14px; }

    ::ng-deep .pestanias .mat-mdc-tab-labels { gap: 4px; }
    ::ng-deep .pestanias .mat-mdc-tab {
      min-width: 120px;
      border-radius: 10px 10px 0 0;
    }
    ::ng-deep .pestanias .mat-mdc-tab .mdc-tab__content { gap: 6px; }
    ::ng-deep .pestanias .mat-mdc-tab .mat-icon { font-size: 19px; width: 19px; height: 19px; }
    ::ng-deep .pestanias .mat-mdc-tab.mdc-tab--active .mat-icon { color: #7c3aed; }

    @media (max-width: 1180px) {
      .indicadores { grid-template-columns: repeat(3, minmax(0, 1fr)); }
    }
    @media (max-width: 760px) {
      .indicadores { grid-template-columns: repeat(2, minmax(0, 1fr)); }
      .cabecera { flex-direction: column; align-items: flex-start; }
    }
  `,
})
export class InventarioComponent implements OnInit {
  private readonly servicio = inject(InventarioService);
  private readonly snackbar = inject(MatSnackBar);
  private readonly auth = inject(AuthService);

  resumen: ResumenInventario = {
    productosConExistencia: 0,
    unidadesFisicas: 0,
    valorInventario: 0,
    alertasActivas: 0,
    ajustesPendientes: 0,
  };

  ngOnInit(): void {
    this.cargarResumen();
  }

  get verAjustes(): boolean {
    return this.auth.tieneAlgunRol([
      'ADMIN', 'COMPRAS', 'ALMACEN', 'LOGISTICA', 'DIRECCION', 'FINANZAS', 'AUDITOR',
    ]);
  }

  get verConteos(): boolean {
    return this.auth.tieneAlgunRol([
      'ADMIN', 'COMPRAS', 'ALMACEN', 'LOGISTICA', 'DIRECCION', 'AUDITOR',
    ]);
  }

  get verAlertas(): boolean {
    return this.auth.tieneAlgunRol([
      'ADMIN', 'COMPRAS', 'ALMACEN', 'LOGISTICA', 'DIRECCION', 'AUDITOR',
    ]);
  }

  get verAnalisis(): boolean {
    return this.auth.tieneAlgunRol([
      'ADMIN', 'COMPRAS', 'ALMACEN', 'DIRECCION', 'FINANZAS', 'AUDITOR',
    ]);
  }

  cargarResumen(): void {
    this.servicio.resumen().subscribe({
      next: (resumen) => (this.resumen = resumen),
      error: () => this.snackbar.open('No se pudieron cargar los indicadores', 'Cerrar'),
    });
  }
}
