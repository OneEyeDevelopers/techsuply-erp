import { Component, ChangeDetectionStrategy, OnInit, inject } from '@angular/core';
import { FormArray, FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatDialogModule, MatDialogRef } from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatIconModule } from '@angular/material/icon';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { MatSnackBar } from '@angular/material/snack-bar';
import { ProductosService } from '../../maestra/productos.service';
import { RequisicionesService } from '../../compras/requisiciones.service';
import { Producto } from '../../shared/modelos';

/**
 * Alta manual de una requisición: varias líneas de producto + cantidad.
 */
@Component({
  selector: 'app-requisicion-form',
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
    <h2 mat-dialog-title>Nueva requisición</h2>
    <mat-dialog-content>
      <p class="nota">
        Normalmente el sistema las genera solo cuando el stock baja del umbral; esta opción es
        para solicitarlas manualmente.
      </p>
      <form [formGroup]="formulario">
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
                <input matInput type="number" min="1" formControlName="cantidad" placeholder="Ej. 20" />
                @if ($any(linea).controls.cantidad.hasError('required')) {
                  <mat-error>Obligatoria</mat-error>
                }
                @if ($any(linea).controls.cantidad.hasError('min')) {
                  <mat-error>Mínimo 1</mat-error>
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
        Crear requisición
      </button>
    </mat-dialog-actions>
  `,
  styles: `
    .nota { color: var(--texto-suave); font-size: 13px; }
    .linea { display: flex; align-items: center; gap: 10px; }
    .producto { flex: 1 1 auto; }
    .cantidad { width: 120px; }
  `,
})
export class RequisicionFormDialog implements OnInit {
  private readonly dialogRef = inject(MatDialogRef<RequisicionFormDialog>);
  private readonly servicio = inject(RequisicionesService);
  private readonly productosService = inject(ProductosService);
  private readonly snackbar = inject(MatSnackBar);
  private readonly fb = inject(FormBuilder);

  productos: Producto[] = [];
  guardando = false;

  // eslint-disable-next-line @typescript-eslint/no-explicit-any
  readonly formulario = this.fb.nonNullable.group({
    detalles: this.fb.array([] as any[]),
  });

  get detalles(): FormArray {
    return this.formulario.controls.detalles;
  }

  private nuevaLinea() {
    return this.fb.nonNullable.group({
      productoId: [null as number | null, Validators.required],
      cantidad: [1, [Validators.required, Validators.min(1)]],
    });
  }

  ngOnInit(): void {
    this.productosService.listar({ size: 500 }).subscribe({
      next: (pagina) => (this.productos = pagina.contenido.filter((p) => p.activo)),
    });
    this.agregarLinea();
  }

  agregarLinea(): void {
    this.detalles.push(this.nuevaLinea());
  }

  guardar(): void {
    if (this.formulario.invalid) {
      this.formulario.markAllAsTouched();
      return;
    }
    this.guardando = true;
    this.servicio
      .crear({
        detalles: this.detalles.getRawValue().map((linea) => ({
          productoId: linea.productoId as number,
          cantidad: linea.cantidad as number,
        })),
      })
      .subscribe({
        next: () => this.dialogRef.close(true),
        error: (error) => {
          this.guardando = false;
          this.snackbar.open(error?.error?.message ?? 'No se pudo crear la requisición', 'Cerrar');
        },
      });
  }
}
