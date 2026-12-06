import { Component, ChangeDetectionStrategy, OnInit, inject } from '@angular/core';
import { CommonModule, CurrencyPipe, DatePipe } from '@angular/common';
import { MatButtonModule } from '@angular/material/button';
import { MatDialogModule, MAT_DIALOG_DATA } from '@angular/material/dialog';
import { MatIconModule } from '@angular/material/icon';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { MatSnackBar } from '@angular/material/snack-bar';
import { MatTableModule } from '@angular/material/table';
import { RecepcionesService } from '../../compras/recepciones.service';
import { Recepcion } from '../../shared/modelos';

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
  `,
})
export class RecepcionDetalleDialog implements OnInit {
  private readonly data = inject<{ recepcionId: number; numero: string }>(MAT_DIALOG_DATA);
  private readonly servicio = inject(RecepcionesService);
  private readonly snackbar = inject(MatSnackBar);

  readonly numero = this.data.numero;
  readonly columnas = ['sku', 'descripcion', 'cantidad', 'precio', 'calidad'];
  recepcion: Recepcion | null = null;
  cargando = true;

  ngOnInit(): void {
    this.servicio.obtener(this.data.recepcionId).subscribe({
      next: (recepcion) => {
        this.recepcion = recepcion;
        this.cargando = false;
      },
      error: () => {
        this.cargando = false;
        this.snackbar.open('No se pudo cargar la recepción', 'Cerrar');
      },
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
