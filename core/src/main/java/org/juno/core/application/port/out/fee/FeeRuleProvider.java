/*
 * Juno: E-Wallet and Payments Processing Platform
 * Copyright (C) 2026 Jake Viado
 * Licensed under the GNU AGPLv3. Source: https://github.com/jakeeviado/juno
 */
package org.juno.core.application.port.out.fee;

import java.util.Optional;
import org.juno.core.domain.enums.gateway.PaymentGatewayProvider;
import org.juno.core.domain.enums.transaction.TransactionType;
import org.juno.core.domain.model.FeeRule;

/** Output port for looking up which fee rule applies to a transaction. */
public interface FeeRuleProvider {

  /**
   * Finds the fee rule for a gateway, payment method and transaction type, falling back to the
   * default rule when nothing more specific is configured.
   *
   * @param gateway the payment gateway, or {@code null} for internal transactions
   * @param paymentMethod the payment method, e.g. {@code gcash}
   * @param transactionType the kind of transaction being charged
   * @return the applicable rule, or empty if no fee is configured at all
   */
  Optional<FeeRule> findRule(
      PaymentGatewayProvider gateway, String paymentMethod, TransactionType transactionType);
}
