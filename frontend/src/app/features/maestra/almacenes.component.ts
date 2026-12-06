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
import { AlmacenesService } from '../../maestra/almacenes.service';
import { ConfirmarDialog } from '../../shared/confirmar.dialog';
import { Almacen } from '../../shared/modelos';
import { ColumnaTabla, TablaComponent } from '../../shared/tabla.component';
import { AlmacenFormDialog } from './almacen-form.dialog';

@Component({
  selector: 'app-almacenes',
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
        <h1>Almacenes</h1>
        <p>Sedes donde se controla la existencia por producto</p>
      </div>
      <button mat-flat-button color="accent" *rol="['ADMIN','COMPRAS']" (click)="nuevo()">
        <mat-icon>add</mat-icon> Nuevo almacén
      </button>
    </div>

    <mat-form-field class="buscador" appearance="outline" subscriptSizing="dynamic">
      <mat-label>Buscar</mat-label>
      <mat-icon matPrefix>search</mat-icon>
      <input matInput placeholder="Código, nombre o ubicación…" [(ngModel)]="q" (keyup.enter)="buscar()" />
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
export class AlmacenesComponent implements OnInit {
  private readonly servicio = inject(AlmacenesService);
  private readonly dialog = inject(MatDialog);
  private readonly snackbar = inject(MatSnackBar);
  readonly auth = inject(AuthService);

  q = '';
  pagina = 0;
  tamanio = 10;
  sort = '';
  direction: 'asc' | 'desc' = 'asc';
  filas: Almacen[] = [];
  total = 0;
  cargando = false;

  readonly columnas: ColumnaTabla<Almacen>[] = [
    { campo: 'codigo', titulo: 'Código', ancho: '140px' },
    { campo: 'nombre', titulo: 'Almacén' },
    { campo: 'ubicacion', titulo: 'Ubicación' },
    { campo: 'capacidad', titulo: 'Capacidad', tipo: 'numero', ancho: '120px' },
    {
      campo: 'activo',
      titulo: 'Estado',
      ancho: '110px',
      chip: (a) => (a.activo ? 'ok' : 'neutro'),
      formatear: (a) => (a.activo ? 'Activo' : 'Inactivo'),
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
          this.snackbar.open('No se pudo cargar el catálogo de almacenes', 'Cerrar');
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

  editar(almacen: Almacen): void {
    this.abrirFormulario(almacen);
  }

  private abrirFormulario(almacen: Almacen | null): void {
    const referencia = this.dialog.open(AlmacenFormDialog, {
      width: '640px',
      data: { almacen },
    });
    referencia.afterClosed().subscribe((guardado) => {
      if (guardado) {
        this.snackbar.open(almacen ? 'Almacén actualizado' : 'Almacén creado', 'Cerrar', {
          duration: 3000,
        });
        this.buscar();
      }
    });
  }

  confirmarBaja(almacen: Almacen): void {
    const referencia = this.dialog.open(ConfirmarDialog, {
      width: '420px',
      data: {
        titulo: 'Dar de baja almacén',
        mensaje: `¿Deseas dar de baja "${almacen.nombre}"? Un almacén con existencias no debería desactivarse.`,
        etiquetaConfirmar: 'Dar de baja',
      },
    });
    referencia.afterClosed().subscribe((confirmado) => {
      if (confirmado) {
        this.servicio.darDeBaja(almacen.id).subscribe({
          next: () => {
            this.snackbar.open('Almacén dado de baja', 'Cerrar', { duration: 3000 });
            this.buscar();
          },
          error: () => this.snackbar.open('No se pudo dar de baja el almacén', 'Cerrar'),
        });
      }
    });
  }
}
