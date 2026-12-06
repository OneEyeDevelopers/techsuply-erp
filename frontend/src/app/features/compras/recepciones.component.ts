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
import { OrdenesService } from '../../compras/ordenes.service';
import { RecepcionesService } from '../../compras/recepciones.service';
import { AlmacenesService } from '../../maestra/almacenes.service';
import { ConfirmarDialog } from '../../shared/confirmar.dialog';
import { AccionFila, ColumnaTabla, TablaComponent } from '../../shared/tabla.component';
import { Recepcion } from '../../shared/modelos';
import { DevolucionFormDialog } from './devolucion-form.dialog';
import { RecepcionDetalleDialog } from './recepcion-detalle.dialog';
import { RecepcionFormDialog } from './recepcion-form.dialog';

const ETIQUETAS_ESTADO: Record<string, string> = {
  EN_REVISION: 'En revisión',
  CONFIRMADA: 'Confirmada',
  RECIBIDA: 'Recibida',
  RECHAZADA: 'Rechazada',
};

@Component({
  selector: 'app-recepciones',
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
        <h1>Recepciones</h1>
        <p>Mercancía recibida contra la orden: se verifica cantidad, calidad y precio</p>
      </div>
      <button mat-flat-button color="accent" *rol="['ADMIN','COMPRAS','ALMACEN']" (click)="nuevo()">
        <mat-icon>add</mat-icon> Registrar recepción
      </button>
    </div>

    <mat-form-field class="buscador" appearance="outline" subscriptSizing="dynamic">
      <mat-label>Buscar</mat-label>
      <mat-icon matPrefix>search</mat-icon>
      <input matInput placeholder="Folio de recepción…" [(ngModel)]="q" (keyup.enter)="buscar()" />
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
        [accionesFila]="accionesFila"
        (orden)="alOrdenar($event)"
        (paginaCambiada)="alCambiarPagina($event)"
        (filaClicada)="verDetalle($event)"
      />
    </div>
  `,
})
export class RecepcionesComponent implements OnInit {
  private readonly servicio = inject(RecepcionesService);
  private readonly ordenesService = inject(OrdenesService);
  private readonly almacenesService = inject(AlmacenesService);
  private readonly dialog = inject(MatDialog);
  private readonly snackbar = inject(MatSnackBar);
  readonly auth = inject(AuthService);

  q = '';
  pagina = 0;
  tamanio = 10;
  sort = '';
  direction: 'asc' | 'desc' = 'asc';
  filas: Recepcion[] = [];
  total = 0;
  cargando = false;
  nombresAlmacenes = new Map<number, string>();
  numerosOrdenes = new Map<number, string>();

  readonly columnas: ColumnaTabla<Recepcion>[] = [
    { campo: 'numero', titulo: 'Folio', ancho: '130px' },
    {
      campo: 'fecha',
      titulo: 'Fecha',
      ancho: '170px',
      formatear: (r) => new Date(r.fecha).toLocaleString('es-MX', { dateStyle: 'short', timeStyle: 'short' }),
    },
    {
      campo: 'ordenCompraId',
      titulo: 'Orden',
      ancho: '130px',
      formatear: (r) => this.numerosOrdenes.get(r.ordenCompraId) ?? `#${r.ordenCompraId}`,
    },
    {
      campo: 'almacenId',
      titulo: 'Almacén',
      formatear: (r) => this.nombresAlmacenes.get(r.almacenId) ?? `#${r.almacenId}`,
    },
    { campo: 'montoTotal', titulo: 'Monto', tipo: 'moneda', ancho: '150px' },
    {
      campo: 'estado',
      titulo: 'Estado',
      ancho: '140px',
      chip: (r) =>
        r.estado === 'CONFIRMADA' || r.estado === 'RECIBIDA' ? 'ok'
        : r.estado === 'RECHAZADA' ? 'bad'
        : 'warn',
      formatear: (r) => ETIQUETAS_ESTADO[r.estado] ?? r.estado,
    },
  ];

  readonly accionesFila: AccionFila<Recepcion>[] = [
    { icono: 'visibility', tooltip: 'Ver detalle', ejecutar: (r) => this.verDetalle(r) },
    {
      icono: 'verified',
      tooltip: 'Autorizar diferencia de precio',
      color: 'accent',
      visible: (r) => r.estado === 'EN_REVISION' && this.auth.tieneAlgunRol(['ADMIN', 'COMPRAS']),
      ejecutar: (r) => this.autorizar(r),
    },
    {
      icono: 'assignment_return',
      tooltip: 'Devolver a proveedor',
      color: 'warn',
      visible: (r) =>
        (r.estado === 'CONFIRMADA' || r.estado === 'RECIBIDA')
        && this.auth.tieneAlgunRol(['ADMIN', 'COMPRAS', 'ALMACEN']),
      ejecutar: (r) => this.devolver(r),
    },
  ];

  ngOnInit(): void {
    this.cargarCatalogos();
    this.buscar();
  }

  private cargarCatalogos(): void {
    this.almacenesService.listar({ size: 500 }).subscribe({
      next: (pagina) =>
        pagina.contenido.forEach((almacen) =>
          this.nombresAlmacenes.set(almacen.id, almacen.nombre),
        ),
    });
    this.ordenesService.listar({ size: 500 }).subscribe({
      next: (pagina) =>
        pagina.contenido.forEach((orden) =>
          this.numerosOrdenes.set(orden.id, orden.numero),
        ),
    });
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
          this.snackbar.open('No se pudo cargar el listado de recepciones', 'Cerrar');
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
    const referencia = this.dialog.open(RecepcionFormDialog, { width: '860px' });
    referencia.afterClosed().subscribe((resultado) => {
      if (resultado === 'confirmada') {
        this.snackbar.open('Recepción confirmada: stock y cuenta por pagar actualizados', 'Cerrar', {
          duration: 4000,
        });
      } else if (resultado === 'en-revision') {
        this.snackbar.open(
          'Recepción en revisión: otro usuario con rol Compras debe autorizar la diferencia de precio',
          'Cerrar',
          { duration: 5000 },
        );
      }
      this.buscar();
    });
  }

  devolver(recepcion: Recepcion): void {
    const referencia = this.dialog.open(DevolucionFormDialog, {
      width: '640px',
      data: { recepcion },
    });
    referencia.afterClosed().subscribe((registrado) => {
      if (registrado) {
        this.buscar();
      }
    });
  }

  verDetalle(recepcion: Recepcion): void {
    this.dialog.open(RecepcionDetalleDialog, {
      width: '760px',
      data: { recepcionId: recepcion.id, numero: recepcion.numero },
    });
  }

  autorizar(recepcion: Recepcion): void {
    const referencia = this.dialog.open(ConfirmarDialog, {
      width: '480px',
      data: {
        titulo: 'Autorizar recepción',
        mensaje: `¿Autorizas la diferencia de precio de ${recepcion.numero}? Al confirmarla entrará al inventario y se generará la cuenta por pagar.`,
        etiquetaConfirmar: 'Autorizar y confirmar',
      },
    });
    referencia.afterClosed().subscribe((confirmado) => {
      if (confirmado) {
        this.servicio.autorizar(recepcion.id).subscribe({
          next: () => {
            this.snackbar.open(`${recepcion.numero} confirmada`, 'Cerrar', { duration: 3000 });
            this.buscar();
          },
          error: (error) =>
            this.snackbar.open(error?.error?.message ?? 'No se pudo autorizar', 'Cerrar'),
        });
      }
    });
  }
}
