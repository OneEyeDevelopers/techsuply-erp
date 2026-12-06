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
import { AjusteInventario } from '../../shared/modelos';
import { AjusteFormDialog } from './ajuste-form.dialog';
import { InventarioService } from './inventario.service';
import { RechazoDialog } from './rechazo.dialog';
import { direccionDe, ordenarFilas, paginaDe } from './inventario.util';

@Component({
  selector: 'app-inv-ajustes',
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
          <mat-option value="">Todos</mat-option>
          <mat-option value="PENDIENTE">Pendientes</mat-option>
          <mat-option value="APLICADO">Aplicados</mat-option>
          <mat-option value="RECHAZADO">Rechazados</mat-option>
        </mat-select>
      </mat-form-field>

      <button mat-stroked-button color="primary" (click)="cargar()">
        <mat-icon>refresh</mat-icon> Actualizar
      </button>

      <span class="espaciador"></span>

      @if (puedeSolicitar) {
        <button mat-flat-button color="accent" (click)="nuevo()">
          <mat-icon>add</mat-icon> Nuevo ajuste
        </button>
      }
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
    .estado { width: 190px; }
    .espaciador { flex: 1 1 auto; }
  `,
})
export class AjustesComponent implements OnInit {
  private readonly servicio = inject(InventarioService);
  private readonly dialog = inject(MatDialog);
  private readonly snackbar = inject(MatSnackBar);
  private readonly auth = inject(AuthService);

  readonly columnas: ColumnaTabla<AjusteInventario>[] = [
    { campo: 'numero', titulo: 'Folio', ancho: '120px' },
    { campo: 'sku', titulo: 'SKU', ancho: '130px' },
    { campo: 'descripcion', titulo: 'Producto', truncar: true },
    { campo: 'almacen', titulo: 'Almacén', ancho: '140px' },
    {
      campo: 'tipo',
      titulo: 'Tipo',
      ancho: '100px',
      chip: (fila) => (fila.tipo === 'POSITIVO' ? 'ok' : 'warn'),
      formatear: (fila) => (fila.tipo === 'POSITIVO' ? 'Entrada' : 'Salida'),
    },
    { campo: 'cantidad', titulo: 'Cantidad', tipo: 'numero', ancho: '90px' },
    { campo: 'motivo', titulo: 'Motivo', truncar: true },
    {
      campo: 'estado',
      titulo: 'Estado',
      ancho: '120px',
      chip: (fila) =>
        fila.estado === 'APLICADO' ? 'ok' : fila.estado === 'PENDIENTE' ? 'warn' : 'neutro',
    },
    { campo: 'fecha', titulo: 'Fecha', ancho: '140px', formatear: (f) => this.fecha(f.fecha) },
  ];

  todas: AjusteInventario[] = [];
  filas: AjusteInventario[] = [];
  cargando = false;
  estado = '';
  pagina = 0;
  tamanio = 10;
  sort = 'fecha';
  direction: 'asc' | 'desc' = 'desc';

  get puedeSolicitar(): boolean {
    return this.auth.tieneAlgunRol(['ADMIN', 'ALMACEN', 'LOGISTICA', 'COMPRAS']);
  }

  get puedeAutorizar(): boolean {
    return this.auth.tieneAlgunRol(['ADMIN', 'DIRECCION', 'FINANZAS', 'COMPRAS']);
  }

  get accionesFila(): AccionFila<AjusteInventario>[] {
    return [
      {
        icono: 'check_circle',
        tooltip: 'Aprobar ajuste',
        color: 'primary',
        visible: (fila) => fila.estado === 'PENDIENTE' && this.puedeAutorizar,
        ejecutar: (fila) => this.aprobar(fila),
      },
      {
        icono: 'cancel',
        tooltip: 'Rechazar ajuste',
        color: 'warn',
        visible: (fila) => fila.estado === 'PENDIENTE' && this.puedeAutorizar,
        ejecutar: (fila) => this.rechazar(fila),
      },
    ];
  }

  ngOnInit(): void {
    this.cargar();
  }

  cargar(): void {
    this.cargando = true;
    this.pagina = 0;
    this.servicio.ajustes(this.estado || undefined).subscribe({
      next: (pagina) => {
        this.todas = pagina.contenido;
        this.aplicar();
        this.cargando = false;
      },
      error: () => {
        this.cargando = false;
        this.snackbar.open('No se pudieron cargar los ajustes', 'Cerrar');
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

  nuevo(): void {
    this.dialog
      .open(AjusteFormDialog, { width: '720px', maxWidth: '96vw' })
      .afterClosed()
      .subscribe((guardado) => {
        if (guardado) {
          this.snackbar.open('Ajuste registrado correctamente', 'Cerrar', { duration: 3000 });
          this.cargar();
        }
      });
  }

  private aprobar(fila: AjusteInventario): void {
    this.dialog
      .open(ConfirmarDialog, {
        width: '430px',
        data: {
          titulo: 'Aprobar ajuste',
          mensaje: `¿Autorizas el ajuste ${fila.numero} por ${fila.cantidad} unidades? Se aplicará al inventario de inmediato.`,
          etiquetaConfirmar: 'Aprobar y aplicar',
        },
      })
      .afterClosed()
      .subscribe((confirmado) => {
        if (!confirmado) return;
        this.servicio.aprobarAjuste(fila.id).subscribe({
          next: () => {
            this.snackbar.open('Ajuste aprobado y aplicado', 'Cerrar', { duration: 3000 });
            this.cargar();
          },
          error: (error) =>
            this.snackbar.open(
              error?.error?.message ?? 'No se pudo aprobar el ajuste',
              'Cerrar',
            ),
        });
      });
  }

  private rechazar(fila: AjusteInventario): void {
    this.dialog
      .open(RechazoDialog, { width: '480px', data: { numero: fila.numero } })
      .afterClosed()
      .subscribe((motivo: string | undefined) => {
        if (!motivo) return;
        this.servicio.rechazarAjuste(fila.id, motivo).subscribe({
          next: () => {
            this.snackbar.open('Ajuste rechazado', 'Cerrar', { duration: 3000 });
            this.cargar();
          },
          error: (error) =>
            this.snackbar.open(
              error?.error?.message ?? 'No se pudo rechazar el ajuste',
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
