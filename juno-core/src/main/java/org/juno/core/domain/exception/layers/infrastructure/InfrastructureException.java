/*
 * Juno Core - Payment & Wallet Engine
 * Copyright (C) 2026 Jake Viado (oomkilled)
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
package org.juno.core.domain.exception.layers.infrastructure;

import org.juno.core.domain.enums.http.ErrorCode;
import org.juno.core.domain.exception.layers.application.ApplicationException;
import org.juno.core.domain.exception.layers.domain.DomainException;
import org.juno.core.domain.exception.AppException;

/**
 * Base exception for failures originating in external systems or infrastructure.
 *
 * <p>Throw an {@code InfrastructureException} subclass when an operation fails
 * due to a dependency outside the application's control (the domain and
 * use-case logic are correct, but the environment is not cooperating)</p>
 *
 * @see DomainException
 * @see ApplicationException
 */
public abstract class InfrastructureException extends AppException {
    protected InfrastructureException(ErrorCode code) {
        super(code);
    }
}
