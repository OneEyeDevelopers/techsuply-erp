import { Component, ChangeDetectionStrategy, OnInit, inject } from '@angular/core';
import { CommonModule, CurrencyPipe, DatePipe } from '@angular/common';
import { MatButtonModule } from '@angular/material/button';
import { MatDialog, MatDialogModule, MAT_DIALOG_DATA } from '@angular/material/dialog';
import { MatIconModule } from '@angular/material/icon';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { MatSnackBar } from '@angular/material/snack-bar';
import { MatTableModule } from '@angular/material/table';
import { AuthService } from '../../core/auth.service';
import { RecepcionesService } from '../../compras/recepciones.service';
import { DevolucionProveedor, Recepcion } from '../../shared/modelos';
import { DevolucionFormDialog } from './devolucion-form.dialog';

const ETIQUETAS_ESTADO: Record<string, string> = {
  EN_REVISION: 'En revisión',
  CONFIRMADA: 'Confirmada',
  RECIBIDA: 'Recibida',
  RECHAZADA: 'Rechazada',
};

@Component({
  selector: 'app-recepcion-detalle',
  changeDetection: ChangeDetectionStrategy.Eager,
  standalone: true,
  imports: [
    CommonModule,
    CurrencyPipe,
    DatePipe,
    MatDialogModule,
    MatTableModule,
    MatButtonModule,
    MatIconModule,
    MatProgressSpinnerModule,
  ],
  template: `
    <h2 mat-dialog-title>
      {{ numero }}
      @if (recepcion) {
        <span class="chip" [class]="claseEstado">{{ etiquetaEstado }}</span>
      }
    </h2>
    <mat-dialog-content>
      @if (cargando) {
        <div class="centro"><mat-spinner diameter="36" /></div>
      } @else if (recepcion) {
        <p class="meta">
          Recibida el {{ recepcion.fecha | date: 'medium' }} · orden #{{ recepcion.ordenCompraId }}
          · almacén #{{ recepcion.almacenId }}
        </p>

        <table mat-table [dataSource]="recepcion.detalles">
          <ng-container matColumnDef="sku">
            <th mat-header-cell *matHeaderCellDef>SKU</th>
            <td mat-cell *matCellDef="let fila">{{ fila.sku }}</td>
          </ng-container>
          <ng-container matColumnDef="descripcion">
            <th mat-header-cell *matHeaderCellDef>Descripción</th>
            <td mat-cell *matCellDef="let fila">{{ fila.descripcion }}</td>
          </ng-container>
          <ng-container matColumnDef="cantidad">
            <th mat-header-cell *matHeaderCellDef>Cantidad</th>
            <td mat-cell *matCellDef="let fila">{{ fila.cantidad }}</td>
          </ng-container>
          <ng-container matColumnDef="precio">
            <th mat-header-cell *matHeaderCellDef>Precio recibido</th>
            <td mat-cell *matCellDef="let fila">{{ fila.precioUnitarioRecibido | currency: 'MXN' : 'symbol' : '1.2-2' }}</td>
          </ng-container>
          <ng-container matColumnDef="calidad">
            <th mat-header-cell *matHeaderCellDef>Calidad</th>
            <td mat-cell *matCellDef="let fila">
              <span class="chip" [class]="fila.estadoCalidad === 'ACEPTADA' ? 'ok' : fila.estadoCalidad === 'RECHAZADA' ? 'bad' : 'warn'">
                {{ fila.estadoCalidad }}
              </span>
              @if (fila.motivoRechazo) {
                <span class="motivo"> · {{ fila.motivoRechazo }}</span>
              }
            </td>
          </ng-container>
          <tr mat-header-row *matHeaderRowDef="columnas"></tr>
          <tr mat-row *matRowDef="let fila; columns: columnas"></tr>
        </table>

        <p class="total">
          Monto recibido: <strong>{{ recepcion.montoTotal | currency: 'MXN' : 'symbol' : '1.2-2' }}</strong>
        </p>

        <section class="devoluciones">
          <div class="devoluciones-cabecera">
            <strong>Devoluciones a proveedor</strong>
            @if (puedeDevolver) {
              <button mat-stroked-button color="warn" (click)="abrirDevolucion()">
                <mat-icon>assignment_return</mat-icon> Registrar devolución
              </button>
            }
          </div>
          @if (cargandoDevoluciones) {
            <div class="centro-chico"><mat-spinner diameter="22" /></div>
          } @else if (devoluciones.length === 0) {
            <p class="sin-devoluciones">Sin devoluciones registradas para esta recepción.</p>
          } @else {
            <div class="devolucion-lista">
              @for (devolucion of devoluciones; track devolucion.id) {
                <div class="devolucion-fila">
                  <span class="numero">{{ devolucion.numero }}</span>
                  <span class="sku">{{ devolucion.sku }}</span>
                  <span class="cantidad">−{{ devolucion.cantidad }}</span>
                  <span class="motivo">{{ devolucion.motivo }}</span>
                  <span class="fecha">{{ devolucion.fecha | date: 'short' }}</span>
                </div>
              }
            </div>
          }
        </section>
      }
    </mat-dialog-content>
    <mat-dialog-actions align="end">
      <button mat-button mat-dialog-close>Cerrar</button>
    </mat-dialog-actions>
  `,
  styles: `
    .meta { color: var(--texto-suave); }
    .motivo { font-size: 11px; color: #b91c1c; }
    .total { text-align: right; font-size: 16px; }
    .total strong { color: #4c1d95; }
    .centro { display: flex; justify-content: center; padding: 32px 0; }
    mat-dialog-title { display: flex; align-items: center; gap: 12px; }
    .devoluciones { margin-top: 18px; padding-top: 14px; border-top: 1px solid #f0edf7; }
    .devoluciones-cabecera {
      display: flex; align-items: center; justify-content: space-between; gap: 12px;
    }
    .devoluciones-cabecera strong { font-size: 13px; color: #2b2738; }
    .sin-devoluciones { color: #8a8798; font-size: 12px; margin: 10px 0 2px; }
    .centro-chico { display: flex; justify-content: center; padding: 10px 0; }
    .devolucion-lista { margin-top: 8px; display: grid; gap: 6px; }
    .devolucion-fila {
      display: grid; grid-template-columns: 110px 110px 50px 1fr auto; gap: 10px;
      align-items: center; padding: 8px 10px; border-radius: 10px;
      background: #faf8fe; border: 1px solid #f0edf7; font-size: 12px;
    }
    .devolucion-fila .numero { font-weight: 600; color: #4c1d95; }
    .devolucion-fila .cantidad { color: #b91c1c; font-weight: 600; }
    .devolucion-fila .motivo { color: #5f5b6d; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
    .devolucion-fila .fecha { color: #8a8798; }
  `,
})
export class RecepcionDetalleDialog implements OnInit {
  private readonly data = inject<{ recepcionId: number; numero: string }>(MAT_DIALOG_DATA);
  private readonly servicio = inject(RecepcionesService);
  private readonly snackbar = inject(MatSnackBar);
  private readonly dialog = inject(MatDialog);
  readonly auth = inject(AuthService);

  readonly numero = this.data.numero;
  readonly columnas = ['sku', 'descripcion', 'cantidad', 'precio', 'calidad'];
  recepcion: Recepcion | null = null;
  devoluciones: DevolucionProveedor[] = [];
  cargando = true;
  cargandoDevoluciones = true;

  ngOnInit(): void {
    this.servicio.obtener(this.data.recepcionId).subscribe({
      next: (recepcion) => {
        this.recepcion = recepcion;
        this.cargando = false;
        this.cargarDevoluciones();
      },
      error: () => {
        this.cargando = false;
        this.cargandoDevoluciones = false;
        this.snackbar.open('No se pudo cargar la recepción', 'Cerrar');
      },
    });
  }

  get puedeDevolver(): boolean {
    return !!this.recepcion
      && (this.recepcion.estado === 'CONFIRMADA' || this.recepcion.estado === 'RECIBIDA')
      && this.auth.tieneAlgunRol(['ADMIN', 'COMPRAS', 'ALMACEN']);
  }

  cargarDevoluciones(): void {
    if (!this.recepcion) {
      return;
    }
    this.cargandoDevoluciones = true;
    this.servicio.listarDevoluciones(this.recepcion.id).subscribe({
      next: (devoluciones) => {
        this.devoluciones = devoluciones;
        this.cargandoDevoluciones = false;
      },
      error: () => {
        this.cargandoDevoluciones = false;
        this.devoluciones = [];
      },
    });
  }

  abrirDevolucion(): void {
    if (!this.recepcion) {
      return;
    }
    const referencia = this.dialog.open(DevolucionFormDialog, {
      width: '640px',
      data: { recepcion: this.recepcion },
    });
    referencia.afterClosed().subscribe((registrado) => {
      if (registrado) {
        this.cargarDevoluciones();
      }
    });
  }

  get etiquetaEstado(): string {
    return this.recepcion ? ETIQUETAS_ESTADO[this.recepcion.estado] ?? this.recepcion.estado : '';
  }

  get claseEstado(): string {
    if (!this.recepcion) {
      return 'neutro';
    }
    return this.recepcion.estado === 'CONFIRMADA' || this.recepcion.estado === 'RECIBIDA' ? 'ok'
      : this.recepcion.estado === 'RECHAZADA' ? 'bad'
      : 'warn';
  }
}
