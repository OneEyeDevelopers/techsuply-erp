import { CommonModule } from '@angular/common';
import { Component, ChangeDetectionStrategy, inject } from '@angular/core';
import { MatButtonModule } from '@angular/material/button';
import { MatDialog } from '@angular/material/dialog';
import { MatIconModule } from '@angular/material/icon';
import { MatListModule } from '@angular/material/list';
import { MatToolbarModule } from '@angular/material/toolbar';
import { MatTooltipModule } from '@angular/material/tooltip';
import { RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { ConfirmarDialog } from '../shared/confirmar.dialog';
import { AuthService } from './auth.service';

interface OpcionMenu {
  ruta: string;
  icono: string;
  nombre: string;
  /** Roles que pueden ver la opción; vacío = todos los autenticados. */
  roles?: string[];
}

const ETIQUETAS_ROL: Record<string, string> = {
  ADMIN: 'Administrador',
  COMPRAS: 'Compras',
  ALMACEN: 'Almacén',
  VENTAS: 'Ventas',
  DIRECCION: 'Dirección',
  LOGISTICA: 'Logística',
  AUDITOR: 'Auditoría',
  FINANZAS: 'Finanzas',
};

/**
 * Cascarón de la aplicación: barra lateral violeta contraíble con marca,
 * menú, perfil del usuario y cierre de sesión dentro de la misma barra.
 * Usa un layout flex (no MatSidenav) para que el contenido se reacomode
 * de inmediato en cada expansión/contracción del menú.
 */
@Component({
  selector: 'app-layout',
  changeDetection: ChangeDetectionStrategy.Eager,
  standalone: true,
  imports: [
    CommonModule,
    RouterOutlet,
    RouterLink,
    RouterLinkActive,
    MatToolbarModule,
    MatListModule,
    MatIconModule,
    MatButtonModule,
    MatTooltipModule,
  ],
  template: `
    <div class="contenedor">
      <aside class="menu" [class.contraido]="!expandido">
        <div class="marca">
          <div class="logo">TS</div>
          @if (expandido) {
            <div class="marca-texto">
              <strong>TechSupply</strong>
              <span>ERP Logístico</span>
            </div>
          }
        </div>

        <nav class="secciones">
          @if (expandido) {
            <div class="seccion">Catálogos</div>
          }
          <mat-nav-list>
            @for (opcion of opcionesVisibles(catalogo); track opcion.ruta) {
              <a
                mat-list-item
                [routerLink]="opcion.ruta"
                routerLinkActive="activo"
                [matTooltip]="expandido ? '' : opcion.nombre"
                matTooltipPosition="right"
              >
                <mat-icon matListItemIcon>{{ opcion.icono }}</mat-icon>
                @if (expandido) {
                  <span>{{ opcion.nombre }}</span>
                }
              </a>
            }
          </mat-nav-list>

          @if (expandido) {
            <div class="seccion">Operación</div>
          }
          <mat-nav-list>
            @for (opcion of opcionesVisibles(operacion); track opcion.ruta) {
              <a
                mat-list-item
                [routerLink]="opcion.ruta"
                routerLinkActive="activo"
                [matTooltip]="expandido ? '' : opcion.nombre"
                matTooltipPosition="right"
              >
                <mat-icon matListItemIcon>{{ opcion.icono }}</mat-icon>
                @if (expandido) {
                  <span>{{ opcion.nombre }}</span>
                }
              </a>
            }
          </mat-nav-list>
        </nav>

        <div class="pie-menu">
          <div class="avatar" [matTooltip]="usuario">{{ iniciales }}</div>
          @if (expandido) {
            <div class="usuario-texto">
              <strong>{{ usuario }}</strong>
              <span>{{ rolesEtiqueta }}</span>
            </div>
          }
          <button
            mat-icon-button
            class="logout"
            matTooltip="Cerrar sesión"
            (click)="confirmarCierre()"
          >
            <mat-icon>logout</mat-icon>
          </button>
        </div>
      </aside>

      <main class="principal">
        <mat-toolbar class="barra">
          <button
            mat-icon-button
            class="toggle"
            [matTooltip]="expandido ? 'Contraer menú' : 'Expandir menú'"
            (click)="expandido = !expandido"
          >
            <mat-icon>{{ expandido ? 'menu_open' : 'menu' }}</mat-icon>
          </button>
          <span class="titulo-barra">TechSupply Solutions</span>
          <span class="espaciador"></span>
          <span class="fecha">{{ fechaHoy }}</span>
        </mat-toolbar>
        <div class="contenido">
          <router-outlet />
        </div>
      </main>
    </div>
  `,
  styles: `
    .contenedor {
      display: flex;
      height: 100vh;
      width: 100%;
      overflow: hidden;
      background: var(--fondo-app);
    }

    .menu {
      flex: 0 0 auto;
      width: 260px;
      height: 100vh;
      display: flex;
      flex-direction: column;
      overflow: hidden;
      border-radius: 0 20px 20px 0;
      background: linear-gradient(175deg, #241a4f 0%, #3b1d6e 55%, #4c1d95 100%);
      color: #ece7fb;
      transition: width 0.22s ease;
    }
    .menu.contraido { width: 84px; border-radius: 0 16px 16px 0; }

    .marca {
      display: flex; align-items: center; gap: 12px;
      padding: 18px 16px 14px;
      border-bottom: 1px solid rgba(255, 255, 255, 0.10);
      min-height: 77px;
    }
    .menu.contraido .marca { justify-content: center; padding: 18px 0 14px; }
    .logo {
      min-width: 44px; width: 44px; height: 44px; border-radius: 13px;
      background: linear-gradient(135deg, #f59e0b, #fbbf24);
      display: grid; place-items: center;
      color: #241a4f; font-weight: 800; font-size: 16px;
      box-shadow: 0 6px 14px rgba(245, 158, 11, 0.35);
    }
    .marca-texto { display: flex; flex-direction: column; line-height: 1.2; white-space: nowrap; }
    .marca-texto strong { font-size: 17px; }
    .marca-texto span { font-size: 11px; color: #b7a9e8; }

    .secciones { flex: 1 1 auto; min-width: 0; overflow-y: auto; overflow-x: hidden; padding-top: 6px; }
    .seccion {
      margin: 12px 22px 6px;
      font-size: 11px; letter-spacing: 1.2px; text-transform: uppercase;
      color: #9d8fd8; white-space: nowrap;
    }

    ::ng-deep .menu .mat-mdc-list-item {
      color: #d6cdf6 !important;
      border-radius: 12px;
      margin: 3px 12px;
      height: 44px;
      width: auto;
      transition: background 0.15s ease;
    }
    ::ng-deep .menu .mat-mdc-list-item .mdc-list-item__primary-text {
      color: #d6cdf6 !important;
    }
    ::ng-deep .menu .mat-mdc-list-item .mat-icon { color: #c9bdf2; }
    ::ng-deep .menu .mat-mdc-list-item:hover { background: rgba(255, 255, 255, 0.09) !important; }
    ::ng-deep .menu .mat-mdc-list-item.activo {
      background: linear-gradient(90deg, rgba(245, 158, 11, 0.30), rgba(245, 158, 11, 0.08)) !important;
    }
    ::ng-deep .menu .mat-mdc-list-item.activo .mdc-list-item__primary-text {
      color: #ffffff !important;
    }
    ::ng-deep .menu .mat-mdc-list-item.activo .mat-icon { color: #fbbf24 !important; }

    .menu.contraido ::ng-deep .mat-mdc-list-item {
      margin: 3px 16px; padding: 0; width: 52px;
      justify-content: center;
    }
    .menu.contraido ::ng-deep .mat-mdc-list-item .mat-icon { margin: 0; }

    .pie-menu {
      margin-top: auto;
      display: flex; align-items: center; gap: 10px;
      padding: 14px 16px;
      border-top: 1px solid rgba(255, 255, 255, 0.12);
      background: rgba(0, 0, 0, 0.14);
      min-height: 73px;
    }
    .menu.contraido .pie-menu { flex-direction: column; gap: 8px; padding: 12px 8px; }
    .avatar {
      min-width: 36px; width: 36px; height: 36px; border-radius: 50%;
      background: linear-gradient(135deg, #7c3aed, #a855f7);
      color: #fff; display: grid; place-items: center; font-weight: 700; font-size: 14px;
    }
    .usuario-texto {
      display: flex; flex-direction: column; line-height: 1.2;
      flex: 1; min-width: 0; white-space: nowrap;
    }
    .usuario-texto strong { font-size: 13px; overflow: hidden; text-overflow: ellipsis; }
    .usuario-texto span { font-size: 11px; color: #b7a9e8; overflow: hidden; text-overflow: ellipsis; }
    ::ng-deep .menu .logout .mat-icon { color: #c9bdf2; }
    ::ng-deep .menu .logout:hover .mat-icon { color: #fbbf24; }

    .principal {
      flex: 1 1 auto;
      min-width: 0;
      height: 100vh;
      display: flex;
      flex-direction: column;
      overflow: hidden;
    }
    .barra {
      flex: 0 0 auto;
      background: #ffffff;
      border-bottom: 1px solid var(--borde-suave);
      color: #2b2738;
      height: 64px;
      padding: 0 18px;
      gap: 12px;
    }
    .toggle { color: #4c1d95; }
    .titulo-barra { font-weight: 600; }
    .espaciador { flex: 1 1 auto; }
    .fecha { font-size: 12px; color: #8a8798; }

    .contenido { flex: 1 1 auto; overflow-y: auto; padding: 26px 30px; }
  `,
})
export class LayoutComponent {
  readonly auth = inject(AuthService);
  private readonly dialog = inject(MatDialog);
  readonly fechaHoy = (() => {
    const texto = new Intl.DateTimeFormat('es-MX', {
      weekday: 'long',
      day: 'numeric',
      month: 'short',
    }).format(new Date());
    return texto.charAt(0).toUpperCase() + texto.slice(1);
  })();
  expandido = true;

  readonly catalogo: OpcionMenu[] = [
    {
      ruta: '/productos', icono: 'inventory_2', nombre: 'Productos',
      roles: ['ADMIN', 'COMPRAS', 'ALMACEN', 'VENTAS', 'DIRECCION', 'LOGISTICA'],
    },
    {
      ruta: '/lineas-producto', icono: 'category', nombre: 'Líneas de producto',
      roles: ['ADMIN', 'COMPRAS', 'ALMACEN', 'DIRECCION', 'LOGISTICA'],
    },
    {
      ruta: '/proveedores', icono: 'local_shipping', nombre: 'Proveedores',
      roles: ['ADMIN', 'COMPRAS', 'ALMACEN', 'VENTAS', 'DIRECCION', 'LOGISTICA'],
    },
    {
      ruta: '/almacenes', icono: 'warehouse', nombre: 'Almacenes',
      roles: ['ADMIN', 'COMPRAS', 'ALMACEN', 'DIRECCION', 'LOGISTICA'],
    },
    {
      ruta: '/clientes', icono: 'groups', nombre: 'Clientes',
      roles: ['ADMIN', 'VENTAS'],
    },
  ];

  readonly operacion: OpcionMenu[] = [
    {
      ruta: '/requisiciones', icono: 'fact_check', nombre: 'Requisiciones',
      roles: ['ADMIN', 'COMPRAS', 'ALMACEN', 'DIRECCION', 'LOGISTICA'],
    },
    {
      ruta: '/ordenes-compra', icono: 'shopping_cart', nombre: 'Órdenes de compra',
      roles: ['ADMIN', 'COMPRAS', 'ALMACEN', 'DIRECCION', 'LOGISTICA'],
    },
    {
      ruta: '/recepciones', icono: 'inventory', nombre: 'Recepciones',
      roles: ['ADMIN', 'COMPRAS', 'ALMACEN', 'LOGISTICA'],
    },
    {
      ruta: '/cotizaciones', icono: 'request_quote', nombre: 'Cotizaciones',
      roles: ['ADMIN', 'VENTAS'],
    },
    {
      ruta: '/ordenes-venta', icono: 'point_of_sale', nombre: 'Órdenes de venta',
      roles: ['ADMIN', 'VENTAS', 'ALMACEN'],
    },
    {
      ruta: '/inventario', icono: 'stacked_bar_chart', nombre: 'Inventario',
      roles: ['ADMIN', 'COMPRAS', 'ALMACEN', 'VENTAS', 'DIRECCION', 'LOGISTICA', 'AUDITOR', 'FINANZAS'],
    },
    {
      ruta: '/facturas', icono: 'receipt_long', nombre: 'Facturas y cobros',
      roles: ['ADMIN', 'FINANZAS', 'VENTAS', 'DIRECCION', 'AUDITOR'],
    },
    {
      ruta: '/contabilidad', icono: 'account_balance', nombre: 'Contabilidad',
      roles: ['ADMIN', 'FINANZAS', 'DIRECCION', 'AUDITOR'],
    },
    {
      ruta: '/dashboards-reporteria', icono: 'insights', nombre: 'Dashboards y Reportes',
      roles: ['ADMIN', 'DIRECCION', 'FINANZAS', 'VENTAS', 'COMPRAS', 'ALMACEN', 'AUDITOR'],
    },
  ];

  opcionesVisibles(opciones: OpcionMenu[]): OpcionMenu[] {
    return opciones.filter(
      (opcion) => !opcion.roles || opcion.roles.length === 0
        || this.auth.tieneAlgunRol(opcion.roles),
    );
  }

  get usuario(): string {
    return this.auth.usuario() ?? '';
  }

  get iniciales(): string {
    const nombre = this.usuario.split('_')[0] ?? 'U';
    return nombre.slice(0, 2).toUpperCase();
  }

  get rolesEtiqueta(): string {
    const etiquetas = this.auth.roles().map((rol) => {
      const clave = rol.replace(/^ROLE_/, '');
      return ETIQUETAS_ROL[clave] ?? clave;
    });
    const visibles = etiquetas.slice(0, 2).join(' · ');
    return etiquetas.length > 2 ? `${visibles} +${etiquetas.length - 2}` : visibles;
  }

  confirmarCierre(): void {
    const referencia = this.dialog.open(ConfirmarDialog, {
      width: '420px',
      data: {
        titulo: 'Cerrar sesión',
        mensaje: '¿Deseas cerrar la sesión actual?',
        etiquetaConfirmar: 'Cerrar sesión',
      },
    });
    referencia.afterClosed().subscribe((confirmado) => {
      if (confirmado) {
        this.auth.logout();
      }
    });
  }
}
