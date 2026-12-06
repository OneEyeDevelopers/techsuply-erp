import { Component, ChangeDetectionStrategy, OnInit, inject } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatDialogModule, MatDialogRef, MAT_DIALOG_DATA } from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { MatSnackBar } from '@angular/material/snack-bar';
import { RecepcionesService } from '../../compras/recepciones.service';
import { Recepcion } from '../../shared/modelos';

/**
 * RN-C08: devolución a proveedor contra una recepción confirmada.
 * El sistema registra la salida de inventario con motivo DEVOLUCION_COMPRA
 * y publica el evento para que contabilidad cancele la parte proporcional
 * de la cuenta por pagar.
 */
@Component({
  selector: 'app-devolucion-form',
  changeDetection: ChangeDetectionStrategy.Eager,
  standalone: true,
  imports: [
    ReactiveFormsModule,
    MatDialogModule,
    MatFormFieldModule,
    MatInputModule,
    MatSelectModule,
    MatButtonModule,
  ],
  template: `
    <h2 mat-dialog-title>Devolución a proveedor</h2>
    <mat-dialog-content>
      <p class="intro">
        Devolución contra <strong>{{ recepcion.numero }}</strong>. La salida se registra
        en el kardex con motivo «Devolución a proveedor» y reduce el stock del almacén.
      </p>

      <form [formGroup]="formulario" class="rejilla">
        <mat-form-field appearance="outline" class="ancho" subscriptSizing="dynamic">
          <mat-label>Línea recibida</mat-label>
          <mat-select formControlName="detalleRecepcionId">
            @for (linea of lineasDevolvibles; track linea.detalleRecepcionId) {
              <mat-option [value]="linea.detalleRecepcionId">
                {{ linea.sku }} · {{ linea.descripcion }} (recibidas {{ linea.cantidad }})
              </mat-option>
            }
          </mat-select>
          @if (formulario.controls.detalleRecepcionId.hasError('required')) {
            <mat-error>Selecciona la línea a devolver</mat-error>
          }
        </mat-form-field>

        <mat-form-field appearance="outline" subscriptSizing="dynamic">
          <mat-label>Cantidad</mat-label>
          <input matInput type="number" min="1" formControlName="cantidad"
            placeholder="Ej. 1" [max]="maximaCantidad" />
          <mat-hint>Máximo {{ maximaCantidad }}</mat-hint>
          @if (formulario.controls.cantidad.hasError('required')) {
            <mat-error>La cantidad es obligatoria</mat-error>
          }
          @if (formulario.controls.cantidad.hasError('min')) {
            <mat-error>Debe ser mayor que 0</mat-error>
          }
          @if (formulario.controls.cantidad.hasError('max')) {
            <mat-error>No puedes devolver más de lo recibido</mat-error>
          }
        </mat-form-field>

        <mat-form-field appearance="outline" class="ancho" subscriptSizing="dynamic">
          <mat-label>Motivo</mat-label>
          <textarea matInput rows="2" maxlength="300" formControlName="motivo"
            placeholder="Ej. Producto dañado, no cumple especificaciones…"></textarea>
          <mat-hint align="end">{{ formulario.controls.motivo.value.length }}/300</mat-hint>
          @if (formulario.controls.motivo.hasError('required')) {
            <mat-error>Explica el motivo de la devolución</mat-error>
          }
        </mat-form-field>
      </form>
    </mat-dialog-content>
    <mat-dialog-actions align="end">
      <button mat-button mat-dialog-close>Cancelar</button>
      <button
        mat-flat-button
        color="primary"
        [disabled]="formulario.invalid || guardando"
        (click)="guardar()"
      >
        {{ guardando ? 'Guardando…' : 'Registrar devolución' }}
      </button>
    </mat-dialog-actions>
  `,
  styles: `
    .intro { margin: 0 0 14px; color: #5f5b6d; font-size: 12.5px; line-height: 1.5; }
    .rejilla { display: grid; grid-template-columns: minmax(0, 1fr) 150px; gap: 6px 18px; }
    .ancho { grid-column: 1 / -1; }
  `,
})
export class DevolucionFormDialog implements OnInit {
  private readonly dialogRef = inject(MatDialogRef<DevolucionFormDialog>);
  private readonly data = inject<{ recepcion: Recepcion }>(MAT_DIALOG_DATA);
  private readonly servicio = inject(RecepcionesService);
  private readonly snackbar = inject(MatSnackBar);

  readonly recepcion = this.data.recepcion;
  guardando = false;

  readonly formulario = inject(FormBuilder).nonNullable.group({
    detalleRecepcionId: [null as number | null, Validators.required],
    cantidad: [1, [Validators.required, Validators.min(1)]],
    motivo: ['', [Validators.required, Validators.maxLength(300)]],
  });

  ngOnInit(): void {
    this.formulario.controls.detalleRecepcionId.valueChanges.subscribe(() => {
      this.formulario.controls.cantidad.updateValueAndValidity();
    });
  }

  get lineasDevolvibles() {
    return this.recepcion.detalles.filter((linea) => linea.estadoCalidad === 'ACEPTADA');
  }

  get maximaCantidad(): number {
    const linea = this.recepcion.detalles.find(
      (item) => item.detalleRecepcionId === this.formulario.controls.detalleRecepcionId.value,
    );
    return linea?.cantidad ?? 0;
  }

  guardar(): void {
    if (this.formulario.invalid) {
      this.formulario.markAllAsTouched();
      return;
    }
    const valores = this.formulario.getRawValue();
    this.guardando = true;
    this.servicio
      .crearDevolucion({
        recepcionId: this.recepcion.id,
        detalleRecepcionId: valores.detalleRecepcionId as number,
        cantidad: valores.cantidad,
        motivo: valores.motivo,
      })
      .subscribe({
        next: () => {
          this.snackbar.open('Devolución registrada: salida aplicada al inventario', 'Cerrar', {
            duration: 4000,
          });
          this.dialogRef.close(true);
        },
        error: (error) => {
          this.guardando = false;
          this.snackbar.open(
            error?.error?.message ?? 'No se pudo registrar la devolución',
            'Cerrar',
          );
        },
      });
  }
}
