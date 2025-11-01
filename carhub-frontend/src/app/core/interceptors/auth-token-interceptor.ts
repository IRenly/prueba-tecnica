import { HttpInterceptorFn, HttpErrorResponse, HttpRequest } from '@angular/common/http';
import { TokenStorage } from '../services/token-storage';
import { inject } from '@angular/core';
import { Router } from '@angular/router';
import { AuthSessionService } from '../services/auth-session';
import { Observable, throwError, of } from 'rxjs';
import { catchError, switchMap } from 'rxjs/operators';
import { Auth } from '../services/auth';

export const authTokenInterceptor: HttpInterceptorFn = (req, next) => {
  const router = inject(Router);
  const session = inject(AuthSessionService);
  const auth = inject(Auth);

  const token = TokenStorage.getToken();
  if (token) {
    req = req.clone({ setHeaders: { Authorization: `Bearer ${token}` } });
  }
  return next(req).pipe(
    catchError((err: HttpErrorResponse) => {
      const isAuthPath = req.url.includes('/auth/login') || req.url.includes('/auth/register') || req.url.includes('/auth/refresh') || req.url.includes('/auth/logout');
      if ((err.status === 401 || err.status === 403) && !isAuthPath) {
        // Intentar refresh con cookie HttpOnly
        return auth.refresh().pipe(
          switchMap(r => {
            session.setAuthenticated(r.token);
            const retried = attachAuth(req, r.token);
            return next(retried);
          }),
          catchError(() => {
            session.clear();
            router.navigate(['/auth/login']);
            return throwError(() => err);
          })
        );
      }
      return throwError(() => err);
    })
  );
};

function attachAuth(req: HttpRequest<any>, token: string): HttpRequest<any> {
  return req.clone({ setHeaders: { Authorization: `Bearer ${token}` } });
}
