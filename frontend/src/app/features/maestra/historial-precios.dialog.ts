import { CommonModule, CurrencyPipe, DatePipe } from '@angular/common';
import { Component, ChangeDetectionStrategy, OnInit, inject } from '@angular/core';
import { MatDialogModule, MAT_DIALOG_DATA } from '@angular/material/dialog';
import { MatIconModule } from '@angular/material/icon';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { MatTableModule } from '@angular/material/table';
import { ProveedoresService } from '../../maestra/proveedores.service';
import { HistorialPrecio, Proveedor } from '../../shared/modelos';

@Component({
  selector: 'app-historial-precios',
  changeDetection: ChangeDetectionStrategy.Eager,
  standalone: true,
  imports: [
    CommonModule,
    CurrencyPipe,
    DatePipe,
    MatDialogModule,
    MatTableModule,
    MatProgressSpinnerModule,
    MatIconModule,
  ],
  template: `
    <h2 mat-dialog-title>Historial de precios · {{ proveedor.nombre }}</h2>
    <mat-dialog-content>
      @if (cargando) {
        <div class="centro"><mat-spinner diameter="36" /></div>
      } @else if (registros.length === 0) {
        <div class="centro">
          <mat-icon>history</mat-icon>
          <p>Aún no hay precios registrados. Se alimentan al emitir órdenes y recibir mercancía.</p>
        </div>
      } @else {
        <table mat-table [dataSource]="registros">
          <ng-container matColumnDef="sku">
            <th mat-header-cell *matHeaderCellDef>SKU</th>
            <td mat-cell *matCellDef="let fila">{{ fila.sku }}</td>
          </ng-container>
          <ng-container matColumnDef="precio">
            <th mat-header-cell *matHeaderCellDef>Precio</th>
            <td mat-cell *matCellDef="let fila">{{ fila.precio | currency: 'MXN' : 'symbol' : '1.2-2' }}</td>
          </ng-container>
          <ng-container matColumnDef="fecha">
            <th mat-header-cell *matHeaderCellDef>Fecha</th>
            <td mat-cell *matCellDef="let fila">{{ fila.fecha | date: 'medium' }}</td>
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
    .centro {
      display: flex; flex-direction: column; align-items: center; gap: 8px;
      padding: 32px 0; color: #6d6a7c;
    }
  `,
})
export class HistorialPreciosDialog implements OnInit {
  private readonly data = inject<{ proveedor: Proveedor }>(MAT_DIALOG_DATA);
  private readonly servicio = inject(ProveedoresService);

  readonly proveedor = this.data.proveedor;
  readonly columnas = ['sku', 'precio', 'fecha'];
  registros: HistorialPrecio[] = [];
  cargando = true;

  ngOnInit(): void {
    this.servicio.historialPrecios(this.proveedor.id).subscribe({
      next: (registros) => {
        this.registros = registros;
        this.cargando = false;
      },
      error: () => (this.cargando = false),
    });
  }
}
