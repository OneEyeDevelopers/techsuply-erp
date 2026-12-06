import { ChangeDetectionStrategy, Component, OnInit, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatCheckboxModule } from '@angular/material/checkbox';
import { MatDialog } from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatIconModule } from '@angular/material/icon';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { MatSnackBar } from '@angular/material/snack-bar';
import { Sort } from '@angular/material/sort';
import { AuthService } from '../../core/auth.service';
import { AlmacenesService } from '../../maestra/almacenes.service';
import { AccionFila, ColumnaTabla, TablaComponent } from '../../shared/tabla.component';
import { Almacen, ExistenciaInventario } from '../../shared/modelos';
import { InventarioService } from './inventario.service';
import { KardexDialog } from './kardex.dialog';
import { direccionDe, ordenarFilas, paginaDe } from './inventario.util';

@Component({
  selector: 'app-inv-existencias',
  changeDetection: ChangeDetectionStrategy.Eager,
  standalone: true,
  imports: [
    FormsModule,
    MatButtonModule,
    MatCheckboxModule,
    MatFormFieldModule,
    MatIconModule,
    MatInputModule,
    MatSelectModule,
    TablaComponent,
  ],
  template: `
    <div class="filtros">
      <mat-form-field appearance="outline" subscriptSizing="dynamic" class="buscar">
        <mat-label>Buscar producto</mat-label>
        <mat-icon matPrefix>search</mat-icon>
        <input
          matInput
          placeholder="SKU o descripción…"
          [(ngModel)]="q"
          (keyup.enter)="cargar()"
        />
      </mat-form-field>

      <mat-form-field appearance="outline" subscriptSizing="dynamic" class="almacen">
        <mat-label>Almacén</mat-label>
        <mat-select [(ngModel)]="almacenId" (selectionChange)="cargar()">
          <mat-option [value]="null">Todos</mat-option>
          @for (almacen of almacenes; track almacen.id) {
            <mat-option [value]="almacen.id">{{ almacen.nombre }}</mat-option>
          }
        </mat-select>
      </mat-form-field>

      <mat-checkbox [(ngModel)]="soloBajo" (change)="cargar()" color="primary">
        Solo stock bajo
      </mat-checkbox>

      <button mat-stroked-button color="primary" (click)="cargar()">
        <mat-icon>refresh</mat-icon> Actualizar
      </button>

      <span class="contador">{{ todas.length }} existencias</span>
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
      (filaClicada)="abrirKardex($event)"
    />
  `,
  styles: `
    .filtros {
      display: flex; flex-wrap: wrap; align-items: center; gap: 12px;
      padding: 16px 18px; margin-bottom: 6px;
      border: 1px solid var(--borde-suave); border-radius: 14px;
      background: #ffffff;
    }
    .buscar { width: min(320px, 100%); }
    .almacen { width: 190px; }
    .contador { margin-left: auto; color: #8a8798; font-size: 12px; }
  `,
})
export class ExistenciasComponent implements OnInit {
  private readonly servicio = inject(InventarioService);
  private readonly almacenesService = inject(AlmacenesService);
  private readonly dialog = inject(MatDialog);
  private readonly snackbar = inject(MatSnackBar);
  private readonly auth = inject(AuthService);

  readonly columnas: ColumnaTabla<ExistenciaInventario>[] = [
    { campo: 'sku', titulo: 'SKU', ancho: '130px' },
    { campo: 'descripcion', titulo: 'Producto', truncar: true },
    { campo: 'almacen', titulo: 'Almacén', ancho: '160px' },
    { campo: 'cantidadFisica', titulo: 'Física', tipo: 'numero', ancho: '90px' },
    { campo: 'cantidadReservada', titulo: 'Reservada', tipo: 'numero', ancho: '100px' },
    { campo: 'disponible', titulo: 'Disponible', tipo: 'numero', ancho: '100px' },
    { campo: 'costoPromedio', titulo: 'Costo prom.', tipo: 'moneda', ancho: '140px' },
    {
      campo: 'stockBajo',
      titulo: 'Estado',
      ancho: '120px',
      chip: (fila) => (fila.stockBajo ? 'bad' : 'ok'),
      formatear: (fila) => (fila.stockBajo ? 'Stock bajo' : 'Suficiente'),
    },
  ];

  almacenes: Almacen[] = [];
  todas: ExistenciaInventario[] = [];
  filas: ExistenciaInventario[] = [];
  cargando = false;
  q = '';
  almacenId: number | null = null;
  soloBajo = false;
  pagina = 0;
  tamanio = 10;
  sort = 'sku';
  direction: 'asc' | 'desc' = 'asc';

  get accionesFila(): AccionFila<ExistenciaInventario>[] {
    const acciones: AccionFila<ExistenciaInventario>[] = [
      {
        icono: 'timeline',
        tooltip: 'Ver kardex',
        ejecutar: (fila) => this.abrirKardex(fila),
      },
    ];
    if (this.auth.tieneAlgunRol(['ADMIN', 'COMPRAS', 'ALMACEN', 'LOGISTICA'])) {
      acciones.push({
        icono: 'qr_code_2',
        tooltip: 'Etiqueta PDF',
        color: 'accent',
        ejecutar: (fila) => this.descargarEtiqueta(fila),
      });
    }
    return acciones;
  }

  ngOnInit(): void {
    this.almacenesService.listar({ size: 200 }).subscribe({
      next: (pagina) => (this.almacenes = pagina.contenido.filter((a) => a.activo)),
    });
    this.cargar();
  }

  cargar(): void {
    this.cargando = true;
    this.pagina = 0;
    this.servicio
      .existencias({ q: this.q, almacenId: this.almacenId, stockBajo: this.soloBajo })
      .subscribe({
        next: (pagina) => {
          this.todas = pagina.contenido;
          this.aplicar();
          this.cargando = false;
        },
        error: () => {
          this.cargando = false;
          this.snackbar.open('No se pudieron cargar las existencias', 'Cerrar');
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

  abrirKardex(fila: ExistenciaInventario): void {
    this.dialog.open(KardexDialog, {
      width: '1040px',
      maxWidth: '96vw',
      data: {
        productoId: fila.productoId,
        sku: fila.sku,
        descripcion: fila.descripcion,
        almacenId: fila.almacenId,
      },
    });
  }

  descargarEtiqueta(fila: ExistenciaInventario): void {
    this.servicio.etiqueta(fila.productoId).subscribe({
      next: (blob) => {
        const url = URL.createObjectURL(blob);
        window.open(url, '_blank');
        setTimeout(() => URL.revokeObjectURL(url), 30000);
      },
      error: () => this.snackbar.open('No se pudo generar la etiqueta PDF', 'Cerrar'),
    });
  }

  private aplicar(): void {
    const ordenadas = ordenarFilas(this.todas, this.sort, this.direction);
    this.filas = paginaDe(ordenadas, this.pagina, this.tamanio);
  }
}
