import { HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { catchError, switchMap, throwError } from 'rxjs';
import { AuthService } from './auth.service';

/**
 * Adjunta el Bearer token a las llamadas a la API y, ante un 401,
 * intenta renovar la sesión una vez con el refresh token.
 */
export const authInterceptor: HttpInterceptorFn = (req, next) => {
  const auth = inject(AuthService);

  const token = auth.accessToken();
  const esPeticionAuth = req.url.includes('/auth/');
  const peticion = token && !esPeticionAuth
    ? req.clone({ setHeaders: { Authorization: `Bearer ${token}` } })
    : req;

  return next(peticion).pipe(
    catchError((error: HttpErrorResponse) => {
      if (error.status === 401 && !esPeticionAuth) {
        return auth.refresh().pipe(
          switchMap((respuesta) =>
            next(req.clone({ setHeaders: { Authorization: `Bearer ${respuesta.accessToken}` } })),
          ),
          catchError(() => {
            auth.logout();
            return throwError(() => error);
          }),
        );
      }
      return throwError(() => error);
    }),
  );
};
