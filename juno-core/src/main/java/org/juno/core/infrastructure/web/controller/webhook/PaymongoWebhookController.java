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
package org.juno.core.infrastructure.web.controller.webhook;

import org.juno.core.application.command.webhook.IngestWebhookCommand;
import org.juno.core.application.port.in.webhook.PaymongoWebhookUseCase;
import org.juno.core.domain.exception.webhook.WebhookSignatureException;
import org.juno.core.infrastructure.gateway.paymongo.dto.PaymongoEventPayload;
import org.juno.core.infrastructure.util.security.PaymongoSignatureVerifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tools.jackson.databind.ObjectMapper;

@RestController
@RequestMapping("/api/v1/webhooks/paymongo")
public class PaymongoWebhookController {

    private static final Logger log = LoggerFactory.getLogger(PaymongoWebhookController.class);

    private final PaymongoWebhookUseCase paymongoWebhookUseCase;
    private final PaymongoSignatureVerifier signatureVerifier;
    private final ObjectMapper objectMapper;
    private final String secret;

    public PaymongoWebhookController(
            PaymongoWebhookUseCase paymongoWebhookUseCase,
            PaymongoSignatureVerifier signatureVerifier,
            ObjectMapper objectMapper,
            @Value("${paymongo.webhook-secret}") String secret)
    {
        this.paymongoWebhookUseCase = paymongoWebhookUseCase;
        this.signatureVerifier = signatureVerifier;
        this.objectMapper = objectMapper;
        this.secret = secret;
    }

    /**
     * Handles incoming webhook HTTP POST requests from Paymongo.
     */
    @PostMapping
    public ResponseEntity<Void> handleWebhook(@RequestBody String payload, @RequestHeader("Paymongo-Signature") String signatureHeader) {
        log.info("Received incoming Paymongo webhook HTTP request");

        if (signatureHeader == null || signatureHeader.isBlank() || !signatureVerifier.isValidSignature(payload, signatureHeader, secret)) {
            throw new WebhookSignatureException();
        }

        try {
            PaymongoEventPayload eventPayload = objectMapper.readValue(payload, PaymongoEventPayload.class);

            IngestWebhookCommand command = new IngestWebhookCommand(
                    "PAYMONGO",
                    eventPayload.data().id(),
                    eventPayload.data().attributes().type(),
                    payload
            );

            paymongoWebhookUseCase.receiveEvent(command);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            log.error("Failed to parse Paymongo payload", e);
            throw new WebhookSignatureException(e);
        }
    }
}