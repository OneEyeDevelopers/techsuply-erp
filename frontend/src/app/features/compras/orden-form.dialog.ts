import { Component, ChangeDetectionStrategy, OnInit, inject } from '@angular/core';
import { CommonModule, CurrencyPipe } from '@angular/common';
import { FormArray, FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatDialogModule, MatDialogRef, MAT_DIALOG_DATA } from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatIconModule } from '@angular/material/icon';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { MatSnackBar } from '@angular/material/snack-bar';
import { OrdenesService } from '../../compras/ordenes.service';
import { ProductosService } from '../../maestra/productos.service';
import { ProveedoresService } from '../../maestra/proveedores.service';
import { OrdenCompra, Producto, Proveedor } from '../../shared/modelos';

/**
 * Alta y edición de órdenes de compra. Solo se pueden modificar en BORRADOR.
 */
@Component({
  selector: 'app-orden-form',
  changeDetection: ChangeDetectionStrategy.Eager,
  standalone: true,
  imports: [
    CommonModule,
    CurrencyPipe,
    ReactiveFormsModule,
    MatDialogModule,
    MatFormFieldModule,
    MatInputModule,
    MatSelectModule,
    MatButtonModule,
    MatIconModule,
  ],
  template: `
    <h2 mat-dialog-title>{{ orden ? 'Editar orden ' + orden.numero : 'Nueva orden de compra' }}</h2>
    <mat-dialog-content>
      @if (orden) {
        <p class="nota">La orden está en borrador; al emitirla dejará de ser editable.</p>
      }
      <form [formGroup]="formulario">
        <mat-form-field appearance="outline" class="ancho" subscriptSizing="dynamic">
          <mat-label>Proveedor</mat-label>
          <mat-select formControlName="proveedorId">
            @for (proveedor of proveedores; track proveedor.id) {
              <mat-option [value]="proveedor.id">{{ proveedor.nombre }}</mat-option>
            }
          </mat-select>
          <mat-error>Selecciona un proveedor</mat-error>
        </mat-form-field>

        <div formArrayName="detalles">
          @for (linea of detalles.controls; track $index; let i = $index) {
            <div class="linea" [formGroupName]="i">
              <mat-form-field appearance="outline" subscriptSizing="dynamic" class="producto">
                <mat-label>Producto</mat-label>
                <mat-select formControlName="productoId">
                  @for (producto of productos; track producto.id) {
                    <mat-option [value]="producto.id">
                      {{ producto.sku }} · {{ producto.descripcion }}
                    </mat-option>
                  }
                </mat-select>
                <mat-error>Selecciona un producto</mat-error>
              </mat-form-field>
              <mat-form-field appearance="outline" subscriptSizing="dynamic" class="cantidad">
                <mat-label>Cantidad</mat-label>
                <input matInput type="number" min="1" formControlName="cantidad" placeholder="Ej. 10" />
                @if ($any(linea).controls.cantidad.hasError('required')) {
                  <mat-error>Obligatoria</mat-error>
                }
                @if ($any(linea).controls.cantidad.hasError('min')) {
                  <mat-error>Mínimo 1</mat-error>
                }
              </mat-form-field>
              <mat-form-field appearance="outline" subscriptSizing="dynamic" class="precio">
                <mat-label>Precio unit.</mat-label>
                <input matInput type="number" min="0" formControlName="precioUnitario" placeholder="Ej. 1500" />
                @if ($any(linea).controls.precioUnitario.hasError('required')) {
                  <mat-error>Obligatorio</mat-error>
                }
                @if ($any(linea).controls.precioUnitario.hasError('min')) {
                  <mat-error>No negativo</mat-error>
                }
              </mat-form-field>
              <button
                mat-icon-button
                color="warn"
                matTooltip="Quitar línea"
                [disabled]="detalles.length === 1"
                (click)="detalles.removeAt(i)"
              >
                <mat-icon>delete_outline</mat-icon>
              </button>
            </div>
          }
        </div>
        <button mat-button type="button" (click)="agregarLinea()">
          <mat-icon>add</mat-icon> Agregar producto
        </button>

        <p class="total-estimado">
          Subtotal estimado (sin IVA):
          <strong>{{ subtotalEstimado | currency: 'MXN' : 'symbol' : '1.2-2' }}</strong>
        </p>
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
        {{ orden ? 'Guardar borrador' : 'Crear orden en borrador' }}
      </button>
    </mat-dialog-actions>
  `,
  styles: `
    .nota { color: var(--texto-suave); font-size: 13px; }
    .linea { display: flex; align-items: center; gap: 10px; }
    .producto { flex: 1 1 auto; }
    .cantidad { width: 110px; }
    .precio { width: 150px; }
    .total-estimado { text-align: right; color: var(--texto-suave); font-size: 13px; }
    .ancho { width: 100%; }
  `,
})
export class OrdenFormDialog implements OnInit {
  private readonly dialogRef = inject(MatDialogRef<OrdenFormDialog>);
  private readonly data = inject<{ orden?: OrdenCompra | null }>(MAT_DIALOG_DATA, {
    optional: true,
  });
  private readonly servicio = inject(OrdenesService);
  private readonly productosService = inject(ProductosService);
  private readonly proveedoresService = inject(ProveedoresService);
  private readonly snackbar = inject(MatSnackBar);
  private readonly fb = inject(FormBuilder);

  readonly orden = this.data?.orden ?? null;
  productos: Producto[] = [];
  proveedores: Proveedor[] = [];
  guardando = false;

  // eslint-disable-next-line @typescript-eslint/no-explicit-any
  readonly formulario = this.fb.nonNullable.group({
    proveedorId: [this.orden?.proveedorId ?? null as number | null, Validators.required],
    detalles: this.fb.array([] as any[]),
  });

  get detalles(): FormArray {
    return this.formulario.controls.detalles;
  }

  get subtotalEstimado(): number {
    return this.detalles.getRawValue().reduce(
      (suma, linea) => suma + (linea.cantidad ?? 0) * (linea.precioUnitario ?? 0),
      0,
    );
  }

  private nuevaLinea(productoId: number | null, cantidad: number, precio: number) {
    return this.fb.nonNullable.group({
      productoId: [productoId, Validators.required],
      cantidad: [cantidad, [Validators.required, Validators.min(1)]],
      precioUnitario: [precio, [Validators.required, Validators.min(0)]],
    });
  }

  ngOnInit(): void {
    this.productosService.listar({ size: 500 }).subscribe({
      next: (pagina) => (this.productos = pagina.contenido.filter((p) => p.activo)),
    });
    this.proveedoresService.listar({ size: 500 }).subscribe({
      next: (pagina) => (this.proveedores = pagina.contenido.filter((p) => p.activo)),
    });

    if (this.orden && this.orden.detalles.length > 0) {
      this.orden.detalles.forEach((detalle) =>
        this.detalles.push(
          this.nuevaLinea(detalle.productoId, detalle.cantidad, detalle.precioUnitario),
        ),
      );
    } else {
      this.agregarLinea();
    }
  }

  agregarLinea(): void {
    this.detalles.push(this.nuevaLinea(null, 1, 0));
  }

  guardar(): void {
    if (this.formulario.invalid) {
      this.formulario.markAllAsTouched();
      return;
    }
    const valores = this.formulario.getRawValue();
    const dto = {
      proveedorId: valores.proveedorId as number,
      detalles: this.detalles.getRawValue().map((linea) => ({
        productoId: linea.productoId as number,
        cantidad: linea.cantidad as number,
        precioUnitario: linea.precioUnitario as number,
      })),
    };

    this.guardando = true;
    const accion = this.orden
      ? this.servicio.actualizarBorrador(this.orden.id, dto)
      : this.servicio.crear(dto);

    accion.subscribe({
      next: () => this.dialogRef.close(true),
      error: (error) => {
        this.guardando = false;
        this.snackbar.open(error?.error?.message ?? 'No se pudo guardar la orden', 'Cerrar');
      },
    });
  }
}
