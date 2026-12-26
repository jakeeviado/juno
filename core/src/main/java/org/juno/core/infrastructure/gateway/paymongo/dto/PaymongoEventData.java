/*
 * Juno: E-Wallet and Payments Processing Platform
 * Copyright (C) 2026 Jake Viado
 * Licensed under the GNU AGPLv3. Source: https://github.com/jakeeviado/juno
 */
package org.juno.core.infrastructure.gateway.paymongo.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * Data Transfer Object representing the core data payload structure of a Paymongo webhook event.
 *
 * @param id the unique identifier of the Paymongo event
 * @param attributes metadata attributes containing environment and resource details
 * @param type the type of object wrapped by the payload
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record PaymongoEventData(String id, PaymongoEventAttributes attributes, String type) {}
