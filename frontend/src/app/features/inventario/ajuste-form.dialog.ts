import { Component, ChangeDetectionStrategy, OnInit, inject } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatDialogModule, MatDialogRef } from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatIconModule } from '@angular/material/icon';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { MatSnackBar } from '@angular/material/snack-bar';
import { AlmacenesService } from '../../maestra/almacenes.service';
import { ProductosService } from '../../maestra/productos.service';
import { Almacen, Producto } from '../../shared/modelos';
import { InventarioService } from './inventario.service';

@Component({
  selector: 'app-ajuste-form',
  changeDetection: ChangeDetectionStrategy.Eager,
  standalone: true,
  imports: [
    ReactiveFormsModule,
    MatDialogModule,
    MatFormFieldModule,
    MatInputModule,
    MatSelectModule,
    MatButtonModule,
    MatIconModule,
  ],
  template: `
    <h2 mat-dialog-title>Nuevo ajuste de inventario</h2>
    <mat-dialog-content>
      <p class="intro">
        Registra la diferencia con un motivo claro. Los ajustes con valor superior a
        <strong>$5,000</strong> quedan pendientes de autorización (RN-S11).
      </p>

      <form [formGroup]="formulario" class="rejilla">
        <mat-form-field appearance="outline" class="ancho" subscriptSizing="dynamic">
          <mat-label>Producto</mat-label>
          <mat-select formControlName="productoId">
            @for (producto of productos; track producto.id) {
              <mat-option [value]="producto.id">
                {{ producto.sku }} · {{ producto.descripcion }}
              </mat-option>
            }
          </mat-select>
          @if (formulario.controls.productoId.hasError('required')) {
            <mat-error>Selecciona el producto</mat-error>
          }
        </mat-form-field>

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
          <mat-label>Tipo de ajuste</mat-label>
          <mat-select formControlName="tipo">
            <mat-option value="POSITIVO">Entrada (positivo)</mat-option>
            <mat-option value="NEGATIVO">Salida (negativo)</mat-option>
          </mat-select>
        </mat-form-field>

        <mat-form-field appearance="outline" subscriptSizing="dynamic">
          <mat-label>Cantidad</mat-label>
          <input matInput type="number" min="1" formControlName="cantidad" placeholder="Ej. 5" />
          @if (formulario.controls.cantidad.hasError('required')) {
            <mat-error>La cantidad es obligatoria</mat-error>
          }
          @if (formulario.controls.cantidad.hasError('min')) {
            <mat-error>Debe ser mayor que 0</mat-error>
          }
        </mat-form-field>

        <mat-form-field appearance="outline" class="ancho" subscriptSizing="dynamic">
          <mat-label>Motivo</mat-label>
          <textarea
            matInput
            rows="3"
            maxlength="300"
            formControlName="motivo"
            placeholder="Ej. Mercancía dañada en maniobra, diferencia detectada en conteo…"
          ></textarea>
          <mat-hint align="end">{{ formulario.controls.motivo.value.length }}/300</mat-hint>
          @if (formulario.controls.motivo.hasError('required')) {
            <mat-error>Explica el motivo del ajuste</mat-error>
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
        {{ guardando ? 'Guardando…' : 'Registrar ajuste' }}
      </button>
    </mat-dialog-actions>
  `,
  styles: `
    .intro { margin: 0 0 16px; color: #5f5b6d; font-size: 12.5px; line-height: 1.5; }
    .rejilla { display: grid; grid-template-columns: minmax(0, 1fr) minmax(0, 1fr); gap: 6px 18px; }
    .ancho { grid-column: 1 / -1; }
    @media (max-width: 620px) {
      .rejilla { grid-template-columns: minmax(0, 1fr); }
      .ancho { grid-column: auto; }
    }
  `,
})
export class AjusteFormDialog implements OnInit {
  private readonly dialogRef = inject(MatDialogRef<AjusteFormDialog>);
  private readonly servicio = inject(InventarioService);
  private readonly productosService = inject(ProductosService);
  private readonly almacenesService = inject(AlmacenesService);
  private readonly snackbar = inject(MatSnackBar);

  readonly formulario = inject(FormBuilder).nonNullable.group({
    productoId: [null as number | null, Validators.required],
    almacenId: [null as number | null, Validators.required],
    tipo: ['POSITIVO' as 'POSITIVO' | 'NEGATIVO', Validators.required],
    cantidad: [1, [Validators.required, Validators.min(1)]],
    motivo: ['', [Validators.required, Validators.maxLength(300)]],
  });

  productos: Producto[] = [];
  almacenes: Almacen[] = [];
  guardando = false;

  ngOnInit(): void {
    this.productosService.listar({ size: 500 }).subscribe({
      next: (pagina) => (this.productos = pagina.contenido.filter((p) => p.activo)),
    });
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
      .crearAjuste({
        productoId: valores.productoId as number,
        almacenId: valores.almacenId as number,
        tipo: valores.tipo,
        cantidad: valores.cantidad,
        motivo: valores.motivo.trim(),
      })
      .subscribe({
        next: () => this.dialogRef.close(true),
        error: (error) => {
          this.guardando = false;
          this.snackbar.open(
            error?.error?.message ?? 'No se pudo registrar el ajuste',
            'Cerrar',
          );
        },
      });
  }
}
