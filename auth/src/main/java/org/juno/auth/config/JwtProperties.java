/*
 * Juno: E-Wallet and Payments Processing Platform
 * Copyright (C) 2026 Jake Viado
 * SPDX-License-Identifier: AGPL-3.0-only
 */
package org.juno.auth.config;

import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

/**
 * Token settings bound from the {@code jwt.*} properties.
 *
 * @param privateKey Base64 of the PKCS#8 DER RSA private key used to sign tokens
 * @param accessTtl access token lifetime
 * @param refreshTtl refresh token lifetime
 */
@ConfigurationProperties(prefix = "jwt")
public record JwtProperties(
    String privateKey,
    @DefaultValue("15m") Duration accessTtl,
    @DefaultValue("7d") Duration refreshTtl) {}
