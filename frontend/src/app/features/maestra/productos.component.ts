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
import { ProductosService } from '../../maestra/productos.service';
import { ConfirmarDialog } from '../../shared/confirmar.dialog';
import { Producto } from '../../shared/modelos';
import { ColumnaTabla, TablaComponent } from '../../shared/tabla.component';
import { ProductoFormDialog } from './producto-form.dialog';

@Component({
  selector: 'app-productos',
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
        <h1>Productos</h1>
        <p>Catálogo centralizado con SKU automático, umbrales y proveedor principal</p>
      </div>
      <button mat-flat-button color="accent" *rol="['ADMIN','COMPRAS']" (click)="nuevo()">
        <mat-icon>add</mat-icon> Nuevo producto
      </button>
    </div>

    <mat-form-field class="buscador" appearance="outline" subscriptSizing="dynamic">
      <mat-label>Buscar</mat-label>
      <mat-icon matPrefix>search</mat-icon>
      <input
        matInput
        placeholder="SKU, descripción o unidad…"
        [(ngModel)]="q"
        (keyup.enter)="buscar()"
      />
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
export class ProductosComponent implements OnInit {
  private readonly servicio = inject(ProductosService);
  private readonly lineasService = inject(LineasService);
  private readonly dialog = inject(MatDialog);
  private readonly snackbar = inject(MatSnackBar);
  readonly auth = inject(AuthService);

  q = '';
  pagina = 0;
  tamanio = 10;
  sort = '';
  direction: 'asc' | 'desc' = 'asc';
  filas: Producto[] = [];
  total = 0;
  cargando = false;
  nombresLineas = new Map<number, string>();

  readonly columnas: ColumnaTabla<Producto>[] = [
    { campo: 'sku', titulo: 'SKU', ancho: '130px' },
    { campo: 'descripcion', titulo: 'Descripción', truncar: true },
    {
      campo: 'lineaProductoId',
      titulo: 'Línea',
      formatear: (p) => this.nombresLineas.get(p.lineaProductoId) ?? `#${p.lineaProductoId}`,
    },
    { campo: 'precio', titulo: 'Precio', tipo: 'moneda', ancho: '140px' },
    { campo: 'umbralMinimo', titulo: 'Umbral', tipo: 'numero', ancho: '90px' },
    {
      campo: 'activo',
      titulo: 'Estado',
      ancho: '110px',
      chip: (p) => (p.activo ? 'ok' : 'neutro'),
      formatear: (p) => (p.activo ? 'Activo' : 'Inactivo'),
    },
  ];

  ngOnInit(): void {
    this.cargarLineas();
    this.buscar();
  }

  private cargarLineas(): void {
    this.lineasService.todas().subscribe({
      next: (pagina) =>
        pagina.contenido.forEach((linea) => this.nombresLineas.set(linea.id, linea.nombre)),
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
          this.snackbar.open('No se pudo cargar el catálogo de productos', 'Cerrar');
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

  editar(producto: Producto): void {
    this.abrirFormulario(producto);
  }

  private abrirFormulario(producto: Producto | null): void {
    const referencia = this.dialog.open(ProductoFormDialog, {
      width: '760px',
      data: { producto },
    });
    referencia.afterClosed().subscribe((guardado) => {
      if (guardado) {
        this.snackbar.open(
          producto ? 'Producto actualizado' : 'Producto creado con SKU automático',
          'Cerrar',
          { duration: 3000 },
        );
        this.buscar();
      }
    });
  }

  confirmarBaja(producto: Producto): void {
    const referencia = this.dialog.open(ConfirmarDialog, {
      width: '420px',
      data: {
        titulo: 'Dar de baja producto',
        mensaje: `¿Deseas dar de baja "${producto.descripcion}"? Dejará de ofrecerse en documentos nuevos.`,
        etiquetaConfirmar: 'Dar de baja',
      },
    });
    referencia.afterClosed().subscribe((confirmado) => {
      if (confirmado) {
        this.servicio.darDeBaja(producto.id).subscribe({
          next: () => {
            this.snackbar.open('Producto dado de baja', 'Cerrar', { duration: 3000 });
            this.buscar();
          },
          error: () => this.snackbar.open('No se pudo dar de baja el producto', 'Cerrar'),
        });
      }
    });
  }
}
