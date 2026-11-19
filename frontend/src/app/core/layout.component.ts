import { CommonModule } from '@angular/common';
import { Component, inject } from '@angular/core';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatListModule } from '@angular/material/list';
import { MatSidenavModule } from '@angular/material/sidenav';
import { MatToolbarModule } from '@angular/material/toolbar';
import { MatTooltipModule } from '@angular/material/tooltip';
import { RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { AuthService } from './auth.service';

interface OpcionMenu {
  ruta: string;
  icono: string;
  nombre: string;
}

/**
 * Cascarón de la aplicación interna: barra lateral contraíble con
 * gradiente violeta, barra superior blanca y área de contenido.
 */
@Component({
  selector: 'app-layout',
  standalone: true,
  imports: [
    CommonModule,
    RouterOutlet,
    RouterLink,
    RouterLinkActive,
    MatToolbarModule,
    MatSidenavModule,
    MatListModule,
    MatIconModule,
    MatButtonModule,
    MatTooltipModule,
  ],
  template: `
    <mat-sidenav-container class="contenedor">
      <mat-sidenav
        mode="side"
        [opened]="abierto"
        class="menu"
        [class.contraido]="!abierto"
      >
        <div class="marca">
          <div class="logo">TS</div>
          @if (abierto) {
            <div class="marca-texto">
              <strong>TechSupply</strong>
              <span>ERP Logístico</span>
            </div>
          }
        </div>

        @if (abierto) {
          <div class="seccion">Catálogos</div>
        }
        <mat-nav-list>
          @for (opcion of catalogo; track opcion.ruta) {
            <a
              mat-list-item
              [routerLink]="opcion.ruta"
              routerLinkActive="activo"
              [matTooltip]="abierto ? '' : opcion.nombre"
              matTooltipPosition="right"
            >
              <mat-icon matListItemIcon>{{ opcion.icono }}</mat-icon>
              @if (abierto) {
                <span>{{ opcion.nombre }}</span>
              }
            </a>
          }
        </mat-nav-list>

        @if (abierto) {
          <div class="seccion">Operación</div>
        }
        <mat-nav-list>
          @for (opcion of operacion; track opcion.ruta) {
            <a
              mat-list-item
              [routerLink]="opcion.ruta"
              routerLinkActive="activo"
              [matTooltip]="abierto ? '' : opcion.nombre"
              matTooltipPosition="right"
            >
              <mat-icon matListItemIcon>{{ opcion.icono }}</mat-icon>
              @if (abierto) {
                <span>{{ opcion.nombre }}</span>
              }
            </a>
          }
        </mat-nav-list>
      </mat-sidenav>

      <mat-sidenav-content>
        <mat-toolbar class="barra">
          <button mat-icon-button matTooltip="Contraer / expandir menú" (click)="abierto = !abierto">
            <mat-icon>{{ abierto ? 'menu_open' : 'menu' }}</mat-icon>
          </button>
          <span class="titulo-barra">TechSupply Solutions</span>
          <span class="espaciador"></span>
          <div class="usuario">
            <div class="avatar">{{ iniciales }}</div>
            <div class="usuario-texto">
              <strong>{{ usuario }}</strong>
              <span>{{ rolesEtiqueta }}</span>
            </div>
          </div>
          <button mat-icon-button matTooltip="Cerrar sesión" (click)="cerrarSesion()">
            <mat-icon>logout</mat-icon>
          </button>
        </mat-toolbar>
        <div class="contenido">
          <router-outlet />
        </div>
      </mat-sidenav-content>
    </mat-sidenav-container>
  `,
  styles: `
    .contenedor { height: 100vh; background: var(--fondo-app); }

    .menu {
      width: 252px;
      border: none;
      border-radius: 0 20px 20px 0;
      background: linear-gradient(175deg, #241a4f 0%, #3b1d6e 55%, #4c1d95 100%);
      color: #ece7fb;
      transition: width 0.22s ease;
      ::ng-deep .mat-drawer-inner-container { overflow: hidden; }
    }
    .menu.contraido { width: 78px; border-radius: 0; }

    .marca { display: flex; align-items: center; gap: 12px; padding: 22px 17px 18px; }
    .menu.contraido .marca { justify-content: center; padding: 22px 0 18px; }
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
      margin: 3px 13px; padding: 0; width: 52px;
      justify-content: center;
    }
    .menu.contraido ::ng-deep .mat-mdc-list-item .mat-icon { margin: 0; }

    .barra {
      background: #ffffff;
      border-bottom: 1px solid var(--borde-suave);
      color: #2b2738;
      height: 64px;
      gap: 10px;
    }
    .titulo-barra { font-weight: 600; }
    .espaciador { flex: 1 1 auto; }

    .usuario { display: flex; align-items: center; gap: 10px; margin-right: 6px; }
    .avatar {
      width: 36px; height: 36px; border-radius: 50%;
      background: linear-gradient(135deg, #7c3aed, #a855f7);
      color: #fff; display: grid; place-items: center; font-weight: 700; font-size: 14px;
    }
    .usuario-texto { display: flex; flex-direction: column; line-height: 1.2; }
    .usuario-texto strong { font-size: 13px; }
    .usuario-texto span { font-size: 11px; color: var(--texto-suave); }

    .contenido { padding: 26px 30px; }
  `,
})
export class LayoutComponent {
  readonly auth = inject(AuthService);
  abierto = true;

  readonly catalogo: OpcionMenu[] = [
    { ruta: '/productos', icono: 'inventory_2', nombre: 'Productos' },
    { ruta: '/lineas-producto', icono: 'category', nombre: 'Líneas de producto' },
    { ruta: '/proveedores', icono: 'local_shipping', nombre: 'Proveedores' },
    { ruta: '/almacenes', icono: 'warehouse', nombre: 'Almacenes' },
  ];

  readonly operacion: OpcionMenu[] = [
    { ruta: '/requisiciones', icono: 'fact_check', nombre: 'Requisiciones' },
    { ruta: '/ordenes-compra', icono: 'shopping_cart', nombre: 'Órdenes de compra' },
    { ruta: '/recepciones', icono: 'inventory', nombre: 'Recepciones' },
    { ruta: '/inventario', icono: 'stacked_bar_chart', nombre: 'Inventario' },
  ];

  get usuario(): string {
    return this.auth.usuario() ?? '';
  }

  get iniciales(): string {
    const nombre = this.usuario.split('_')[0] ?? 'U';
    return nombre.slice(0, 2).toUpperCase();
  }

  get rolesEtiqueta(): string {
    return this.auth.roles().join(' · ');
  }

  cerrarSesion(): void {
    this.auth.logout();
  }
}
