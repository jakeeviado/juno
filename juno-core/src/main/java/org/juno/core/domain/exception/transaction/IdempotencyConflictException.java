package org.juno.core.domain.exception.transaction;

import org.juno.core.domain.enums.http.ErrorCode;
import org.juno.core.domain.exception.layers.application.ApplicationException;

public class IdempotencyConflictException extends ApplicationException {
	public IdempotencyConflictException() {
		super(ErrorCode.DUPLICATE_REQUEST);
	}
}
