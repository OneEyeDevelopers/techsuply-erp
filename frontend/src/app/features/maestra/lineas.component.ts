import { Component, ChangeDetectionStrategy, OnInit, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatDialog } from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatIconModule } from '@angular/material/icon';
import { MatInputModule } from '@angular/material/input';
import { MatSnackBar } from '@angular/material/snack-bar';
import { Sort } from '@angular/material/sort';
import { AuthService } from '../../core/auth.service';
import { RolDirective } from '../../core/rol.directive';
import { LineasService } from '../../maestra/lineas.service';
import { ConfirmarDialog } from '../../shared/confirmar.dialog';
import { LineaProducto } from '../../shared/modelos';
import { ColumnaTabla, TablaComponent } from '../../shared/tabla.component';
import { LineaFormDialog } from './linea-form.dialog';

const ETIQUETA_NIVEL: Record<number, string> = {
  1: 'Línea',
  2: 'Familia',
  3: 'Subfamilia',
};

@Component({
  selector: 'app-lineas',
  changeDetection: ChangeDetectionStrategy.Eager,
  standalone: true,
  imports: [
    FormsModule,
    RolDirective,
    MatButtonModule,
    MatIconModule,
    MatInputModule,
    MatFormFieldModule,
    TablaComponent,
  ],
  template: `
    <div class="cabecera-pagina">
      <div class="titulos">
        <h1>Líneas de producto</h1>
        <p>Clasificación de tres niveles: línea → familia → subfamilia. El prefijo define el SKU.</p>
      </div>
      <button mat-flat-button color="accent" *rol="['ADMIN','COMPRAS']" (click)="nuevo()">
        <mat-icon>add</mat-icon> Nueva línea
      </button>
    </div>

    <mat-form-field class="buscador" appearance="outline" subscriptSizing="dynamic">
      <mat-label>Buscar</mat-label>
      <mat-icon matPrefix>search</mat-icon>
      <input matInput placeholder="Código o nombre…" [(ngModel)]="q" (keyup.enter)="buscar()" />
      @if (q) {
        <button matSuffix mat-icon-button aria-label="Limpiar" (click)="q = ''; buscar()">
          <mat-icon>close</mat-icon>
        </button>
      }
    </mat-form-field>

    <div class="tabla-contenedor">
      <app-tabla
        [columnas]="columnas"
        [filas]="filas"
        [cargando]="cargando"
        [totalElementos]="total"
        [pagina]="pagina"
        [tamanioPagina]="tamanio"
        [acciones]="auth.tieneAlgunRol(['ADMIN','COMPRAS'])"
        (orden)="alOrdenar($event)"
        (paginaCambiada)="alCambiarPagina($event)"
        (editar)="editar($event)"
        (eliminar)="confirmarBaja($event)"
      />
    </div>
  `,
})
export class LineasComponent implements OnInit {
  private readonly servicio = inject(LineasService);
  private readonly dialog = inject(MatDialog);
  private readonly snackbar = inject(MatSnackBar);
  readonly auth = inject(AuthService);

  q = '';
  pagina = 0;
  tamanio = 10;
  sort = '';
  direction: 'asc' | 'desc' = 'asc';
  filas: LineaProducto[] = [];
  total = 0;
  cargando = false;

  readonly columnas: ColumnaTabla<LineaProducto>[] = [
    { campo: 'codigo', titulo: 'Código', ancho: '120px' },
    { campo: 'nombre', titulo: 'Nombre' },
    {
      campo: 'nivel',
      titulo: 'Nivel',
      ancho: '130px',
      chip: (l) => (l.nivel === 1 ? 'ok' : l.nivel === 2 ? 'warn' : 'bad'),
      formatear: (l) => ETIQUETA_NIVEL[l.nivel] ?? `Nivel ${l.nivel}`,
    },
    { campo: 'prefijoSku', titulo: 'Prefijo SKU', ancho: '120px' },
    {
      campo: 'activo',
      titulo: 'Estado',
      ancho: '110px',
      chip: (l) => (l.activo ? 'ok' : 'neutro'),
      formatear: (l) => (l.activo ? 'Activa' : 'Inactiva'),
    },
  ];

  ngOnInit(): void {
    this.buscar();
  }

  buscar(): void {
    this.cargando = true;
    this.servicio
      .listar({ q: this.q, page: this.pagina, size: this.tamanio, sort: this.sort || undefined, direction: this.direction })
      .subscribe({
        next: (pagina) => {
          this.filas = pagina.contenido;
          this.total = pagina.totalElementos;
          this.cargando = false;
        },
        error: () => {
          this.cargando = false;
          this.snackbar.open('No se pudo cargar el catálogo de líneas', 'Cerrar');
        },
      });
  }

  alOrdenar(evento: Sort): void {
    this.sort = evento.active;
    this.direction = evento.direction === 'desc' ? 'desc' : 'asc';
    this.pagina = 0;
    this.buscar();
  }

  alCambiarPagina(evento: { pagina: number; tamanio: number }): void {
    this.pagina = evento.pagina;
    this.tamanio = evento.tamanio;
    this.buscar();
  }

  nuevo(): void {
    this.abrirFormulario(null);
  }

  editar(linea: LineaProducto): void {
    this.abrirFormulario(linea);
  }

  private abrirFormulario(linea: LineaProducto | null): void {
    const referencia = this.dialog.open(LineaFormDialog, {
      width: '640px',
      data: { linea },
    });
    referencia.afterClosed().subscribe((guardado) => {
      if (guardado) {
        this.snackbar.open(linea ? 'Línea actualizada' : 'Línea creada', 'Cerrar', {
          duration: 3000,
        });
        this.buscar();
      }
    });
  }

  confirmarBaja(linea: LineaProducto): void {
    const referencia = this.dialog.open(ConfirmarDialog, {
      width: '420px',
      data: {
        titulo: 'Dar de baja línea',
        mensaje: `¿Deseas dar de baja "${linea.nombre}"? Los productos existentes la conservan en su historial.`,
        etiquetaConfirmar: 'Dar de baja',
      },
    });
    referencia.afterClosed().subscribe((confirmado) => {
      if (confirmado) {
        this.servicio.darDeBaja(linea.id).subscribe({
          next: () => {
            this.snackbar.open('Línea dada de baja', 'Cerrar', { duration: 3000 });
            this.buscar();
          },
          error: () => this.snackbar.open('No se pudo dar de baja la línea', 'Cerrar'),
        });
      }
    });
  }
}
