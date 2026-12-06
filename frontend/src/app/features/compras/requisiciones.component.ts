import { Component, ChangeDetectionStrategy, OnInit, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatDialog } from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatIconModule } from '@angular/material/icon';
import { MatInputModule } from '@angular/material/input';
import { MatSnackBar } from '@angular/material/snack-bar';
import { MatButtonToggleModule } from '@angular/material/button-toggle';
import { Sort } from '@angular/material/sort';
import { AuthService } from '../../core/auth.service';
import { RolDirective } from '../../core/rol.directive';
import { RequisicionesService } from '../../compras/requisiciones.service';
import { ConfirmarDialog } from '../../shared/confirmar.dialog';
import { AccionFila, ColumnaTabla, TablaComponent } from '../../shared/tabla.component';
import { EstadoRequisicion, Requisicion } from '../../shared/modelos';
import { RequisicionDetalleDialog } from './requisicion-detalle.dialog';
import { RequisicionFormDialog } from './requisicion-form.dialog';
import { RechazoRequisicionDialog } from './rechazo-requisicion.dialog';

const ETIQUETAS_ESTADO: Record<EstadoRequisicion, string> = {
  PENDIENTE: 'Pendiente',
  APROBADA: 'Aprobada',
  RECHAZADA: 'Rechazada',
  CONVERTIDA: 'Convertida',
};

@Component({
  selector: 'app-requisiciones',
  changeDetection: ChangeDetectionStrategy.Eager,
  standalone: true,
  imports: [
    FormsModule,
    RolDirective,
    MatButtonModule,
    MatButtonToggleModule,
    MatIconModule,
    MatInputModule,
    MatFormFieldModule,
    TablaComponent,
  ],
  template: `
    <div class="cabecera-pagina">
      <div class="titulos">
        <h1>Requisiciones</h1>
        <p>El sistema las genera por stock bajo; el gerente de compras las revisa y convierte en órdenes</p>
      </div>
      <button mat-flat-button color="accent" *rol="['ADMIN','COMPRAS','ALMACEN']" (click)="nuevo()">
        <mat-icon>add</mat-icon> Nueva requisición
      </button>
    </div>

    <mat-button-toggle-group
      class="filtro-estado"
      [value]="estadoFiltro"
      (change)="estadoFiltro = $event.value; buscar()"
    >
      <mat-button-toggle value="">Todas</mat-button-toggle>
      <mat-button-toggle value="PENDIENTE">Pendientes</mat-button-toggle>
      <mat-button-toggle value="APROBADA">Aprobadas</mat-button-toggle>
      <mat-button-toggle value="RECHAZADA">Rechazadas</mat-button-toggle>
      <mat-button-toggle value="CONVERTIDA">Convertidas</mat-button-toggle>
    </mat-button-toggle-group>

    <mat-form-field class="buscador" appearance="outline" subscriptSizing="dynamic">
      <mat-label>Buscar</mat-label>
      <mat-icon matPrefix>search</mat-icon>
      <input matInput placeholder="Folio de requisición…" [(ngModel)]="q" (keyup.enter)="buscar()" />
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
  styles: `
    .filtro-estado { margin-right: 16px; }
    ::ng-deep .filtro-estado .mat-button-toggle-checked {
      background: #7c3aed !important;
      color: #ffffff !important;
    }
  `,
})
export class RequisicionesComponent implements OnInit {
  private readonly servicio = inject(RequisicionesService);
  private readonly dialog = inject(MatDialog);
  private readonly snackbar = inject(MatSnackBar);
  readonly auth = inject(AuthService);

  q = '';
  estadoFiltro = '';
  pagina = 0;
  tamanio = 10;
  sort = '';
  direction: 'asc' | 'desc' = 'asc';
  filas: Requisicion[] = [];
  total = 0;
  cargando = false;

  readonly columnas: ColumnaTabla<Requisicion>[] = [
    { campo: 'numero', titulo: 'Folio', ancho: '130px' },
    {
      campo: 'fecha',
      titulo: 'Fecha',
      ancho: '180px',
      formatear: (r) => new Date(r.fecha).toLocaleString('es-MX', { dateStyle: 'short', timeStyle: 'short' }),
    },
    {
      campo: 'detalles',
      titulo: 'Cantidad total',
      tipo: 'numero',
      ancho: '120px',
      formatear: (r) => String(r.detalles.reduce((suma, d) => suma + d.cantidad, 0)),
    },
    {
      campo: 'estado',
      titulo: 'Estado',
      ancho: '130px',
      chip: (r) =>
        r.estado === 'PENDIENTE' ? 'warn'
        : r.estado === 'APROBADA' ? 'ok'
        : r.estado === 'RECHAZADA' ? 'bad'
        : 'neutro',
      formatear: (r) => ETIQUETAS_ESTADO[r.estado],
    },
  ];

  readonly accionesFila: AccionFila<Requisicion>[] = [
    {
      icono: 'visibility',
      tooltip: 'Ver detalle',
      ejecutar: (r) => this.verDetalle(r),
    },
    {
      icono: 'check_circle',
      tooltip: 'Aprobar',
      color: 'primary',
      visible: (r) => r.estado === 'PENDIENTE' && this.auth.tieneAlgunRol(['ADMIN', 'COMPRAS']),
      ejecutar: (r) => this.aprobar(r),
    },
    {
      icono: 'cancel',
      tooltip: 'Rechazar',
      color: 'warn',
      visible: (r) => r.estado === 'PENDIENTE' && this.auth.tieneAlgunRol(['ADMIN', 'COMPRAS']),
      ejecutar: (r) => this.rechazar(r),
    },
    {
      icono: 'shopping_cart',
      tooltip: 'Generar orden de compra',
      color: 'accent',
      visible: (r) => r.estado === 'APROBADA' && this.auth.tieneAlgunRol(['ADMIN', 'COMPRAS']),
      ejecutar: (r) => this.generarOrden(r),
    },
  ];

  ngOnInit(): void {
    this.buscar();
  }

  buscar(): void {
    this.cargando = true;
    this.servicio
      .listar({
        q: this.q,
        estado: this.estadoFiltro || undefined,
        page: this.pagina,
        size: this.tamanio,
        sort: this.sort || undefined,
        direction: this.direction,
      })
      .subscribe({
        next: (pagina) => {
          this.filas = pagina.contenido;
          this.total = pagina.totalElementos;
          this.cargando = false;
        },
        error: () => {
          this.cargando = false;
          this.snackbar.open('No se pudo cargar el listado de requisiciones', 'Cerrar');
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
    const referencia = this.dialog.open(RequisicionFormDialog, { width: '680px' });
    referencia.afterClosed().subscribe((creada) => {
      if (creada) {
        this.snackbar.open('Requisición creada', 'Cerrar', { duration: 3000 });
        this.buscar();
      }
    });
  }

  verDetalle(requisicion: Requisicion): void {
    this.dialog.open(RequisicionDetalleDialog, {
      width: '640px',
      data: { requisicion },
    });
  }

  aprobar(requisicion: Requisicion): void {
    const referencia = this.dialog.open(ConfirmarDialog, {
      width: '440px',
      data: {
        titulo: 'Aprobar requisición',
        mensaje: `¿Apruebas la requisición ${requisicion.numero}? Podrá convertirse en orden de compra.`,
        etiquetaConfirmar: 'Aprobar',
      },
    });
    referencia.afterClosed().subscribe((confirmado) => {
      if (confirmado) {
        this.servicio.aprobar(requisicion.id).subscribe({
          next: () => {
            this.snackbar.open(`${requisicion.numero} aprobada`, 'Cerrar', { duration: 3000 });
            this.buscar();
          },
          error: (error) =>
            this.snackbar.open(error?.error?.message ?? 'No se pudo aprobar', 'Cerrar'),
        });
      }
    });
  }

  rechazar(requisicion: Requisicion): void {
    const referencia = this.dialog.open(RechazoRequisicionDialog, {
      width: '480px',
      data: { requisicion },
    });
    referencia.afterClosed().subscribe((motivo) => {
      if (motivo) {
        this.servicio.rechazar(requisicion.id, motivo).subscribe({
          next: () => {
            this.snackbar.open(`${requisicion.numero} rechazada`, 'Cerrar', { duration: 3000 });
            this.buscar();
          },
          error: (error) =>
            this.snackbar.open(error?.error?.message ?? 'No se pudo rechazar', 'Cerrar'),
        });
      }
    });
  }

  generarOrden(requisicion: Requisicion): void {
    const referencia = this.dialog.open(ConfirmarDialog, {
      width: '460px',
      data: {
        titulo: 'Generar orden de compra',
        mensaje: `Se creará una orden en borrador con el proveedor principal y el precio vigente de cada producto de ${requisicion.numero}.`,
        etiquetaConfirmar: 'Generar OC',
      },
    });
    referencia.afterClosed().subscribe((confirmado) => {
      if (confirmado) {
        this.servicio.convertirEnOrden(requisicion.id).subscribe({
          next: (orden) => {
            this.snackbar.open(`Orden ${orden.numero} creada en borrador`, 'Cerrar', {
              duration: 4000,
            });
            this.buscar();
          },
          error: (error) =>
            this.snackbar.open(error?.error?.message ?? 'No se pudo generar la orden', 'Cerrar'),
        });
      }
    });
  }
}
