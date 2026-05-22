package org.watchdogs.juno.infrastructure.gateway.paymongo;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.watchdogs.juno.domain.exception.gateway.PaymentGatewayException;
import org.watchdogs.juno.domain.port.gateway.PaymentGatewayClient;
import org.watchdogs.juno.infrastructure.gateway.paymongo.dto.PaymongoPaymentIntentResponse;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

import static org.springframework.http.HttpHeaders.AUTHORIZATION;

/**
 * PayMongo implementation of {@link PaymentGatewayClient}.
 *
 * <p>Communicates with the PayMongo REST API using HTTP Basic authentication,
 * with the secret key as the username and an empty password.
 *
 * @see <a href="https://developers.paymongo.com/reference">PayMongo API Reference</a>
 */
@Component
public class PaymongoPaymentGatewayClient implements PaymentGatewayClient {

    private final RestClient restClient;
    private final String authHeader;

    /**
     * @param paymongoRestClient  pre-configured {@link RestClient} with PayMongo base URL
     * @param secretKey           PayMongo secret key injected from {@code paymongo.secret-key}
     */
    public PaymongoPaymentGatewayClient(
            RestClient paymongoRestClient,
            @Value("${paymongo.secret-key}") String secretKey)
    {
        this.restClient = paymongoRestClient;
        this.authHeader = HttpHeaders.encodeBasicAuth(secretKey, "", StandardCharsets.UTF_8);
    }

    /**
     * Creates a PayMongo Payment Intent for the given amount, currency, and payment source.
     *
     * <p>Amount is converted to the smallest currency unit (centavos for PHP)
     * before being sent to the API.
     *
     * @param amount    payment amount in major currency units (e.g. {@code 100.00} for ₱100)
     * @param currency  ISO 4217 currency code (e.g. {@code "PHP"})
     * @param source    payment method type (e.g. {@code "card"}, {@code "gcash"})
     * @return the created Payment Intent ID
     * @throws PaymentGatewayException if PayMongo returns an empty response
     * @see <a href="https://developers.paymongo.com/reference/create-a-paymentintent">Create a Payment Intent</a>
     */
    @Override
    public String createPaymentIntent(BigDecimal amount, String currency, String source) {
        long centavos = amount
                .multiply(BigDecimal.valueOf(100))
                .setScale(0, RoundingMode.HALF_UP)
                .longValueExact();

        Map<String, Object> body = Map.of(
                PaymongoFields.DATA, Map.of(PaymongoFields.ATTRIBUTES, buildAttributes(centavos, currency, source)));

        PaymongoPaymentIntentResponse response = restClient.post()
                .uri(PaymongoEndpoints.PAYMENT_INTENTS)
                .header(AUTHORIZATION, authHeader)
                .contentType(MediaType.APPLICATION_JSON)
                .body(body)
                .retrieve()
                .body(PaymongoPaymentIntentResponse.class);

        if (response == null) {
            throw new PaymentGatewayException("Empty response from Paymongo");
        }

        return response.data().attributes().id();
    }

    /**
     * @param centavos amount in centavos
     * @param currency ISO 4217 currency code
     * @param source   payment method type, normalized to lowercase
     * @return attributes map for the request payload
     */
    private Map<String, Object> buildAttributes(long centavos, String currency, String source) {
        return Map.of(
                PaymongoFields.AMOUNT, centavos,
                PaymongoFields.CURRENCY, currency,
                PaymongoFields.PAYMENT_METHOD_ALLOWED, List.of(source.toLowerCase())
        );
    }
}
