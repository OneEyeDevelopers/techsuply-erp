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
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { MatSnackBar } from '@angular/material/snack-bar';
import { LineasService } from '../../maestra/lineas.service';
import { LineaProducto, LineaProductoInput } from '../../shared/modelos';

@Component({
  selector: 'app-linea-form',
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
  ],
  template: `
    <h2 mat-dialog-title>{{ linea ? 'Editar línea' : 'Nueva línea' }}</h2>
    <mat-dialog-content>
      <form [formGroup]="formulario" class="rejilla">
        <mat-form-field appearance="outline" subscriptSizing="dynamic">
          <mat-label>Código</mat-label>
          <input matInput formControlName="codigo" placeholder="Ej. MEM" />
          <mat-error>El código es obligatorio</mat-error>
        </mat-form-field>
        <mat-form-field appearance="outline" subscriptSizing="dynamic">
          <mat-label>Nivel</mat-label>
          <mat-select formControlName="nivel">
            <mat-option [value]="1">1 · Línea</mat-option>
            <mat-option [value]="2">2 · Familia</mat-option>
            <mat-option [value]="3">3 · Subfamilia</mat-option>
          </mat-select>
          <mat-error>Selecciona el nivel</mat-error>
        </mat-form-field>
        <mat-form-field appearance="outline" class="ancho" subscriptSizing="dynamic">
          <mat-label>Nombre</mat-label>
          <input matInput formControlName="nombre" placeholder="Ej. Memorias RAM" />
          <mat-error>El nombre es obligatorio</mat-error>
        </mat-form-field>
        @if (formulario.controls.nivel.value === 1) {
          <mat-form-field appearance="outline" class="ancho" subscriptSizing="dynamic">
            <mat-label>Prefijo de SKU</mat-label>
            <input matInput formControlName="prefijoSku" placeholder="Ej. MEM" maxlength="6" />
            <mat-hint>Los SKU se generan como PREFIJO-000001 · máximo 6 caracteres</mat-hint>
            <mat-error>El prefijo es obligatorio en el nivel 1 (máx. 6 caracteres)</mat-error>
          </mat-form-field>
        } @else {
          <mat-form-field appearance="outline" class="ancho" subscriptSizing="dynamic">
            <mat-label>Línea padre</mat-label>
            <mat-select formControlName="lineaPadreId">
              @for (padre of padres; track padre.id) {
                <mat-option [value]="padre.id">{{ padre.codigo }} · {{ padre.nombre }}</mat-option>
              }
            </mat-select>
            <mat-error>Selecciona la línea padre</mat-error>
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
    .rejilla { display: grid; grid-template-columns: minmax(0, 1fr) minmax(0, 1fr); gap: 6px 18px; }
    .ancho { grid-column: 1 / -1; }
    @media (max-width: 640px) {
      .rejilla { grid-template-columns: minmax(0, 1fr); }
      .ancho { grid-column: auto; }
    }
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
      this.formulario.markAllAsTouched();
      return;
    }
    const valores = this.formulario.getRawValue();
    const dto: LineaProductoInput = {
      codigo: valores.codigo,
      nombre: valores.nombre,
      nivel: valores.nivel,
    };
    if (valores.nivel === 1) {
      const prefijo = (valores.prefijoSku ?? '').trim().toUpperCase();
      if (!prefijo) {
        this.snackbar.open('El prefijo de SKU es obligatorio en el nivel 1', 'Cerrar');
        return;
      }
      dto.prefijoSku = prefijo;
      dto.lineaPadreId = null;
    } else {
      if (!valores.lineaPadreId) {
        this.snackbar.open('Selecciona la línea padre', 'Cerrar');
        return;
      }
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
