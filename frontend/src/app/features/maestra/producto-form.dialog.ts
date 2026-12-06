import { CommonModule } from '@angular/common';
import { Component, ChangeDetectionStrategy, OnInit, inject } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import {
  MAT_DIALOG_DATA,
  MatDialogModule,
  MatDialogRef,
} from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatIconModule } from '@angular/material/icon';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { MatSnackBar } from '@angular/material/snack-bar';
import { LineasService } from '../../maestra/lineas.service';
import { ProductosService } from '../../maestra/productos.service';
import { ProveedoresService } from '../../maestra/proveedores.service';
import { LineaProducto, Producto, ProductoInput, Proveedor } from '../../shared/modelos';

const UNIDADES = ['pieza', 'caja', 'paquete', 'juego', 'metro', 'kilogramo', 'litro', 'rollo', 'unidad'];

@Component({
  selector: 'app-producto-form',
  changeDetection: ChangeDetectionStrategy.Eager,
  standalone: true,
  imports: [
    CommonModule,
    ReactiveFormsModule,
    MatDialogModule,
    MatFormFieldModule,
    MatInputModule,
    MatSelectModule,
    MatButtonModule,
    MatIconModule,
  ],
  template: `
    <h2 mat-dialog-title>
      {{ producto ? 'Editar producto' : 'Nuevo producto' }}
    </h2>
    <mat-dialog-content>
      <form [formGroup]="formulario" class="rejilla">
        <mat-form-field appearance="outline" class="ancho" subscriptSizing="dynamic">
          <mat-label>SKU</mat-label>
          <input matInput formControlName="sku" [placeholder]="producto ? '' : 'Se genera automáticamente al guardar'" />
          <mat-hint>
            <mat-icon class="hint-icono">auto_awesome</mat-icon>
            {{ producto ? 'El SKU es inmutable (RN-M01)' : 'El sistema lo asigna con el prefijo de la línea' }}
          </mat-hint>
        </mat-form-field>

        <mat-form-field appearance="outline" class="ancho" subscriptSizing="dynamic">
          <mat-label>Descripción</mat-label>
          <textarea
            matInput
            formControlName="descripcion"
            maxlength="200"
            rows="2"
            placeholder="Ej. Router WiFi 6 AX3000"
          ></textarea>
          <mat-hint align="end">
            {{ formulario.controls.descripcion.value.length }}/200
          </mat-hint>
          @if (formulario.controls.descripcion.hasError('required')) {
            <mat-error>La descripción es obligatoria</mat-error>
          }
          @if (formulario.controls.descripcion.hasError('minlength')) {
            <mat-error>Describe el producto con al menos 3 caracteres</mat-error>
          }
          @if (formulario.controls.descripcion.hasError('maxlength')) {
            <mat-error>La descripción admite máximo 200 caracteres</mat-error>
          }
        </mat-form-field>

        <mat-form-field appearance="outline" subscriptSizing="dynamic">
          <mat-label>Unidad de medida</mat-label>
          <mat-select formControlName="unidadMedida">
            @for (unidad of unidades; track unidad) {
              <mat-option [value]="unidad">{{ unidad }}</mat-option>
            }
          </mat-select>
          <mat-error>Selecciona una unidad de medida</mat-error>
        </mat-form-field>

        <mat-form-field appearance="outline" subscriptSizing="dynamic">
          <mat-label>Línea de producto</mat-label>
          <mat-select formControlName="lineaProductoId">
            @for (linea of lineas; track linea.id) {
              <mat-option [value]="linea.id">
                {{ linea.codigo }} · {{ linea.nombre }}
              </mat-option>
            }
          </mat-select>
          <mat-error>Selecciona la línea del producto</mat-error>
        </mat-form-field>

        <mat-form-field appearance="outline" subscriptSizing="dynamic">
          <mat-label>Precio (MXN)</mat-label>
          <input matInput type="number" min="0" formControlName="precio" placeholder="Ej. 1500.00" />
          @if (formulario.controls.precio.hasError('required')) {
            <mat-error>El precio es obligatorio</mat-error>
          }
          @if (formulario.controls.precio.hasError('min')) {
            <mat-error>El precio no puede ser negativo</mat-error>
          }
        </mat-form-field>

        <mat-form-field appearance="outline" subscriptSizing="dynamic">
          <mat-label>Tasa de IVA %</mat-label>
          <input matInput type="number" min="0" max="100" formControlName="tasaIva" placeholder="Ej. 16" />
          @if (formulario.controls.tasaIva.hasError('required')) {
            <mat-error>La tasa de IVA es obligatoria</mat-error>
          }
          @if (formulario.controls.tasaIva.hasError('min') || formulario.controls.tasaIva.hasError('max')) {
            <mat-error>La tasa debe estar entre 0 y 100</mat-error>
          }
        </mat-form-field>

        <mat-form-field appearance="outline" subscriptSizing="dynamic">
          <mat-label>Proveedor principal</mat-label>
          <mat-select formControlName="proveedorPrincipalId">
            <mat-option [value]="0">Sin proveedor principal</mat-option>
            @for (proveedor of proveedores; track proveedor.id) {
              <mat-option [value]="proveedor.id">{{ proveedor.nombre }}</mat-option>
            }
          </mat-select>
          <mat-hint>Se usa para proponer la orden de compra automática</mat-hint>
        </mat-form-field>

        <mat-form-field appearance="outline" subscriptSizing="dynamic">
          <mat-label>Umbral mínimo</mat-label>
          <input matInput type="number" min="0" formControlName="umbralMinimo" placeholder="Ej. 10" />
          <mat-hint>Al bajar de aquí se dispara la requisición</mat-hint>
          @if (formulario.controls.umbralMinimo.hasError('min')) {
            <mat-error>No puede ser negativo</mat-error>
          }
        </mat-form-field>

        <mat-form-field appearance="outline" subscriptSizing="dynamic">
          <mat-label>Cantidad de reorden</mat-label>
          <input matInput type="number" min="1" formControlName="cantidadReorden" placeholder="Ej. 50" />
          <mat-hint>Cantidad sugerida en la requisición automática</mat-hint>
          @if (formulario.controls.cantidadReorden.hasError('min')) {
            <mat-error>Debe ser mayor que 0</mat-error>
          }
        </mat-form-field>

        <mat-form-field appearance="outline" subscriptSizing="dynamic">
          <mat-label>Stock de seguridad</mat-label>
          <input matInput type="number" min="0" formControlName="stockSeguridad" placeholder="Ej. 5" />
          @if (formulario.controls.stockSeguridad.hasError('min')) {
            <mat-error>No puede ser negativo</mat-error>
          }
        </mat-form-field>

        <mat-form-field appearance="outline" subscriptSizing="dynamic">
          <mat-label>Código anterior</mat-label>
          <input matInput formControlName="codigoAnterior" placeholder="Ej. LEG-8823" />
          <mat-hint>Opcional · código del sistema anterior</mat-hint>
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
        {{ producto ? 'Guardar cambios' : 'Crear producto' }}
      </button>
    </mat-dialog-actions>
  `,
  styles: `
    .rejilla { display: grid; grid-template-columns: minmax(0, 1fr) minmax(0, 1fr); gap: 6px 18px; }
    .ancho { grid-column: 1 / -1; }
    .hint-icono { font-size: 14px; width: 14px; height: 14px; vertical-align: -2px; color: #7c3aed; }
    @media (max-width: 640px) {
      .rejilla { grid-template-columns: minmax(0, 1fr); }
      .ancho { grid-column: auto; }
    }
  `,
})
export class ProductoFormDialog implements OnInit {
  private readonly dialogRef = inject(MatDialogRef<ProductoFormDialog>);
  private readonly data = inject<{ producto?: Producto | null }>(MAT_DIALOG_DATA, {
    optional: true,
  });
  private readonly servicio = inject(ProductosService);
  private readonly lineasService = inject(LineasService);
  private readonly proveedoresService = inject(ProveedoresService);
  private readonly snackbar = inject(MatSnackBar);

  readonly producto = this.data?.producto ?? null;
  readonly unidades = UNIDADES;
  lineas: LineaProducto[] = [];
  proveedores: Proveedor[] = [];
  guardando = false;

  readonly formulario = inject(FormBuilder).nonNullable.group({
    sku: [{ value: this.producto?.sku ?? '', disabled: true }],
    descripcion: [
      this.producto?.descripcion ?? '',
      [Validators.required, Validators.minLength(3), Validators.maxLength(200)],
    ],
    unidadMedida: [this.producto?.unidadMedida ?? 'pieza', Validators.required],
    precio: [this.producto?.precio ?? 0, [Validators.required, Validators.min(0)]],
    tasaIva: [this.producto?.tasaIva ?? 16, [Validators.required, Validators.min(0), Validators.max(100)]],
    lineaProductoId: [this.producto?.lineaProductoId ?? null as number | null, Validators.required],
    proveedorPrincipalId: [this.producto?.proveedorPrincipalId ?? 0],
    umbralMinimo: [this.producto?.umbralMinimo ?? null as number | null, Validators.min(0)],
    cantidadReorden: [this.producto?.cantidadReorden ?? null as number | null, Validators.min(1)],
    stockSeguridad: [this.producto?.stockSeguridad ?? null as number | null, Validators.min(0)],
    codigoAnterior: [this.producto?.codigoAnterior ?? ''],
  });

  ngOnInit(): void {
    this.lineasService.todas().subscribe({
      next: (pagina) => (this.lineas = pagina.contenido.filter((linea) => linea.activo)),
    });
    this.proveedoresService.listar({ size: 500 }).subscribe({
      next: (pagina) => (this.proveedores = pagina.contenido.filter((p) => p.activo)),
    });
  }

  guardar(): void {
    if (this.formulario.invalid) {
      this.formulario.markAllAsTouched();
      return;
    }
    const valores = this.formulario.getRawValue();
    const dto: ProductoInput = {
      descripcion: valores.descripcion,
      unidadMedida: valores.unidadMedida,
      precio: valores.precio,
      tasaIva: valores.tasaIva,
      lineaProductoId: valores.lineaProductoId as number,
      proveedorPrincipalId: valores.proveedorPrincipalId === 0 ? null : valores.proveedorPrincipalId,
      umbralMinimo: valores.umbralMinimo,
      cantidadReorden: valores.cantidadReorden,
      stockSeguridad: valores.stockSeguridad,
      codigoAnterior: valores.codigoAnterior || null,
    };
    // El SKU siempre lo asigna el sistema (RN-M01); nunca se envía.

    this.guardando = true;
    const accion = this.producto
      ? this.servicio.actualizar(this.producto.id, dto)
      : this.servicio.crear(dto);

    accion.subscribe({
      next: () => this.dialogRef.close(true),
      error: (error) => {
        this.guardando = false;
        this.snackbar.open(error?.error?.message ?? 'No se pudo guardar el producto', 'Cerrar');
      },
    });
  }
}
