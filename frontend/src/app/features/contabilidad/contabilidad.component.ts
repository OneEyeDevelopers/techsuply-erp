import { CurrencyPipe, DatePipe, DecimalPipe } from '@angular/common';
import { Component, ChangeDetectionStrategy, OnInit, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatCardModule } from '@angular/material/card';
import { MatChipsModule } from '@angular/material/chips';
import { MatDialog } from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatIconModule } from '@angular/material/icon';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { MatSnackBar } from '@angular/material/snack-bar';
import { MatTabsModule } from '@angular/material/tabs';
import {
  Asiento,
  BalanceGeneral,
  BalancePrueba,
  ContabilidadService,
  CuentaContable,
  CuentaContableInput,
  EstadoResultados,
  FlujoCaja,
  MayorGeneral,
  Naturaleza,
  PeriodoContable,
  TipoCuenta,
} from '../../contabilidad/contabilidad.service';
import { AuthService } from '../../core/auth.service';
import { ConfirmarDialog } from '../../shared/confirmar.dialog';
import { AsientoManualDialog } from './asiento-manual.dialog';

@Component({
  selector: 'app-contabilidad',
  changeDetection: ChangeDetectionStrategy.Eager,
  standalone: true,
  imports: [
    CurrencyPipe,
    DatePipe,
    DecimalPipe,
    FormsModule,
    MatButtonModule,
    MatCardModule,
    MatChipsModule,
    MatFormFieldModule,
    MatIconModule,
    MatInputModule,
    MatSelectModule,
    MatTabsModule,
  ],
  template: `
    <section class="cabecera">
      <div>
        <p class="eyebrow">Finanzas · Contabilidad General</p>
        <h1>Contabilidad y Estados Financieros</h1>
        <p class="bajada">
          Catálogo de cuentas, pólizas contables y contraasientos, libro mayor, balanza de
          comprobación y estados financieros básicos.
        </p>
      </div>
      <div class="acciones-cabecera">
        @if (esFinanzas) {
          <button mat-flat-button color="primary" (click)="abrirAsientoManual()">
            <mat-icon>add_circle</mat-icon> Nuevo asiento manual
          </button>
        }
        <button mat-stroked-button (click)="cargarTodo()">
          <mat-icon>refresh</mat-icon> Actualizar
        </button>
      </div>
    </section>

    <div class="filtros-globales">
      <mat-form-field appearance="outline">
        <mat-label>Desde</mat-label>
        <input matInput type="date" [(ngModel)]="desde" />
      </mat-form-field>
      <mat-form-field appearance="outline">
        <mat-label>Hasta / Fecha corte</mat-label>
        <input matInput type="date" [(ngModel)]="hasta" />
      </mat-form-field>
      <button mat-stroked-button color="primary" (click)="aplicarRango()">
        <mat-icon>filter_alt</mat-icon> Consultar periodo
      </button>
    </div>

    <mat-tab-group animationDuration="150ms">
      <!-- PESTAÑA 1: PLAN DE CUENTAS -->
      <mat-tab label="Plan de cuentas">
        <div class="panel-tab">
          @if (esFinanzas) {
            <mat-card class="tarjeta-alta">
              <h3>Alta rápida en catálogo contable</h3>
              <div class="grid-alta">
                <mat-form-field appearance="outline">
                  <mat-label>Código</mat-label>
                  <input matInput [(ngModel)]="nuevaCuenta.codigo" placeholder="1105" />
                </mat-form-field>
                <mat-form-field appearance="outline">
                  <mat-label>Nombre de cuenta</mat-label>
                  <input matInput [(ngModel)]="nuevaCuenta.nombre" placeholder="Inversiones temporales" />
                </mat-form-field>
                <mat-form-field appearance="outline">
                  <mat-label>Tipo</mat-label>
                  <mat-select [(ngModel)]="nuevaCuenta.tipo">
                    @for (t of tiposCuenta; track t) {
                      <mat-option [value]="t">{{ t }}</mat-option>
                    }
                  </mat-select>
                </mat-form-field>
                <mat-form-field appearance="outline">
                  <mat-label>Naturaleza</mat-label>
                  <mat-select [(ngModel)]="nuevaCuenta.naturaleza">
                    <mat-option value="DEUDORA">DEUDORA</mat-option>
                    <mat-option value="ACREEDORA">ACREEDORA</mat-option>
                  </mat-select>
                </mat-form-field>
                <mat-form-field appearance="outline">
                  <mat-label>Nivel</mat-label>
                  <input matInput type="number" min="1" max="5" [(ngModel)]="nuevaCuenta.nivel" />
                </mat-form-field>
                <button mat-flat-button color="primary" (click)="crearCuenta()">
                  <mat-icon>save</mat-icon> Agregar cuenta
                </button>
              </div>
            </mat-card>
          }

          <div class="barra-busqueda">
            <mat-form-field appearance="outline" class="buscador">
              <mat-label>Buscar por código, nombre o tipo</mat-label>
              <input matInput [(ngModel)]="filtroCuenta" />
              <mat-icon matSuffix>search</mat-icon>
            </mat-form-field>
          </div>

          <div class="tabla-contenedor">
            <table class="tabla-erp">
              <thead>
                <tr>
                  <th>Código</th>
                  <th>Nombre</th>
                  <th>Tipo</th>
                  <th>Naturaleza</th>
                  <th>Nivel</th>
                  <th>Afectable</th>
                  <th>Estado</th>
                </tr>
              </thead>
              <tbody>
                @for (c of cuentasFiltradas; track c.id) {
                  <tr [class.cuenta-mayor]="!c.aceptaMovimientos">
                    <td><strong>{{ c.codigo }}</strong></td>
                    <td [style.padding-left.px]="(c.nivel - 1) * 18">{{ c.nombre }}</td>
                    <td>{{ c.tipo }}</td>
                    <td>{{ c.naturaleza }}</td>
                    <td>{{ c.nivel }}</td>
                    <td>{{ c.aceptaMovimientos ? 'Sí (Detalle)' : 'No (Acumulativa)' }}</td>
                    <td>
                      <span class="badge" [class.ok]="c.activa">{{ c.activa ? 'Activa' : 'Inactiva' }}</span>
                    </td>
                  </tr>
                }
              </tbody>
            </table>
          </div>
        </div>
      </mat-tab>

      <!-- PESTAÑA 2: ASIENTOS Y CONTRAASIENTOS -->
      <mat-tab label="Asientos y contraasientos">
        <div class="panel-tab">
          @for (asiento of asientos; track asiento.id) {
            <mat-card class="tarjeta-asiento">
              <div class="cabecera-asiento">
                <div>
                  <strong>{{ asiento.numero }}</strong> ·
                  <span>{{ asiento.fecha | date: 'dd/MM/yyyy' }}</span> ·
                  <span class="badge">{{ asiento.origenTipo }}</span>
                  @if (asiento.origenNumero) {
                    <span class="origen-ref">({{ asiento.origenNumero }})</span>
                  }
                  <p class="desc-asiento">{{ asiento.descripcion }}</p>
                </div>
                @if (esFinanzas && asiento.origenTipo !== 'CONTRAASIENTO') {
                  <button mat-stroked-button color="warn" (click)="confirmarContraasiento(asiento)">
                    <mat-icon>undo</mat-icon> Contraasiento
                  </button>
                }
              </div>

              <table class="tabla-erp compacta">
                <thead>
                  <tr>
                    <th>Línea</th>
                    <th>Cuenta</th>
                    <th class="num">Debe</th>
                    <th class="num">Haber</th>
                  </tr>
                </thead>
                <tbody>
                  @for (p of asiento.partidas; track p.linea) {
                    <tr>
                      <td>{{ p.linea }}</td>
                      <td><strong>{{ p.codigoCuenta }}</strong> · {{ p.nombreCuenta }}</td>
                      <td class="num">{{ p.debe | currency: 'MXN' }}</td>
                      <td class="num">{{ p.haber | currency: 'MXN' }}</td>
                    </tr>
                  }
                </tbody>
              </table>
            </mat-card>
          } @empty {
            <p class="vacio">No hay asientos contables registrados en el rango seleccionado.</p>
          }
        </div>
      </mat-tab>

      <!-- PESTAÑA 3: MAYOR GENERAL -->
      <mat-tab label="Mayor general">
        <div class="panel-tab">
          <div class="barra-busqueda">
            <mat-form-field appearance="outline" class="selector-cuenta">
              <mat-label>Cuenta contable</mat-label>
              <mat-select [(ngModel)]="codigoCuentaMayor" (selectionChange)="cargarMayor()">
                @for (c of cuentas; track c.id) {
                  <mat-option [value]="c.codigo">{{ c.codigo }} · {{ c.nombre }}</mat-option>
                }
              </mat-select>
            </mat-form-field>
            <button mat-flat-button color="primary" (click)="cargarMayor()">Consultar mayor</button>
          </div>

          @if (mayor) {
            <div class="resumen-mayor">
              <div><small>Cuenta</small><strong>{{ mayor.codigoCuenta }} · {{ mayor.nombreCuenta }}</strong></div>
              <div><small>Saldo inicial</small><strong>{{ mayor.saldoInicial | currency: 'MXN' }}</strong></div>
              <div><small>Total cargos</small><strong>{{ mayor.totalDebe | currency: 'MXN' }}</strong></div>
              <div><small>Total abonos</small><strong>{{ mayor.totalHaber | currency: 'MXN' }}</strong></div>
              <div><small>Saldo final</small><strong>{{ mayor.saldoFinal | currency: 'MXN' }}</strong></div>
            </div>

            <div class="tabla-contenedor">
              <table class="tabla-erp">
                <thead>
                  <tr>
                    <th>Fecha</th>
                    <th>Asiento</th>
                    <th>Descripción</th>
                    <th>Origen</th>
                    <th class="num">Debe</th>
                    <th class="num">Haber</th>
                    <th class="num">Saldo acumulado</th>
                  </tr>
                </thead>
                <tbody>
                  @for (m of mayor.movimientos; track m.asientoId + '-' + m.asientoNumero) {
                    <tr>
                      <td>{{ m.fecha | date: 'dd/MM/yyyy' }}</td>
                      <td><strong>{{ m.asientoNumero }}</strong></td>
                      <td>{{ m.descripcion }}</td>
                      <td>{{ m.origenTipo }} {{ m.origenNumero ?? '' }}</td>
                      <td class="num">{{ m.debe | currency: 'MXN' }}</td>
                      <td class="num">{{ m.haber | currency: 'MXN' }}</td>
                      <td class="num"><strong>{{ m.saldoAcumulado | currency: 'MXN' }}</strong></td>
                    </tr>
                  }
                </tbody>
              </table>
            </div>
          }
        </div>
      </mat-tab>

      <!-- PESTAÑA 4: BALANCE DE PRUEBA -->
      <mat-tab label="Balance de prueba">
        <div class="panel-tab">
          @if (balancePrueba) {
            <div class="estado-cuadre" [class.ok]="balancePrueba.cuadrado" [class.error]="!balancePrueba.cuadrado">
              <mat-icon>{{ balancePrueba.cuadrado ? 'check_circle' : 'error' }}</mat-icon>
              <span>
                {{
                  balancePrueba.cuadrado
                    ? 'Balanza cuadrada: Cargos = Abonos'
                    : 'Advertencia: Balanza con diferencia de cuadre'
                }}
              </span>
            </div>

            <div class="tabla-contenedor">
              <table class="tabla-erp">
                <thead>
                  <tr>
                    <th>Código</th>
                    <th>Cuenta</th>
                    <th class="num">Ini. Deudor</th>
                    <th class="num">Ini. Acreedor</th>
                    <th class="num">Debe</th>
                    <th class="num">Haber</th>
                    <th class="num">Fin. Deudor</th>
                    <th class="num">Fin. Acreedor</th>
                  </tr>
                </thead>
                <tbody>
                  @for (r of balancePrueba.cuentas; track r.cuentaId) {
                    <tr>
                      <td><strong>{{ r.codigo }}</strong></td>
                      <td>{{ r.nombre }}</td>
                      <td class="num">{{ r.saldoInicialDeudor | currency: 'MXN' }}</td>
                      <td class="num">{{ r.saldoInicialAcreedor | currency: 'MXN' }}</td>
                      <td class="num">{{ r.movimientosDebe | currency: 'MXN' }}</td>
                      <td class="num">{{ r.movimientosHaber | currency: 'MXN' }}</td>
                      <td class="num">{{ r.saldoFinalDeudor | currency: 'MXN' }}</td>
                      <td class="num">{{ r.saldoFinalAcreedor | currency: 'MXN' }}</td>
                    </tr>
                  }
                </tbody>
                <tfoot>
                  <tr>
                    <td colspan="2"><strong>Totales</strong></td>
                    <td class="num"><strong>{{ balancePrueba.totalInicialDeudor | currency: 'MXN' }}</strong></td>
                    <td class="num"><strong>{{ balancePrueba.totalInicialAcreedor | currency: 'MXN' }}</strong></td>
                    <td class="num"><strong>{{ balancePrueba.totalMovimientosDebe | currency: 'MXN' }}</strong></td>
                    <td class="num"><strong>{{ balancePrueba.totalMovimientosHaber | currency: 'MXN' }}</strong></td>
                    <td class="num"><strong>{{ balancePrueba.totalFinalDeudor | currency: 'MXN' }}</strong></td>
                    <td class="num"><strong>{{ balancePrueba.totalFinalAcreedor | currency: 'MXN' }}</strong></td>
                  </tr>
                </tfoot>
              </table>
            </div>
          }
        </div>
      </mat-tab>

      <!-- PESTAÑA 5: ESTADOS FINANCIEROS Y PERIODOS -->
      <mat-tab label="Estados financieros">
        <div class="panel-tab grid-estados">
          @if (estadoResultados) {
            <mat-card class="tarjeta-estado">
              <h3>Estado de Resultados ({{ estadoResultados.desde }} al {{ estadoResultados.hasta }})</h3>
              <table class="tabla-erp compacta">
                <tbody>
                  <tr><td>Ingresos operativos</td><td class="num">{{ estadoResultados.totalIngresos | currency: 'MXN' }}</td></tr>
                  <tr><td>(-) Costo de ventas</td><td class="num">{{ estadoResultados.totalCostos | currency: 'MXN' }}</td></tr>
                  <tr class="subtotal"><td><strong>Utilidad bruta</strong></td><td class="num"><strong>{{ estadoResultados.utilidadBruta | currency: 'MXN' }}</strong></td></tr>
                  <tr><td>(-) Gastos operativos</td><td class="num">{{ estadoResultados.totalGastos | currency: 'MXN' }}</td></tr>
                  <tr class="total-final"><td><strong>Utilidad neta del periodo</strong></td><td class="num"><strong>{{ estadoResultados.utilidadNeta | currency: 'MXN' }}</strong></td></tr>
                </tbody>
              </table>
            </mat-card>
          }

          @if (balanceGeneral) {
            <mat-card class="tarjeta-estado">
              <h3>Balance General al {{ balanceGeneral.fechaCorte }}</h3>
              <table class="tabla-erp compacta">
                <tbody>
                  <tr><td>Total Activos</td><td class="num"><strong>{{ balanceGeneral.totalActivos | currency: 'MXN' }}</strong></td></tr>
                  <tr><td>Total Pasivos</td><td class="num">{{ balanceGeneral.totalPasivos | currency: 'MXN' }}</td></tr>
                  <tr><td>Capital Contable</td><td class="num">{{ balanceGeneral.totalCapital | currency: 'MXN' }}</td></tr>
                  <tr><td>Resultado del ejercicio</td><td class="num">{{ balanceGeneral.resultadoEjercicio | currency: 'MXN' }}</td></tr>
                  <tr class="total-final">
                    <td><strong>Pasivo + Capital ({{ balanceGeneral.cuadrado ? 'Cuadrado' : 'Descuadrado' }})</strong></td>
                    <td class="num"><strong>{{ balanceGeneral.totalPasivoMasCapital | currency: 'MXN' }}</strong></td>
                  </tr>
                </tbody>
              </table>
            </mat-card>
          }

          @if (flujoCaja) {
            <mat-card class="tarjeta-estado">
              <h3>Flujo de Caja Directo</h3>
              <table class="tabla-erp compacta">
                <tbody>
                  <tr><td>Saldo inicial de efectivo</td><td class="num">{{ flujoCaja.saldoInicialEfectivo | currency: 'MXN' }}</td></tr>
                  <tr><td>(+) Entradas de efectivo</td><td class="num">{{ flujoCaja.totalEntradas | currency: 'MXN' }}</td></tr>
                  <tr><td>(-) Salidas de efectivo</td><td class="num">{{ flujoCaja.totalSalidas | currency: 'MXN' }}</td></tr>
                  <tr class="total-final"><td><strong>Saldo final de efectivo</strong></td><td class="num"><strong>{{ flujoCaja.saldoFinalEfectivo | currency: 'MXN' }}</strong></td></tr>
                </tbody>
              </table>
            </mat-card>
          }

          <mat-card class="tarjeta-estado">
            <h3>Periodos contables</h3>
            <table class="tabla-erp compacta">
              <thead>
                <tr>
                  <th>Periodo</th>
                  <th>Estado</th>
                  <th>Acción</th>
                </tr>
              </thead>
              <tbody>
                @for (per of periodos; track per.id) {
                  <tr>
                    <td><strong>{{ per.etiqueta }}</strong></td>
                    <td>
                      <span class="badge" [class.ok]="per.estado === 'ABIERTO'">{{ per.estado }}</span>
                    </td>
                    <td>
                      @if (esFinanzas && per.estado === 'ABIERTO') {
                        <button mat-stroked-button (click)="cerrarPeriodo(per)">Cerrar periodo</button>
                      }
                      @if (esAdmin && per.estado === 'CERRADO') {
                        <button mat-stroked-button color="warn" (click)="reabrirPeriodo(per)">Reabrir</button>
                      }
                    </td>
                  </tr>
                }
              </tbody>
            </table>
          </mat-card>
        </div>
      </mat-tab>
    </mat-tab-group>
  `,
  styles: `
    .cabecera {
      display: flex; justify-content: space-between; align-items: flex-start;
      gap: 16px; margin-bottom: 18px;
    }
    .eyebrow { margin: 0; font-size: 12px; text-transform: uppercase; letter-spacing: 1px; color: #6d28d9; font-weight: 600; }
    h1 { margin: 4px 0; font-size: 26px; color: #1f1635; }
    .bajada { margin: 0; color: #6b667a; max-width: 720px; }
    .acciones-cabecera { display: flex; gap: 10px; }
    .filtros-globales { display: flex; gap: 12px; align-items: center; margin-bottom: 14px; flex-wrap: wrap; }
    .panel-tab { padding: 18px 4px; display: flex; flex-direction: column; gap: 16px; }
    .tarjeta-alta, .tarjeta-asiento, .tarjeta-estado { padding: 16px; border-radius: 14px; }
    .grid-alta { display: grid; grid-template-columns: repeat(auto-fit, minmax(170px, 1fr)); gap: 10px; align-items: center; }
    .barra-busqueda { display: flex; gap: 12px; align-items: center; }
    .buscador, .selector-cuenta { width: 380px; max-width: 100%; }
    .tabla-contenedor { overflow-x: auto; background: #fff; border-radius: 14px; border: 1px solid #ebe6f5; }
    .tabla-erp { width: 100%; border-collapse: collapse; font-size: 13px; }
    .tabla-erp th {
      background: #f5f1fc; color: #4c1d95; text-align: left;
      padding: 10px 12px; font-size: 11px; text-transform: uppercase; letter-spacing: 0.05em;
    }
    .tabla-erp td { padding: 9px 12px; border-bottom: 1px solid #f0ecf8; }
    .tabla-erp th.num, .tabla-erp td.num { text-align: right; }
    .tabla-erp tfoot td { background: #faf8fe; border-top: 2px solid #d8cef0; }
    .cuenta-mayor { background: #faf8fe; font-weight: 600; }
    .badge {
      display: inline-block; padding: 2px 9px; border-radius: 999px;
      font-size: 11px; background: #ede9fe; color: #5b21b6; font-weight: 600;
    }
    .badge.ok { background: #dcfce7; color: #166534; }
    .cabecera-asiento { display: flex; justify-content: space-between; align-items: center; margin-bottom: 10px; }
    .desc-asiento { margin: 4px 0 0; color: #4b465c; }
    .origen-ref { color: #6b667a; font-size: 12px; margin-left: 4px; }
    .resumen-mayor {
      display: grid; grid-template-columns: repeat(auto-fit, minmax(170px, 1fr)); gap: 12px;
      background: #fff; padding: 14px; border-radius: 14px; border: 1px solid #ebe6f5;
    }
    .resumen-mayor small { display: block; color: #6b667a; font-size: 11px; }
    .resumen-mayor strong { font-size: 15px; color: #241a4f; }
    .estado-cuadre {
      display: flex; align-items: center; gap: 8px; padding: 10px 14px;
      border-radius: 10px; font-weight: 600;
    }
    .estado-cuadre.ok { background: #ecfdf5; color: #065f46; }
    .estado-cuadre.error { background: #fef2f2; color: #991b1b; }
    .grid-estados { display: grid; grid-template-columns: repeat(auto-fit, minmax(360px, 1fr)); gap: 16px; }
    .subtotal td { background: #f8f6fc; }
    .total-final td { background: #f3eefc; color: #3b0764; }
    .vacio { color: #6b667a; font-style: italic; }
  `,
})
export class ContabilidadComponent implements OnInit {
  private readonly api = inject(ContabilidadService);
  private readonly auth = inject(AuthService);
  private readonly dialog = inject(MatDialog);
  private readonly snack = inject(MatSnackBar);

  readonly tiposCuenta: TipoCuenta[] = ['ACTIVO', 'PASIVO', 'CAPITAL', 'INGRESOS', 'COSTOS', 'GASTOS'];

  desde = `${new Date().toISOString().slice(0, 7)}-01`;
  hasta = new Date().toISOString().slice(0, 10);

  cuentas: CuentaContable[] = [];
  filtroCuenta = '';
  nuevaCuenta: CuentaContableInput = {
    codigo: '',
    nombre: '',
    tipo: 'ACTIVO',
    naturaleza: 'DEUDORA',
    nivel: 3,
    aceptaMovimientos: true,
  };

  asientos: Asiento[] = [];
  periodos: PeriodoContable[] = [];
  codigoCuentaMayor = '1101';
  mayor: MayorGeneral | null = null;
  balancePrueba: BalancePrueba | null = null;
  estadoResultados: EstadoResultados | null = null;
  balanceGeneral: BalanceGeneral | null = null;
  flujoCaja: FlujoCaja | null = null;

  get esFinanzas(): boolean {
    return this.auth.tieneAlgunRol(['FINANZAS', 'ADMIN']);
  }

  get esAdmin(): boolean {
    return this.auth.tieneAlgunRol(['ADMIN']);
  }

  get cuentasFiltradas(): CuentaContable[] {
    const q = this.filtroCuenta.trim().toLowerCase();
    if (!q) return this.cuentas;
    return this.cuentas.filter(
      (c) =>
        c.codigo.toLowerCase().includes(q) ||
        c.nombre.toLowerCase().includes(q) ||
        c.tipo.toLowerCase().includes(q),
    );
  }

  ngOnInit(): void {
    this.cargarTodo();
  }

  cargarTodo(): void {
    this.api.listarCuentas().subscribe((cuentas) => {
      this.cuentas = cuentas;
      if (!this.codigoCuentaMayor && cuentas.length > 0) {
        this.codigoCuentaMayor = cuentas[0].codigo;
      }
      this.cargarMayor();
    });
    this.api.listarPeriodos().subscribe((p) => (this.periodos = p));
    this.aplicarRango();
  }

  aplicarRango(): void {
    this.api.listarAsientos(this.desde, this.hasta).subscribe((a) => (this.asientos = a));
    this.api.consultarBalancePrueba(this.desde, this.hasta).subscribe((b) => (this.balancePrueba = b));
    this.api
      .consultarEstadoResultados(this.desde, this.hasta)
      .subscribe((er) => (this.estadoResultados = er));
    this.api.consultarBalanceGeneral(this.hasta).subscribe((bg) => (this.balanceGeneral = bg));
    this.api.consultarFlujoCaja(this.desde, this.hasta).subscribe((fc) => (this.flujoCaja = fc));
    if (this.codigoCuentaMayor) {
      this.cargarMayor();
    }
  }

  cargarMayor(): void {
    if (!this.codigoCuentaMayor) return;
    this.api
      .consultarMayorGeneral(this.codigoCuentaMayor, this.desde, this.hasta)
      .subscribe((m) => (this.mayor = m));
  }

  crearCuenta(): void {
    if (!this.nuevaCuenta.codigo.trim() || !this.nuevaCuenta.nombre.trim()) return;
    this.api.crearCuenta(this.nuevaCuenta).subscribe({
      next: () => {
        this.snack.open('Cuenta contable registrada', 'OK', { duration: 3000 });
        this.nuevaCuenta = {
          codigo: '',
          nombre: '',
          tipo: 'ACTIVO',
          naturaleza: 'DEUDORA',
          nivel: 3,
          aceptaMovimientos: true,
        };
        this.cargarTodo();
      },
    });
  }

  abrirAsientoManual(): void {
    const ref = this.dialog.open(AsientoManualDialog, {
      width: '760px',
      data: { cuentas: this.cuentas },
    });
    ref.afterClosed().subscribe((payload) => {
      if (!payload) return;
      this.api.registrarAsientoManual(payload).subscribe({
        next: (creado) => {
          this.snack.open(`Asiento ${creado.numero} registrado`, 'OK', { duration: 3500 });
          this.aplicarRango();
        },
      });
    });
  }

  confirmarContraasiento(asiento: Asiento): void {
    const ref = this.dialog.open(ConfirmarDialog, {
      width: '440px',
      data: {
        titulo: `Generar contraasiento de ${asiento.numero}`,
        mensaje: 'Se creará una póliza inversa con cargos y abonos invertidos. ¿Continuar?',
        etiquetaConfirmar: 'Generar contraasiento',
      },
    });
    ref.afterClosed().subscribe((ok) => {
      if (!ok) return;
      this.api.generarContraasiento(asiento.id, 'Reversa solicitada desde interfaz contable').subscribe({
        next: (reversa) => {
          this.snack.open(`Contraasiento ${reversa.numero} generado`, 'OK', { duration: 3500 });
          this.aplicarRango();
        },
      });
    });
  }

  cerrarPeriodo(periodo: PeriodoContable): void {
    this.api.cerrarPeriodo(periodo.id).subscribe({
      next: () => {
        this.snack.open(`Periodo ${periodo.etiqueta} cerrado`, 'OK', { duration: 3000 });
        this.cargarTodo();
      },
    });
  }

  reabrirPeriodo(periodo: PeriodoContable): void {
    this.api
      .reabrirPeriodo(periodo.id, 'Reapertura autorizada por administración para ajuste contable')
      .subscribe({
        next: () => {
          this.snack.open(`Periodo ${periodo.etiqueta} reabierto`, 'OK', { duration: 3000 });
          this.cargarTodo();
        },
      });
  }
}
