/*
 * Juno: E-Wallet and Payments Processing Platform
 * Copyright (C) 2026 Jake Viado
 * Licensed under the GNU AGPLv3. Source: https://github.com/jakeeviado/juno
 */
package org.juno.core.infrastructure.web.common;

import org.juno.core.domain.enums.http.ErrorCode;

public record ApiError(ErrorCode code, String message, Object details) {}
