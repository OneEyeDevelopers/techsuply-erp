import { Routes } from '@angular/router';
import { authGuard } from './core/auth.guard';

export const routes: Routes = [
  {
    path: 'login',
    loadComponent: () =>
      import('./features/login/login.component').then((m) => m.LoginComponent),
  },
  {
    path: '',
    canActivate: [authGuard],
    loadComponent: () => import('./core/layout.component').then((m) => m.LayoutComponent),
    children: [
      { path: '', pathMatch: 'full', redirectTo: 'inicio' },
      {
        path: 'inicio',
        loadComponent: () => import('./features/inicio.component').then((m) => m.InicioComponent),
      },
      {
        path: 'productos',
        loadComponent: () =>
          import('./features/maestra/productos.component').then((m) => m.ProductosComponent),
      },
      {
        path: 'proveedores',
        loadComponent: () =>
          import('./features/maestra/proveedores.component').then((m) => m.ProveedoresComponent),
      },
      {
        path: 'almacenes',
        loadComponent: () =>
          import('./features/maestra/almacenes.component').then((m) => m.AlmacenesComponent),
      },
      {
        path: 'lineas-producto',
        loadComponent: () =>
          import('./features/maestra/lineas.component').then((m) => m.LineasComponent),
      },
      {
        path: 'requisiciones',
        loadComponent: () =>
          import('./features/compras/requisiciones.component').then(
            (m) => m.RequisicionesComponent,
          ),
      },
      {
        path: 'ordenes-compra',
        loadComponent: () =>
          import('./features/compras/ordenes.component').then((m) => m.OrdenesComponent),
      },
      {
        path: 'recepciones',
        loadComponent: () =>
          import('./features/compras/recepciones.component').then((m) => m.RecepcionesComponent),
      },
      {
        path: 'inventario',
        loadComponent: () =>
          import('./features/inventario/inventario.component').then((m) => m.InventarioComponent),
      },
    ],
  },
  { path: '**', redirectTo: '' },
];
