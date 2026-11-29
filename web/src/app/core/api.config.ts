/**
 * Base path of the Juno gateway. Relative on purpose: in dev, `proxy.conf.json`
 * forwards it to the gateway (:8000); in prod, serve web and gateway behind the same origin.
 */
export const API_BASE = '/api/v1';

/** Envelope returned by every core/gateway endpoint (mirrors Java `ApiResponse<T>`). */
export interface ApiResponse<T> {
  success: boolean;
  message?: string;
  data?: T;
  error?: { code: string; message: string; details?: unknown };
  timestamp: string;
  path?: string;
  traceId?: string;
}
