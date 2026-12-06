import { Component, ChangeDetectionStrategy, inject } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MAT_DIALOG_DATA, MatDialogModule, MatDialogRef } from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatIconModule } from '@angular/material/icon';
import { MatInputModule } from '@angular/material/input';
import { MatSnackBar } from '@angular/material/snack-bar';
import { AuthService } from '../../core/auth.service';
import { ConteoInventario } from '../../shared/modelos';
import { InventarioService } from './inventario.service';

@Component({
  selector: 'app-conteo-captura',
  changeDetection: ChangeDetectionStrategy.Eager,
  standalone: true,
  imports: [
    ReactiveFormsModule,
    MatDialogModule,
    MatFormFieldModule,
    MatInputModule,
    MatButtonModule,
    MatIconModule,
  ],
  template: `
    <h2 mat-dialog-title class="titulo">
      <mat-icon>fact_check</mat-icon>
      <div>
        <span>Conteo {{ datos.numero }}</span>
        <small>{{ datos.almacen }} · {{ datos.fecha }} · Clase {{ datos.claseAbc }}</small>
      </div>
    </h2>

    <mat-dialog-content>
      @if (datos.estado === 'PROGRAMADO' && puedeCapturar) {
        <p class="nota">
          Captura la cantidad física encontrada. La diferencia se calcula contra la
          existencia del sistema al momento de programar el conteo.
        </p>
      } @else {
        <p class="nota">Consulta de cantidades capturadas y diferencias detectadas.</p>
      }

      <form [formGroup]="formulario">
        <div formArrayName="detalles" class="lineas">
          @for (linea of detalles.controls; track $index; let i = $index) {
            <div class="linea" [formGroupName]="i">
              <div class="producto">
                <strong>{{ $any(linea).controls.sku.value }}</strong>
                <span>{{ $any(linea).controls.descripcion.value }}</span>
              </div>
              <div class="sistema">
                <small> Sistema </small>
                <strong>{{ $any(linea).controls.cantidadSistema.value }}</strong>
              </div>
              <mat-form-field appearance="outline" subscriptSizing="dynamic" class="contada">
                <mat-label>Contada</mat-label>
                <input
                  matInput
                  type="number"
                  min="0"
                  formControlName="cantidadContada"
                  [readonly]="datos.estado !== 'PROGRAMADO' || !puedeCapturar"
                />
                @if ($any(linea).controls.cantidadContada.hasError('min')) {
                  <mat-error>No puede ser negativo</mat-error>
                }
              </mat-form-field>
              <div class="diferencia" [class.alerta]="diferenciaDe(i) !== 0">
                <small>Diferencia</small>
                <strong>{{ diferenciaDe(i) > 0 ? '+' : '' }}{{ diferenciaDe(i) }}</strong>
              </div>
            </div>
          }
        </div>
      </form>
    </mat-dialog-content>

    <mat-dialog-actions align="end">
      <button mat-button mat-dialog-close>Cerrar</button>
      @if (datos.estado === 'PROGRAMADO' && puedeCapturar) {
        <button mat-flat-button color="primary" [disabled]="guardando" (click)="guardar()">
          {{ guardando ? 'Guardando…' : 'Guardar captura' }}
        </button>
      }
      @if (datos.estado === 'CAPTURADO' && puedeCapturar) {
        <button mat-flat-button color="accent" [disabled]="guardando" (click)="cerrarConteo()">
          {{ guardando ? 'Cerrando…' : 'Cerrar conteo y generar ajustes' }}
        </button>
      }
    </mat-dialog-actions>
  `,
  styles: `
    .titulo { display: flex; align-items: center; gap: 10px; }
    .titulo mat-icon { color: #7c3aed; }
    .titulo div { display: flex; flex-direction: column; line-height: 1.25; }
    .titulo small { color: #6d6a7c; font-size: 12px; font-weight: 400; }
    .nota { margin: 0 0 14px; color: #5f5b6d; font-size: 12.5px; }
    .lineas { display: flex; flex-direction: column; gap: 8px; }
    .linea {
      display: grid;
      grid-template-columns: minmax(0, 1fr) 90px 130px 100px;
      align-items: center;
      gap: 12px;
      padding: 10px 12px;
      border: 1px solid #ece8f5;
      border-radius: 12px;
      background: #fbfaff;
    }
    .producto { display: flex; flex-direction: column; min-width: 0; }
    .producto strong { font-size: 12.5px; color: #4c1d95; }
    .producto span {
      font-size: 12px; color: #6d6a7c;
      overflow: hidden; text-overflow: ellipsis; white-space: nowrap;
    }
    .sistema, .diferencia { display: flex; flex-direction: column; align-items: center; }
    .sistema small, .diferencia small { font-size: 10px; color: #8a8798; text-transform: uppercase; }
    .sistema strong { font-size: 14px; }
    .diferencia strong { font-size: 14px; color: #4338ca; }
    .diferencia.alerta strong { color: #b45309; }
    .contada { width: 130px; }
    @media (max-width: 720px) {
      .linea { grid-template-columns: minmax(0, 1fr) 80px; }
      .contada { grid-column: 1 / -1; width: 100%; }
    }
  `,
})
export class ConteoCapturaDialog {
  readonly datos = inject<ConteoInventario>(MAT_DIALOG_DATA);
  private readonly dialogRef = inject(MatDialogRef<ConteoCapturaDialog>);
  private readonly servicio = inject(InventarioService);
  private readonly snackbar = inject(MatSnackBar);
  private readonly fb = inject(FormBuilder);
  private readonly auth = inject(AuthService);

  readonly formulario = this.fb.group({
    detalles: this.fb.array(
      this.datos.detalles.map((detalle) =>
        this.fb.group({
          productoId: [detalle.productoId],
          sku: [detalle.sku],
          descripcion: [detalle.descripcion],
          cantidadSistema: [detalle.cantidadSistema],
          cantidadContada: [
            detalle.cantidadContada ?? detalle.cantidadSistema,
            [Validators.required, Validators.min(0)],
          ],
        }),
      ),
    ),
  });

  guardando = false;

  get puedeCapturar(): boolean {
    return this.auth.tieneAlgunRol(['ADMIN', 'ALMACEN', 'LOGISTICA']);
  }

  get detalles() {
    return this.formulario.controls.detalles;
  }

  diferenciaDe(indice: number): number {
    const grupo = this.detalles.at(indice);
    const sistema = Number(grupo.get('cantidadSistema')?.value ?? 0);
    const contada = Number(grupo.get('cantidadContada')?.value ?? 0);
    return contada - sistema;
  }

  guardar(): void {
    if (this.formulario.invalid) {
      this.formulario.markAllAsTouched();
      return;
    }
    const detalles = this.detalles.getRawValue().map((detalle) => ({
      productoId: detalle.productoId as number,
      cantidadContada: Number(detalle.cantidadContada ?? 0),
    }));
    this.guardando = true;
    this.servicio.capturarConteo(this.datos.id, detalles).subscribe({
      next: () => this.dialogRef.close(true),
      error: (error) => {
        this.guardando = false;
        this.snackbar.open(
          error?.error?.message ?? 'No se pudo guardar la captura del conteo',
          'Cerrar',
        );
      },
    });
  }

  cerrarConteo(): void {
    this.guardando = true;
    this.servicio.cerrarConteo(this.datos.id).subscribe({
      next: () => this.dialogRef.close(true),
      error: (error) => {
        this.guardando = false;
        this.snackbar.open(
          error?.error?.message ?? 'No se pudo cerrar el conteo',
          'Cerrar',
        );
      },
    });
  }
}
