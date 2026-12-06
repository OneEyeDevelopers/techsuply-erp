import { Component, ChangeDetectionStrategy } from '@angular/core';
import { MatCardModule } from '@angular/material/card';

/**
 * Pantalla de bienvenida temporal; se sustituye por el dashboard
 * de alertas de inventario en el Sprint 3.
 */
@Component({
  selector: 'app-inicio',
  changeDetection: ChangeDetectionStrategy.Eager,
  standalone: true,
  imports: [MatCardModule],
  template: `
    <mat-card>
      <mat-card-header>
        <mat-card-title>Bienvenido al ERP de TechSupply</mat-card-title>
      </mat-card-header>
      <mat-card-content>
        <p>Usa el menú lateral para gestionar productos, proveedores, almacenes,
        compras e inventario.</p>
      </mat-card-content>
    </mat-card>
  `,
})
export class InicioComponent {}
