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
import { ClientesService } from '../../maestra/clientes.service';
import { ConfirmarDialog } from '../../shared/confirmar.dialog';
import { Cliente } from '../../shared/modelos';
import { ColumnaTabla, TablaComponent } from '../../shared/tabla.component';
import { ClienteFormDialog } from './cliente-form.dialog';

@Component({
  selector: 'app-clientes',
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
        <h1>Clientes</h1>
        <p>Catálogo de clientes, líneas de crédito autorizadas y plazos comerciales</p>
      </div>
      <button mat-flat-button color="accent" *rol="['ADMIN','VENTAS']" (click)="nuevo()">
        <mat-icon>add</mat-icon> Nuevo cliente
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
        [acciones]="auth.tieneAlgunRol(['ADMIN','VENTAS'])"
        (orden)="alOrdenar($event)"
        (paginaCambiada)="alCambiarPagina($event)"
        (editar)="editar($event)"
        (eliminar)="confirmarBaja($event)"
      />
    </div>
  `,
})
export class ClientesComponent implements OnInit {
  private readonly servicio = inject(ClientesService);
  private readonly dialog = inject(MatDialog);
  private readonly snackbar = inject(MatSnackBar);
  readonly auth = inject(AuthService);

  q = '';
  pagina = 0;
  tamanio = 10;
  sort = '';
  direction: 'asc' | 'desc' = 'asc';
  filas: Cliente[] = [];
  total = 0;
  cargando = false;

  readonly columnas: ColumnaTabla<Cliente>[] = [
    { campo: 'nombre', titulo: 'Cliente' },
    { campo: 'identificadorFiscal', titulo: 'RFC', ancho: '150px' },
    { campo: 'contacto', titulo: 'Contacto' },
    { campo: 'limiteCredito', titulo: 'Límite crédito', tipo: 'moneda', ancho: '150px' },
    { campo: 'plazoCreditoDias', titulo: 'Plazo (días)', tipo: 'numero', ancho: '120px' },
    {
      campo: 'activo',
      titulo: 'Estado',
      ancho: '110px',
      chip: (c) => (c.activo ? 'ok' : 'neutro'),
      formatear: (c) => (c.activo ? 'Activo' : 'Inactivo'),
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
          this.snackbar.open('No se pudo cargar el catálogo de clientes', 'Cerrar');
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

  editar(cliente: Cliente): void {
    this.abrirFormulario(cliente);
  }

  private abrirFormulario(cliente: Cliente | null): void {
    const referencia = this.dialog.open(ClienteFormDialog, {
      width: '760px',
      data: { cliente },
    });
    referencia.afterClosed().subscribe((guardado) => {
      if (guardado) {
        this.snackbar.open(cliente ? 'Cliente actualizado' : 'Cliente creado', 'Cerrar', { duration: 3000 });
        this.buscar();
      }
    });
  }

  confirmarBaja(cliente: Cliente): void {
    const referencia = this.dialog.open(ConfirmarDialog, {
      width: '420px',
      data: {
        titulo: 'Dar de baja cliente',
        mensaje: `¿Deseas dar de baja a "${cliente.nombre}"? Se conservará en el historial.`,
        etiquetaConfirmar: 'Dar de baja',
      },
    });
    referencia.afterClosed().subscribe((confirmado) => {
      if (confirmado) {
        this.servicio.darDeBaja(cliente.id).subscribe({
          next: () => {
            this.snackbar.open('Cliente dado de baja', 'Cerrar', { duration: 3000 });
            this.buscar();
          },
          error: () => this.snackbar.open('No se pudo dar de baja el cliente', 'Cerrar'),
        });
      }
    });
  }
}
