package org.juno.core.domain.exception.transaction;

import java.math.BigDecimal;

public class InvalidAmountException extends RuntimeException {
    public InvalidAmountException(BigDecimal amount) {
        super("Amount must be positive, you've got: " + amount.toPlainString());
    }
}
