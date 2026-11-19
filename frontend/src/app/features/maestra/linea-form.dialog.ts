import { Component, OnInit, inject } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import {
  MAT_DIALOG_DATA,
  MatDialogModule,
  MatDialogRef,
} from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { MatSnackBar } from '@angular/material/snack-bar';
import { LineasService } from '../../maestra/lineas.service';
import { LineaProducto, LineaProductoInput } from '../../shared/modelos';

@Component({
  selector: 'app-linea-form',
  standalone: true,
  imports: [
    ReactiveFormsModule,
    MatDialogModule,
    MatFormFieldModule,
    MatInputModule,
    MatSelectModule,
    MatButtonModule,
  ],
  template: `
    <h2 mat-dialog-title>{{ linea ? 'Editar línea' : 'Nueva línea' }}</h2>
    <mat-dialog-content>
      <form [formGroup]="formulario" class="rejilla">
        <mat-form-field appearance="outline" subscriptSizing="dynamic">
          <mat-label>Código</mat-label>
          <input matInput formControlName="codigo" />
        </mat-form-field>
        <mat-form-field appearance="outline" subscriptSizing="dynamic">
          <mat-label>Nivel</mat-label>
          <mat-select formControlName="nivel">
            <mat-option [value]="1">1 · Línea</mat-option>
            <mat-option [value]="2">2 · Familia</mat-option>
            <mat-option [value]="3">3 · Subfamilia</mat-option>
          </mat-select>
        </mat-form-field>
        <mat-form-field appearance="outline" class="ancho" subscriptSizing="dynamic">
          <mat-label>Nombre</mat-label>
          <input matInput formControlName="nombre" />
        </mat-form-field>
        @if (formulario.controls.nivel.value === 1) {
          <mat-form-field appearance="outline" class="ancho" subscriptSizing="dynamic">
            <mat-label>Prefijo de SKU</mat-label>
            <input matInput formControlName="prefijoSku" placeholder="CMP" />
            <mat-hint>Los SKU se generan como PREFIJO-000001</mat-hint>
          </mat-form-field>
        } @else {
          <mat-form-field appearance="outline" class="ancho" subscriptSizing="dynamic">
            <mat-label>Línea padre</mat-label>
            <mat-select formControlName="lineaPadreId">
              @for (padre of padres; track padre.id) {
                <mat-option [value]="padre.id">{{ padre.codigo }} · {{ padre.nombre }}</mat-option>
              }
            </mat-select>
          </mat-form-field>
        }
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
        {{ linea ? 'Guardar cambios' : 'Crear línea' }}
      </button>
    </mat-dialog-actions>
  `,
  styles: `
    .rejilla { display: grid; grid-template-columns: 1fr 1fr; gap: 8px 20px; }
    .ancho { grid-column: 1 / -1; }
  `,
})
export class LineaFormDialog implements OnInit {
  private readonly dialogRef = inject(MatDialogRef<LineaFormDialog>);
  private readonly data = inject<{ linea?: LineaProducto | null }>(MAT_DIALOG_DATA, {
    optional: true,
  });
  private readonly servicio = inject(LineasService);
  private readonly snackbar = inject(MatSnackBar);

  readonly linea = this.data?.linea ?? null;
  padres: LineaProducto[] = [];
  guardando = false;

  readonly formulario = inject(FormBuilder).nonNullable.group({
    codigo: [this.linea?.codigo ?? '', Validators.required],
    nombre: [this.linea?.nombre ?? '', Validators.required],
    nivel: [this.linea?.nivel ?? 1, Validators.required],
    prefijoSku: [this.linea?.prefijoSku ?? ''],
    lineaPadreId: [this.linea?.lineaPadreId ?? null as number | null],
  });

  ngOnInit(): void {
    this.servicio.todas().subscribe({
      next: (pagina) => (this.padres = pagina.contenido.filter((l) => l.activo)),
    });
  }

  guardar(): void {
    if (this.formulario.invalid) {
      return;
    }
    const valores = this.formulario.getRawValue();
    const dto: LineaProductoInput = {
      codigo: valores.codigo,
      nombre: valores.nombre,
      nivel: valores.nivel,
    };
    if (valores.nivel === 1) {
      dto.prefijoSku = (valores.prefijoSku ?? '').toUpperCase();
      dto.lineaPadreId = null;
    } else {
      dto.prefijoSku = null;
      dto.lineaPadreId = valores.lineaPadreId;
    }

    this.guardando = true;
    const accion = this.linea
      ? this.servicio.actualizar(this.linea.id, dto)
      : this.servicio.crear(dto);

    accion.subscribe({
      next: () => this.dialogRef.close(true),
      error: (error) => {
        this.guardando = false;
        this.snackbar.open(error?.error?.message ?? 'No se pudo guardar la línea', 'Cerrar');
      },
    });
  }
}
