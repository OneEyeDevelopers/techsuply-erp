import { CommonModule, CurrencyPipe, DatePipe } from '@angular/common';
import { ChangeDetectionStrategy, Component, inject } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MAT_DIALOG_DATA, MatDialogModule, MatDialogRef } from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { MatSnackBar } from '@angular/material/snack-bar';
import { FacturaVenta, MedioPago } from '../../shared/modelos';
import { FacturasService } from '../../ventas/facturas.service';

export interface RegistrarPagoDialogData {
  factura: FacturaVenta;
  soloLectura?: boolean;
}

@Component({
  selector: 'app-registrar-pago-dialog',
  changeDetection: ChangeDetectionStrategy.Eager,
  standalone: true,
  imports: [
    CommonModule,
    ReactiveFormsModule,
    CurrencyPipe,
    DatePipe,
    MatDialogModule,
    MatButtonModule,
    MatFormFieldModule,
    MatInputModule,
    MatSelectModule,
  ],
  template: `
    <h2 mat-dialog-title>
      {{ data.soloLectura ? 'Detalle de factura y abonos' : 'Registrar cobro' }} · {{ data.factura.numero }}
    </h2>

    <mat-dialog-content>
      <div class="resumen">
        <div><span>Cliente</span><strong>{{ data.factura.clienteNombre }}</strong></div>
        <div><span>Total factura</span><strong>{{ data.factura.total | currency: 'MXN' }}</strong></div>
        <div><span>Saldo pendiente</span><strong class="saldo">{{ data.factura.saldo | currency: 'MXN' }}</strong></div>
      </div>

      @if (!data.soloLectura && data.factura.saldo > 0) {
        <form [formGroup]="form" (ngSubmit)="guardar()" class="formulario">
          <mat-form-field appearance="outline">
            <mat-label>Monto a abonar (MXN)</mat-label>
            <input matInput type="number" step="0.01" formControlName="monto" />
            <mat-hint>Máximo {{ data.factura.saldo | currency: 'MXN' }}</mat-hint>
          </mat-form-field>

          <mat-form-field appearance="outline">
            <mat-label>Medio de pago</mat-label>
            <mat-select formControlName="medio">
              @for (m of medios; track m.valor) {
                <mat-option [value]="m.valor">{{ m.etiqueta }}</mat-option>
              }
            </mat-select>
          </mat-form-field>

          <mat-form-field appearance="outline" class="completo">
            <mat-label>Referencia / Folio bancario (opcional)</mat-label>
            <input matInput formControlName="referencia" maxlength="100" />
          </mat-form-field>
        </form>
      }

      @if (data.factura.pagos.length > 0) {
        <h3>Abonos registrados ({{ data.factura.pagos.length }})</h3>
        <table class="tabla-pagos">
          <thead>
            <tr>
              <th>Fecha</th>
              <th>Medio</th>
              <th>Referencia</th>
              <th class="derecha">Monto</th>
            </tr>
          </thead>
          <tbody>
            @for (p of data.factura.pagos; track p.id) {
              <tr>
                <td>{{ p.fecha | date: 'dd/MM/yyyy' }}</td>
                <td>{{ p.medio }}</td>
                <td>{{ p.referencia || '—' }}</td>
                <td class="derecha">{{ p.monto | currency: 'MXN' }}</td>
              </tr>
            }
          </tbody>
        </table>
      } @else {
        <p class="sin-pagos">Esta factura aún no tiene abonos registrados.</p>
      }
    </mat-dialog-content>

    <mat-dialog-actions align="end">
      <button mat-button mat-dialog-close>Cerrar</button>
      @if (!data.soloLectura && data.factura.saldo > 0) {
        <button
          mat-flat-button
          color="primary"
          [disabled]="form.invalid || guardando"
          (click)="guardar()"
        >
          {{ guardando ? 'Registrando...' : 'Registrar pago' }}
        </button>
      }
    </mat-dialog-actions>
  `,
  styles: `
    .resumen {
      display: grid;
      grid-template-columns: repeat(3, 1fr);
      gap: 12px;
      padding: 12px 14px;
      border-radius: 12px;
      background: #f5f3ff;
      margin-bottom: 16px;
    }
    .resumen div { display: flex; flex-direction: column; gap: 2px; }
    .resumen span { font-size: 11px; color: #6b7280; text-transform: uppercase; }
    .resumen strong { font-size: 14px; color: #1f2937; }
    .resumen strong.saldo { color: #5b21b6; }
    .formulario {
      display: grid;
      grid-template-columns: 1fr 1fr;
      gap: 12px;
      margin-bottom: 12px;
    }
    .completo { grid-column: 1 / -1; }
    h3 { margin: 12px 0 8px; font-size: 13px; color: #374151; }
    .tabla-pagos { width: 100%; border-collapse: collapse; font-size: 13px; }
    .tabla-pagos th, .tabla-pagos td {
      padding: 8px 10px;
      border-bottom: 1px solid #e5e7eb;
      text-align: left;
    }
    .tabla-pagos .derecha { text-align: right; }
    .sin-pagos { font-size: 13px; color: #6b7280; margin: 8px 0; }
  `,
})
export class RegistrarPagoDialog {
  readonly data = inject<RegistrarPagoDialogData>(MAT_DIALOG_DATA);
  private readonly fb = inject(FormBuilder);
  private readonly servicio = inject(FacturasService);
  private readonly dialogRef = inject(MatDialogRef<RegistrarPagoDialog>);
  private readonly snackbar = inject(MatSnackBar);

  guardando = false;

  readonly medios: { valor: MedioPago; etiqueta: string }[] = [
    { valor: 'TRANSFERENCIA', etiqueta: 'Transferencia SPEI' },
    { valor: 'CHEQUE', etiqueta: 'Cheque' },
    { valor: 'EFECTIVO', etiqueta: 'Efectivo' },
    { valor: 'TARJETA', etiqueta: 'Tarjeta' },
  ];

  readonly form = this.fb.nonNullable.group({
    monto: [
      this.data.factura.saldo,
      [Validators.required, Validators.min(0.01), Validators.max(this.data.factura.saldo)],
    ],
    medio: ['TRANSFERENCIA' as MedioPago, [Validators.required]],
    referencia: [''],
  });

  guardar(): void {
    if (this.form.invalid || this.guardando) return;
    this.guardando = true;
    const { monto, medio, referencia } = this.form.getRawValue();
    this.servicio
      .registrarPago(this.data.factura.id, {
        monto: Number(monto),
        medio,
        referencia: referencia.trim() || null,
      })
      .subscribe({
        next: () => {
          this.snackbar.open('Pago registrado y póliza contable generada', 'Cerrar', {
            duration: 3500,
          });
          this.dialogRef.close(true);
        },
        error: (err) => {
          this.guardando = false;
          this.snackbar.open(err?.error?.message ?? 'No se pudo registrar el pago', 'Cerrar');
        },
      });
  }
}
