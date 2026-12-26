/*
 * Juno: E-Wallet and Payments Processing Platform
 * Copyright (C) 2026 Jake Viado
 * Licensed under the GNU AGPLv3. Source: https://github.com/jakeeviado/juno
 */
package org.juno.core.integration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

import java.math.BigDecimal;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.HexFormat;
import java.util.List;
import java.util.UUID;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import org.junit.jupiter.api.Test;
import org.juno.core.application.command.webhook.PaymentSuccessCommand;
import org.juno.core.application.port.in.webhook.settlement.PaymentSuccessUseCase;
import org.juno.core.domain.entity.transaction.Transaction;
import org.juno.core.domain.enums.transaction.TransactionStatus;
import org.juno.core.domain.enums.transaction.TransactionType;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * A gateway delivers webhooks at least once, so the same payment can be reported many times. The
 * customer must be credited exactly once.
 */
class WebhookIdempotencyIntegrationTest extends PostgresIntegrationTest {

  private static final BigDecimal AMOUNT = new BigDecimal("1000.00");
  private static final BigDecimal FEE = new BigDecimal("50.00");

  @Autowired PaymentSuccessUseCase paymentSuccessUseCase;

  /**
   * The settlement itself: eight deliveries of the same payment handled at the same moment. The row
   * lock on the transaction makes one of them settle it and the rest see that it is done.
   */
  @Test
  void settlingTheSamePaymentConcurrentlyCreditsTheWalletOnce() throws Exception {
    UUID customer = createWallet();
    Transaction deposit = initiatedDeposit(customer);
    BigDecimal floatBefore = balanceOf(PAYMONGO_FLOAT_WALLET_ID);
    BigDecimal feeWalletBefore = balanceOf(FEE_WALLET_ID);
    PaymentSuccessCommand command =
        new PaymentSuccessCommand(
            deposit.getGatewayReference(), PAYMONGO_FLOAT_WALLET_ID, FEE_WALLET_ID);

    List<Outcome<Boolean>> outcomes =
        runConcurrently(
            8,
            () -> {
              paymentSuccessUseCase.handleSuccessfulPayment(command);
              return true;
            });

    assertThat(outcomes).allSatisfy(o -> assertThat(o.error()).isNull());
    assertCreditedOnce(deposit, customer, floatBefore, feeWalletBefore);
  }

  /**
   * The whole path a real gateway takes: a signed HTTP request to the webhook endpoint, then
   * ingestion, dispatch to the PayMongo handler and settlement. The same event is delivered twice
   * in quick succession and once more after the payment has settled.
   */
  @Test
  void aDuplicateWebhookDeliveredOverHttpCreditsTheWalletOnce() throws Exception {
    UUID customer = createWallet();
    Transaction deposit = initiatedDeposit(customer);
    BigDecimal floatBefore = balanceOf(PAYMONGO_FLOAT_WALLET_ID);
    BigDecimal feeWalletBefore = balanceOf(FEE_WALLET_ID);
    String eventId = "evt_" + UUID.randomUUID();
    String payload = paymentPaidEvent(eventId, deposit.getGatewayReference());

    assertThat(postWebhook(payload).statusCode()).isEqualTo(200);
    assertThat(postWebhook(payload).statusCode()).isEqualTo(200);

    await()
        .atMost(Duration.ofSeconds(15))
        .pollInterval(Duration.ofMillis(100))
        .untilAsserted(
            () ->
                assertThat(statusOf(deposit))
                    .as(
                        "status of the deposit; the webhook's failure_reason is: %s",
                        failureReasonOf(eventId))
                    .isEqualTo("COMPLETED"));

    assertThat(postWebhook(payload).statusCode()).isEqualTo(200);

    assertThat(
            jdbc.queryForObject(
                "SELECT COUNT(*) FROM payment_gateway_webhooks WHERE event_id = ?",
                Long.class,
                eventId))
        .as("stored copies of the event")
        .isEqualTo(1L);
    assertThat(
            jdbc.queryForObject(
                "SELECT processed FROM payment_gateway_webhooks WHERE event_id = ?",
                Boolean.class,
                eventId))
        .isTrue();
    assertCreditedOnce(deposit, customer, floatBefore, feeWalletBefore);
  }

  private void assertCreditedOnce(
      Transaction deposit, UUID customer, BigDecimal floatBefore, BigDecimal feeWalletBefore) {
    assertThat(statusOf(deposit)).isEqualTo("COMPLETED");
    // the customer gets the amount minus the fee, the platform the fee, the gateway float pays both
    assertThat(balanceOf(customer)).isEqualByComparingTo(AMOUNT.subtract(FEE));
    assertThat(balanceOf(FEE_WALLET_ID).subtract(feeWalletBefore)).isEqualByComparingTo(FEE);
    assertThat(balanceOf(PAYMONGO_FLOAT_WALLET_ID).subtract(floatBefore))
        .isEqualByComparingTo(AMOUNT.negate());
    // two double-entry pairs (net amount and fee) for this one payment, and no more
    assertThat(ledgerEntryCount(deposit.getId())).isEqualTo(4);
    assertThat(netLedgerOf(deposit.getId())).isEqualByComparingTo("0");
  }

  /** A deposit that has been started with the gateway and is waiting for its webhook. */
  private Transaction initiatedDeposit(UUID walletId) {
    return transactionRepository.save(
        Transaction.builder()
            .idempotencyKey(newKey())
            .walletId(walletId)
            .type(TransactionType.DEPOSIT)
            .status(TransactionStatus.INITIATED)
            .amount(AMOUNT)
            .feeAmount(FEE)
            .currency("PHP")
            .gatewayReference("pi_" + UUID.randomUUID())
            .gatewayProvider("paymongo")
            .build());
  }

  private String statusOf(Transaction transaction) {
    return jdbc.queryForObject(
        "SELECT status FROM transactions WHERE id = ?", String.class, transaction.getId());
  }

  private String failureReasonOf(String eventId) {
    List<String> reasons =
        jdbc.queryForList(
            "SELECT failure_reason FROM payment_gateway_webhooks WHERE event_id = ?",
            String.class,
            eventId);
    return reasons.isEmpty() ? "(webhook not stored)" : String.valueOf(reasons.get(0));
  }

  /** A PayMongo {@code payment.paid} event: the event wraps the payment, which names its intent. */
  private static String paymentPaidEvent(String eventId, String paymentIntentId) {
    return """
    {"data":{"id":"%s","type":"event","attributes":{"type":"payment.paid","livemode":false,\
    "data":{"id":"pay_%s","type":"payment","attributes":{"amount":100000,"currency":"PHP",\
    "status":"paid","payment_intent_id":"%s"}}}}}\
    """
        .formatted(eventId, UUID.randomUUID(), paymentIntentId);
  }

  private HttpResponse<String> postWebhook(String payload) throws Exception {
    long timestamp = Instant.now().getEpochSecond();
    String signature = "t=" + timestamp + ",te=" + hmacSha256Hex(timestamp + "." + payload);
    HttpRequest request =
        HttpRequest.newBuilder(URI.create("http://localhost:" + port + "/api/v1/webhooks/paymongo"))
            .header("Content-Type", "application/json")
            .header("Paymongo-Signature", signature)
            .POST(HttpRequest.BodyPublishers.ofString(payload))
            .build();
    return HttpClient.newHttpClient().send(request, HttpResponse.BodyHandlers.ofString());
  }

  private static String hmacSha256Hex(String signedPayload) throws Exception {
    Mac mac = Mac.getInstance("HmacSHA256");
    mac.init(
        new SecretKeySpec(PAYMONGO_WEBHOOK_SECRET.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
    return HexFormat.of().formatHex(mac.doFinal(signedPayload.getBytes(StandardCharsets.UTF_8)));
  }
}
