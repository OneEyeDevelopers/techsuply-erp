import { Component, inject } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatCardModule } from '@angular/material/card';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatIconModule } from '@angular/material/icon';
import { MatInputModule } from '@angular/material/input';
import { MatProgressBarModule } from '@angular/material/progress-bar';
import { Router } from '@angular/router';
import { AuthService } from '../../core/auth.service';

@Component({
  selector: 'app-login',
  standalone: true,
  imports: [
    ReactiveFormsModule,
    MatCardModule,
    MatFormFieldModule,
    MatInputModule,
    MatButtonModule,
    MatIconModule,
    MatProgressBarModule,
  ],
  template: `
    <div class="fondo">
      <div class="adorno">
        <div class="logo">TS</div>
        <h1>TechSupply <span>ERP</span></h1>
        <p>Compras · Inventario · Ventas · Contabilidad en una sola plataforma</p>
      </div>
      <mat-card class="tarjeta">
        <mat-card-header>
          <mat-card-title>Inicia sesión</mat-card-title>
          <mat-card-subtitle>Usa tu usuario corporativo</mat-card-subtitle>
        </mat-card-header>
        <mat-card-content>
          <form [formGroup]="formulario" (ngSubmit)="ingresar()">
            <mat-form-field appearance="outline" class="ancho" subscriptSizing="dynamic">
              <mat-label>Usuario</mat-label>
              <mat-icon matPrefix>person</mat-icon>
              <input matInput formControlName="username" autocomplete="username" />
              <mat-error>El usuario es obligatorio</mat-error>
            </mat-form-field>
            <mat-form-field appearance="outline" class="ancho" subscriptSizing="dynamic">
              <mat-label>Contraseña</mat-label>
              <mat-icon matPrefix>lock</mat-icon>
              <input
                matInput
                type="password"
                formControlName="password"
                autocomplete="current-password"
              />
              <mat-error>La contraseña es obligatoria</mat-error>
            </mat-form-field>
            @if (error) {
              <p class="error">{{ error }}</p>
            }
            @if (cargando) {
              <mat-progress-bar mode="indeterminate" />
            }
            <button
              mat-flat-button
              color="accent"
              class="ancho"
              type="submit"
              [disabled]="formulario.invalid || cargando"
            >
              Entrar
            </button>
          </form>
        </mat-card-content>
      </mat-card>
    </div>
  `,
  styles: `
    .fondo {
      min-height: 100vh;
      display: flex; align-items: center; justify-content: center; gap: 64px;
      padding: 24px;
      background:
        radial-gradient(1000px 600px at 10% -10%, rgba(245, 158, 11, 0.25), transparent 60%),
        linear-gradient(140deg, #1e1145 0%, #2e1065 55%, #4c1d95 100%);
    }
    .adorno { max-width: 420px; color: #f5f3ff; }
    .adorno .logo {
      width: 64px; height: 64px; border-radius: 18px; margin-bottom: 20px;
      background: linear-gradient(135deg, #f59e0b, #fbbf24);
      display: grid; place-items: center;
      color: #241a4f; font-weight: 800; font-size: 22px;
      box-shadow: 0 10px 24px rgba(245, 158, 11, 0.4);
    }
    .adorno h1 { font-size: 34px; margin: 0; }
    .adorno h1 span { color: #fbbf24; }
    .adorno p { color: #c4b5fd; margin-top: 8px; }
    .tarjeta { width: 400px; padding: 20px 16px; border-radius: 18px; }
    .ancho { width: 100%; margin-bottom: 10px; }
    .error { color: #b91c1c; font-size: 13px; }
    @media (max-width: 900px) { .adorno { display: none; } }
  `,
})
export class LoginComponent {
  private readonly auth = inject(AuthService);
  private readonly router = inject(Router);
  private readonly fb = inject(FormBuilder);

  readonly formulario = this.fb.nonNullable.group({
    username: ['', [Validators.required]],
    password: ['', [Validators.required]],
  });

  cargando = false;
  error = '';

  ingresar(): void {
    if (this.formulario.invalid) {
      return;
    }
    this.cargando = true;
    this.error = '';
    this.auth
      .login(this.formulario.value.username ?? '', this.formulario.value.password ?? '')
      .subscribe({
        next: () => this.router.navigate(['/']),
        error: () => {
          this.error = 'Usuario o contraseña inválidos';
          this.cargando = false;
        },
      });
  }
}
