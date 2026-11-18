import { CommonModule } from '@angular/common';
import { Component, inject } from '@angular/core';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatListModule } from '@angular/material/list';
import { MatSidenavModule } from '@angular/material/sidenav';
import { MatToolbarModule } from '@angular/material/toolbar';
import { RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { AuthService } from './auth.service';

interface OpcionMenu {
  ruta: string;
  icono: string;
  nombre: string;
}

/**
 * Cascarón de la aplicación interna: barra superior, menú lateral
 * y área de contenido. Cada funcionalidad se carga dentro del
 * router-outlet.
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
  ],
  template: `
    <mat-sidenav-container class="contenedor">
      <mat-sidenav mode="side" opened class="menu">
        <div class="marca">TechSupply <strong>ERP</strong></div>
        <mat-nav-list>
          @for (opcion of opciones; track opcion.ruta) {
            <a
              mat-list-item
              [routerLink]="opcion.ruta"
              routerLinkActive="activo"
            >
              <mat-icon>{{ opcion.icono }}</mat-icon>
              <span>{{ opcion.nombre }}</span>
            </a>
          }
        </mat-nav-list>
      </mat-sidenav>

      <mat-sidenav-content>
        <mat-toolbar color="primary">
          <span>TechSupply Solutions</span>
          <span class="espaciador"></span>
          <span class="usuario">{{ usuario }}</span>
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
    .contenedor { height: 100vh; }
    .menu { width: 240px; background: #fafafa; }
    .marca { padding: 20px 16px; font-size: 20px; color: #3f51b5; }
    .activo { background: #e8eaf6 !important; }
    .espaciador { flex: 1 1 auto; }
    .usuario { font-size: 14px; margin-right: 8px; }
    .contenido { padding: 24px; }
  `,
})
export class LayoutComponent {
  readonly auth = inject(AuthService);

  readonly opciones: OpcionMenu[] = [
    { ruta: '/productos', icono: 'inventory_2', nombre: 'Productos' },
    { ruta: '/proveedores', icono: 'local_shipping', nombre: 'Proveedores' },
    { ruta: '/almacenes', icono: 'warehouse', nombre: 'Almacenes' },
    { ruta: '/requisiciones', icono: 'fact_check', nombre: 'Requisiciones' },
    { ruta: '/ordenes-compra', icono: 'shopping_cart', nombre: 'Órdenes de compra' },
    { ruta: '/recepciones', icono: 'inventory', nombre: 'Recepciones' },
    { ruta: '/inventario', icono: 'stacked_bar_chart', nombre: 'Inventario' },
  ];

  get usuario(): string {
    return this.auth.usuario() ?? '';
  }

  cerrarSesion(): void {
    this.auth.logout();
  }
}
