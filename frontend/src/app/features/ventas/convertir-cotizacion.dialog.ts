import { CommonModule } from '@angular/common';
import { Component, ChangeDetectionStrategy, OnInit, inject } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MAT_DIALOG_DATA, MatDialogModule, MatDialogRef } from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatSelectModule } from '@angular/material/select';
import { MatSnackBar } from '@angular/material/snack-bar';
import { AlmacenesService } from '../../maestra/almacenes.service';
import { Almacen, CanalVenta, Cotizacion } from '../../shared/modelos';
import { CotizacionesService } from '../../ventas/cotizaciones.service';

@Component({
  selector: 'app-convertir-cotizacion',
  changeDetection: ChangeDetectionStrategy.Eager,
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, MatDialogModule, MatFormFieldModule, MatSelectModule, MatButtonModule],
  template: `
    <h2 mat-dialog-title>Convertir {{ cotizacion.numero }} a Orden de Venta</h2>
    <mat-dialog-content>
      <p class="nota">Selecciona el almacén de surtido y el canal comercial para generar la orden en borrador.</p>
      <form [formGroup]="formulario" class="rejilla">
        <mat-form-field appearance="outline" subscriptSizing="dynamic">
          <mat-label>Almacén de surtido</mat-label>
          <mat-select formControlName="almacenId">
            @for (almacen of almacenes; track almacen.id) {
              <mat-option [value]="almacen.id">{{ almacen.codigo }} · {{ almacen.nombre }}</mat-option>
            }
          </mat-select>
          <mat-error>Selecciona un almacén</mat-error>
        </mat-form-field>

        <mat-form-field appearance="outline" subscriptSizing="dynamic">
          <mat-label>Canal de venta</mat-label>
          <mat-select formControlName="canal">
            <mat-option value="INTERNO">Interno</mat-option>
            <mat-option value="PORTAL">Portal</mat-option>
          </mat-select>
        </mat-form-field>
      </form>
    </mat-dialog-content>
    <mat-dialog-actions align="end">
      <button mat-button mat-dialog-close>Cancelar</button>
      <button
        mat-flat-button
        color="primary"
        [disabled]="formulario.invalid || guardando"
        (click)="convertir()"
      >
        Convertir a Orden de Venta
      </button>
    </mat-dialog-actions>
  `,
  styles: `
    .nota { color: var(--texto-suave); font-size: 13px; margin-bottom: 12px; }
    .rejilla { display: grid; grid-template-columns: 1fr 1fr; gap: 14px; }
  `,
})
export class ConvertirCotizacionDialog implements OnInit {
  private readonly dialogRef = inject(MatDialogRef<ConvertirCotizacionDialog>);
  private readonly data = inject<{ cotizacion: Cotizacion }>(MAT_DIALOG_DATA);
  private readonly servicio = inject(CotizacionesService);
  private readonly almacenesService = inject(AlmacenesService);
  private readonly snackbar = inject(MatSnackBar);

  readonly cotizacion = this.data.cotizacion;
  almacenes: Almacen[] = [];
  guardando = false;

  readonly formulario = inject(FormBuilder).nonNullable.group({
    almacenId: [null as number | null, Validators.required],
    canal: ['INTERNO' as CanalVenta, Validators.required],
  });

  ngOnInit(): void {
    this.almacenesService.listar({ size: 200 }).subscribe({
      next: (pagina) => (this.almacenes = pagina.contenido.filter((a) => a.activo)),
    });
  }

  convertir(): void {
    if (this.formulario.invalid) {
      this.formulario.markAllAsTouched();
      return;
    }
    const valores = this.formulario.getRawValue();
    this.guardando = true;
    this.servicio
      .convertir(this.cotizacion.id, {
        almacenId: valores.almacenId as number,
        canal: valores.canal,
      })
      .subscribe({
        next: (orden) => this.dialogRef.close(orden),
        error: (error) => {
          this.guardando = false;
          this.snackbar.open(error?.error?.message ?? 'No se pudo convertir la cotización', 'Cerrar');
        },
      });
  }
}
