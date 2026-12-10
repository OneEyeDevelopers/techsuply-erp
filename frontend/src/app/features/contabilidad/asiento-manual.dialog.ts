import { CurrencyPipe } from '@angular/common';
import { Component, ChangeDetectionStrategy, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MAT_DIALOG_DATA, MatDialogModule, MatDialogRef } from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatIconModule } from '@angular/material/icon';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { AsientoManualInput, CuentaContable } from '../../contabilidad/contabilidad.service';

interface LineaFormulario {
  codigoCuenta: string;
  debe: number;
  haber: number;
}

@Component({
  selector: 'app-asiento-manual-dialog',
  changeDetection: ChangeDetectionStrategy.Eager,
  standalone: true,
  imports: [
    CurrencyPipe,
    FormsModule,
    MatDialogModule,
    MatFormFieldModule,
    MatInputModule,
    MatSelectModule,
    MatButtonModule,
    MatIconModule,
  ],
  template: `
    <h2 mat-dialog-title>Registrar asiento contable manual</h2>
    <mat-dialog-content class="contenido-dialog">
      <div class="fila-cabecera">
        <mat-form-field appearance="outline">
          <mat-label>Fecha del asiento</mat-label>
          <input matInput type="date" [(ngModel)]="fecha" required />
        </mat-form-field>
        <mat-form-field appearance="outline" class="descripcion">
          <mat-label>Concepto / Descripción</mat-label>
          <input matInput [(ngModel)]="descripcion" maxlength="300" required />
        </mat-form-field>
      </div>

      <table class="tabla-partidas">
        <thead>
          <tr>
            <th>Cuenta contable</th>
            <th class="num">Debe (Cargo)</th>
            <th class="num">Haber (Abono)</th>
            <th></th>
          </tr>
        </thead>
        <tbody>
          @for (linea of lineas; track $index; let i = $index) {
            <tr>
              <td>
                <mat-form-field appearance="outline" class="campo-cuenta">
                  <mat-select [(ngModel)]="linea.codigoCuenta" placeholder="Selecciona cuenta">
                    @for (c of cuentasAfectables; track c.id) {
                      <mat-option [value]="c.codigo">{{ c.codigo }} · {{ c.nombre }}</mat-option>
                    }
                  </mat-select>
                </mat-form-field>
              </td>
              <td>
                <mat-form-field appearance="outline" class="campo-monto">
                  <input matInput type="number" min="0" step="0.01" [(ngModel)]="linea.debe" />
                </mat-form-field>
              </td>
              <td>
                <mat-form-field appearance="outline" class="campo-monto">
                  <input matInput type="number" min="0" step="0.01" [(ngModel)]="linea.haber" />
                </mat-form-field>
              </td>
              <td>
                <button
                  mat-icon-button
                  color="warn"
                  type="button"
                  [disabled]="lineas.length <= 2"
                  (click)="quitarLinea(i)"
                >
                  <mat-icon>delete</mat-icon>
                </button>
              </td>
            </tr>
          }
        </tbody>
      </table>

      <div class="pie-partidas">
        <button mat-stroked-button type="button" (click)="agregarLinea()">
          <mat-icon>add</mat-icon> Agregar partida
        </button>

        <div class="totales" [class.cuadrado]="estaCuadrado" [class.descuadrado]="!estaCuadrado">
          <span>Debe: <strong>{{ totalDebe | currency: 'MXN' }}</strong></span>
          <span>Haber: <strong>{{ totalHaber | currency: 'MXN' }}</strong></span>
          <span>
            {{ estaCuadrado ? 'Partida doble cuadrada' : 'Diferencia: ' + (diferencia | currency: 'MXN') }}
          </span>
        </div>
      </div>
    </mat-dialog-content>
    <mat-dialog-actions align="end">
      <button mat-button mat-dialog-close>Cancelar</button>
      <button mat-flat-button color="primary" [disabled]="!puedeGuardar" (click)="guardar()">
        Guardar asiento
      </button>
    </mat-dialog-actions>
  `,
  styles: `
    .contenido-dialog { display: flex; flex-direction: column; gap: 12px; min-width: 680px; }
    .fila-cabecera { display: flex; gap: 12px; margin-top: 6px; }
    .descripcion { flex: 1; }
    .tabla-partidas { width: 100%; border-collapse: collapse; }
    .tabla-partidas th { text-align: left; font-size: 12px; color: #5b21b6; padding-bottom: 4px; }
    .tabla-partidas th.num { text-align: right; }
    .campo-cuenta { width: 320px; }
    .campo-monto { width: 135px; }
    .pie-partidas { display: flex; justify-content: space-between; align-items: center; margin-top: 8px; }
    .totales {
      display: flex; gap: 16px; padding: 8px 14px; border-radius: 10px; font-size: 13px;
    }
    .totales.cuadrado { background: #ecfdf5; color: #065f46; }
    .totales.descuadrado { background: #fef2f2; color: #991b1b; }
  `,
})
export class AsientoManualDialog {
  private readonly ref = inject(MatDialogRef<AsientoManualDialog>);
  readonly data = inject<{ cuentas: CuentaContable[] }>(MAT_DIALOG_DATA);

  readonly cuentasAfectables = this.data.cuentas.filter((c) => c.aceptaMovimientos && c.activa);
  fecha = new Date().toISOString().slice(0, 10);
  descripcion = '';
  lineas: LineaFormulario[] = [
    { codigoCuenta: '', debe: 0, haber: 0 },
    { codigoCuenta: '', debe: 0, haber: 0 },
  ];

  get totalDebe(): number {
    return this.lineas.reduce((acc, l) => acc + (Number(l.debe) || 0), 0);
  }

  get totalHaber(): number {
    return this.lineas.reduce((acc, l) => acc + (Number(l.haber) || 0), 0);
  }

  get diferencia(): number {
    return Math.abs(this.totalDebe - this.totalHaber);
  }

  get estaCuadrado(): boolean {
    return this.totalDebe > 0 && this.diferencia < 0.005;
  }

  get puedeGuardar(): boolean {
    return (
      Boolean(this.fecha) &&
      this.descripcion.trim().length > 0 &&
      this.estaCuadrado &&
      this.lineas.every(
        (l) => Boolean(l.codigoCuenta) && ((Number(l.debe) || 0) > 0 || (Number(l.haber) || 0) > 0),
      )
    );
  }

  agregarLinea(): void {
    this.lineas.push({ codigoCuenta: '', debe: 0, haber: 0 });
  }

  quitarLinea(indice: number): void {
    if (this.lineas.length > 2) {
      this.lineas.splice(indice, 1);
    }
  }

  guardar(): void {
    if (!this.puedeGuardar) return;
    const payload: AsientoManualInput = {
      fecha: this.fecha,
      descripcion: this.descripcion.trim(),
      partidas: this.lineas.map((l) => ({
        codigoCuenta: l.codigoCuenta,
        debe: Number(l.debe) || 0,
        haber: Number(l.haber) || 0,
      })),
    };
    this.ref.close(payload);
  }
}
