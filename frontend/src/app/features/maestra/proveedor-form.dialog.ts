import { CommonModule } from '@angular/common';
import { Component, ChangeDetectionStrategy, inject } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import {
  MAT_DIALOG_DATA,
  MatDialogModule,
  MatDialogRef,
} from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSnackBar } from '@angular/material/snack-bar';
import { ProveedoresService } from '../../maestra/proveedores.service';
import { Proveedor, ProveedorInput } from '../../shared/modelos';

@Component({
  selector: 'app-proveedor-form',
  changeDetection: ChangeDetectionStrategy.Eager,
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, MatDialogModule, MatFormFieldModule, MatInputModule, MatButtonModule],
  template: `
    <h2 mat-dialog-title>{{ proveedor ? 'Editar proveedor' : 'Nuevo proveedor' }}</h2>
    <mat-dialog-content>
      <form [formGroup]="formulario" class="rejilla">
        <mat-form-field appearance="outline" class="ancho" subscriptSizing="dynamic">
          <mat-label>Razón social</mat-label>
          <input matInput formControlName="nombre" placeholder="Ej. TechImport S.A." />
          <mat-error>La razón social es obligatoria</mat-error>
        </mat-form-field>
        <mat-form-field appearance="outline" subscriptSizing="dynamic">
          <mat-label>Identificador fiscal (RFC)</mat-label>
          <input matInput formControlName="identificadorFiscal" placeholder="Ej. TIMP010101A1" />
        </mat-form-field>
        <mat-form-field appearance="outline" subscriptSizing="dynamic">
          <mat-label>Contacto</mat-label>
          <input matInput formControlName="contacto" placeholder="Ej. Ventas Corporativas" />
        </mat-form-field>
        <mat-form-field appearance="outline" subscriptSizing="dynamic">
          <mat-label>Teléfono</mat-label>
          <input matInput formControlName="telefono" placeholder="Ej. 555-123-4567" />
        </mat-form-field>
        <mat-form-field appearance="outline" subscriptSizing="dynamic">
          <mat-label>Correo</mat-label>
          <input matInput type="email" formControlName="correo" placeholder="Ej. ventas@proveedor.com" />
          <mat-error>Ingresa un correo válido</mat-error>
        </mat-form-field>
        <mat-form-field appearance="outline" subscriptSizing="dynamic">
          <mat-label>Dirección</mat-label>
          <input matInput formControlName="direccion" placeholder="Ej. Av. Industrial 123" />
        </mat-form-field>
        <mat-form-field appearance="outline" subscriptSizing="dynamic">
          <mat-label>Días de crédito</mat-label>
          <input matInput type="number" min="0" formControlName="diasCredito" placeholder="Ej. 30" />
          @if (formulario.controls.diasCredito.hasError('required')) {
            <mat-error>Los días de crédito son obligatorios</mat-error>
          }
          @if (formulario.controls.diasCredito.hasError('min')) {
            <mat-error>No puede ser negativo</mat-error>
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
        {{ proveedor ? 'Guardar cambios' : 'Crear proveedor' }}
      </button>
    </mat-dialog-actions>
  `,
  styles: `
    .rejilla { display: grid; grid-template-columns: minmax(0, 1fr) minmax(0, 1fr); gap: 6px 18px; }
    .ancho { grid-column: 1 / -1; }
    @media (max-width: 640px) {
      .rejilla { grid-template-columns: minmax(0, 1fr); }
      .ancho { grid-column: auto; }
    }
  `,
})
export class ProveedorFormDialog {
  private readonly dialogRef = inject(MatDialogRef<ProveedorFormDialog>);
  private readonly data = inject<{ proveedor?: Proveedor | null }>(MAT_DIALOG_DATA, {
    optional: true,
  });
  private readonly servicio = inject(ProveedoresService);
  private readonly snackbar = inject(MatSnackBar);

  readonly proveedor = this.data?.proveedor ?? null;
  guardando = false;

  readonly formulario = inject(FormBuilder).nonNullable.group({
    nombre: [this.proveedor?.nombre ?? '', Validators.required],
    identificadorFiscal: [this.proveedor?.identificadorFiscal ?? ''],
    contacto: [this.proveedor?.contacto ?? ''],
    telefono: [this.proveedor?.telefono ?? ''],
    correo: [this.proveedor?.correo ?? '', Validators.email],
    direccion: [this.proveedor?.direccion ?? ''],
    diasCredito: [this.proveedor?.diasCredito ?? 30, [Validators.required, Validators.min(0)]],
  });

  guardar(): void {
    if (this.formulario.invalid) {
      this.formulario.markAllAsTouched();
      return;
    }
    const valores = this.formulario.getRawValue();
    const dto: ProveedorInput = {
      nombre: valores.nombre,
      identificadorFiscal: valores.identificadorFiscal || null,
      contacto: valores.contacto || null,
      telefono: valores.telefono || null,
      correo: valores.correo || null,
      direccion: valores.direccion || null,
      diasCredito: valores.diasCredito,
    };

    this.guardando = true;
    const accion = this.proveedor
      ? this.servicio.actualizar(this.proveedor.id, dto)
      : this.servicio.crear(dto);

    accion.subscribe({
      next: () => this.dialogRef.close(true),
      error: (error) => {
        this.guardando = false;
        this.snackbar.open(error?.error?.message ?? 'No se pudo guardar el proveedor', 'Cerrar');
      },
    });
  }
}
