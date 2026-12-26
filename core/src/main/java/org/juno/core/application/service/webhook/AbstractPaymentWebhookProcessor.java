/*
 * Juno: E-Wallet and Payments Processing Platform
 * Copyright (C) 2026 Jake Viado
 * Licensed under the GNU AGPLv3. Source: https://github.com/jakeeviado/juno
 */
package org.juno.core.application.service.webhook;

import java.time.Instant;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import org.juno.core.application.port.out.webhook.WebhookEventHandler;
import org.juno.core.domain.entity.webhook.PaymentGatewayWebhook;
import org.juno.core.domain.exception.layers.domain.EntityNotFoundException;
import org.juno.core.domain.port.repository.webhook.WebhookRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Abstract base processor providing common orchestration logic for webhook ingestion and execution.
 */
public abstract class AbstractPaymentWebhookProcessor {

  protected final Logger log = LoggerFactory.getLogger(AbstractPaymentWebhookProcessor.class);
  protected final WebhookRepository webhookRepository;
  protected final Map<String, WebhookEventHandler> handlers;

  protected AbstractPaymentWebhookProcessor(
      WebhookRepository webhookRepository, Map<String, WebhookEventHandler> handlers) {
    this.webhookRepository = webhookRepository;
    this.handlers = handlers;
  }

  /**
   * Fetches a stored webhook by its unique identifier and dispatches it to the appropriate {@link
   * WebhookEventHandler} based on its provider and event type.
   */
  public void processEvent(UUID webhookId) {
    PaymentGatewayWebhook webhook =
        webhookRepository.findById(webhookId).orElseThrow(EntityNotFoundException::new);

    if (webhook.isProcessed()) {
      log.info("Webhook {} already processed, skipping...", webhookId);
      return;
    }

    try {
      String lookupKey = webhook.getProvider() + ":" + webhook.getEventType();
      WebhookEventHandler handler = handlers.get(lookupKey);

      if (handler != null) {
        handler.handle(webhook);
        webhook.setProcessed(true);
        webhook.setProcessedAt(Instant.now());
      } else {
        log.warn("Unhandled webhook event: {}", lookupKey);
        webhook.setFailureReason("No handler registered for lookup key: " + lookupKey);
        webhook.setProcessed(false);
      }
    } catch (Exception e) {
      log.error("Failed processing webhook {}: {}", webhookId, e.getMessage(), e);
      webhook.setFailureReason(e.getMessage());
    } finally {
      webhookRepository.save(webhook);
    }
  }

  protected Optional<PaymentGatewayWebhook> findExistingWebhook(String provider, String eventId) {
    Optional<PaymentGatewayWebhook> existing =
        webhookRepository.findByProviderAndEventId(provider, eventId);
    if (existing.isPresent()) {
      log.info("Duplicate {} webhook event ignored for event ID: {}", provider, eventId);
    }
    return existing;
  }
}
