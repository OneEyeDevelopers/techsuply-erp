import { Component, ChangeDetectionStrategy, OnInit, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatDialog } from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatIconModule } from '@angular/material/icon';
import { MatSelectModule } from '@angular/material/select';
import { MatSnackBar } from '@angular/material/snack-bar';
import { Sort } from '@angular/material/sort';
import { AuthService } from '../../core/auth.service';
import { AccionFila, ColumnaTabla, TablaComponent } from '../../shared/tabla.component';
import { ConteoInventario } from '../../shared/modelos';
import { ConteoCapturaDialog } from './conteo-captura.dialog';
import { ConteoFormDialog } from './conteo-form.dialog';
import { InventarioService } from './inventario.service';
import { direccionDe, ordenarFilas, paginaDe } from './inventario.util';

interface ConteoFila extends ConteoInventario {
  lineas: number;
  diferencias: number;
}

@Component({
  selector: 'app-inv-conteos',
  changeDetection: ChangeDetectionStrategy.Eager,
  standalone: true,
  imports: [
    FormsModule,
    MatButtonModule,
    MatFormFieldModule,
    MatIconModule,
    MatSelectModule,
    TablaComponent,
  ],
  template: `
    <div class="filtros">
      <mat-form-field appearance="outline" subscriptSizing="dynamic" class="estado">
        <mat-label>Estado</mat-label>
        <mat-select [(ngModel)]="estado" (selectionChange)="cargar()">
          <mat-option value="">Todos</mat-option>
          <mat-option value="PROGRAMADO">Programados</mat-option>
          <mat-option value="CAPTURADO">Capturados</mat-option>
          <mat-option value="CERRADO">Cerrados</mat-option>
        </mat-select>
      </mat-form-field>

      <button mat-stroked-button color="primary" (click)="cargar()">
        <mat-icon>refresh</mat-icon> Actualizar
      </button>

      <span class="espaciador"></span>

      @if (puedeProgramar) {
        <button mat-flat-button color="accent" (click)="nuevo()">
          <mat-icon>add</mat-icon> Programar conteo
        </button>
      }
    </div>

    <app-tabla
      [columnas]="columnas"
      [filas]="filas"
      [cargando]="cargando"
      [totalElementos]="todas.length"
      [pagina]="pagina"
      [tamanioPagina]="tamanio"
      [accionesFila]="accionesFila"
      (orden)="alOrdenar($event)"
      (paginaCambiada)="alCambiarPagina($event)"
      (filaClicada)="abrir($event)"
    />
  `,
  styles: `
    .filtros {
      display: flex; flex-wrap: wrap; align-items: center; gap: 12px;
      padding: 16px 18px; margin-bottom: 6px;
      border: 1px solid var(--borde-suave); border-radius: 14px;
      background: #ffffff;
    }
    .estado { width: 190px; }
    .espaciador { flex: 1 1 auto; }
  `,
})
export class ConteosComponent implements OnInit {
  private readonly servicio = inject(InventarioService);
  private readonly dialog = inject(MatDialog);
  private readonly snackbar = inject(MatSnackBar);
  private readonly auth = inject(AuthService);

  readonly columnas: ColumnaTabla<ConteoFila>[] = [
    { campo: 'numero', titulo: 'Folio', ancho: '120px' },
    { campo: 'almacen', titulo: 'Almacén', ancho: '170px' },
    { campo: 'fecha', titulo: 'Fecha', ancho: '120px' },
    {
      campo: 'claseAbc',
      titulo: 'Clase',
      ancho: '90px',
      chip: (fila) => (fila.claseAbc === 'A' ? 'ok' : fila.claseAbc === 'B' ? 'warn' : 'neutro'),
    },
    {
      campo: 'estado',
      titulo: 'Estado',
      ancho: '130px',
      chip: (fila) =>
        fila.estado === 'CERRADO' ? 'ok' : fila.estado === 'CAPTURADO' ? 'warn' : 'neutro',
    },
    {
      campo: 'lineas',
      titulo: 'Líneas',
      ancho: '90px',
      tipo: 'numero',
      formatear: (fila) => String(fila.detalles.length),
    },
    {
      campo: 'diferencias',
      titulo: 'Diferencias',
      ancho: '110px',
      tipo: 'numero',
      formatear: (fila) => String(this.diferencias(fila)),
    },
  ];

  todas: ConteoFila[] = [];
  filas: ConteoFila[] = [];
  cargando = false;
  estado = '';
  pagina = 0;
  tamanio = 10;
  sort = 'fecha';
  direction: 'asc' | 'desc' = 'desc';

  get puedeProgramar(): boolean {
    return this.auth.tieneAlgunRol(['ADMIN', 'ALMACEN', 'LOGISTICA']);
  }

  get accionesFila(): AccionFila<ConteoFila>[] {
    return [
      {
        icono: 'playlist_add_check',
        tooltip: 'Capturar o consultar conteo',
        color: 'primary',
        ejecutar: (fila) => this.abrir(fila),
      },
    ];
  }

  ngOnInit(): void {
    this.cargar();
  }

  cargar(): void {
    this.cargando = true;
    this.pagina = 0;
    this.servicio.conteos(this.estado || undefined).subscribe({
      next: (pagina) => {
        this.todas = pagina.contenido.map((conteo) => ({
          ...conteo,
          lineas: conteo.detalles.length,
          diferencias: this.diferencias(conteo),
        }));
        this.aplicar();
        this.cargando = false;
      },
      error: () => {
        this.cargando = false;
        this.snackbar.open('No se pudieron cargar los conteos', 'Cerrar');
      },
    });
  }

  alOrdenar(evento: Sort): void {
    this.sort = evento.active;
    this.direction = direccionDe(evento);
    this.aplicar();
  }

  alCambiarPagina(evento: { pagina: number; tamanio: number }): void {
    this.pagina = evento.pagina;
    this.tamanio = evento.tamanio;
    this.aplicar();
  }

  nuevo(): void {
    this.dialog
      .open(ConteoFormDialog, { width: '600px', maxWidth: '96vw' })
      .afterClosed()
      .subscribe((creado) => {
        if (creado) {
          this.snackbar.open('Conteo programado correctamente', 'Cerrar', { duration: 3000 });
          this.cargar();
        }
      });
  }

  abrir(conteo: ConteoInventario): void {
    this.dialog
      .open(ConteoCapturaDialog, {
        width: '860px',
        maxWidth: '96vw',
        data: conteo,
      })
      .afterClosed()
      .subscribe((actualizado) => {
        if (actualizado) {
          this.snackbar.open('Conteo actualizado', 'Cerrar', { duration: 3000 });
          this.cargar();
        }
      });
  }

  private diferencias(conteo: ConteoInventario): number {
    return conteo.detalles.filter(
      (detalle) => detalle.diferencia != null && detalle.diferencia !== 0,
    ).length;
  }

  private aplicar(): void {
    const ordenadas = ordenarFilas(this.todas, this.sort, this.direction);
    this.filas = paginaDe(ordenadas, this.pagina, this.tamanio);
  }
}
