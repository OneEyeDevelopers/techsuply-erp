import { CurrencyPipe, DatePipe } from '@angular/common';
import { Component, ChangeDetectionStrategy, OnInit, inject } from '@angular/core';
import { MatButtonModule } from '@angular/material/button';
import { MAT_DIALOG_DATA, MatDialogModule } from '@angular/material/dialog';
import { MatIconModule } from '@angular/material/icon';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { MatSnackBar } from '@angular/material/snack-bar';
import { MatTableModule } from '@angular/material/table';
import { MovimientoInventario } from '../../shared/modelos';
import { InventarioService } from './inventario.service';

export interface DatosKardex {
  productoId: number;
  sku: string;
  descripcion: string;
  almacenId?: number | null;
}

@Component({
  selector: 'app-kardex-dialog',
  changeDetection: ChangeDetectionStrategy.Eager,
  standalone: true,
  imports: [
    DatePipe,
    CurrencyPipe,
    MatDialogModule,
    MatTableModule,
    MatButtonModule,
    MatIconModule,
    MatProgressSpinnerModule,
  ],
  template: `
    <h2 mat-dialog-title class="titulo">
      <mat-icon>timeline</mat-icon>
      <div>
        <span>Kardex · {{ datos.sku }}</span>
        <small>{{ datos.descripcion }}</small>
      </div>
    </h2>
    <mat-dialog-content>
      @if (cargando) {
        <div class="centro"><mat-spinner diameter="36" /></div>
      } @else if (movimientos.length === 0) {
        <div class="centro vacio">
          <mat-icon>receipt_long</mat-icon>
          <p>Este producto todavía no tiene movimientos de inventario.</p>
        </div>
      } @else {
        <p class="nota">Movimientos inmutables, ordenados del más antiguo al más reciente.</p>
        <table mat-table [dataSource]="movimientos" class="tabla-kardex">
          <ng-container matColumnDef="fecha">
            <th mat-header-cell *matHeaderCellDef>Fecha</th>
            <td mat-cell *matCellDef="let fila">{{ fila.fecha | date: 'dd/MM/yy HH:mm' }}</td>
          </ng-container>
          <ng-container matColumnDef="tipo">
            <th mat-header-cell *matHeaderCellDef>Tipo</th>
            <td mat-cell *matCellDef="let fila">
              <span class="chip" [class]="fila.tipo === 'ENTRADA' ? 'ok' : 'warn'">
                {{ fila.tipo }}
              </span>
            </td>
          </ng-container>
          <ng-container matColumnDef="motivo">
            <th mat-header-cell *matHeaderCellDef>Motivo</th>
            <td mat-cell *matCellDef="let fila">{{ etiquetaMotivo(fila.motivo) }}</td>
          </ng-container>
          <ng-container matColumnDef="cantidad">
            <th mat-header-cell *matHeaderCellDef class="num">Cantidad</th>
            <td mat-cell *matCellDef="let fila" class="num">
              {{ fila.tipo === 'ENTRADA' ? '+' : '−' }}{{ fila.cantidad }}
            </td>
          </ng-container>
          <ng-container matColumnDef="costo">
            <th mat-header-cell *matHeaderCellDef class="num">Costo unit.</th>
            <td mat-cell *matCellDef="let fila" class="num">
              {{ fila.costoUnitario | currency: 'MXN' : 'symbol' : '1.2-4' }}
            </td>
          </ng-container>
          <ng-container matColumnDef="saldo">
            <th mat-header-cell *matHeaderCellDef class="num">Saldo</th>
            <td mat-cell *matCellDef="let fila" class="num saldo">{{ fila.saldoPosterior }}</td>
          </ng-container>
          <ng-container matColumnDef="referencia">
            <th mat-header-cell *matHeaderCellDef>Referencia</th>
            <td mat-cell *matCellDef="let fila">{{ fila.referencia }}</td>
          </ng-container>
          <tr mat-header-row *matHeaderRowDef="columnas"></tr>
          <tr mat-row *matRowDef="let fila; columns: columnas"></tr>
        </table>
      }
    </mat-dialog-content>
    <mat-dialog-actions align="end">
      <button mat-button mat-dialog-close>Cerrar</button>
    </mat-dialog-actions>
  `,
  styles: `
    .titulo { display: flex; align-items: center; gap: 10px; }
    .titulo mat-icon { color: #7c3aed; }
    .titulo div { display: flex; flex-direction: column; line-height: 1.25; }
    .titulo small { color: #6d6a7c; font-size: 12px; font-weight: 400; }
    .centro { display: flex; flex-direction: column; align-items: center; gap: 8px; padding: 34px 0; }
    .vacio mat-icon { font-size: 40px; width: 40px; height: 40px; color: #a09caf; }
    .vacio p { margin: 0; color: #6d6a7c; }
    .nota { margin: 0 0 14px; color: #6d6a7c; font-size: 12px; }
    .tabla-kardex { width: 100%; }
    .num { text-align: right; }
    .saldo { font-weight: 700; color: #4c1d95; }
  `,
})
export class KardexDialog implements OnInit {
  readonly datos = inject<DatosKardex>(MAT_DIALOG_DATA);
  private readonly servicio = inject(InventarioService);
  private readonly snackbar = inject(MatSnackBar);

  readonly columnas = ['fecha', 'tipo', 'motivo', 'cantidad', 'costo', 'saldo', 'referencia'];
  movimientos: MovimientoInventario[] = [];
  cargando = true;

  ngOnInit(): void {
    this.servicio.kardex(this.datos.productoId, this.datos.almacenId).subscribe({
      next: (filas) => {
        this.movimientos = filas;
        this.cargando = false;
      },
      error: () => {
        this.cargando = false;
        this.snackbar.open('No se pudo cargar el kardex del producto', 'Cerrar');
      },
    });
  }

  etiquetaMotivo(motivo: string): string {
    const etiquetas: Record<string, string> = {
      COMPRA: 'Compra',
      VENTA: 'Venta',
      AJUSTE_POSITIVO: 'Ajuste positivo',
      AJUSTE_NEGATIVO: 'Ajuste negativo',
      DEVOLUCION_COMPRA: 'Devolución a proveedor',
    };
    return etiquetas[motivo] ?? motivo;
  }
}
