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
import { AlmacenesService } from '../../maestra/almacenes.service';
import { Almacen, AlmacenInput } from '../../shared/modelos';

@Component({
  selector: 'app-almacen-form',
  changeDetection: ChangeDetectionStrategy.Eager,
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, MatDialogModule, MatFormFieldModule, MatInputModule, MatButtonModule],
  template: `
    <h2 mat-dialog-title>{{ almacen ? 'Editar almacén' : 'Nuevo almacén' }}</h2>
    <mat-dialog-content>
      <form [formGroup]="formulario" class="rejilla">
        <mat-form-field appearance="outline" subscriptSizing="dynamic">
          <mat-label>Código</mat-label>
          <input matInput formControlName="codigo" placeholder="Ej. ALM-NORTE" />
          <mat-error>El código es obligatorio</mat-error>
        </mat-form-field>
        <mat-form-field appearance="outline" subscriptSizing="dynamic">
          <mat-label>Capacidad</mat-label>
          <input matInput type="number" min="1" formControlName="capacidad" placeholder="Ej. 1000" />
          @if (formulario.controls.capacidad.hasError('required')) {
            <mat-error>La capacidad es obligatoria</mat-error>
          }
          @if (formulario.controls.capacidad.hasError('min')) {
            <mat-error>Debe ser mayor que 0</mat-error>
          }
        </mat-form-field>
        <mat-form-field appearance="outline" class="ancho" subscriptSizing="dynamic">
          <mat-label>Nombre</mat-label>
          <input matInput formControlName="nombre" placeholder="Ej. Bodega Norte" />
          <mat-error>El nombre es obligatorio</mat-error>
        </mat-form-field>
        <mat-form-field appearance="outline" class="ancho" subscriptSizing="dynamic">
          <mat-label>Ubicación</mat-label>
          <input matInput formControlName="ubicacion" placeholder="Ej. Parque Industrial, nave 4" />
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
        {{ almacen ? 'Guardar cambios' : 'Crear almacén' }}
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
export class AlmacenFormDialog {
  private readonly dialogRef = inject(MatDialogRef<AlmacenFormDialog>);
  private readonly data = inject<{ almacen?: Almacen | null }>(MAT_DIALOG_DATA, {
    optional: true,
  });
  private readonly servicio = inject(AlmacenesService);
  private readonly snackbar = inject(MatSnackBar);

  readonly almacen = this.data?.almacen ?? null;
  guardando = false;

  readonly formulario = inject(FormBuilder).nonNullable.group({
    codigo: [this.almacen?.codigo ?? '', Validators.required],
    nombre: [this.almacen?.nombre ?? '', Validators.required],
    ubicacion: [this.almacen?.ubicacion ?? ''],
    capacidad: [this.almacen?.capacidad ?? 100, [Validators.required, Validators.min(1)]],
  });

  guardar(): void {
    if (this.formulario.invalid) {
      this.formulario.markAllAsTouched();
      return;
    }
    const valores = this.formulario.getRawValue();
    const dto: AlmacenInput = {
      codigo: valores.codigo,
      nombre: valores.nombre,
      ubicacion: valores.ubicacion || null,
      capacidad: valores.capacidad,
    };

    this.guardando = true;
    const accion = this.almacen
      ? this.servicio.actualizar(this.almacen.id, dto)
      : this.servicio.crear(dto);

    accion.subscribe({
      next: () => this.dialogRef.close(true),
      error: (error) => {
        this.guardando = false;
        this.snackbar.open(error?.error?.message ?? 'No se pudo guardar el almacén', 'Cerrar');
      },
    });
  }
}
