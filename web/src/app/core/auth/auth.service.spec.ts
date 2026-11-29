import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { provideRouter } from '@angular/router';
import { AuthService, LOGIN_URL, LOGOUT_URL, REFRESH_URL } from './auth.service';

function jwt(payload: object): string {
  const b64 = (o: object) => btoa(JSON.stringify(o));
  return `${b64({ alg: 'HS256' })}.${b64(payload)}.sig`;
}

const envelope = (accessToken: string, refreshToken: string) => ({
  success: true,
  data: { accessToken, refreshToken },
  timestamp: new Date().toISOString(),
});

describe('AuthService', () => {
  let auth: AuthService;
  let http: HttpTestingController;

  beforeEach(() => {
    localStorage.clear();
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting(), provideRouter([])],
    });
    auth = TestBed.inject(AuthService);
    http = TestBed.inject(HttpTestingController);
  });

  afterEach(() => http.verify());

  it('login stores the access token in memory and exposes the user', () => {
    const access = jwt({ sub: 'user-1', roles: ['ADMIN'], token_type: 'ACCESS' });
    auth.login({ username: 'a', password: 'b' }).subscribe();

    const req = http.expectOne(LOGIN_URL);
    expect(req.request.body).toEqual({ username: 'a', password: 'b' });
    req.flush(envelope(access, 'refresh-1'));

    expect(auth.isAuthenticated()).toBe(true);
    expect(auth.user()).toEqual({ id: 'user-1', roles: ['ADMIN'] });
    expect(localStorage.getItem('juno.refresh')).toBe('refresh-1');
  });

  it('restore is a no-op without a refresh token', () => {
    auth.restore().subscribe();
    http.expectNone(REFRESH_URL);
    expect(auth.isAuthenticated()).toBe(false);
  });

  it('restore refreshes using the stored token and rotates it', () => {
    localStorage.setItem('juno.refresh', 'old');
    auth.restore().subscribe();

    const req = http.expectOne(REFRESH_URL);
    expect(req.request.body).toEqual({ refreshToken: 'old' });
    req.flush(envelope(jwt({ sub: 'u' }), 'new'));

    expect(auth.isAuthenticated()).toBe(true);
    expect(localStorage.getItem('juno.refresh')).toBe('new');
  });

  it('restore clears the session when the refresh token is rejected', () => {
    localStorage.setItem('juno.refresh', 'bad');
    auth.restore().subscribe();

    http.expectOne(REFRESH_URL).flush({}, { status: 401, statusText: 'Unauthorized' });

    expect(auth.isAuthenticated()).toBe(false);
    expect(localStorage.getItem('juno.refresh')).toBeNull();
  });

  it('concurrent refresh calls share one request', () => {
    localStorage.setItem('juno.refresh', 'r');
    auth.refresh().subscribe();
    auth.refresh().subscribe();

    http.expectOne(REFRESH_URL).flush(envelope(jwt({ sub: 'u' }), 'r2'));
  });

  it('logout clears tokens and revokes the refresh token on the server', () => {
    auth.login({ username: 'a', password: 'b' }).subscribe();
    http.expectOne(LOGIN_URL).flush(envelope(jwt({ sub: 'u' }), 'r'));

    auth.logout();

    expect(auth.isAuthenticated()).toBe(false);
    expect(localStorage.getItem('juno.refresh')).toBeNull();
    const req = http.expectOne(LOGOUT_URL);
    expect(req.request.body).toEqual({ refreshToken: 'r' });
    req.flush(null, { status: 204, statusText: 'No Content' });
  });

  it('logout still clears the session when the server call fails', () => {
    auth.login({ username: 'a', password: 'b' }).subscribe();
    http.expectOne(LOGIN_URL).flush(envelope(jwt({ sub: 'u' }), 'r'));

    auth.logout();
    http.expectOne(LOGOUT_URL).flush({}, { status: 500, statusText: 'Server Error' });

    expect(auth.isAuthenticated()).toBe(false);
  });
});
