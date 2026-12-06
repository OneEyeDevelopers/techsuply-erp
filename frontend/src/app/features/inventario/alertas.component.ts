import { Component, ChangeDetectionStrategy, OnInit, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatDialog } from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatIconModule } from '@angular/material/icon';
import { MatSelectModule } from '@angular/material/select';
import { MatSnackBar } from '@angular/material/snack-bar';
import { Sort } from '@angular/material/sort';
import { AuthService } from '../../core/auth.service';
import { ConfirmarDialog } from '../../shared/confirmar.dialog';
import { AccionFila, ColumnaTabla, TablaComponent } from '../../shared/tabla.component';
import { AlertaInventario } from '../../shared/modelos';
import { InventarioService } from './inventario.service';
import { direccionDe, ordenarFilas, paginaDe } from './inventario.util';

@Component({
  selector: 'app-inv-alertas',
  changeDetection: ChangeDetectionStrategy.Eager,
  standalone: true,
  imports: [
    FormsModule,
    MatButtonModule,
    MatFormFieldModule,
    MatIconModule,
    MatSelectModule,
    TablaComponent,
  ],
  template: `
    <div class="filtros">
      <mat-form-field appearance="outline" subscriptSizing="dynamic" class="estado">
        <mat-label>Estado</mat-label>
        <mat-select [(ngModel)]="estado" (selectionChange)="cargar()">
          <mat-option value="ACTIVA">Activas</mat-option>
          <mat-option value="RESUELTA">Resueltas</mat-option>
          <mat-option value="">Todas</mat-option>
        </mat-select>
      </mat-form-field>

      <button mat-stroked-button color="primary" (click)="cargar()">
        <mat-icon>refresh</mat-icon> Actualizar
      </button>

      <span class="leyenda">
        <span class="chip bad">Stock bajo</span>
        <span class="chip neutro">Obsoleto</span>
      </span>
      <span class="contador">{{ todas.length }} alertas</span>
    </div>

    <app-tabla
      [columnas]="columnas"
      [filas]="filas"
      [cargando]="cargando"
      [totalElementos]="todas.length"
      [pagina]="pagina"
      [tamanioPagina]="tamanio"
      [accionesFila]="accionesFila"
      (orden)="alOrdenar($event)"
      (paginaCambiada)="alCambiarPagina($event)"
    />
  `,
  styles: `
    .filtros {
      display: flex; flex-wrap: wrap; align-items: center; gap: 12px;
      padding: 16px 18px; margin-bottom: 6px;
      border: 1px solid var(--borde-suave); border-radius: 14px;
      background: #ffffff;
    }
    .estado { width: 180px; }
    .leyenda { display: flex; align-items: center; gap: 8px; }
    .contador { margin-left: auto; color: #8a8798; font-size: 12px; }
  `,
})
export class AlertasComponent implements OnInit {
  private readonly servicio = inject(InventarioService);
  private readonly dialog = inject(MatDialog);
  private readonly snackbar = inject(MatSnackBar);
  private readonly auth = inject(AuthService);

  readonly columnas: ColumnaTabla<AlertaInventario>[] = [
    {
      campo: 'tipo',
      titulo: 'Tipo',
      ancho: '140px',
      chip: (fila) => (fila.tipo === 'STOCK_BAJO' ? 'bad' : 'neutro'),
      formatear: (fila) => (fila.tipo === 'STOCK_BAJO' ? 'Stock bajo' : 'Obsoleto'),
    },
    { campo: 'sku', titulo: 'SKU', ancho: '130px' },
    { campo: 'descripcion', titulo: 'Producto', truncar: true },
    {
      campo: 'estado',
      titulo: 'Estado',
      ancho: '120px',
      chip: (fila) => (fila.estado === 'ACTIVA' ? 'warn' : 'ok'),
    },
    {
      campo: 'fechaGeneracion',
      titulo: 'Generada',
      ancho: '150px',
      formatear: (fila) => this.fecha(fila.fechaGeneracion),
    },
    {
      campo: 'fechaResolucion',
      titulo: 'Resuelta',
      ancho: '150px',
      formatear: (fila) => (fila.fechaResolucion ? this.fecha(fila.fechaResolucion) : '—'),
    },
  ];

  todas: AlertaInventario[] = [];
  filas: AlertaInventario[] = [];
  cargando = false;
  estado = 'ACTIVA';
  pagina = 0;
  tamanio = 10;
  sort = 'fechaGeneracion';
  direction: 'asc' | 'desc' = 'desc';

  get puedeResolver(): boolean {
    return this.auth.tieneAlgunRol(['ADMIN', 'COMPRAS', 'ALMACEN', 'LOGISTICA']);
  }

  get accionesFila(): AccionFila<AlertaInventario>[] {
    return [
      {
        icono: 'task_alt',
        tooltip: 'Resolver alerta',
        color: 'primary',
        visible: (fila) => fila.estado === 'ACTIVA' && this.puedeResolver,
        ejecutar: (fila) => this.resolver(fila),
      },
    ];
  }

  ngOnInit(): void {
    this.cargar();
  }

  cargar(): void {
    this.cargando = true;
    this.pagina = 0;
    this.servicio.alertas(this.estado || undefined).subscribe({
      next: (pagina) => {
        this.todas = pagina.contenido;
        this.aplicar();
        this.cargando = false;
      },
      error: () => {
        this.cargando = false;
        this.snackbar.open('No se pudieron cargar las alertas', 'Cerrar');
      },
    });
  }

  alOrdenar(evento: Sort): void {
    this.sort = evento.active;
    this.direction = direccionDe(evento);
    this.aplicar();
  }

  alCambiarPagina(evento: { pagina: number; tamanio: number }): void {
    this.pagina = evento.pagina;
    this.tamanio = evento.tamanio;
    this.aplicar();
  }

  private resolver(fila: AlertaInventario): void {
    this.dialog
      .open(ConfirmarDialog, {
        width: '430px',
        data: {
          titulo: 'Resolver alerta',
          mensaje: `¿Marcar como resuelta la alerta de ${fila.sku}? Úsalo cuando el stock ya se haya regularizado o el producto se haya dado de baja.`,
          etiquetaConfirmar: 'Resolver',
        },
      })
      .afterClosed()
      .subscribe((confirmado) => {
        if (!confirmado) return;
        this.servicio.resolverAlerta(fila.id).subscribe({
          next: () => {
            this.snackbar.open('Alerta resuelta', 'Cerrar', { duration: 3000 });
            this.cargar();
          },
          error: (error) =>
            this.snackbar.open(
              error?.error?.message ?? 'No se pudo resolver la alerta',
              'Cerrar',
            ),
        });
      });
  }

  private fecha(valor: string): string {
    return new Intl.DateTimeFormat('es-MX', {
      day: '2-digit',
      month: 'short',
      year: '2-digit',
    }).format(new Date(valor));
  }

  private aplicar(): void {
    const ordenadas = ordenarFilas(this.todas, this.sort, this.direction);
    this.filas = paginaDe(ordenadas, this.pagina, this.tamanio);
  }
}
