export interface LoginRequest {
  username: string;
  password: string;
}

/** Payload of `data` on login and refresh. Mirrors gateway `JwtService` (ACCESS 15m, REFRESH 7d). */
export interface TokenPair {
  accessToken: string;
  refreshToken: string;
}

/** Claims we read from the access token. UI use only; the gateway is the real verifier. */
export interface JwtPayload {
  sub: string;
  roles?: string[];
  exp: number;
  token_type: 'ACCESS' | 'REFRESH';
}

export interface SessionUser {
  id: string;
  roles: string[];
}
