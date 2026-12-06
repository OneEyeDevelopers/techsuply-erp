import { CommonModule, CurrencyPipe } from '@angular/common';
import { Component, EventEmitter, Input, Output } from '@angular/core';
import { ChangeDetectionStrategy } from '@angular/core';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatPaginatorModule, PageEvent } from '@angular/material/paginator';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { MatSortModule, Sort } from '@angular/material/sort';
import { MatTableModule } from '@angular/material/table';
import { MatTooltipModule } from '@angular/material/tooltip';

export interface ColumnaTabla<T> {
  campo: string;
  titulo: string;
  tipo?: 'texto' | 'moneda' | 'numero';
  ancho?: string;
  /** Recorta el texto con puntos suspensivos y muestra el completo en tooltip. */
  truncar?: boolean;
  /** Devuelve 'ok' | 'warn' | 'bad' | 'neutro' para pintar el chip. */
  chip?: (fila: T) => string | null;
  formatear?: (fila: T) => string;
}

export interface CambioPagina {
  pagina: number;
  tamanio: number;
}

export interface AccionFila<T> {
  icono: string;
  tooltip: string;
  color?: 'primary' | 'accent' | 'warn';
  visible?: (fila: T) => boolean;
  ejecutar: (fila: T) => void;
}

/**
 * Tabla reutilizable de la aplicación: ordenamiento, paginación,
 * monedas, chips de estado y acciones de edición/baja.
 */
@Component({
  selector: 'app-tabla',
  standalone: true,
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [
    CommonModule,
    CurrencyPipe,
    MatTableModule,
    MatSortModule,
    MatPaginatorModule,
    MatIconModule,
    MatButtonModule,
    MatTooltipModule,
    MatProgressSpinnerModule,
  ],
  template: `
    <div class="tabla">
      <table mat-table [dataSource]="filas" matSort (matSortChange)="orden.emit($event)">
        @for (col of columnas; track col.campo) {
          <ng-container [matColumnDef]="col.campo">
            <th mat-header-cell *matHeaderCellDef mat-sort-header [style.width]="col.ancho" [style.min-width]="col.ancho">
              {{ col.titulo }}
            </th>
            <td
              mat-cell
              *matCellDef="let fila"
              [class.truncar]="col.truncar"
              [style.min-width]="col.ancho"
              [attr.title]="col.truncar ? texto(fila, col) : null"
            >
              @if (col.chip) {
                <span class="chip" [class]="col.chip(fila)">
                  {{ col.formatear ? col.formatear(fila) : valor(fila, col.campo) }}
                </span>
              } @else if (col.tipo === 'moneda') {
                {{ valor(fila, col.campo) | currency: 'MXN' : 'symbol' : '1.2-2' }}
              } @else {
                {{ col.formatear ? col.formatear(fila) : valor(fila, col.campo) }}
              }
            </td>
          </ng-container>
        }
        @if (acciones || accionesFila.length > 0) {
          <ng-container matColumnDef="acciones">
            <th mat-header-cell *matHeaderCellDef class="celda-acciones"></th>
            <td mat-cell *matCellDef="let fila" class="celda-acciones">
              @for (accion of accionesFila; track accion.icono + accion.tooltip) {
                @if (!accion.visible || accion.visible(fila)) {
                  <button
                    mat-icon-button
                    [color]="accion.color ?? 'primary'"
                    [matTooltip]="accion.tooltip"
                    (click)="$event.stopPropagation(); accion.ejecutar(fila)"
                  >
                    <mat-icon>{{ accion.icono }}</mat-icon>
                  </button>
                }
              }
              @if (acciones) {
                <button
                  mat-icon-button
                  color="primary"
                  matTooltip="Editar"
                  (click)="$event.stopPropagation(); editar.emit(fila)"
                >
                  <mat-icon>edit</mat-icon>
                </button>
                <button
                  mat-icon-button
                  color="warn"
                  matTooltip="Dar de baja"
                  (click)="$event.stopPropagation(); eliminar.emit(fila)"
                >
                  <mat-icon>delete_outline</mat-icon>
                </button>
              }
            </td>
          </ng-container>
        }
        <tr mat-header-row *matHeaderRowDef="columnasMostradas"></tr>
        <tr
          mat-row
          *matRowDef="let fila; columns: columnasMostradas"
          class="fila"
          (click)="filaClicada.emit(fila)"
        ></tr>
      </table>

      @if (cargando) {
        <div class="centro"><mat-spinner diameter="38" /></div>
      } @else if (filas.length === 0) {
        <div class="centro vacio">
          <mat-icon>inbox</mat-icon>
          <p>No hay registros que coincidan</p>
        </div>
      }

      <mat-paginator
        [length]="totalElementos"
        [pageSize]="tamanioPagina"
        [pageIndex]="pagina"
        [pageSizeOptions]="[10, 20, 50]"
        (page)="alCambiarPagina($event)"
        showFirstLastButtons
      />
    </div>
  `,
  styles: `
    .tabla { min-height: 320px; overflow-x: auto; }
    .tabla th, .tabla td { padding-left: 8px; padding-right: 8px; }
    .fila { cursor: pointer; }
    .celda-acciones {
      width: 128px; min-width: 128px; text-align: right; white-space: nowrap;
      padding-left: 4px; padding-right: 8px;
    }
    .truncar {
      min-width: 120px;
      max-width: 340px;
      overflow: hidden;
      text-overflow: ellipsis;
      white-space: nowrap;
    }
    .centro {
      display: flex; flex-direction: column; align-items: center; justify-content: center;
      gap: 8px; padding: 40px 0; color: #6d6a7c;
    }
    .vacio mat-icon { font-size: 40px; width: 40px; height: 40px; }
  `,
})
export class TablaComponent<T> {
  @Input({ required: true }) columnas: ColumnaTabla<T>[] = [];
  @Input() filas: T[] = [];
  @Input() cargando = false;
  @Input() totalElementos = 0;
  @Input() pagina = 0;
  @Input() tamanioPagina = 10;
  @Input() acciones = false;
  @Input() accionesFila: AccionFila<T>[] = [];

  @Output() orden = new EventEmitter<Sort>();
  @Output() paginaCambiada = new EventEmitter<CambioPagina>();
  @Output() editar = new EventEmitter<T>();
  @Output() eliminar = new EventEmitter<T>();
  @Output() filaClicada = new EventEmitter<T>();

  get columnasMostradas(): string[] {
    const nombres = this.columnas.map((columna) => columna.campo);
    return this.acciones || this.accionesFila.length > 0 ? [...nombres, 'acciones'] : nombres;
  }

  valor(fila: T, campo: string): any {
    // eslint-disable-next-line @typescript-eslint/no-explicit-any
    return (fila as any)[campo];
  }

  texto(fila: T, columna: ColumnaTabla<T>): string {
    return columna.formatear ? columna.formatear(fila) : String(this.valor(fila, columna.campo) ?? '');
  }

  alCambiarPagina(evento: PageEvent): void {
    this.paginaCambiada.emit({ pagina: evento.pageIndex, tamanio: evento.pageSize });
  }
}
