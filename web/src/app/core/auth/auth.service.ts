import { isPlatformBrowser } from '@angular/common';
import { HttpClient } from '@angular/common/http';
import { Injectable, PLATFORM_ID, computed, inject, signal } from '@angular/core';
import { Router } from '@angular/router';
import { Observable, catchError, finalize, map, of, shareReplay, tap, throwError } from 'rxjs';
import { API_BASE, ApiResponse } from '../api.config';
import { JwtPayload, LoginRequest, SessionUser, TokenPair } from './auth.models';

const REFRESH_KEY = 'juno.refresh';

export const LOGIN_URL = `${API_BASE}/auth/login`;
export const REFRESH_URL = `${API_BASE}/auth/refresh`;
export const LOGOUT_URL = `${API_BASE}/auth/logout`;

function decodeJwt(token: string): JwtPayload | null {
  try {
    const payload = token.split('.')[1].replace(/-/g, '+').replace(/_/g, '/');
    return JSON.parse(atob(payload)) as JwtPayload;
  } catch {
    return null;
  }
}

/**
 * Session state. The access token lives in memory only; the refresh token is kept in
 * localStorage so a page reload can restore the session via {@link restore}.
 */
@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly http = inject(HttpClient);
  private readonly router = inject(Router);
  private readonly isBrowser = isPlatformBrowser(inject(PLATFORM_ID));

  private readonly accessToken = signal<string | null>(null);
  private refreshInFlight$: Observable<string> | null = null;

  readonly token = this.accessToken.asReadonly();
  readonly isAuthenticated = computed(() => this.accessToken() !== null);
  readonly user = computed<SessionUser | null>(() => {
    const token = this.accessToken();
    const payload = token ? decodeJwt(token) : null;
    return payload ? { id: payload.sub, roles: payload.roles ?? [] } : null;
  });

  login(credentials: LoginRequest): Observable<void> {
    return this.http
      .post<ApiResponse<TokenPair>>(LOGIN_URL, credentials)
      .pipe(map((res) => void this.store(res)));
  }

  /** Called once at startup. Never errors: no/invalid refresh token just means logged out. */
  restore(): Observable<void> {
    if (!this.getRefreshToken()) {
      return of(undefined);
    }
    return this.refresh().pipe(
      map(() => undefined),
      catchError(() => of(undefined)),
    );
  }

  /**
   * Exchanges the refresh token for a new pair. Concurrent callers share one request, so a
   * burst of 401s triggers a single refresh.
   */
  refresh(): Observable<string> {
    if (this.refreshInFlight$) {
      return this.refreshInFlight$;
    }
    const refreshToken = this.getRefreshToken();
    if (!refreshToken) {
      this.clear();
      return throwError(() => new Error('No refresh token'));
    }
    this.refreshInFlight$ = this.http
      .post<ApiResponse<TokenPair>>(REFRESH_URL, { refreshToken })
      .pipe(
        map((res) => this.store(res)),
        tap({ error: () => this.clear() }),
        finalize(() => (this.refreshInFlight$ = null)),
        shareReplay({ bufferSize: 1, refCount: false }),
      );
    return this.refreshInFlight$;
  }

  /** Revokes the refresh token server-side (best effort), then clears the local session. */
  logout(): void {
    const refreshToken = this.getRefreshToken();
    this.clear();
    if (refreshToken) {
      this.http.post(LOGOUT_URL, { refreshToken }).subscribe({ error: () => undefined });
    }
    void this.router.navigateByUrl('/');
  }

  private store(res: ApiResponse<TokenPair>): string {
    const tokens = res.data;
    if (!res.success || !tokens?.accessToken || !tokens.refreshToken) {
      throw new Error(res.error?.message ?? 'Malformed auth response');
    }
    this.accessToken.set(tokens.accessToken);
    this.setRefreshToken(tokens.refreshToken);
    return tokens.accessToken;
  }

  private clear(): void {
    this.accessToken.set(null);
    this.setRefreshToken(null);
  }

  private getRefreshToken(): string | null {
    return this.isBrowser ? localStorage.getItem(REFRESH_KEY) : null;
  }

  private setRefreshToken(value: string | null): void {
    if (!this.isBrowser) return;
    if (value) localStorage.setItem(REFRESH_KEY, value);
    else localStorage.removeItem(REFRESH_KEY);
  }
}
