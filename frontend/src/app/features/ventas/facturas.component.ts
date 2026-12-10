import { ChangeDetectionStrategy, Component, OnInit, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatDialog } from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatIconModule } from '@angular/material/icon';
import { MatInputModule } from '@angular/material/input';
import { MatSnackBar } from '@angular/material/snack-bar';
import { AuthService } from '../../core/auth.service';
import { FacturaVenta } from '../../shared/modelos';
import { AccionFila, ColumnaTabla, TablaComponent } from '../../shared/tabla.component';
import { FacturasService } from '../../ventas/facturas.service';
import { RegistrarPagoDialog } from './registrar-pago.dialog';

const ETIQUETAS_ESTADO: Record<string, string> = {
  PENDIENTE: 'Pendiente',
  PARCIAL: 'Parcial',
  PAGADA: 'Pagada',
  VENCIDA: 'Vencida',
  CANCELADA: 'Cancelada',
};

@Component({
  selector: 'app-facturas',
  changeDetection: ChangeDetectionStrategy.Eager,
  standalone: true,
  imports: [
    FormsModule,
    MatButtonModule,
    MatIconModule,
    MatFormFieldModule,
    MatInputModule,
    TablaComponent,
  ],
  template: `
    <div class="cabecera-pagina">
      <div class="titulos">
        <h1>Facturas y cobros</h1>
        <p>Emisión de facturas desde remisión, control de cartera por vencer y registro de abonos</p>
      </div>

      @if (auth.tieneAlgunRol(['ADMIN', 'FINANZAS', 'VENTAS'])) {
        <div class="emision-rapida">
          <mat-form-field appearance="outline" subscriptSizing="dynamic" class="campo-remision">
            <mat-label>ID Remisión</mat-label>
            <input matInput type="number" min="1" [(ngModel)]="remisionIdInput" placeholder="Ej. 1" />
          </mat-form-field>
          <button
            mat-flat-button
            color="primary"
            [disabled]="!remisionIdInput || emitiendo"
            (click)="emitirDesdeRemision()"
          >
            <mat-icon>receipt</mat-icon>
            {{ emitiendo ? 'Emitiendo...' : 'Emitir factura' }}
          </button>
        </div>
      }
    </div>

    <div class="tabla-contenedor">
      <app-tabla
        [columnas]="columnas"
        [filas]="filasPaginadas"
        [cargando]="cargando"
        [totalElementos]="filas.length"
        [pagina]="pagina"
        [tamanioPagina]="tamanio"
        [accionesFila]="accionesFila"
        (paginaCambiada)="alCambiarPagina($event)"
      />
    </div>
  `,
  styles: `
    .emision-rapida {
      display: flex;
      align-items: center;
      gap: 10px;
    }
    .campo-remision { width: 140px; }
  `,
})
export class FacturasComponent implements OnInit {
  private readonly servicio = inject(FacturasService);
  private readonly dialog = inject(MatDialog);
  private readonly snackbar = inject(MatSnackBar);
  readonly auth = inject(AuthService);

  filas: FacturaVenta[] = [];
  pagina = 0;
  tamanio = 10;
  cargando = false;
  emitiendo = false;
  remisionIdInput: number | null = null;

  get filasPaginadas(): FacturaVenta[] {
    const inicio = this.pagina * this.tamanio;
    return this.filas.slice(inicio, inicio + this.tamanio);
  }

  readonly columnas: ColumnaTabla<FacturaVenta>[] = [
    { campo: 'numero', titulo: 'Factura', ancho: '130px' },
    { campo: 'remisionNumero', titulo: 'Remisión', ancho: '130px' },
    { campo: 'clienteNombre', titulo: 'Cliente' },
    {
      campo: 'fecha',
      titulo: 'Emisión',
      ancho: '115px',
      formatear: (f) => new Date(`${f.fecha}T00:00:00`).toLocaleDateString('es-MX'),
    },
    {
      campo: 'fechaVencimiento',
      titulo: 'Vencimiento',
      ancho: '120px',
      formatear: (f) => new Date(`${f.fechaVencimiento}T00:00:00`).toLocaleDateString('es-MX'),
    },
    { campo: 'total', titulo: 'Total', tipo: 'moneda', ancho: '135px' },
    { campo: 'saldo', titulo: 'Saldo', tipo: 'moneda', ancho: '135px' },
    {
      campo: 'estado',
      titulo: 'Estado',
      ancho: '115px',
      chip: (f) =>
        f.estado === 'PAGADA' ? 'ok'
        : f.estado === 'VENCIDA' || f.estado === 'CANCELADA' ? 'bad'
        : 'neutro',
      formatear: (f) => ETIQUETAS_ESTADO[f.estado] ?? f.estado,
    },
  ];

  readonly accionesFila: AccionFila<FacturaVenta>[] = [
    {
      icono: 'payments',
      tooltip: 'Registrar abono / cobro',
      color: 'primary',
      visible: (f) =>
        f.saldo > 0 && f.estado !== 'CANCELADA' && this.auth.tieneAlgunRol(['ADMIN', 'FINANZAS']),
      ejecutar: (f) => this.abrirCobro(f, false),
    },
    {
      icono: 'receipt_long',
      tooltip: 'Ver historial de abonos',
      color: 'accent',
      visible: () => true,
      ejecutar: (f) => this.abrirCobro(f, true),
    },
  ];

  ngOnInit(): void {
    this.cargar();
  }

  cargar(): void {
    this.cargando = true;
    this.servicio.listar().subscribe({
      next: (lista) => {
        this.filas = lista;
        this.cargando = false;
      },
      error: () => {
        this.cargando = false;
        this.snackbar.open('No se pudo cargar el listado de facturas', 'Cerrar');
      },
    });
  }

  alCambiarPagina(evento: { pagina: number; tamanio: number }): void {
    this.pagina = evento.pagina;
    this.tamanio = evento.tamanio;
  }

  emitirDesdeRemision(): void {
    if (!this.remisionIdInput || this.emitiendo) return;
    this.emitiendo = true;
    this.servicio.emitirDesdeRemision(Number(this.remisionIdInput)).subscribe({
      next: (factura) => {
        this.emitiendo = false;
        this.remisionIdInput = null;
        this.snackbar.open(`Factura ${factura.numero} emitida correctamente`, 'Cerrar', {
          duration: 3500,
        });
        this.cargar();
      },
      error: (err) => {
        this.emitiendo = false;
        this.snackbar.open(err?.error?.message ?? 'No se pudo emitir la factura', 'Cerrar');
      },
    });
  }

  abrirCobro(factura: FacturaVenta, soloLectura: boolean): void {
    const ref = this.dialog.open(RegistrarPagoDialog, {
      width: '560px',
      data: { factura, soloLectura },
    });
    ref.afterClosed().subscribe((actualizado) => {
      if (actualizado) {
        this.cargar();
      }
    });
  }
}
