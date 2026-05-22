package org.watchdogs.juno.domain.exception.gateway;

public class PaymentGatewayException extends RuntimeException {
    public PaymentGatewayException(String message) {
        super(message);
    }
}
