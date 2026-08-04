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

import org.juno.core.domain.service.webhook.PaymongoWebhookService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST controller adapter for receiving incoming Paymongo webhook HTTP requests.
 */
@RestController
@RequestMapping("/api/v1/webhooks/paymongo")
public class PaymongoWebhookController {

    private static final Logger log = LoggerFactory.getLogger(PaymongoWebhookController.class);
    private final PaymongoWebhookService paymongoWebhookService;

    /**
     * Constructs a new {@link PaymongoWebhookController}.
     *
     * @param paymongoWebhookService domain service for receiving Paymongo webhooks
     */
    public PaymongoWebhookController(PaymongoWebhookService paymongoWebhookService) {
        this.paymongoWebhookService = paymongoWebhookService;
    }

    /**
     * Handles incoming webhook HTTP POST requests from Paymongo.
     *
     * @param payload the raw JSON payload string
     * @param paymongoSignature the Paymongo-Signature header value for HMAC verification
     * @return HTTP 200 OK acknowledging receipt of the event
     */
    @PostMapping
    public ResponseEntity<Void> handleWebhook(@RequestBody String payload, @RequestHeader("Paymongo-Signature") String paymongoSignature) {
        log.info("Received incoming Paymongo webhook HTTP request");
        paymongoWebhookService.receiveEvent(payload, paymongoSignature);
        return ResponseEntity.ok().build();
    }
}