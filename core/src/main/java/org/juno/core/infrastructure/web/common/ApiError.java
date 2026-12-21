/*
 * Juno: E-Wallet and Payments Processing Platform
 * Copyright (C) 2026 Jake Viado
 * SPDX-License-Identifier: AGPL-3.0-only
 */
package org.juno.core.infrastructure.web.common;

import org.juno.core.domain.enums.http.ErrorCode;

public record ApiError(ErrorCode code, String message, Object details) {}
