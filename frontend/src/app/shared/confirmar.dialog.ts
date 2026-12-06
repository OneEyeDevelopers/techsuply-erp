import { Component, ChangeDetectionStrategy, inject } from '@angular/core';
import { MatButtonModule } from '@angular/material/button';
import { MAT_DIALOG_DATA, MatDialogModule } from '@angular/material/dialog';
import { MatIconModule } from '@angular/material/icon';

export interface DatosConfirmar {
  titulo: string;
  mensaje: string;
  etiquetaConfirmar?: string;
}

/**
 * Diálogo reutilizable de confirmación. Devuelve `true` al confirmar.
 */
@Component({
  selector: 'app-confirmar',
  changeDetection: ChangeDetectionStrategy.Eager,
  standalone: true,
  imports: [MatDialogModule, MatButtonModule, MatIconModule],
  template: `
    <h2 mat-dialog-title>
      <mat-icon class="icono">help_outline</mat-icon>
      {{ datos.titulo }}
    </h2>
    <mat-dialog-content>
      <p>{{ datos.mensaje }}</p>
    </mat-dialog-content>
    <mat-dialog-actions align="end">
      <button mat-button mat-dialog-close>Cancelar</button>
      <button mat-flat-button color="warn" [mat-dialog-close]="true">
        {{ datos.etiquetaConfirmar ?? 'Confirmar' }}
      </button>
    </mat-dialog-actions>
  `,
  styles: `
    .icono { vertical-align: -5px; margin-right: 6px; color: #b45309; }
    p { color: #4b4453; }
  `,
})
export class ConfirmarDialog {
  readonly datos = inject<DatosConfirmar>(MAT_DIALOG_DATA);
}
