import { Component, ChangeDetectionStrategy, OnInit, inject } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatDialogModule, MatDialogRef } from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatIconModule } from '@angular/material/icon';
import { MatSelectModule } from '@angular/material/select';
import { MatSnackBar } from '@angular/material/snack-bar';
import { AlmacenesService } from '../../maestra/almacenes.service';
import { Almacen } from '../../shared/modelos';
import { InventarioService } from './inventario.service';

@Component({
  selector: 'app-conteo-form',
  changeDetection: ChangeDetectionStrategy.Eager,
  standalone: true,
  imports: [
    ReactiveFormsModule,
    MatDialogModule,
    MatFormFieldModule,
    MatSelectModule,
    MatButtonModule,
    MatIconModule,
  ],
  template: `
    <h2 mat-dialog-title>Programar conteo cíclico</h2>
    <mat-dialog-content>
      <p class="intro">
        Se tomará una fotografía del stock actual de todos los productos con existencia
        en el almacén. Después podrás capturar las cantidades físicas y cerrar el conteo
        para generar los ajustes por diferencia.
      </p>

      <form [formGroup]="formulario" class="rejilla">
        <mat-form-field appearance="outline" subscriptSizing="dynamic">
          <mat-label>Almacén</mat-label>
          <mat-select formControlName="almacenId">
            @for (almacen of almacenes; track almacen.id) {
              <mat-option [value]="almacen.id">{{ almacen.nombre }}</mat-option>
            }
          </mat-select>
          @if (formulario.controls.almacenId.hasError('required')) {
            <mat-error>Selecciona el almacén</mat-error>
          }
        </mat-form-field>

        <mat-form-field appearance="outline" subscriptSizing="dynamic">
          <mat-label>Clase ABC</mat-label>
          <mat-select formControlName="claseAbc">
            <mat-option value="A">Clase A · alta rotación</mat-option>
            <mat-option value="B">Clase B · rotación media</mat-option>
            <mat-option value="C">Clase C · baja rotación</mat-option>
          </mat-select>
          @if (formulario.controls.claseAbc.hasError('required')) {
            <mat-error>Selecciona la clase ABC</mat-error>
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
        {{ guardando ? 'Programando…' : 'Programar conteo' }}
      </button>
    </mat-dialog-actions>
  `,
  styles: `
    .intro { margin: 0 0 16px; color: #5f5b6d; font-size: 12.5px; line-height: 1.5; }
    .rejilla { display: grid; grid-template-columns: minmax(0, 1fr) minmax(0, 1fr); gap: 8px 18px; }
    @media (max-width: 560px) { .rejilla { grid-template-columns: minmax(0, 1fr); } }
  `,
})
export class ConteoFormDialog implements OnInit {
  private readonly dialogRef = inject(MatDialogRef<ConteoFormDialog>);
  private readonly servicio = inject(InventarioService);
  private readonly almacenesService = inject(AlmacenesService);
  private readonly snackbar = inject(MatSnackBar);

  readonly formulario = inject(FormBuilder).nonNullable.group({
    almacenId: [null as number | null, Validators.required],
    claseAbc: ['A', Validators.required],
  });

  almacenes: Almacen[] = [];
  guardando = false;

  ngOnInit(): void {
    this.almacenesService.listar({ size: 200 }).subscribe({
      next: (pagina) => (this.almacenes = pagina.contenido.filter((a) => a.activo)),
    });
  }

  guardar(): void {
    if (this.formulario.invalid) {
      this.formulario.markAllAsTouched();
      return;
    }
    const valores = this.formulario.getRawValue();
    this.guardando = true;
    this.servicio
      .crearConteo({
        almacenId: valores.almacenId as number,
        claseAbc: valores.claseAbc,
      })
      .subscribe({
        next: () => this.dialogRef.close(true),
        error: (error) => {
          this.guardando = false;
          this.snackbar.open(
            error?.error?.message ?? 'No se pudo programar el conteo',
            'Cerrar',
          );
        },
      });
  }
}
