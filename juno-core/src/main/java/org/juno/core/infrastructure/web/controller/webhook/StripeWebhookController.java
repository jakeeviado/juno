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

import com.stripe.exception.SignatureVerificationException;
import com.stripe.model.Event;
import com.stripe.net.Webhook;
import org.juno.core.application.command.webhook.IngestWebhookCommand;
import org.juno.core.application.port.in.webhook.StripeWebhookUseCase;
import org.juno.core.domain.exception.webhook.WebhookSignatureException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/webhooks/stripe")
public class StripeWebhookController {

    private static final Logger log = LoggerFactory.getLogger(StripeWebhookController.class);

    private final StripeWebhookUseCase stripeWebhookUseCase;
    private final String secret;

    public StripeWebhookController(
            StripeWebhookUseCase stripeWebhookUseCase,
            @Value("${stripe.webhook-secret}") String secret)
    {
        this.stripeWebhookUseCase = stripeWebhookUseCase;
        this.secret = secret;
    }

    /**
     * Handles incoming webhook HTTP POST requests from Stripe.
     */
    @PostMapping
    public ResponseEntity<Void> handleWebhook(@RequestBody String payload, @RequestHeader("Stripe-Signature") String signatureHeader) {
        log.info("Received incoming Stripe webhook HTTP request");

        Event event;
        try {
            event = Webhook.constructEvent(payload, signatureHeader, secret);
        } catch (SignatureVerificationException e) {
            throw new WebhookSignatureException(e);
        }

        IngestWebhookCommand command = new IngestWebhookCommand(
                "STRIPE",
                event.getId(),
                event.getType(),
                payload
        );

        stripeWebhookUseCase.receiveEvent(command);
        return ResponseEntity.ok().build();
    }
}