/*
 * Juno Core: Digital Wallet and Payment Microservice
 * Copyright (C) 2026 Jake Viado
 */
package org.juno.core.infrastructure.gateway.paymongo.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * Root Data Transfer Object for deserializing incoming Paymongo webhook JSON payloads.
 *
 * @param data the wrapped event data containing identifier and attributes
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record PaymongoEventPayload(PaymongoEventData data) {}
