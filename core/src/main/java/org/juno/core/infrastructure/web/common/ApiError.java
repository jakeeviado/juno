/*
 * Juno Core: Digital Wallet and Payment Microservice
 * Copyright (C) 2026 Jake Viado
 */
package org.juno.core.infrastructure.web.common;

import org.juno.core.domain.enums.http.ErrorCode;

public record ApiError(ErrorCode code, String message, Object details) {}
