import { Component, ChangeDetectionStrategy, inject } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatIconModule } from '@angular/material/icon';
import { MatInputModule } from '@angular/material/input';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { Router } from '@angular/router';
import { AuthService } from '../../core/auth.service';

interface CuentaDemo {
  etiqueta: string;
  usuario: string;
}

@Component({
  selector: 'app-login',
  changeDetection: ChangeDetectionStrategy.Eager,
  standalone: true,
  imports: [
    ReactiveFormsModule,
    MatFormFieldModule,
    MatInputModule,
    MatButtonModule,
    MatIconModule,
    MatProgressSpinnerModule,
  ],
  template: `
    <div class="pantalla">
      <section class="panel-marca">
        <div class="marca">
          <div class="logo">TS</div>
          <div class="marca-nombre">
            <strong>TechSupply</strong>
            <span>ERP Logístico</span>
          </div>
        </div>

        <div class="hero">
          <p class="eyebrow">Compras · Inventario · Operación</p>
          <h1>Tu cadena de suministro, <span>en orden.</span></h1>
          <p class="bajada">
            Requisiciones, órdenes de compra, recepciones y existencias conectadas
            en una sola plataforma, con control por roles y trazabilidad completa.
          </p>

          <ul class="beneficios">
            <li>
              <span class="icono"><mat-icon>fact_check</mat-icon></span>
              <div><strong>Compras con autorizaciones</strong><small>Del requerimiento a la recepción sin capturas duplicadas.</small></div>
            </li>
            <li>
              <span class="icono"><mat-icon>monitoring</mat-icon></span>
              <div><strong>Inventario en tiempo real</strong><small>Kardex, alertas de stock, conteos y análisis ABC.</small></div>
            </li>
            <li>
              <span class="icono"><mat-icon>shield_person</mat-icon></span>
              <div><strong>Acceso por responsabilidad</strong><small>Cada rol ve únicamente lo que necesita operar.</small></div>
            </li>
          </ul>
        </div>

        <div class="panel-pie">
          <span>TechSupply Solutions · Fase 3</span>
          <span class="punto"></span>
          <span>Ambiente de demostración</span>
        </div>
      </section>

      <section class="panel-acceso">
        <div class="tarjeta">
          <div class="cabecera">
            <span class="sello"><mat-icon>lock_open</mat-icon> Acceso seguro</span>
            <h2>Bienvenido de nuevo</h2>
            <p>Ingresa con tu usuario corporativo para continuar.</p>
          </div>

          <form [formGroup]="formulario" (ngSubmit)="ingresar()" class="formulario">
            <mat-form-field appearance="outline" subscriptSizing="dynamic">
              <mat-label>Usuario</mat-label>
              <mat-icon matPrefix>badge</mat-icon>
              <input matInput formControlName="username" autocomplete="username" placeholder="ej. laura_compras" />
              @if (formulario.controls.username.hasError('required')) {
                <mat-error>El usuario es obligatorio</mat-error>
              }
            </mat-form-field>

            <mat-form-field appearance="outline" subscriptSizing="dynamic">
              <mat-label>Contraseña</mat-label>
              <mat-icon matPrefix>key</mat-icon>
              <input
                matInput
                [type]="verPassword ? 'text' : 'password'"
                formControlName="password"
                autocomplete="current-password"
                placeholder="••••••••"
              />
              <button
                mat-icon-button
                matSuffix
                type="button"
                [attr.aria-label]="verPassword ? 'Ocultar contraseña' : 'Mostrar contraseña'"
                (click)="verPassword = !verPassword"
              >
                <mat-icon>{{ verPassword ? 'visibility_off' : 'visibility' }}</mat-icon>
              </button>
              @if (formulario.controls.password.hasError('required')) {
                <mat-error>La contraseña es obligatoria</mat-error>
              }
            </mat-form-field>

            @if (error) {
              <div class="alerta">
                <mat-icon>error_outline</mat-icon>
                <span>{{ error }}</span>
              </div>
            }

            <button
              mat-flat-button
              color="primary"
              class="entrar"
              type="submit"
              [disabled]="formulario.invalid || cargando"
            >
              @if (cargando) {
                <mat-progress-spinner diameter="18" mode="indeterminate" />
              } @else {
                <mat-icon>arrow_forward</mat-icon>
              }
              <span>{{ cargando ? 'Validando acceso…' : 'Entrar al sistema' }}</span>
            </button>
          </form>

          <div class="demo">
            <div class="demo-titulo">
              <mat-icon>science</mat-icon>
              <span>Cuentas de demostración</span>
            </div>
            <div class="demo-botones">
              @for (cuenta of cuentasDemo; track cuenta.usuario) {
                <button type="button" class="demo-boton" (click)="usarDemo(cuenta)">
                  {{ cuenta.etiqueta }}
                </button>
              }
            </div>
            <p class="demo-nota">Contraseña para todas: <code>password123</code></p>
          </div>
        </div>

        <p class="legal">© 2026 TechSupply Solutions · Uso interno</p>
      </section>
    </div>
  `,
  styles: `
    :host { display: block; }

    .pantalla {
      min-height: 100vh;
      display: grid;
      grid-template-columns: minmax(0, 1.05fr) minmax(420px, 0.95fr);
      background: #f6f4fb;
    }

    .panel-marca {
      position: relative;
      display: flex;
      flex-direction: column;
      padding: 42px 56px;
      overflow: hidden;
      color: #f5f3ff;
      background:
        radial-gradient(900px 520px at -5% 0%, rgba(245, 158, 11, 0.32), transparent 58%),
        radial-gradient(700px 520px at 100% 100%, rgba(168, 85, 247, 0.40), transparent 62%),
        linear-gradient(150deg, #1c1240 0%, #2e1065 48%, #4c1d95 100%);
    }
    .panel-marca::after {
      content: '';
      position: absolute;
      inset: 0;
      background-image:
        linear-gradient(rgba(255, 255, 255, 0.035) 1px, transparent 1px),
        linear-gradient(90deg, rgba(255, 255, 255, 0.035) 1px, transparent 1px);
      background-size: 42px 42px;
      mask-image: radial-gradient(600px 500px at 30% 40%, #000 20%, transparent 80%);
      pointer-events: none;
    }

    .marca { display: flex; align-items: center; gap: 14px; position: relative; z-index: 1; }
    .logo {
      width: 48px; height: 48px; border-radius: 14px;
      background: linear-gradient(135deg, #f59e0b, #fbbf24);
      display: grid; place-items: center;
      color: #241a4f; font-weight: 800; font-size: 17px;
      box-shadow: 0 10px 24px rgba(245, 158, 11, 0.35);
    }
    .marca-nombre { display: flex; flex-direction: column; line-height: 1.15; }
    .marca-nombre strong { font-size: 19px; letter-spacing: 0.2px; }
    .marca-nombre span { font-size: 12px; color: #c4b5fd; }

    .hero {
      position: relative;
      z-index: 1;
      max-width: 560px;
      margin: auto 0;
      padding: 48px 0;
    }
    .eyebrow {
      display: inline-block;
      margin: 0 0 18px;
      padding: 6px 12px;
      border-radius: 999px;
      border: 1px solid rgba(251, 191, 36, 0.35);
      background: rgba(245, 158, 11, 0.12);
      color: #fcd34d;
      font-size: 11px;
      font-weight: 600;
      letter-spacing: 1.2px;
      text-transform: uppercase;
    }
    .hero h1 {
      margin: 0;
      font-size: clamp(36px, 4.2vw, 54px);
      line-height: 1.05;
      letter-spacing: -1.5px;
      font-weight: 800;
    }
    .hero h1 span {
      color: #fbbf24;
      background: linear-gradient(90deg, #fbbf24, #fde68a);
      -webkit-background-clip: text;
      background-clip: text;
      -webkit-text-fill-color: transparent;
    }
    .bajada {
      margin: 18px 0 30px;
      max-width: 480px;
      color: #c9bdf2;
      font-size: 15px;
      line-height: 1.6;
    }

    .beneficios { list-style: none; margin: 0; padding: 0; display: grid; gap: 14px; }
    .beneficios li {
      display: flex; align-items: flex-start; gap: 14px;
      padding: 14px 16px;
      border-radius: 14px;
      border: 1px solid rgba(255, 255, 255, 0.09);
      background: rgba(255, 255, 255, 0.045);
      backdrop-filter: blur(4px);
    }
    .beneficios .icono {
      flex: 0 0 auto;
      width: 38px; height: 38px; border-radius: 11px;
      display: grid; place-items: center;
      background: rgba(245, 158, 11, 0.16);
      color: #fbbf24;
    }
    .beneficios .icono mat-icon { font-size: 21px; width: 21px; height: 21px; }
    .beneficios div { display: flex; flex-direction: column; gap: 2px; }
    .beneficios strong { font-size: 13.5px; }
    .beneficios small { color: #b7a9e8; font-size: 12px; line-height: 1.45; }

    .panel-pie {
      position: relative; z-index: 1;
      display: flex; align-items: center; gap: 10px;
      color: #9d8fd8; font-size: 11.5px;
    }
    .punto { width: 4px; height: 4px; border-radius: 50%; background: #f59e0b; }

    .panel-acceso {
      display: flex;
      flex-direction: column;
      align-items: center;
      justify-content: center;
      gap: 18px;
      padding: 40px 28px;
    }

    .tarjeta {
      width: min(440px, 100%);
      padding: 34px 34px 26px;
      border-radius: 22px;
      background: #ffffff;
      border: 1px solid #ece8f5;
      box-shadow: 0 26px 70px rgba(46, 16, 101, 0.13);
    }

    .cabecera { margin-bottom: 24px; }
    .sello {
      display: inline-flex; align-items: center; gap: 6px;
      margin-bottom: 14px;
      padding: 5px 10px;
      border-radius: 999px;
      background: #f3e8ff;
      color: #6d28d9;
      font-size: 11px;
      font-weight: 700;
      letter-spacing: 0.4px;
      text-transform: uppercase;
    }
    .sello mat-icon { font-size: 14px; width: 14px; height: 14px; }
    .cabecera h2 { margin: 0; font-size: 26px; letter-spacing: -0.5px; color: #241a4f; }
    .cabecera p { margin: 6px 0 0; color: #716d80; font-size: 13.5px; }

    .formulario { display: flex; flex-direction: column; gap: 14px; }
    .formulario mat-form-field { width: 100%; }
    .formulario mat-icon[matPrefix] { color: #8b5cf6; margin-right: 6px; }

    .alerta {
      display: flex; align-items: center; gap: 8px;
      padding: 10px 12px;
      border-radius: 10px;
      background: #fef2f2;
      border: 1px solid #fecaca;
      color: #b91c1c;
      font-size: 12.5px;
    }
    .alerta mat-icon { font-size: 18px; width: 18px; height: 18px; }

    .entrar {
      height: 48px;
      margin-top: 4px;
      border-radius: 12px;
      font-weight: 600;
      font-size: 14px;
      background: linear-gradient(135deg, #6d28d9, #7c3aed) !important;
      color: #ffffff !important;
      box-shadow: 0 10px 24px rgba(109, 40, 217, 0.28);
    }
    .entrar mat-icon { margin-left: 6px; }
    .entrar mat-progress-spinner { margin-right: 8px; }

    .demo {
      margin-top: 24px;
      padding-top: 20px;
      border-top: 1px dashed #e6e1f0;
    }
    .demo-titulo {
      display: flex; align-items: center; gap: 6px;
      color: #6d6a7c; font-size: 11px; font-weight: 700;
      letter-spacing: 0.8px; text-transform: uppercase;
    }
    .demo-titulo mat-icon { font-size: 16px; width: 16px; height: 16px; color: #8b5cf6; }
    .demo-botones { display: flex; flex-wrap: wrap; gap: 8px; margin-top: 10px; }
    .demo-boton {
      padding: 6px 11px;
      border-radius: 8px;
      border: 1px solid #ddd4f0;
      background: #faf8ff;
      color: #5b21b6;
      font-size: 11.5px;
      font-weight: 600;
      cursor: pointer;
      transition: background 0.15s ease, border-color 0.15s ease;
    }
    .demo-boton:hover { background: #f3e8ff; border-color: #c4b5fd; }
    .demo-nota { margin: 10px 0 0; color: #8a8798; font-size: 11.5px; }
    .demo-nota code {
      padding: 2px 6px;
      border-radius: 5px;
      background: #f3f0fa;
      color: #4c1d95;
      font-size: 11px;
    }

    .legal { margin: 0; color: #a09caf; font-size: 11px; }

    @media (max-width: 980px) {
      .pantalla { grid-template-columns: 1fr; }
      .panel-marca { display: none; }
      .panel-acceso { min-height: 100vh; background: linear-gradient(160deg, #faf8ff, #f1ebff); }
    }
    @media (max-width: 520px) {
      .tarjeta { padding: 26px 20px 20px; border-radius: 18px; }
      .panel-acceso { padding: 24px 14px; }
    }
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

  readonly cuentasDemo: CuentaDemo[] = [
    { etiqueta: 'Administrador', usuario: 'victor_admin' },
    { etiqueta: 'Compras', usuario: 'laura_compras' },
    { etiqueta: 'Almacén', usuario: 'vero_logistica' },
    { etiqueta: 'Dirección', usuario: 'direccion_gerencia' },
  ];

  cargando = false;
  error = '';
  verPassword = false;

  usarDemo(cuenta: CuentaDemo): void {
    this.formulario.setValue({ username: cuenta.usuario, password: 'password123' });
    this.error = '';
  }

  ingresar(): void {
    if (this.formulario.invalid) {
      this.formulario.markAllAsTouched();
      return;
    }
    this.cargando = true;
    this.error = '';
    this.auth
      .login(this.formulario.value.username ?? '', this.formulario.value.password ?? '')
      .subscribe({
        next: () => this.router.navigate(['/']),
        error: () => {
          this.error = 'Usuario o contraseña inválidos. Verifica tus datos e intenta de nuevo.';
          this.cargando = false;
        },
      });
  }
}
