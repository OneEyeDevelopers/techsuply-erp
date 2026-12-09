import { CommonModule } from '@angular/common';
import { Component, ChangeDetectionStrategy, inject } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MAT_DIALOG_DATA, MatDialogModule, MatDialogRef } from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSnackBar } from '@angular/material/snack-bar';
import { ClientesService } from '../../maestra/clientes.service';
import { Cliente, ClienteInput } from '../../shared/modelos';

@Component({
  selector: 'app-cliente-form',
  changeDetection: ChangeDetectionStrategy.Eager,
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, MatDialogModule, MatFormFieldModule, MatInputModule, MatButtonModule],
  template: `
    <h2 mat-dialog-title>{{ cliente ? 'Editar cliente' : 'Nuevo cliente' }}</h2>
    <mat-dialog-content>
      <form [formGroup]="formulario" class="rejilla">
        <mat-form-field appearance="outline" class="ancho" subscriptSizing="dynamic">
          <mat-label>Nombre o razón social</mat-label>
          <input matInput formControlName="nombre" placeholder="Ej. Comercializadora del Golfo S.A." />
          <mat-error>El nombre es obligatorio</mat-error>
        </mat-form-field>
        <mat-form-field appearance="outline" subscriptSizing="dynamic">
          <mat-label>Identificador fiscal (RFC)</mat-label>
          <input matInput formControlName="identificadorFiscal" placeholder="Ej. CGO990101ABC" />
        </mat-form-field>
        <mat-form-field appearance="outline" subscriptSizing="dynamic">
          <mat-label>Contacto</mat-label>
          <input matInput formControlName="contacto" placeholder="Ej. Laura Méndez" />
        </mat-form-field>
        <mat-form-field appearance="outline" subscriptSizing="dynamic">
          <mat-label>Teléfono</mat-label>
          <input matInput formControlName="telefono" placeholder="Ej. 272-100-2030" />
        </mat-form-field>
        <mat-form-field appearance="outline" subscriptSizing="dynamic">
          <mat-label>Correo</mat-label>
          <input matInput type="email" formControlName="correo" placeholder="Ej. compras@cliente.com" />
          <mat-error>Ingresa un correo válido</mat-error>
        </mat-form-field>
        <mat-form-field appearance="outline" class="ancho" subscriptSizing="dynamic">
          <mat-label>Dirección fiscal o de entrega</mat-label>
          <input matInput formControlName="direccion" placeholder="Ej. Blvd. Oriente 450" />
        </mat-form-field>
        <mat-form-field appearance="outline" subscriptSizing="dynamic">
          <mat-label>Límite de crédito (MXN)</mat-label>
          <input matInput type="number" min="0" formControlName="limiteCredito" placeholder="Ej. 50000" />
          <mat-error>Ingresa un límite válido</mat-error>
        </mat-form-field>
        <mat-form-field appearance="outline" subscriptSizing="dynamic">
          <mat-label>Plazo de crédito (días)</mat-label>
          <input matInput type="number" min="0" formControlName="plazoCreditoDias" placeholder="Ej. 30" />
          <mat-error>Ingresa un plazo válido</mat-error>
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
        {{ cliente ? 'Guardar cambios' : 'Crear cliente' }}
      </button>
    </mat-dialog-actions>
  `,
  styles: `
    .rejilla { display: grid; grid-template-columns: minmax(0, 1fr) minmax(0, 1fr); gap: 10px 18px; padding-top: 4px; }
    .ancho { grid-column: 1 / -1; }
    @media (max-width: 640px) {
      .rejilla { grid-template-columns: minmax(0, 1fr); }
      .ancho { grid-column: auto; }
    }
  `,
})
export class ClienteFormDialog {
  private readonly dialogRef = inject(MatDialogRef<ClienteFormDialog>);
  private readonly data = inject<{ cliente?: Cliente | null }>(MAT_DIALOG_DATA, { optional: true });
  private readonly servicio = inject(ClientesService);
  private readonly snackbar = inject(MatSnackBar);

  readonly cliente = this.data?.cliente ?? null;
  guardando = false;

  readonly formulario = inject(FormBuilder).nonNullable.group({
    nombre: [this.cliente?.nombre ?? '', Validators.required],
    identificadorFiscal: [this.cliente?.identificadorFiscal ?? ''],
    contacto: [this.cliente?.contacto ?? ''],
    telefono: [this.cliente?.telefono ?? ''],
    correo: [this.cliente?.correo ?? '', Validators.email],
    direccion: [this.cliente?.direccion ?? ''],
    limiteCredito: [this.cliente?.limiteCredito ?? 25000, [Validators.required, Validators.min(0)]],
    plazoCreditoDias: [this.cliente?.plazoCreditoDias ?? 30, [Validators.required, Validators.min(0)]],
  });

  guardar(): void {
    if (this.formulario.invalid) {
      this.formulario.markAllAsTouched();
      return;
    }
    const valores = this.formulario.getRawValue();
    const dto: ClienteInput = {
      nombre: valores.nombre,
      identificadorFiscal: valores.identificadorFiscal || null,
      contacto: valores.contacto || null,
      telefono: valores.telefono || null,
      correo: valores.correo || null,
      direccion: valores.direccion || null,
      limiteCredito: valores.limiteCredito,
      plazoCreditoDias: valores.plazoCreditoDias,
    };

    this.guardando = true;
    const accion = this.cliente
      ? this.servicio.actualizar(this.cliente.id, dto)
      : this.servicio.crear(dto);

    accion.subscribe({
      next: () => this.dialogRef.close(true),
      error: (error) => {
        this.guardando = false;
        this.snackbar.open(error?.error?.message ?? 'No se pudo guardar el cliente', 'Cerrar');
      },
    });
  }
}
