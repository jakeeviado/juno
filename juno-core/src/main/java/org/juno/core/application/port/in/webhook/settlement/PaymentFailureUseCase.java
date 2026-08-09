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

import org.juno.core.application.command.webhook.PaymentFailureCommand;

/**
 * Inbound port defining the use case for handling failed payment settlement events.
 * <p>
 * Handles failed payment notifications by updating internal transaction statuses to {@code FAILED},
 * releasing reserved resources, and recording failure reason codes.
 * </p>
 */
public interface PaymentFailureUseCase {

    /**
     * Handles a failed payment webhook notification.
     *
     * @param command command containing failure reasons, transaction IDs, and error payload metadata
     */
    void handleFailure(PaymentFailureCommand command);
}
