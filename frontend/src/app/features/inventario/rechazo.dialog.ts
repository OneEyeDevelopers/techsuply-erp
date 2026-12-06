import { Component, ChangeDetectionStrategy, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MAT_DIALOG_DATA, MatDialogModule, MatDialogRef } from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';

export interface DatosRechazo {
  numero: string;
}

@Component({
  selector: 'app-rechazo-dialog',
  changeDetection: ChangeDetectionStrategy.Eager,
  standalone: true,
  imports: [FormsModule, MatDialogModule, MatFormFieldModule, MatInputModule, MatButtonModule],
  template: `
    <h2 mat-dialog-title>Rechazar {{ datos.numero }}</h2>
    <mat-dialog-content>
      <p>Indica el motivo por el que rechazas este ajuste. El solicitante podrá consultarlo.</p>
      <mat-form-field appearance="outline" class="ancho" subscriptSizing="dynamic">
        <mat-label>Motivo del rechazo</mat-label>
        <textarea matInput rows="3" maxlength="300" [(ngModel)]="motivo" placeholder="Ej. No coincide con la evidencia física"></textarea>
      </mat-form-field>
    </mat-dialog-content>
    <mat-dialog-actions align="end">
      <button mat-button mat-dialog-close>Cancelar</button>
      <button mat-flat-button color="warn" [disabled]="!motivo.trim()" (click)="rechazar()">
        Rechazar ajuste
      </button>
    </mat-dialog-actions>
  `,
  styles: `
    p { color: #5f5b6d; font-size: 13px; }
    .ancho { width: 100%; }
  `,
})
export class RechazoDialog {
  readonly datos = inject<DatosRechazo>(MAT_DIALOG_DATA);
  private readonly dialogRef = inject(MatDialogRef<RechazoDialog>);
  motivo = '';

  rechazar(): void {
    this.dialogRef.close(this.motivo.trim());
  }
}
