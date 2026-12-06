import { Component, ChangeDetectionStrategy, OnInit, inject } from '@angular/core';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatSnackBar } from '@angular/material/snack-bar';
import { Sort } from '@angular/material/sort';
import { ColumnaTabla, TablaComponent } from '../../shared/tabla.component';
import { AnalisisAbc, RotacionInventario } from '../../shared/modelos';
import { InventarioService } from './inventario.service';
import { direccionDe, ordenarFilas, paginaDe } from './inventario.util';

@Component({
  selector: 'app-inv-analisis',
  changeDetection: ChangeDetectionStrategy.Eager,
  standalone: true,
  imports: [MatButtonModule, MatIconModule, TablaComponent],
  template: `
    <div class="barra">
      <p>
        El análisis ABC clasifica el valor del consumo anual (80/15/5). La rotación
        compara el costo de ventas de los últimos 365 días contra el inventario actual.
      </p>
      <button mat-stroked-button color="primary" (click)="cargar()">
        <mat-icon>refresh</mat-icon> Recalcular
      </button>
    </div>

    <div class="paneles">
      <section class="panel">
        <header>
          <div class="titulo">
            <mat-icon>donut_large</mat-icon>
            <div>
              <strong>Análisis ABC</strong>
              <small>Valor de consumo anual por producto</small>
            </div>
          </div>
          <div class="resumen">
            <span class="chip ok">A · {{ conteo('A') }}</span>
            <span class="chip warn">B · {{ conteo('B') }}</span>
            <span class="chip neutro">C · {{ conteo('C') }}</span>
          </div>
        </header>

        <app-tabla
          [columnas]="columnasAbc"
          [filas]="filasAbc"
          [cargando]="cargandoAbc"
          [totalElementos]="abc.length"
          [pagina]="paginaAbc"
          [tamanioPagina]="tamanioAbc"
          (orden)="ordenarAbc($event)"
          (paginaCambiada)="paginarAbc($event)"
        />
      </section>

      <section class="panel">
        <header>
          <div class="titulo">
            <mat-icon>sync_alt</mat-icon>
            <div>
              <strong>Rotación de inventario</strong>
              <small>Costo de ventas / inventario promedio</small>
            </div>
          </div>
        </header>

        <app-tabla
          [columnas]="columnasRotacion"
          [filas]="filasRotacion"
          [cargando]="cargandoRotacion"
          [totalElementos]="rotacion.length"
          [pagina]="paginaRotacion"
          [tamanioPagina]="tamanioRotacion"
          (orden)="ordenarRotacion($event)"
          (paginaCambiada)="paginarRotacion($event)"
        />
      </section>
    </div>
  `,
  styles: `
    .barra {
      display: flex; align-items: center; justify-content: space-between; gap: 16px;
      padding: 14px 18px; margin-bottom: 16px;
      border: 1px solid var(--borde-suave); border-radius: 14px;
      background: #ffffff;
    }
    .barra p { margin: 0; max-width: 760px; color: #5f5b6d; font-size: 12.5px; line-height: 1.5; }
    .paneles { display: grid; gap: 18px; }
    .panel {
      border: 1px solid var(--borde-suave); border-radius: 16px;
      background: #ffffff; overflow: hidden;
    }
    .panel header {
      display: flex; align-items: center; justify-content: space-between; gap: 14px;
      padding: 16px 18px; border-bottom: 1px solid #f0edf7;
      background: linear-gradient(180deg, #fbfaff, #ffffff);
    }
    .titulo { display: flex; align-items: center; gap: 10px; }
    .titulo mat-icon { color: #7c3aed; }
    .titulo div { display: flex; flex-direction: column; line-height: 1.25; }
    .titulo strong { font-size: 14px; color: #241a4f; }
    .titulo small { font-size: 11.5px; color: #8a8798; }
    .resumen { display: flex; gap: 6px; }
  `,
})
export class AnalisisComponent implements OnInit {
  private readonly servicio = inject(InventarioService);
  private readonly snackbar = inject(MatSnackBar);

  readonly columnasAbc: ColumnaTabla<AnalisisAbc>[] = [
    { campo: 'sku', titulo: 'SKU', ancho: '130px' },
    { campo: 'descripcion', titulo: 'Producto', truncar: true },
    { campo: 'valorConsumoAnual', titulo: 'Consumo anual', tipo: 'moneda', ancho: '150px' },
    {
      campo: 'porcentajeAcumulado',
      titulo: '% acumulado',
      ancho: '120px',
      formatear: (fila) => `${fila.porcentajeAcumulado.toFixed(2)}%`,
    },
    {
      campo: 'clase',
      titulo: 'Clase',
      ancho: '90px',
      chip: (fila) => (fila.clase === 'A' ? 'ok' : fila.clase === 'B' ? 'warn' : 'neutro'),
    },
  ];

  readonly columnasRotacion: ColumnaTabla<RotacionInventario>[] = [
    { campo: 'sku', titulo: 'SKU', ancho: '130px' },
    { campo: 'descripcion', titulo: 'Producto', truncar: true },
    { campo: 'costoVentas', titulo: 'Costo ventas', tipo: 'moneda', ancho: '140px' },
    { campo: 'inventarioPromedio', titulo: 'Inventario', tipo: 'moneda', ancho: '140px' },
    {
      campo: 'rotacion',
      titulo: 'Rotación',
      ancho: '110px',
      formatear: (fila) => `${fila.rotacion.toFixed(2)}×`,
    },
    {
      campo: 'diasInventario',
      titulo: 'Días',
      ancho: '100px',
      formatear: (fila) => `${fila.diasInventario.toFixed(1)} días`,
    },
  ];

  abc: AnalisisAbc[] = [];
  filasAbc: AnalisisAbc[] = [];
  cargandoAbc = false;
  paginaAbc = 0;
  tamanioAbc = 10;
  sortAbc = 'valorConsumoAnual';
  directionAbc: 'asc' | 'desc' = 'desc';

  rotacion: RotacionInventario[] = [];
  filasRotacion: RotacionInventario[] = [];
  cargandoRotacion = false;
  paginaRotacion = 0;
  tamanioRotacion = 10;
  sortRotacion = 'rotacion';
  directionRotacion: 'asc' | 'desc' = 'desc';

  ngOnInit(): void {
    this.cargar();
  }

  cargar(): void {
    this.cargandoAbc = true;
    this.cargandoRotacion = true;
    this.servicio.analisisAbc().subscribe({
      next: (filas) => {
        this.abc = filas;
        this.aplicarAbc();
        this.cargandoAbc = false;
      },
      error: () => {
        this.cargandoAbc = false;
        this.snackbar.open('No se pudo calcular el análisis ABC', 'Cerrar');
      },
    });
    this.servicio.rotacion().subscribe({
      next: (filas) => {
        this.rotacion = filas;
        this.aplicarRotacion();
        this.cargandoRotacion = false;
      },
      error: () => {
        this.cargandoRotacion = false;
        this.snackbar.open('No se pudo calcular la rotación', 'Cerrar');
      },
    });
  }

  conteo(clase: 'A' | 'B' | 'C'): number {
    return this.abc.filter((fila) => fila.clase === clase).length;
  }

  ordenarAbc(evento: Sort): void {
    this.sortAbc = evento.active;
    this.directionAbc = direccionDe(evento);
    this.paginaAbc = 0;
    this.aplicarAbc();
  }

  paginarAbc(evento: { pagina: number; tamanio: number }): void {
    this.paginaAbc = evento.pagina;
    this.tamanioAbc = evento.tamanio;
    this.aplicarAbc();
  }

  ordenarRotacion(evento: Sort): void {
    this.sortRotacion = evento.active;
    this.directionRotacion = direccionDe(evento);
    this.paginaRotacion = 0;
    this.aplicarRotacion();
  }

  paginarRotacion(evento: { pagina: number; tamanio: number }): void {
    this.paginaRotacion = evento.pagina;
    this.tamanioRotacion = evento.tamanio;
    this.aplicarRotacion();
  }

  private aplicarAbc(): void {
    this.filasAbc = paginaDe(
      ordenarFilas(this.abc, this.sortAbc, this.directionAbc),
      this.paginaAbc,
      this.tamanioAbc,
    );
  }

  private aplicarRotacion(): void {
    this.filasRotacion = paginaDe(
      ordenarFilas(this.rotacion, this.sortRotacion, this.directionRotacion),
      this.paginaRotacion,
      this.tamanioRotacion,
    );
  }
}
