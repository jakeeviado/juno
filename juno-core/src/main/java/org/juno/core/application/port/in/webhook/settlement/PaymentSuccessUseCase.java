/*
 * Juno Core - Payment & Wallet Engine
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

import org.juno.core.application.command.webhook.PaymentSuccessCommand;

/**
 * Inbound port defining the use case for handling successful payment settlement notifications.
 * <p>
 * Executes post-payment settlement workflows, such as finalizing pending deposits,
 * updating transaction statuses to {@code COMPLETED}, and creating corresponding double-entry ledger records.
 * </p>
 */
public interface PaymentSuccessUseCase {

    /**
     * Handles a successful payment webhook notification.
     *
     * @param command command containing the successful payment transaction details and metadata
     */
    void handleSuccessfulPayment(PaymentSuccessCommand command);
}
