import { Component, ChangeDetectionStrategy, OnInit, inject } from '@angular/core';
import { MatDialog } from '@angular/material/dialog';
import { MatSnackBar } from '@angular/material/snack-bar';
import { Sort } from '@angular/material/sort';
import { AuthService } from '../../core/auth.service';
import { AlmacenesService } from '../../maestra/almacenes.service';
import { ClientesService } from '../../maestra/clientes.service';
import { ConfirmarDialog } from '../../shared/confirmar.dialog';
import { OrdenVenta } from '../../shared/modelos';
import { AccionFila, ColumnaTabla, TablaComponent } from '../../shared/tabla.component';
import { OrdenesVentaService } from '../../ventas/ordenes-venta.service';

const ETIQUETAS_ESTADO: Record<string, string> = {
  BORRADOR: 'Borrador',
  CONFIRMADA: 'Confirmada',
  REMITIDA: 'Remitida',
  FACTURADA: 'Facturada',
  CANCELADA: 'Cancelada',
};

@Component({
  selector: 'app-ordenes-venta',
  changeDetection: ChangeDetectionStrategy.Eager,
  standalone: true,
  imports: [TablaComponent],
  template: `
    <div class="cabecera-pagina">
      <div class="titulos">
        <h1>Órdenes de venta</h1>
        <p>Validación de crédito del cliente, reserva de stock en almacén y emisión de remisiones</p>
      </div>
    </div>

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
      />
    </div>
  `,
})
export class OrdenesVentaComponent implements OnInit {
  private readonly servicio = inject(OrdenesVentaService);
  private readonly clientesService = inject(ClientesService);
  private readonly almacenesService = inject(AlmacenesService);
  private readonly dialog = inject(MatDialog);
  private readonly snackbar = inject(MatSnackBar);
  readonly auth = inject(AuthService);

  pagina = 0;
  tamanio = 10;
  sort = 'id';
  direction: 'asc' | 'desc' = 'desc';
  filas: OrdenVenta[] = [];
  total = 0;
  cargando = false;
  nombresClientes = new Map<number, string>();
  nombresAlmacenes = new Map<number, string>();

  readonly columnas: ColumnaTabla<OrdenVenta>[] = [
    { campo: 'numero', titulo: 'Folio', ancho: '135px' },
    {
      campo: 'fecha',
      titulo: 'Fecha',
      ancho: '165px',
      formatear: (o) => new Date(o.fecha).toLocaleString('es-MX', { dateStyle: 'short', timeStyle: 'short' }),
    },
    {
      campo: 'clienteId',
      titulo: 'Cliente',
      formatear: (o) => this.nombresClientes.get(o.clienteId) ?? `#${o.clienteId}`,
    },
    {
      campo: 'almacenId',
      titulo: 'Almacén',
      ancho: '150px',
      formatear: (o) => (o.almacenId ? (this.nombresAlmacenes.get(o.almacenId) ?? `#${o.almacenId}`) : '—'),
    },
    { campo: 'canal', titulo: 'Canal', ancho: '105px' },
    { campo: 'total', titulo: 'Total', tipo: 'moneda', ancho: '145px' },
    {
      campo: 'estado',
      titulo: 'Estado',
      ancho: '125px',
      chip: (o) =>
        o.estado === 'CONFIRMADA' || o.estado === 'REMITIDA' || o.estado === 'FACTURADA' ? 'ok'
        : o.estado === 'CANCELADA' ? 'bad'
        : 'neutro',
      formatear: (o) => ETIQUETAS_ESTADO[o.estado] ?? o.estado,
    },
  ];

  readonly accionesFila: AccionFila<OrdenVenta>[] = [
    {
      icono: 'verified',
      tooltip: 'Confirmar orden (valida crédito y reserva stock)',
      color: 'accent',
      visible: (o) => o.estado === 'BORRADOR' && this.auth.tieneAlgunRol(['ADMIN', 'VENTAS']),
      ejecutar: (o) => this.confirmar(o),
    },
    {
      icono: 'local_shipping',
      tooltip: 'Emitir remisión y descontar stock',
      color: 'primary',
      visible: (o) =>
        o.estado === 'CONFIRMADA' && this.auth.tieneAlgunRol(['ADMIN', 'VENTAS', 'ALMACEN']),
      ejecutar: (o) => this.remitir(o),
    },
  ];

  ngOnInit(): void {
    this.clientesService.listar({ size: 500 }).subscribe({
      next: (pagina) =>
        pagina.contenido.forEach((c) => this.nombresClientes.set(c.id, c.nombre)),
    });
    this.almacenesService.listar({ size: 200 }).subscribe({
      next: (pagina) =>
        pagina.contenido.forEach((a) => this.nombresAlmacenes.set(a.id, a.nombre)),
    });
    this.buscar();
  }

  buscar(): void {
    this.cargando = true;
    this.servicio
      .listar({ page: this.pagina, size: this.tamanio, sort: this.sort, direction: this.direction })
      .subscribe({
        next: (pagina) => {
          this.filas = pagina.contenido;
          this.total = pagina.totalElementos;
          this.cargando = false;
        },
        error: () => {
          this.cargando = false;
          this.snackbar.open('No se pudo cargar el listado de órdenes de venta', 'Cerrar');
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

  confirmar(orden: OrdenVenta): void {
    const referencia = this.dialog.open(ConfirmarDialog, {
      width: '460px',
      data: {
        titulo: 'Confirmar orden de venta',
        mensaje: `Al confirmar ${orden.numero} se validará el límite de crédito disponible del cliente y se reservará el stock en el almacén asignado.`,
        etiquetaConfirmar: 'Confirmar orden',
      },
    });
    referencia.afterClosed().subscribe((confirmado) => {
      if (confirmado) {
        this.servicio.confirmar(orden.id).subscribe({
          next: () => {
            this.snackbar.open(`${orden.numero} confirmada y stock reservado`, 'Cerrar', {
              duration: 3500,
            });
            this.buscar();
          },
          error: (error) =>
            this.snackbar.open(error?.error?.message ?? 'No se pudo confirmar la orden', 'Cerrar'),
        });
      }
    });
  }

  remitir(orden: OrdenVenta): void {
    const referencia = this.dialog.open(ConfirmarDialog, {
      width: '460px',
      data: {
        titulo: 'Emitir remisión de venta',
        mensaje: `Se generará la remisión para ${orden.numero} y se descontará el inventario físico del almacén.`,
        etiquetaConfirmar: 'Emitir remisión',
      },
    });
    referencia.afterClosed().subscribe((confirmado) => {
      if (confirmado) {
        this.servicio.remitir(orden.id).subscribe({
          next: (remision) => {
            this.snackbar.open(`Remisión ${remision.numero} emitida`, 'Cerrar', {
              duration: 3500,
            });
            this.buscar();
          },
          error: (error) =>
            this.snackbar.open(error?.error?.message ?? 'No se pudo emitir la remisión', 'Cerrar'),
        });
      }
    });
  }
}
