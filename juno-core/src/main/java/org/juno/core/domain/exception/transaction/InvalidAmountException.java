package org.juno.core.domain.exception.transaction;

import org.juno.core.domain.enums.http.ErrorCode;
import org.juno.core.domain.exception.layers.domain.DomainException;

public class InvalidAmountException extends DomainException {
    public InvalidAmountException() {
        super(ErrorCode.INVALID_AMOUNT);
    }
}
