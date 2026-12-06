import { Component, ChangeDetectionStrategy, OnInit, inject } from '@angular/core';
import { CommonModule, CurrencyPipe } from '@angular/common';
import { FormArray, FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatDialogModule, MatDialogRef } from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatIconModule } from '@angular/material/icon';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { MatSnackBar } from '@angular/material/snack-bar';
import { OrdenesService } from '../../compras/ordenes.service';
import { RecepcionesService } from '../../compras/recepciones.service';
import { AlmacenesService } from '../../maestra/almacenes.service';
import { Almacen, DetalleOC, OrdenCompra } from '../../shared/modelos';

/**
 * Registro de recepción contra una orden: líneas con cantidad pendiente,
 * precio recibido, calidad y motivo de rechazo.
 */
@Component({
  selector: 'app-recepcion-form',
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
    <h2 mat-dialog-title>Registrar recepción</h2>
    <mat-dialog-content>
      <form [formGroup]="formulario">
        <div class="selectores">
          <mat-form-field appearance="outline" subscriptSizing="dynamic" class="orden">
            <mat-label>Orden de compra</mat-label>
            <mat-select formControlName="ordenId" (selectionChange)="cargarOrden($event.value)">
              @for (orden of ordenes; track orden.id) {
                <mat-option [value]="orden.id">
                  {{ orden.numero }} · {{ orden.estado }}
                </mat-option>
              }
            </mat-select>
            <mat-error>Selecciona la orden a recibir</mat-error>
          </mat-form-field>
          <mat-form-field appearance="outline" subscriptSizing="dynamic" class="almacen">
            <mat-label>Almacén de destino</mat-label>
            <mat-select formControlName="almacenId">
              @for (almacen of almacenes; track almacen.id) {
                <mat-option [value]="almacen.id">{{ almacen.nombre }}</mat-option>
              }
            </mat-select>
            <mat-error>Selecciona el almacén</mat-error>
          </mat-form-field>
        </div>

        @if (detallesOrden.length > 0) {
          <div formArrayName="detalles">
            @for (linea of detalles.controls; track $index; let i = $index) {
              <div class="linea" [formGroupName]="i">
                <div class="info-producto">
                  <strong>{{ $any(linea).controls.descripcion.value }}</strong>
                  <span>Pendiente: {{ $any(linea).controls.pendiente.value }} ·
                    precio de orden: {{ $any(linea).controls.precioOrden.value | currency: 'MXN' : 'symbol' : '1.2-2' }}</span>
                </div>
                <mat-form-field appearance="outline" subscriptSizing="dynamic" class="cantidad">
                  <mat-label>Cantidad</mat-label>
                  <input matInput type="number" min="1" formControlName="cantidadRecibida" />
                  @if ($any(linea).controls.cantidadRecibida.hasError('required')) {
                    <mat-error>Obligatoria</mat-error>
                  }
                  @if ($any(linea).controls.cantidadRecibida.hasError('min')) {
                    <mat-error>Mínimo 1</mat-error>
                  }
                  @if ($any(linea).controls.cantidadRecibida.hasError('max')) {
                    <mat-error>Supera lo pendiente</mat-error>
                  }
                </mat-form-field>
                <mat-form-field appearance="outline" subscriptSizing="dynamic" class="precio">
                  <mat-label>Precio recibido</mat-label>
                  <input matInput type="number" min="0" formControlName="precioUnitarioRecibido" />
                  @if ($any(linea).controls.precioUnitarioRecibido.hasError('min')) {
                    <mat-error>No negativo</mat-error>
                  }
                </mat-form-field>
                <mat-form-field appearance="outline" subscriptSizing="dynamic" class="calidad">
                  <mat-label>Calidad</mat-label>
                  <mat-select formControlName="estadoCalidad">
                    <mat-option value="ACEPTADA">Aceptada</mat-option>
                    <mat-option value="RECHAZADA">Rechazada</mat-option>
                    <mat-option value="EN_INSPECCION">En inspección</mat-option>
                  </mat-select>
                </mat-form-field>
                @if ($any(linea).controls.estadoCalidad.value === 'RECHAZADA') {
                  <mat-form-field appearance="outline" subscriptSizing="dynamic" class="motivo">
                    <mat-label>Motivo del rechazo</mat-label>
                    <input matInput formControlName="motivoRechazo" placeholder="Ej. Empaque dañado" />
                    <mat-error>El motivo es obligatorio si se rechaza</mat-error>
                  </mat-form-field>
                }
              </div>
            }
          </div>
        } @else if (formulario.controls.ordenId.value) {
          <p class="nota">La orden seleccionada no tiene líneas pendientes por recibir.</p>
        }
      </form>
    </mat-dialog-content>
    <mat-dialog-actions align="end">
      <button mat-button mat-dialog-close>Cancelar</button>
      <button
        mat-flat-button
        color="primary"
        [disabled]="formulario.invalid || guardando || detallesOrden.length === 0"
        (click)="guardar()"
      >
        Registrar recepción
      </button>
    </mat-dialog-actions>
  `,
  styles: `
    .selectores { display: grid; grid-template-columns: 1.2fr 1fr; gap: 0 20px; }
    .linea {
      display: grid; grid-template-columns: 1.4fr 110px 140px 150px 1fr;
      gap: 10px; align-items: center;
      border: 1px solid var(--borde-suave); border-radius: 12px;
      padding: 10px; margin-bottom: 10px; background: #fbfaff;
    }
    .info-producto { display: flex; flex-direction: column; line-height: 1.3; }
    .info-producto span { font-size: 11px; color: var(--texto-suave); }
    .nota { color: var(--texto-suave); }
    .motivo { grid-column: 2 / -1; }
  `,
})
export class RecepcionFormDialog implements OnInit {
  private readonly dialogRef = inject(MatDialogRef<RecepcionFormDialog>);
  private readonly recepcionesService = inject(RecepcionesService);
  private readonly ordenesService = inject(OrdenesService);
  private readonly almacenesService = inject(AlmacenesService);
  private readonly snackbar = inject(MatSnackBar);
  private readonly fb = inject(FormBuilder);

  ordenes: OrdenCompra[] = [];
  almacenes: Almacen[] = [];
  detallesOrden: DetalleOC[] = [];
  guardando = false;

  // eslint-disable-next-line @typescript-eslint/no-explicit-any
  readonly formulario = this.fb.nonNullable.group({
    ordenId: [null as number | null, Validators.required],
    almacenId: [null as number | null, Validators.required],
    detalles: this.fb.array([] as any[]),
  });

  get detalles(): FormArray {
    return this.formulario.controls.detalles;
  }

  ngOnInit(): void {
    this.ordenesService.listar({ size: 500 }).subscribe({
      next: (pagina) =>
        (this.ordenes = pagina.contenido.filter(
          (o) => o.estado === 'EMITIDA' || o.estado === 'ENVIADA' || o.estado === 'PARCIALMENTE_RECIBIDA',
        )),
    });
    this.almacenesService.listar({ size: 500 }).subscribe({
      next: (pagina) => (this.almacenes = pagina.contenido.filter((a) => a.activo)),
    });
  }

  cargarOrden(ordenId: number): void {
    this.detalles.clear();
    this.detallesOrden = [];
    this.ordenesService.obtener(ordenId).subscribe({
      next: (orden) => {
        this.detallesOrden = orden.detalles.filter((d) => d.cantidadPendiente > 0);
        this.detallesOrden.forEach((detalle) =>
          this.detalles.push(this.nuevaLinea(detalle)),
        );
      },
      error: () => this.snackbar.open('No se pudo cargar la orden', 'Cerrar'),
    });
  }

  private nuevaLinea(detalle: DetalleOC) {
    const linea = this.fb.nonNullable.group({
      detalleOcId: [detalle.id, Validators.required],
      descripcion: [`Producto #${detalle.productoId}`],
      pendiente: [detalle.cantidadPendiente],
      precioOrden: [detalle.precioUnitario],
      cantidadRecibida: [
        detalle.cantidadPendiente,
        [Validators.required, Validators.min(1), Validators.max(detalle.cantidadPendiente)],
      ],
      precioUnitarioRecibido: [detalle.precioUnitario, [Validators.min(0)]],
      estadoCalidad: ['ACEPTADA', Validators.required],
      motivoRechazo: [''],
    });
    // Si la calidad es RECHAZADA, el motivo se vuelve obligatorio.
    linea.controls.estadoCalidad.valueChanges.subscribe((calidad) => {
      const motivo = linea.controls.motivoRechazo;
      if (calidad === 'RECHAZADA') {
        motivo.setValidators(Validators.required);
      } else {
        motivo.clearValidators();
      }
      motivo.updateValueAndValidity();
    });
    return linea;
  }

  guardar(): void {
    if (this.formulario.invalid) {
      this.formulario.markAllAsTouched();
      return;
    }
    const valores = this.formulario.getRawValue();
    this.guardando = true;
    this.recepcionesService
      .registrar(valores.ordenId as number, {
        almacenId: valores.almacenId as number,
        detalles: this.detalles.getRawValue().map((linea) => ({
          detalleOcId: linea.detalleOcId as number,
          cantidadRecibida: linea.cantidadRecibida as number,
          precioUnitarioRecibido: linea.precioUnitarioRecibido as number,
          estadoCalidad: linea.estadoCalidad as string,
          motivoRechazo: linea.motivoRechazo || null,
        })),
      })
      .subscribe({
        next: (recepcion) =>
          this.dialogRef.close(
            recepcion.estado === 'EN_REVISION' ? 'en-revision' : 'confirmada',
          ),
        error: (error) => {
          this.guardando = false;
          this.snackbar.open(error?.error?.message ?? 'No se pudo registrar la recepción', 'Cerrar');
        },
      });
  }
}
