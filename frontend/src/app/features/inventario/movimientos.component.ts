import { Component, ChangeDetectionStrategy, OnInit, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatIconModule } from '@angular/material/icon';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { MatSnackBar } from '@angular/material/snack-bar';
import { Sort } from '@angular/material/sort';
import { ColumnaTabla, TablaComponent } from '../../shared/tabla.component';
import { MovimientoInventario } from '../../shared/modelos';
import { InventarioService } from './inventario.service';
import { direccionDe, ordenarFilas, paginaDe } from './inventario.util';

const MOTIVOS = [
  { valor: 'COMPRA', etiqueta: 'Compra' },
  { valor: 'VENTA', etiqueta: 'Venta' },
  { valor: 'AJUSTE_POSITIVO', etiqueta: 'Ajuste positivo' },
  { valor: 'AJUSTE_NEGATIVO', etiqueta: 'Ajuste negativo' },
  { valor: 'DEVOLUCION_COMPRA', etiqueta: 'Devolución a proveedor' },
];

@Component({
  selector: 'app-inv-movimientos',
  changeDetection: ChangeDetectionStrategy.Eager,
  standalone: true,
  imports: [
    FormsModule,
    MatButtonModule,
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
        <input matInput placeholder="SKU o descripción…" [(ngModel)]="q" (keyup.enter)="cargar()" />
      </mat-form-field>

      <mat-form-field appearance="outline" subscriptSizing="dynamic" class="tipo">
        <mat-label>Movimiento</mat-label>
        <mat-select [(ngModel)]="tipo" (selectionChange)="cargar()">
          <mat-option value="">Todos</mat-option>
          <mat-option value="ENTRADA">Entradas</mat-option>
          <mat-option value="SALIDA">Salidas</mat-option>
        </mat-select>
      </mat-form-field>

      <mat-form-field appearance="outline" subscriptSizing="dynamic" class="motivo">
        <mat-label>Motivo</mat-label>
        <mat-select [(ngModel)]="motivo" (selectionChange)="cargar()">
          <mat-option value="">Todos</mat-option>
          @for (opcion of motivos; track opcion.valor) {
            <mat-option [value]="opcion.valor">{{ opcion.etiqueta }}</mat-option>
          }
        </mat-select>
      </mat-form-field>

      <button mat-stroked-button color="primary" (click)="cargar()">
        <mat-icon>refresh</mat-icon> Actualizar
      </button>
      <span class="contador">{{ todas.length }} movimientos</span>
    </div>

    <app-tabla
      [columnas]="columnas"
      [filas]="filas"
      [cargando]="cargando"
      [totalElementos]="todas.length"
      [pagina]="pagina"
      [tamanioPagina]="tamanio"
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
    .buscar { width: min(300px, 100%); }
    .tipo { width: 160px; }
    .motivo { width: 210px; }
    .contador { margin-left: auto; color: #8a8798; font-size: 12px; }
  `,
})
export class MovimientosComponent implements OnInit {
  private readonly servicio = inject(InventarioService);
  private readonly snackbar = inject(MatSnackBar);

  readonly motivos = MOTIVOS;
  readonly columnas: ColumnaTabla<MovimientoInventario>[] = [
    { campo: 'fecha', titulo: 'Fecha', ancho: '110px', formatear: (f) => this.fecha(f.fecha) },
    { campo: 'sku', titulo: 'SKU', ancho: '95px' },
    { campo: 'descripcion', titulo: 'Producto', truncar: true },
    { campo: 'almacen', titulo: 'Almacén', ancho: '110px' },
    {
      campo: 'tipo',
      titulo: 'Tipo',
      ancho: '80px',
      chip: (f) => (f.tipo === 'ENTRADA' ? 'ok' : 'warn'),
    },
    { campo: 'motivo', titulo: 'Motivo', ancho: '105px', formatear: (f) => this.motivoTexto(f.motivo) },
    { campo: 'cantidad', titulo: 'Cantidad', tipo: 'numero', ancho: '70px', formatear: (f) => `${f.tipo === 'ENTRADA' ? '+' : '−'}${f.cantidad}` },
    { campo: 'saldoPosterior', titulo: 'Saldo', tipo: 'numero', ancho: '60px' },
    { campo: 'costoUnitario', titulo: 'Costo unit.', tipo: 'moneda', ancho: '100px' },
    { campo: 'referencia', titulo: 'Referencia', ancho: '105px' },
  ];

  todas: MovimientoInventario[] = [];
  filas: MovimientoInventario[] = [];
  cargando = false;
  q = '';
  tipo = '';
  motivo = '';
  pagina = 0;
  tamanio = 10;
  sort = 'fecha';
  direction: 'asc' | 'desc' = 'desc';

  ngOnInit(): void {
    this.cargar();
  }

  cargar(): void {
    this.cargando = true;
    this.pagina = 0;
    this.servicio.movimientos({ q: this.q, tipo: this.tipo, motivo: this.motivo }).subscribe({
      next: (pagina) => {
        this.todas = pagina.contenido;
        this.aplicar();
        this.cargando = false;
      },
      error: () => {
        this.cargando = false;
        this.snackbar.open('No se pudieron cargar los movimientos', 'Cerrar');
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

  motivoTexto(motivo: string): string {
    return MOTIVOS.find((opcion) => opcion.valor === motivo)?.etiqueta ?? motivo;
  }

  private fecha(valor: string): string {
    const fecha = new Date(valor);
    const dos = (numero: number) => String(numero).padStart(2, '0');
    return `${dos(fecha.getDate())}/${dos(fecha.getMonth() + 1)}/${String(fecha.getFullYear()).slice(-2)} ${dos(fecha.getHours())}:${dos(fecha.getMinutes())}`;
  }

  private aplicar(): void {
    const ordenadas = ordenarFilas(this.todas, this.sort, this.direction);
    this.filas = paginaDe(ordenadas, this.pagina, this.tamanio);
  }
}
