import { Component, ChangeDetectionStrategy, inject } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MAT_DIALOG_DATA, MatDialogModule, MatDialogRef } from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { Requisicion } from '../../shared/modelos';

@Component({
  selector: 'app-rechazo-requisicion',
  changeDetection: ChangeDetectionStrategy.Eager,
  standalone: true,
  imports: [ReactiveFormsModule, MatDialogModule, MatFormFieldModule, MatInputModule, MatButtonModule],
  template: `
    <h2 mat-dialog-title>Rechazar {{ requisicion.numero }}</h2>
    <mat-dialog-content>
      <mat-form-field appearance="outline" class="ancho" subscriptSizing="dynamic">
        <mat-label>Motivo del rechazo</mat-label>
        <textarea matInput rows="3" formControlName="motivo" placeholder="Ej. Presupuesto insuficiente, proveedor sin existencias…"></textarea>
        <mat-error>El motivo es obligatorio (RF-008.1)</mat-error>
        <mat-hint>Este motivo queda registrado en la bitácora de auditoría</mat-hint>
      </mat-form-field>
    </mat-dialog-content>
    <mat-dialog-actions align="end">
      <button mat-button mat-dialog-close>Cancelar</button>
      <button
        mat-flat-button
        color="warn"
        [disabled]="formulario.invalid"
        (click)="confirmar()"
      >
        Rechazar requisición
      </button>
    </mat-dialog-actions>
  `,
  styles: `
    .ancho { width: 100%; }
  `,
})
export class RechazoRequisicionDialog {
  private readonly dialogRef = inject(MatDialogRef<RechazoRequisicionDialog>);
  readonly data = inject<{ requisicion: Requisicion }>(MAT_DIALOG_DATA);
  readonly requisicion = this.data.requisicion;

  readonly formulario = inject(FormBuilder).nonNullable.group({
    motivo: ['', Validators.required],
  });

  confirmar(): void {
    if (this.formulario.invalid) {
      return;
    }
    this.dialogRef.close(this.formulario.controls.motivo.value);
  }
}
