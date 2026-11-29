import { HttpErrorResponse, HttpHandlerFn, HttpInterceptorFn, HttpRequest } from '@angular/common/http';
import { inject } from '@angular/core';
import { catchError, switchMap, throwError } from 'rxjs';
import { API_BASE } from '../api.config';
import { AuthService, LOGIN_URL, LOGOUT_URL, REFRESH_URL } from './auth.service';

const withBearer = (req: HttpRequest<unknown>, token: string) =>
  req.clone({ setHeaders: { Authorization: `Bearer ${token}` } });

/**
 * Attaches the access token to gateway calls. On a 401 it refreshes once and replays the
 * request; if the refresh fails the session is cleared and the user is sent to login.
 */
export const authInterceptor: HttpInterceptorFn = (req, next: HttpHandlerFn) => {
  const auth = inject(AuthService);

  const isApi = req.url.startsWith(API_BASE);
  const isAuthCall = [LOGIN_URL, REFRESH_URL, LOGOUT_URL].includes(req.url);
  if (!isApi || isAuthCall) {
    return next(req);
  }

  const token = auth.token();
  const outgoing = token ? withBearer(req, token) : req;

  return next(outgoing).pipe(
    catchError((err: unknown) => {
      if (!(err instanceof HttpErrorResponse) || err.status !== 401) {
        return throwError(() => err);
      }
      return auth.refresh().pipe(
        catchError((refreshErr: unknown) => {
          auth.logout();
          return throwError(() => refreshErr);
        }),
        switchMap((fresh) => next(withBearer(req, fresh))),
      );
    }),
  );
};
