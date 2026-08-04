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
package org.juno.core.infrastructure.util.security;

import org.springframework.stereotype.Component;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.InvalidKeyException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

@Component
public class PaymongoSignatureVerifier {

    private static final String TIMESTAMP_HEADER_SIGNATURE = "t";
    private static final String TEST_HEADER_SIGNATURE = "te";
    private static final String LIVE_HEADER_SIGNATURE = "li";
    private static final long   DEFAULT_TOLERANCE_SECONDS = 300;
    private static final String HASHING_ALGORITHM = "HmacSHA256";

    /**
     * Verifies Paymongo webhook signature and its freshness
     *
     * <pre>
     * Algorithm:
     * 1. Extract 't', 'te', and 'li' values from header
     * 2. Compute HMAC-SHA256("t.payload", secretKey)
     * 3. Verify computed HMAC matches 'te' (test) OR 'li' (live) signature
     * 4. Verify |currentTime - t| <= 300 seconds (to prevent replay attacks)
     * </pre>
     *
     * @param rawPayload The unparsed HTTP request body string
     * @param signatureHeader The Paymongo-Signature header value (e.g., "t=123,te=abc,li=xyz")
     * @param secretKey The webhook signing secret key
     * @return {@code true} if signature is authentic and within 5-minute tolerance window; {@code false} otherwise
     */
    public boolean isValidSignature(String rawPayload, String signatureHeader, String secretKey) {
        if (rawPayload == null || signatureHeader == null || secretKey == null) {
            return false;
        }

        Map<String, String> parsedHeader = parseHeader(signatureHeader);
        String timestampStr = parsedHeader.get(TIMESTAMP_HEADER_SIGNATURE);
        String testSig = parsedHeader.getOrDefault(TEST_HEADER_SIGNATURE, "");
        String liveSig = parsedHeader.getOrDefault(LIVE_HEADER_SIGNATURE, "");

        if (timestampStr == null || timestampStr.isBlank()) {
            return false;
        }

        String signedPayload = timestampStr + "." + rawPayload;
        String calculated;
        try {
            calculated = calculateHmacSHA256(signedPayload, secretKey);
        } catch (Exception e) {
            return false;
        }

        byte[] calculatedBytes = calculated.getBytes(StandardCharsets.UTF_8);
        boolean webhookIsTest = !testSig.isEmpty() && MessageDigest.isEqual(calculatedBytes, testSig.getBytes(StandardCharsets.UTF_8));
        boolean webhookIsLive = !liveSig.isEmpty() && MessageDigest.isEqual(calculatedBytes, liveSig.getBytes(StandardCharsets.UTF_8));

        if (!webhookIsTest && !webhookIsLive) {
            return false;
        }

        try {
            long timestamp = Long.parseLong(timestampStr);
            long currentEpoch = Instant.now().getEpochSecond();
            if (Math.abs(currentEpoch - timestamp) > DEFAULT_TOLERANCE_SECONDS) {
                return false;
            }
        } catch (NumberFormatException e) {
            return false;
        }

        return true;
    }

    private Map<String, String> parseHeader(String signatureHeader) {
        Map<String, String> map = new HashMap<>();
        for (String part : signatureHeader.split(",")) {
            String[] keyValuePair = part.trim().split("=", 2);
            if (keyValuePair.length == 2){
                map.put(keyValuePair[0], keyValuePair[1]);
            }
        }
        return map;
    }

    private String calculateHmacSHA256(String signedPayload, String secretKey) {
        try {
            Mac sha256_HMAC = Mac.getInstance(HASHING_ALGORITHM);
            SecretKeySpec keySpec = new SecretKeySpec(secretKey.getBytes(StandardCharsets.UTF_8), HASHING_ALGORITHM);
            sha256_HMAC.init(keySpec);
            byte[] hmac = sha256_HMAC.doFinal(signedPayload.getBytes(StandardCharsets.UTF_8));
            StringBuilder hexString = new StringBuilder();
            for (byte b : hmac) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) hexString.append('0');
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (NoSuchAlgorithmException | InvalidKeyException e) {
            throw new IllegalStateException("Failed to calculate HMAC signature", e);
        }
    }
}
