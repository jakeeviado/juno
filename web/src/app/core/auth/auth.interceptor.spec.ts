import { TestBed } from '@angular/core/testing';
import { HttpClient, provideHttpClient, withInterceptors } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { provideRouter } from '@angular/router';
import { authInterceptor } from './auth.interceptor';
import { AuthService, LOGIN_URL, REFRESH_URL } from './auth.service';

const jwt = (sub: string) => `${btoa('{}')}.${btoa(JSON.stringify({ sub }))}.sig`;
const envelope = (accessToken: string, refreshToken: string) => ({
  success: true,
  data: { accessToken, refreshToken },
  timestamp: '',
});

describe('authInterceptor', () => {
  let client: HttpClient;
  let http: HttpTestingController;
  let auth: AuthService;

  beforeEach(() => {
    localStorage.clear();
    TestBed.configureTestingModule({
      providers: [
        provideHttpClient(withInterceptors([authInterceptor])),
        provideHttpClientTesting(),
        provideRouter([]),
      ],
    });
    client = TestBed.inject(HttpClient);
    http = TestBed.inject(HttpTestingController);
    auth = TestBed.inject(AuthService);

    auth.login({ username: 'a', password: 'b' }).subscribe();
    http.expectOne(LOGIN_URL).flush(envelope(jwt('u'), 'refresh-1'));
  });

  afterEach(() => http.verify());

  it('adds the bearer token to gateway calls', () => {
    client.get('/api/v1/wallets/1').subscribe();
    const req = http.expectOne('/api/v1/wallets/1');
    expect(req.request.headers.get('Authorization')).toBe(`Bearer ${jwt('u')}`);
    req.flush({});
  });

  it('does not touch non-gateway requests', () => {
    client.get('https://example.com/x').subscribe();
    const req = http.expectOne('https://example.com/x');
    expect(req.request.headers.has('Authorization')).toBe(false);
    req.flush({});
  });

  it('refreshes once on 401 and replays the request with the new token', () => {
    let result: unknown;
    client.get('/api/v1/wallets/1').subscribe((r) => (result = r));

    http.expectOne('/api/v1/wallets/1').flush({}, { status: 401, statusText: 'Unauthorized' });
    http.expectOne(REFRESH_URL).flush(envelope(jwt('u2'), 'refresh-2'));

    const retry = http.expectOne('/api/v1/wallets/1');
    expect(retry.request.headers.get('Authorization')).toBe(`Bearer ${jwt('u2')}`);
    retry.flush({ ok: true });

    expect(result).toEqual({ ok: true });
  });

  it('logs out when the refresh fails', () => {
    let failed = false;
    client.get('/api/v1/wallets/1').subscribe({ error: () => (failed = true) });

    http.expectOne('/api/v1/wallets/1').flush({}, { status: 401, statusText: 'Unauthorized' });
    http.expectOne(REFRESH_URL).flush({}, { status: 401, statusText: 'Unauthorized' });

    expect(failed).toBe(true);
    expect(auth.isAuthenticated()).toBe(false);
  });
});
