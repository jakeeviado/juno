/*
 * Juno Core: Digital Wallet and Payment Microservice
 * Copyright (C) 2026 Jake Viado
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Affero General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU Affero General Public License for more details.
 *
 * You should have received a copy of the GNU Affero General Public License
 * along with this program. If not, see <https://www.gnu.org/licenses/>.
 */
package org.juno.core.application.port.in.webhook.settlement;

import org.juno.core.application.command.webhook.RefundCommand;

/**
 * Input port interface for processing settlement refund events.
 *
 * <p>Executes business operations in response to gateway refund notifications, such as adjusting
 * balances or recording reversals.
 */
public interface RefundUseCase {

  /**
   * Handles an incoming refund event.
   *
   * @param command the refund command payload.
   */
  void handleRefund(RefundCommand command);
}
