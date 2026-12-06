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
import { ProveedoresService } from '../../maestra/proveedores.service';
import { ConfirmarDialog } from '../../shared/confirmar.dialog';
import { Proveedor } from '../../shared/modelos';
import { ColumnaTabla, TablaComponent } from '../../shared/tabla.component';
import { HistorialPreciosDialog } from './historial-precios.dialog';
import { ProveedorFormDialog } from './proveedor-form.dialog';

@Component({
  selector: 'app-proveedores',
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
        <h1>Proveedores</h1>
        <p>Catálogo centralizado con condiciones de pago e histórico de precios</p>
      </div>
      <button mat-flat-button color="accent" *rol="['ADMIN','COMPRAS']" (click)="nuevo()">
        <mat-icon>add</mat-icon> Nuevo proveedor
      </button>
    </div>

    <mat-form-field class="buscador" appearance="outline" subscriptSizing="dynamic">
      <mat-label>Buscar</mat-label>
      <mat-icon matPrefix>search</mat-icon>
      <input matInput placeholder="Nombre, RFC o correo…" [(ngModel)]="q" (keyup.enter)="buscar()" />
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
        (filaClicada)="verHistorial($event)"
      />
    </div>
  `,
})
export class ProveedoresComponent implements OnInit {
  private readonly servicio = inject(ProveedoresService);
  private readonly dialog = inject(MatDialog);
  private readonly snackbar = inject(MatSnackBar);
  readonly auth = inject(AuthService);

  q = '';
  pagina = 0;
  tamanio = 10;
  sort = '';
  direction: 'asc' | 'desc' = 'asc';
  filas: Proveedor[] = [];
  total = 0;
  cargando = false;

  readonly columnas: ColumnaTabla<Proveedor>[] = [
    { campo: 'nombre', titulo: 'Proveedor' },
    { campo: 'identificadorFiscal', titulo: 'RFC', ancho: '160px' },
    { campo: 'contacto', titulo: 'Contacto' },
    { campo: 'correo', titulo: 'Correo' },
    { campo: 'diasCredito', titulo: 'Días crédito', tipo: 'numero', ancho: '120px' },
    {
      campo: 'activo',
      titulo: 'Estado',
      ancho: '110px',
      chip: (p) => (p.activo ? 'ok' : 'neutro'),
      formatear: (p) => (p.activo ? 'Activo' : 'Inactivo'),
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
          this.snackbar.open('No se pudo cargar el catálogo de proveedores', 'Cerrar');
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

  editar(proveedor: Proveedor): void {
    this.abrirFormulario(proveedor);
  }

  private abrirFormulario(proveedor: Proveedor | null): void {
    const referencia = this.dialog.open(ProveedorFormDialog, {
      width: '760px',
      data: { proveedor },
    });
    referencia.afterClosed().subscribe((guardado) => {
      if (guardado) {
        this.snackbar.open(proveedor ? 'Proveedor actualizado' : 'Proveedor creado', 'Cerrar', {
          duration: 3000,
        });
        this.buscar();
      }
    });
  }

  verHistorial(proveedor: Proveedor): void {
    this.dialog.open(HistorialPreciosDialog, {
      width: '640px',
      data: { proveedor },
    });
  }

  confirmarBaja(proveedor: Proveedor): void {
    const referencia = this.dialog.open(ConfirmarDialog, {
      width: '420px',
      data: {
        titulo: 'Dar de baja proveedor',
        mensaje: `¿Deseas dar de baja a "${proveedor.nombre}"? Se conservará en el historial.`,
        etiquetaConfirmar: 'Dar de baja',
      },
    });
    referencia.afterClosed().subscribe((confirmado) => {
      if (confirmado) {
        this.servicio.darDeBaja(proveedor.id).subscribe({
          next: () => {
            this.snackbar.open('Proveedor dado de baja', 'Cerrar', { duration: 3000 });
            this.buscar();
          },
          error: () => this.snackbar.open('No se pudo dar de baja el proveedor', 'Cerrar'),
        });
      }
    });
  }
}
