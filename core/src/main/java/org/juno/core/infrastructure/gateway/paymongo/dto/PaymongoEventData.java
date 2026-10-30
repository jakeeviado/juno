/*
 * Juno Core: Digital Wallet and Payment Microservice
 * Copyright (C) 2026 Jake Viado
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
