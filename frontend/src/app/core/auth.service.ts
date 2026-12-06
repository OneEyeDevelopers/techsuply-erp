import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Router } from '@angular/router';
import { Observable, tap } from 'rxjs';
import { API_URL } from './config';

export interface TokenResponse {
  accessToken: string;
  refreshToken: string;
  tokenType: string;
  expiresIn: number;
}

const ACCESS_KEY = 'ts_access_token';
const REFRESH_KEY = 'ts_refresh_token';

/**
 * Gestiona la sesión contra /api/v1/auth: login, refresh y logout.
 * Los tokens se guardan en localStorage (suficiente para la demo).
 */
@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly http = inject(HttpClient);
  private readonly router = inject(Router);

  login(username: string, password: string): Observable<TokenResponse> {
    return this.http
      .post<TokenResponse>(`${API_URL}/auth/login`, { username, password })
      .pipe(tap((respuesta) => this.guardarTokens(respuesta)));
  }

  refresh(): Observable<TokenResponse> {
    const refreshToken = localStorage.getItem(REFRESH_KEY) ?? '';
    return this.http
      .post<TokenResponse>(`${API_URL}/auth/refresh`, { refreshToken })
      .pipe(tap((respuesta) => this.guardarTokens(respuesta)));
  }

  logout(): void {
    const refreshToken = localStorage.getItem(REFRESH_KEY) ?? '';
    if (refreshToken) {
      this.http.post(`${API_URL}/auth/logout`, { refreshToken }).subscribe();
    }
    this.limpiarTokens();
    this.router.navigate(['/login']);
  }

  private guardarTokens(respuesta: TokenResponse): void {
    localStorage.setItem(ACCESS_KEY, respuesta.accessToken);
    localStorage.setItem(REFRESH_KEY, respuesta.refreshToken);
  }

  private limpiarTokens(): void {
    localStorage.removeItem(ACCESS_KEY);
    localStorage.removeItem(REFRESH_KEY);
  }

  accessToken(): string | null {
    return localStorage.getItem(ACCESS_KEY);
  }

  estaAutenticado(): boolean {
    return !!this.accessToken();
  }

  usuario(): string | null {
    return this.claim('sub');
  }

  roles(): string[] {
    const roles = this.claim('roles') ?? '';
    return roles.split(',').filter((rol) => rol.length > 0);
  }

  /** ¿El usuario actual tiene al menos uno de los roles indicados? */
  tieneAlgunRol(roles: string[]): boolean {
    const propios = new Set(this.roles().map((rol) => rol.replace('ROLE_', '')));
    return roles.some((rol) => propios.has(rol));
  }

  private claim(nombre: string): string | null {
    const token = this.accessToken();
    if (!token) {
      return null;
    }
    try {
      const payload = JSON.parse(atob(token.split('.')[1]));
      const valor = payload[nombre];
      return typeof valor === 'string' ? valor : null;
    } catch {
      return null;
    }
  }
}
