import { CommonModule, CurrencyPipe } from '@angular/common';
import { Component, ChangeDetectionStrategy, OnInit, inject } from '@angular/core';
import { FormArray, FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatDialogModule, MatDialogRef } from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatIconModule } from '@angular/material/icon';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { MatSnackBar } from '@angular/material/snack-bar';
import { ClientesService } from '../../maestra/clientes.service';
import { ProductosService } from '../../maestra/productos.service';
import { Cliente, Producto } from '../../shared/modelos';
import { CotizacionesService } from '../../ventas/cotizaciones.service';

@Component({
  selector: 'app-cotizacion-form',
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
    <h2 mat-dialog-title>Nueva cotización</h2>
    <mat-dialog-content>
      <p class="nota">Se creará en estado borrador tomando el precio e IVA vigentes del catálogo.</p>
      <form [formGroup]="formulario">
        <div class="cabecera-form">
          <mat-form-field appearance="outline" subscriptSizing="dynamic">
            <mat-label>Cliente</mat-label>
            <mat-select formControlName="clienteId">
              @for (cliente of clientes; track cliente.id) {
                <mat-option [value]="cliente.id">{{ cliente.nombre }}</mat-option>
              }
            </mat-select>
            <mat-error>Selecciona un cliente</mat-error>
          </mat-form-field>

          <mat-form-field appearance="outline" subscriptSizing="dynamic">
            <mat-label>ID Vendedor</mat-label>
            <input matInput type="number" min="1" formControlName="vendedorId" placeholder="Ej. 1" />
            <mat-error>El vendedor es obligatorio</mat-error>
          </mat-form-field>

          <mat-form-field appearance="outline" subscriptSizing="dynamic">
            <mat-label>Vigencia hasta</mat-label>
            <input matInput type="date" formControlName="fechaVigencia" />
            <mat-error>La fecha de vigencia es obligatoria</mat-error>
          </mat-form-field>
        </div>

        <div formArrayName="detalles">
          @for (linea of detalles.controls; track $index; let i = $index) {
            <div class="linea" [formGroupName]="i">
              <mat-form-field appearance="outline" subscriptSizing="dynamic" class="producto">
                <mat-label>Producto</mat-label>
                <mat-select formControlName="productoId">
                  @for (producto of productos; track producto.id) {
                    <mat-option [value]="producto.id">
                      {{ producto.sku }} · {{ producto.descripcion }} ({{ producto.precio | currency:'MXN' }})
                    </mat-option>
                  }
                </mat-select>
                <mat-error>Selecciona un producto</mat-error>
              </mat-form-field>
              <mat-form-field appearance="outline" subscriptSizing="dynamic" class="cantidad">
                <mat-label>Cantidad</mat-label>
                <input matInput type="number" min="1" formControlName="cantidad" />
              </mat-form-field>
              <mat-form-field appearance="outline" subscriptSizing="dynamic" class="descuento">
                <mat-label>Desc. %</mat-label>
                <input matInput type="number" min="0" max="100" formControlName="descuentoPct" />
              </mat-form-field>
              <button
                mat-icon-button
                color="warn"
                matTooltip="Quitar línea"
                [disabled]="detalles.length === 1"
                (click)="detalles.removeAt(i)"
              >
                <mat-icon>delete</mat-icon>
              </button>
            </div>
          }
        </div>
        <button mat-button type="button" (click)="agregarLinea()">
          <mat-icon>add</mat-icon> Agregar producto
        </button>

        <p class="total-estimado">
          Total estimado (con IVA):
          <strong>{{ totalEstimado | currency: 'MXN' : 'symbol' : '1.2-2' }}</strong>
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
        Crear cotización
      </button>
    </mat-dialog-actions>
  `,
  styles: `
    .nota { color: var(--texto-suave); font-size: 13px; }
    .cabecera-form { display: grid; grid-template-columns: 2fr 1fr 1.2fr; gap: 12px; margin-bottom: 12px; }
    .linea { display: flex; align-items: center; gap: 10px; margin-bottom: 8px; }
    .producto { flex: 1 1 auto; }
    .cantidad { width: 105px; }
    .descuento { width: 105px; }
    .total-estimado { text-align: right; color: var(--texto-suave); font-size: 13px; }
  `,
})
export class CotizacionFormDialog implements OnInit {
  private readonly dialogRef = inject(MatDialogRef<CotizacionFormDialog>);
  private readonly servicio = inject(CotizacionesService);
  private readonly clientesService = inject(ClientesService);
  private readonly productosService = inject(ProductosService);
  private readonly snackbar = inject(MatSnackBar);
  private readonly fb = inject(FormBuilder);

  clientes: Cliente[] = [];
  productos: Producto[] = [];
  guardando = false;

  readonly fechaPorDefecto = new Date(Date.now() + 15 * 86400000).toISOString().slice(0, 10);

  // eslint-disable-next-line @typescript-eslint/no-explicit-any
  readonly formulario = this.fb.nonNullable.group({
    clienteId: [null as number | null, Validators.required],
    vendedorId: [1, [Validators.required, Validators.min(1)]],
    fechaVigencia: [this.fechaPorDefecto, Validators.required],
    detalles: this.fb.array([] as any[]),
  });

  get detalles(): FormArray {
    return this.formulario.controls.detalles;
  }

  get totalEstimado(): number {
    return this.detalles.getRawValue().reduce((suma, linea) => {
      const prod = this.productos.find((p) => p.id === linea.productoId);
      if (!prod) return suma;
      const bruto = prod.precio * (linea.cantidad ?? 0);
      const sub = bruto * (1 - (linea.descuentoPct ?? 0) / 100);
      const iva = sub * ((prod.tasaIva ?? 0) / 100);
      return suma + sub + iva;
    }, 0);
  }

  ngOnInit(): void {
    this.clientesService.listar({ size: 500 }).subscribe({
      next: (pagina) => (this.clientes = pagina.contenido.filter((c) => c.activo)),
    });
    this.productosService.listar({ size: 500 }).subscribe({
      next: (pagina) => (this.productos = pagina.contenido.filter((p) => p.activo)),
    });
    this.agregarLinea();
  }

  agregarLinea(): void {
    this.detalles.push(
      this.fb.nonNullable.group({
        productoId: [null as number | null, Validators.required],
        cantidad: [1, [Validators.required, Validators.min(1)]],
        descuentoPct: [0, [Validators.required, Validators.min(0), Validators.max(100)]],
      }),
    );
  }

  guardar(): void {
    if (this.formulario.invalid) {
      this.formulario.markAllAsTouched();
      return;
    }
    const valores = this.formulario.getRawValue();
    this.guardando = true;
    this.servicio
      .crear({
        clienteId: valores.clienteId as number,
        vendedorId: valores.vendedorId,
        fechaVigencia: valores.fechaVigencia,
        detalles: this.detalles.getRawValue().map((linea) => ({
          productoId: linea.productoId as number,
          cantidad: linea.cantidad as number,
          descuentoPct: linea.descuentoPct as number,
        })),
      })
      .subscribe({
        next: () => this.dialogRef.close(true),
        error: (error) => {
          this.guardando = false;
          this.snackbar.open(error?.error?.message ?? 'No se pudo crear la cotización', 'Cerrar');
        },
      });
  }
}
