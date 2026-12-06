import { Component, ChangeDetectionStrategy, OnInit, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatButtonToggleModule } from '@angular/material/button-toggle';
import { MatDialog } from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatIconModule } from '@angular/material/icon';
import { MatInputModule } from '@angular/material/input';
import { MatSnackBar } from '@angular/material/snack-bar';
import { Sort } from '@angular/material/sort';
import { AuthService } from '../../core/auth.service';
import { RolDirective } from '../../core/rol.directive';
import { OrdenesService } from '../../compras/ordenes.service';
import { ProveedoresService } from '../../maestra/proveedores.service';
import { ConfirmarDialog } from '../../shared/confirmar.dialog';
import { AccionFila, ColumnaTabla, TablaComponent } from '../../shared/tabla.component';
import { OrdenCompra } from '../../shared/modelos';
import { OrdenDetalleDialog } from './orden-detalle.dialog';
import { OrdenFormDialog } from './orden-form.dialog';

const ETIQUETAS_ESTADO: Record<string, string> = {
  BORRADOR: 'Borrador',
  EMITIDA: 'Emitida',
  ENVIADA: 'Enviada',
  PARCIALMENTE_RECIBIDA: 'Parcial',
  RECIBIDA: 'Recibida',
  CANCELADA: 'Cancelada',
};

@Component({
  selector: 'app-ordenes',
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
        <h1>Órdenes de compra</h1>
        <p>Se crean en borrador, se emiten al proveedor y se reciben contra la orden</p>
      </div>
      <button mat-flat-button color="accent" *rol="['ADMIN','COMPRAS']" (click)="nuevo()">
        <mat-icon>add</mat-icon> Nueva orden
      </button>
    </div>

    <mat-button-toggle-group
      class="filtro-estado"
      [value]="estadoFiltro"
      (change)="estadoFiltro = $event.value; buscar()"
    >
      <mat-button-toggle value="">Todas</mat-button-toggle>
      <mat-button-toggle value="BORRADOR">Borrador</mat-button-toggle>
      <mat-button-toggle value="EMITIDA">Emitidas</mat-button-toggle>
      <mat-button-toggle value="PARCIALMENTE_RECIBIDA">Parciales</mat-button-toggle>
      <mat-button-toggle value="RECIBIDA">Recibidas</mat-button-toggle>
      <mat-button-toggle value="CANCELADA">Canceladas</mat-button-toggle>
    </mat-button-toggle-group>

    <mat-form-field class="buscador" appearance="outline" subscriptSizing="dynamic">
      <mat-label>Buscar</mat-label>
      <mat-icon matPrefix>search</mat-icon>
      <input matInput placeholder="Folio de la orden…" [(ngModel)]="q" (keyup.enter)="buscar()" />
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
export class OrdenesComponent implements OnInit {
  private readonly servicio = inject(OrdenesService);
  private readonly proveedoresService = inject(ProveedoresService);
  private readonly dialog = inject(MatDialog);
  private readonly snackbar = inject(MatSnackBar);
  readonly auth = inject(AuthService);

  q = '';
  estadoFiltro = '';
  pagina = 0;
  tamanio = 10;
  sort = '';
  direction: 'asc' | 'desc' = 'asc';
  filas: OrdenCompra[] = [];
  total = 0;
  cargando = false;
  nombresProveedores = new Map<number, string>();

  readonly columnas: ColumnaTabla<OrdenCompra>[] = [
    { campo: 'numero', titulo: 'Folio', ancho: '130px' },
    {
      campo: 'fecha',
      titulo: 'Fecha',
      ancho: '170px',
      formatear: (o) => new Date(o.fecha).toLocaleString('es-MX', { dateStyle: 'short', timeStyle: 'short' }),
    },
    {
      campo: 'proveedorId',
      titulo: 'Proveedor',
      formatear: (o) => this.nombresProveedores.get(o.proveedorId) ?? `#${o.proveedorId}`,
    },
    { campo: 'total', titulo: 'Total', tipo: 'moneda', ancho: '150px' },
    {
      campo: 'estado',
      titulo: 'Estado',
      ancho: '130px',
      chip: (o) =>
        o.estado === 'EMITIDA' || o.estado === 'RECIBIDA' ? 'ok'
        : o.estado === 'CANCELADA' ? 'bad'
        : o.estado === 'BORRADOR' ? 'neutro'
        : 'warn',
      formatear: (o) => ETIQUETAS_ESTADO[o.estado] ?? o.estado,
    },
  ];

  readonly accionesFila: AccionFila<OrdenCompra>[] = [
    { icono: 'visibility', tooltip: 'Ver detalle', ejecutar: (o) => this.verDetalle(o) },
    {
      icono: 'edit',
      tooltip: 'Editar borrador',
      visible: (o) => o.estado === 'BORRADOR' && this.auth.tieneAlgunRol(['ADMIN', 'COMPRAS']),
      ejecutar: (o) => this.editar(o),
    },
    {
      icono: 'outbox',
      tooltip: 'Emitir orden',
      color: 'accent',
      visible: (o) => o.estado === 'BORRADOR' && this.auth.tieneAlgunRol(['ADMIN', 'COMPRAS']),
      ejecutar: (o) => this.emitir(o),
    },
    {
      icono: 'block',
      tooltip: 'Cancelar orden',
      color: 'warn',
      visible: (o) =>
        (o.estado === 'BORRADOR' || o.estado === 'EMITIDA' || o.estado === 'ENVIADA')
        && this.auth.tieneAlgunRol(['ADMIN', 'COMPRAS']),
      ejecutar: (o) => this.cancelar(o),
    },
    { icono: 'picture_as_pdf', tooltip: 'Descargar PDF', ejecutar: (o) => this.descargarPdf(o) },
  ];

  ngOnInit(): void {
    this.cargarProveedores();
    this.buscar();
  }

  private cargarProveedores(): void {
    this.proveedoresService.listar({ size: 500 }).subscribe({
      next: (pagina) =>
        pagina.contenido.forEach((proveedor) =>
          this.nombresProveedores.set(proveedor.id, proveedor.nombre),
        ),
    });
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
          this.snackbar.open('No se pudo cargar el listado de órdenes', 'Cerrar');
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
    const referencia = this.dialog.open(OrdenFormDialog, { width: '820px' });
    referencia.afterClosed().subscribe((creada) => {
      if (creada) {
        this.snackbar.open('Orden creada en borrador', 'Cerrar', { duration: 3000 });
        this.buscar();
      }
    });
  }

  editar(orden: OrdenCompra): void {
    const referencia = this.dialog.open(OrdenFormDialog, {
      width: '820px',
      data: { orden },
    });
    referencia.afterClosed().subscribe((actualizada) => {
      if (actualizada) {
        this.snackbar.open('Orden actualizada', 'Cerrar', { duration: 3000 });
        this.buscar();
      }
    });
  }

  verDetalle(orden: OrdenCompra): void {
    this.dialog.open(OrdenDetalleDialog, {
      width: '760px',
      data: { ordenId: orden.id, numero: orden.numero },
    });
  }

  emitir(orden: OrdenCompra): void {
    const referencia = this.dialog.open(ConfirmarDialog, {
      width: '460px',
      data: {
        titulo: 'Emitir orden de compra',
        mensaje: `Al emitir ${orden.numero} se registrará el precio en el historial del proveedor, se generará el PDF y se notificará al proveedor. Una orden emitida ya no se puede editar.`,
        etiquetaConfirmar: 'Emitir orden',
      },
    });
    referencia.afterClosed().subscribe((confirmado) => {
      if (confirmado) {
        this.servicio.emitir(orden.id).subscribe({
          next: () => {
            this.snackbar.open(`${orden.numero} emitida`, 'Cerrar', { duration: 3000 });
            this.buscar();
          },
          error: (error) =>
            this.snackbar.open(error?.error?.message ?? 'No se pudo emitir la orden', 'Cerrar'),
        });
      }
    });
  }

  cancelar(orden: OrdenCompra): void {
    const referencia = this.dialog.open(ConfirmarDialog, {
      width: '440px',
      data: {
        titulo: 'Cancelar orden',
        mensaje: `¿Deseas cancelar ${orden.numero}? Una orden cancelada ya no admite recepciones.`,
        etiquetaConfirmar: 'Cancelar orden',
      },
    });
    referencia.afterClosed().subscribe((confirmado) => {
      if (confirmado) {
        this.servicio.cancelar(orden.id).subscribe({
          next: () => {
            this.snackbar.open(`${orden.numero} cancelada`, 'Cerrar', { duration: 3000 });
            this.buscar();
          },
          error: (error) =>
            this.snackbar.open(error?.error?.message ?? 'No se pudo cancelar la orden', 'Cerrar'),
        });
      }
    });
  }

  descargarPdf(orden: OrdenCompra): void {
    this.servicio.pdf(orden.id).subscribe({
      next: (blob) => {
        const url = URL.createObjectURL(blob);
        window.open(url, '_blank');
        setTimeout(() => URL.revokeObjectURL(url), 30000);
      },
      error: () => this.snackbar.open('No se pudo generar el PDF', 'Cerrar'),
    });
  }
}
