/*
 * Juno: E-Wallet and Payments Processing Platform
 * Copyright (C) 2026 Jake Viado
 * Licensed under the GNU AGPLv3. Source: https://github.com/jakeeviado/juno
 */
package org.juno.auth.token;

/**
 * A freshly signed refresh token and its id.
 *
 * @param token the signed JWT handed to the client
 * @param jti the token id; only tokens whose id is in the refresh store are accepted
 */
public record IssuedRefreshToken(String token, String jti) {}
