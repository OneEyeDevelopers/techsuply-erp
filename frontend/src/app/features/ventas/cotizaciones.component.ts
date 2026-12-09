import { Component, ChangeDetectionStrategy, OnInit, inject } from '@angular/core';
import { MatButtonModule } from '@angular/material/button';
import { MatDialog } from '@angular/material/dialog';
import { MatIconModule } from '@angular/material/icon';
import { MatSnackBar } from '@angular/material/snack-bar';
import { Sort } from '@angular/material/sort';
import { Router } from '@angular/router';
import { AuthService } from '../../core/auth.service';
import { RolDirective } from '../../core/rol.directive';
import { ClientesService } from '../../maestra/clientes.service';
import { ConfirmarDialog } from '../../shared/confirmar.dialog';
import { Cotizacion, OrdenVenta } from '../../shared/modelos';
import { AccionFila, ColumnaTabla, TablaComponent } from '../../shared/tabla.component';
import { CotizacionesService } from '../../ventas/cotizaciones.service';
import { ConvertirCotizacionDialog } from './convertir-cotizacion.dialog';
import { CotizacionFormDialog } from './cotizacion-form.dialog';

const ETIQUETAS_ESTADO: Record<string, string> = {
  BORRADOR: 'Borrador',
  VIGENTE: 'Vigente',
  ACEPTADA: 'Aceptada',
  VENCIDA: 'Vencida',
  CANCELADA: 'Cancelada',
};

@Component({
  selector: 'app-cotizaciones',
  changeDetection: ChangeDetectionStrategy.Eager,
  standalone: true,
  imports: [RolDirective, MatButtonModule, MatIconModule, TablaComponent],
  template: `
    <div class="cabecera-pagina">
      <div class="titulos">
        <h1>Cotizaciones</h1>
        <p>Propuestas comerciales con cálculo automático de precios e IVA y conversión a órdenes</p>
      </div>
      <button mat-flat-button color="accent" *rol="['ADMIN','VENTAS']" (click)="nuevo()">
        <mat-icon>add</mat-icon> Nueva cotización
      </button>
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
export class CotizacionesComponent implements OnInit {
  private readonly servicio = inject(CotizacionesService);
  private readonly clientesService = inject(ClientesService);
  private readonly dialog = inject(MatDialog);
  private readonly snackbar = inject(MatSnackBar);
  private readonly router = inject(Router);
  readonly auth = inject(AuthService);

  pagina = 0;
  tamanio = 10;
  sort = 'id';
  direction: 'asc' | 'desc' = 'desc';
  filas: Cotizacion[] = [];
  total = 0;
  cargando = false;
  nombresClientes = new Map<number, string>();

  readonly columnas: ColumnaTabla<Cotizacion>[] = [
    { campo: 'numero', titulo: 'Folio', ancho: '135px' },
    {
      campo: 'clienteId',
      titulo: 'Cliente',
      formatear: (c) => this.nombresClientes.get(c.clienteId) ?? `#${c.clienteId}`,
    },
    { campo: 'fecha', titulo: 'Fecha', ancho: '120px' },
    { campo: 'fechaVigencia', titulo: 'Vigencia', ancho: '120px' },
    { campo: 'total', titulo: 'Total (c/IVA)', tipo: 'moneda', ancho: '150px' },
    {
      campo: 'estado',
      titulo: 'Estado',
      ancho: '125px',
      chip: (c) =>
        c.estado === 'VIGENTE' || c.estado === 'ACEPTADA' ? 'ok'
        : c.estado === 'CANCELADA' || c.estado === 'VENCIDA' ? 'bad'
        : 'neutro',
      formatear: (c) => ETIQUETAS_ESTADO[c.estado] ?? c.estado,
    },
  ];

  readonly accionesFila: AccionFila<Cotizacion>[] = [
    {
      icono: 'check_circle',
      tooltip: 'Marcar vigente',
      color: 'accent',
      visible: (c) => c.estado === 'BORRADOR' && this.auth.tieneAlgunRol(['ADMIN', 'VENTAS']),
      ejecutar: (c) => this.hacerVigente(c),
    },
    {
      icono: 'shopping_bag',
      tooltip: 'Convertir en orden de venta',
      color: 'primary',
      visible: (c) => c.estado === 'VIGENTE' && this.auth.tieneAlgunRol(['ADMIN', 'VENTAS']),
      ejecutar: (c) => this.convertir(c),
    },
    {
      icono: 'event_busy',
      tooltip: 'Marcar vencida',
      visible: (c) => c.estado === 'VIGENTE' && this.auth.tieneAlgunRol(['ADMIN', 'VENTAS']),
      ejecutar: (c) => this.vencer(c),
    },
    {
      icono: 'block',
      tooltip: 'Cancelar cotización',
      color: 'warn',
      visible: (c) =>
        (c.estado === 'BORRADOR' || c.estado === 'VIGENTE')
        && this.auth.tieneAlgunRol(['ADMIN', 'VENTAS']),
      ejecutar: (c) => this.cancelar(c),
    },
  ];

  ngOnInit(): void {
    this.clientesService.listar({ size: 500 }).subscribe({
      next: (pagina) =>
        pagina.contenido.forEach((c) => this.nombresClientes.set(c.id, c.nombre)),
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
          this.snackbar.open('No se pudo cargar el listado de cotizaciones', 'Cerrar');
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
    const referencia = this.dialog.open(CotizacionFormDialog, { width: '820px' });
    referencia.afterClosed().subscribe((creada) => {
      if (creada) {
        this.snackbar.open('Cotización creada en borrador', 'Cerrar', { duration: 3000 });
        this.buscar();
      }
    });
  }

  hacerVigente(cotizacion: Cotizacion): void {
    this.servicio.hacerVigente(cotizacion.id).subscribe({
      next: () => {
        this.snackbar.open(`${cotizacion.numero} marcada como vigente`, 'Cerrar', { duration: 3000 });
        this.buscar();
      },
      error: (error) =>
        this.snackbar.open(error?.error?.message ?? 'No se pudo activar la cotización', 'Cerrar'),
    });
  }

  convertir(cotizacion: Cotizacion): void {
    const referencia = this.dialog.open(ConvertirCotizacionDialog, {
      width: '520px',
      data: { cotizacion },
    });
    referencia.afterClosed().subscribe((orden: OrdenVenta | undefined) => {
      if (orden) {
        this.snackbar.open(`Orden ${orden.numero} creada desde ${cotizacion.numero}`, 'Ver órdenes', {
          duration: 4500,
        }).onAction().subscribe(() => this.router.navigate(['/ordenes-venta']));
        this.buscar();
      }
    });
  }

  vencer(cotizacion: Cotizacion): void {
    this.servicio.vencer(cotizacion.id).subscribe({
      next: () => {
        this.snackbar.open(`${cotizacion.numero} marcada como vencida`, 'Cerrar', { duration: 3000 });
        this.buscar();
      },
      error: (error) =>
        this.snackbar.open(error?.error?.message ?? 'No se pudo vencer la cotización', 'Cerrar'),
    });
  }

  cancelar(cotizacion: Cotizacion): void {
    const referencia = this.dialog.open(ConfirmarDialog, {
      width: '420px',
      data: {
        titulo: 'Cancelar cotización',
        mensaje: `¿Deseas cancelar la cotización ${cotizacion.numero}?`,
        etiquetaConfirmar: 'Cancelar cotización',
      },
    });
    referencia.afterClosed().subscribe((confirmado) => {
      if (confirmado) {
        this.servicio.cancelar(cotizacion.id).subscribe({
          next: () => {
            this.snackbar.open(`${cotizacion.numero} cancelada`, 'Cerrar', { duration: 3000 });
            this.buscar();
          },
          error: (error) =>
            this.snackbar.open(error?.error?.message ?? 'No se pudo cancelar la cotización', 'Cerrar'),
        });
      }
    });
  }
}
