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
import org.juno.core.application.command.webhook.IngestWebhookCommand;
import org.juno.core.application.port.in.webhook.PaymongoWebhookUseCase;
import org.juno.core.application.port.out.webhook.WebhookEventHandler;
import org.juno.core.domain.entity.webhook.PaymentGatewayWebhook;
import org.juno.core.domain.event.webhook.PaymentWebhookReceivedEvent;
import org.juno.core.domain.port.repository.webhook.WebhookRepository;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

/** Application service responsible for receiving and processing PayMongo webhook events. */
@Service
public class PaymongoWebhookProcessorImpl extends AbstractPaymentWebhookProcessor
    implements PaymongoWebhookUseCase {

  private final WebhookRepository webhookRepository;
  private final ApplicationEventPublisher eventPublisher;

  public PaymongoWebhookProcessorImpl(
      WebhookRepository webhookRepository,
      ApplicationEventPublisher eventPublisher,
      @Qualifier("webhookHandlerMap") Map<String, WebhookEventHandler> eventHandlerMap) {
    super(webhookRepository, eventHandlerMap);
    this.eventPublisher = eventPublisher;
    this.webhookRepository = webhookRepository;
  }

  @Transactional
  @Override
  public PaymentGatewayWebhook receiveEvent(IngestWebhookCommand command) {
    Optional<PaymentGatewayWebhook> existing =
        findExistingWebhook(command.provider(), command.eventId());
    if (existing.isPresent()) {
      return existing.get();
    }

    PaymentGatewayWebhook webhook =
        PaymentGatewayWebhook.builder()
            .provider(command.provider())
            .eventId(command.eventId())
            .eventType(command.eventType())
            .payload(command.rawPayload())
            .receivedAt(Instant.now())
            .processed(false)
            .build();

    PaymentGatewayWebhook savedWebhook = webhookRepository.save(webhook);
    eventPublisher.publishEvent(new PaymentWebhookReceivedEvent(savedWebhook.getId()));
    return savedWebhook;
  }

  @Async
  @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
  public void onPaymentWebhookReceived(PaymentWebhookReceivedEvent event) {
    processEvent(event.webhookId());
  }

  @Override
  public void processEvent(UUID webhookId) {
    super.processEvent(webhookId);
  }
}
