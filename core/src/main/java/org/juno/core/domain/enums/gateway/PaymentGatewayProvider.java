/*
 * Juno: E-Wallet and Payments Processing Platform
 * Copyright (C) 2026 Jake Viado
 * Licensed under the GNU AGPLv3. Source: https://github.com/jakeeviado/juno
 */
package org.juno.core.domain.enums.gateway;

import lombok.Getter;

/**
 * Enumeration representing supported payment gateway providers across the system.
 *
 * <p>Used across application and infrastructure layers to identify, route, and persist
 * provider-specific transactions, webhooks, and gateway adapter configurations.
 */
@Getter
public enum PaymentGatewayProvider {

  /** Paymongo payment gateway integration. */
  PAYMONGO("paymongo"),

  /** Stripe payment gateway integration. */
  STRIPE("stripe");

  /**
   * The lowercase string representation of the provider used in persistence and external routing
   * keys
   */
  private final String value;

  /**
   * Constructs a {@link PaymentGatewayProvider} enum constant with its mapped string value.
   *
   * @param value the string representation of the payment gateway provider
   */
  PaymentGatewayProvider(String value) {
    this.value = value;
  }
}
