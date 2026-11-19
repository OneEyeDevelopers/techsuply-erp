import { Component, OnInit, inject } from '@angular/core';
import { CommonModule, CurrencyPipe, DatePipe } from '@angular/common';
import { MatButtonModule } from '@angular/material/button';
import { MatDialogModule, MAT_DIALOG_DATA } from '@angular/material/dialog';
import { MatIconModule } from '@angular/material/icon';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { MatSnackBar } from '@angular/material/snack-bar';
import { MatTableModule } from '@angular/material/table';
import { OrdenesService } from '../../compras/ordenes.service';
import { OrdenCompra } from '../../shared/modelos';

const ETIQUETAS_ESTADO: Record<string, string> = {
  BORRADOR: 'Borrador',
  EMITIDA: 'Emitida',
  ENVIADA: 'Enviada',
  PARCIALMENTE_RECIBIDA: 'Parcialmente recibida',
  RECIBIDA: 'Recibida',
  CANCELADA: 'Cancelada',
};

@Component({
  selector: 'app-orden-detalle',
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
      @if (orden) {
        <span class="chip" [class]="claseEstado">{{ etiquetaEstado }}</span>
      }
    </h2>
    <mat-dialog-content>
      @if (cargando) {
        <div class="centro"><mat-spinner diameter="36" /></div>
      } @else if (orden) {
        <p class="meta">Creada el {{ orden.fecha | date: 'medium' }}</p>

        <table mat-table [dataSource]="orden.detalles">
          <ng-container matColumnDef="productoId">
            <th mat-header-cell *matHeaderCellDef>Producto</th>
            <td mat-cell *matCellDef="let fila">#{{ fila.productoId }}</td>
          </ng-container>
          <ng-container matColumnDef="cantidad">
            <th mat-header-cell *matHeaderCellDef>Cantidad</th>
            <td mat-cell *matCellDef="let fila">{{ fila.cantidad }}</td>
          </ng-container>
          <ng-container matColumnDef="precioUnitario">
            <th mat-header-cell *matHeaderCellDef>Precio unit.</th>
            <td mat-cell *matCellDef="let fila">{{ fila.precioUnitario | currency: 'MXN' : 'symbol' : '1.2-2' }}</td>
          </ng-container>
          <ng-container matColumnDef="subtotal">
            <th mat-header-cell *matHeaderCellDef>Subtotal</th>
            <td mat-cell *matCellDef="let fila">{{ fila.subtotal | currency: 'MXN' : 'symbol' : '1.2-2' }}</td>
          </ng-container>
          <ng-container matColumnDef="importeIva">
            <th mat-header-cell *matHeaderCellDef>IVA</th>
            <td mat-cell *matCellDef="let fila">{{ fila.importeIva | currency: 'MXN' : 'symbol' : '1.2-2' }}</td>
          </ng-container>
          <tr mat-header-row *matHeaderRowDef="columnas"></tr>
          <tr mat-row *matRowDef="let fila; columns: columnas"></tr>
        </table>

        <p class="total">
          Total: <strong>{{ orden.total | currency: 'MXN' : 'symbol' : '1.2-2' }}</strong>
        </p>
      }
    </mat-dialog-content>
    <mat-dialog-actions align="end">
      <button mat-stroked-button color="primary" [disabled]="!orden" (click)="descargarPdf()">
        <mat-icon>picture_as_pdf</mat-icon> Descargar PDF
      </button>
      <button mat-button mat-dialog-close>Cerrar</button>
    </mat-dialog-actions>
  `,
  styles: `
    .meta { color: var(--texto-suave); }
    .total { text-align: right; font-size: 16px; }
    .total strong { color: #4c1d95; }
    .centro { display: flex; justify-content: center; padding: 32px 0; }
    mat-dialog-title { display: flex; align-items: center; gap: 12px; }
  `,
})
export class OrdenDetalleDialog implements OnInit {
  private readonly data = inject<{ ordenId: number; numero: string }>(MAT_DIALOG_DATA);
  private readonly servicio = inject(OrdenesService);
  private readonly snackbar = inject(MatSnackBar);

  readonly numero = this.data.numero;
  readonly columnas = ['productoId', 'cantidad', 'precioUnitario', 'subtotal', 'importeIva'];
  orden: OrdenCompra | null = null;
  cargando = true;

  ngOnInit(): void {
    // El listado trae el resumen sin líneas; aquí se carga la orden completa.
    this.servicio.obtener(this.data.ordenId).subscribe({
      next: (orden) => {
        this.orden = orden;
        this.cargando = false;
      },
      error: () => {
        this.cargando = false;
        this.snackbar.open('No se pudo cargar la orden', 'Cerrar');
      },
    });
  }

  get etiquetaEstado(): string {
    return this.orden ? ETIQUETAS_ESTADO[this.orden.estado] ?? this.orden.estado : '';
  }

  get claseEstado(): string {
    if (!this.orden) {
      return 'neutro';
    }
    return this.orden.estado === 'EMITIDA' || this.orden.estado === 'RECIBIDA' ? 'ok'
      : this.orden.estado === 'CANCELADA' ? 'bad'
      : this.orden.estado === 'BORRADOR' ? 'neutro'
      : 'warn';
  }

  descargarPdf(): void {
    if (!this.orden) {
      return;
    }
    this.servicio.pdf(this.orden.id).subscribe({
      next: (blob) => {
        const url = URL.createObjectURL(blob);
        window.open(url, '_blank');
        setTimeout(() => URL.revokeObjectURL(url), 30000);
      },
      error: () => this.snackbar.open('No se pudo generar el PDF', 'Cerrar'),
    });
  }
}
