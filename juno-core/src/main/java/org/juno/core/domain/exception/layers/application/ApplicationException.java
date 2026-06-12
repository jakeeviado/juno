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
package org.juno.core.domain.exception.layers.application;

import org.juno.core.domain.enums.http.ErrorCode;
import org.juno.core.domain.exception.layers.domain.DomainException;
import org.juno.core.domain.exception.layers.infrastructure.InfrastructureException;
import org.juno.core.domain.exception.AppException;

/**
 * Base exception for failures at the application / use-case layer.
 *
 * <p>Throw an {@code ApplicationException} subclass when the use-case
 * orchestration (not the domain model) determines that a request cannot
 * proceed.</p>
 *
 * @see DomainException
 * @see InfrastructureException
 */
public abstract class ApplicationException extends AppException {
    protected ApplicationException(ErrorCode code) {
        super(code);
    }
}
