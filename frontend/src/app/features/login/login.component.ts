import { Component, inject } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatCardModule } from '@angular/material/card';
import { MatFormFieldModule } from '@angular/material/form-field';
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
    MatProgressBarModule,
  ],
  template: `
    <div class="fondo">
      <mat-card class="tarjeta">
        <mat-card-header>
          <mat-card-title>TechSupply ERP</mat-card-title>
          <mat-card-subtitle>Inicia sesión con tu usuario corporativo</mat-card-subtitle>
        </mat-card-header>
        <mat-card-content>
          <form [formGroup]="formulario" (ngSubmit)="ingresar()">
            <mat-form-field appearance="outline" class="ancho">
              <mat-label>Usuario</mat-label>
              <input matInput formControlName="username" autocomplete="username" />
            </mat-form-field>
            <mat-form-field appearance="outline" class="ancho">
              <mat-label>Contraseña</mat-label>
              <input
                matInput
                type="password"
                formControlName="password"
                autocomplete="current-password"
              />
            </mat-form-field>
            @if (error) {
              <p class="error">{{ error }}</p>
            }
            @if (cargando) {
              <mat-progress-bar mode="indeterminate" />
            }
            <button
              mat-flat-button
              color="primary"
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
      height: 100vh;
      display: flex;
      align-items: center;
      justify-content: center;
      background: linear-gradient(135deg, #3f51b5, #7986cb);
    }
    .tarjeta { width: 380px; padding: 16px; }
    .ancho { width: 100%; margin-bottom: 8px; }
    .error { color: #b71c1c; font-size: 13px; }
  `,
})
export class LoginComponent {
  private readonly auth = inject(AuthService);
  private readonly router = inject(Router);

  readonly formulario = inject(FormBuilder).nonNullable.group({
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
