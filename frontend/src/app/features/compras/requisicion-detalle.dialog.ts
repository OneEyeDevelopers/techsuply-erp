import { Component, ChangeDetectionStrategy, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { MAT_DIALOG_DATA, MatDialogModule } from '@angular/material/dialog';
import { MatTableModule } from '@angular/material/table';
import { Requisicion } from '../../shared/modelos';

@Component({
  selector: 'app-requisicion-detalle',
  changeDetection: ChangeDetectionStrategy.Eager,
  standalone: true,
  imports: [CommonModule, MatDialogModule, MatTableModule],
  template: `
    <h2 mat-dialog-title>{{ requisicion.numero }}</h2>
    <mat-dialog-content>
      <p class="meta">
        {{ requisicion.fecha | date: 'medium' }} ·
        <span class="chip" [class]="claseEstado">{{ etiquetaEstado }}</span>
      </p>
      @if (requisicion.motivoRechazo) {
        <p class="rechazo"><strong>Motivo del rechazo:</strong> {{ requisicion.motivoRechazo }}</p>
      }
      <table mat-table [dataSource]="requisicion.detalles">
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
        <tr mat-header-row *matHeaderRowDef="columnas"></tr>
        <tr mat-row *matRowDef="let fila; columns: columnas"></tr>
      </table>
    </mat-dialog-content>
    <mat-dialog-actions align="end">
      <button mat-button mat-dialog-close>Cerrar</button>
    </mat-dialog-actions>
  `,
  styles: `
    .meta { display: flex; align-items: center; gap: 10px; color: var(--texto-suave); }
    .rechazo { color: #b91c1c; background: #fdeaea; border-radius: 10px; padding: 10px 14px; }
  `,
})
export class RequisicionDetalleDialog {
  readonly data = inject<{ requisicion: Requisicion }>(MAT_DIALOG_DATA);
  readonly requisicion = this.data.requisicion;
  readonly columnas = ['sku', 'descripcion', 'cantidad'];

  get etiquetaEstado(): string {
    return (
      { PENDIENTE: 'Pendiente', APROBADA: 'Aprobada', RECHAZADA: 'Rechazada', CONVERTIDA: 'Convertida' } as const
    )[this.requisicion.estado];
  }

  get claseEstado(): string {
    return this.requisicion.estado === 'PENDIENTE' ? 'warn'
      : this.requisicion.estado === 'APROBADA' ? 'ok'
      : this.requisicion.estado === 'RECHAZADA' ? 'bad'
      : 'neutro';
  }
}
