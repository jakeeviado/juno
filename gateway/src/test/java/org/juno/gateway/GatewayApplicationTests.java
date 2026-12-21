/*
 * Juno: E-Wallet and Payments Processing Platform
 * Copyright (C) 2026 Jake Viado
 * SPDX-License-Identifier: AGPL-3.0-only
 */
package org.juno.gateway;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(
    properties =
        // throwaway public key, only so the context can start; it verifies nothing real
        "jwt.public-key=MIIBIjANBgkqhkiG9w0BAQEFAAOCAQ8AMIIBCgKCAQEAnNW7g2QtNGRcihCkdpt7Ne4QMuL8YQnhn94mPiYX+qqLA/pIj5qxRAdO6lBE0gSE6bVa0rd9FUmgShAHOCfkyYpg5ZgIxHZnJAIqb7fAM32boL/DIyrI+mkO8oKgNoFpkvx/0LwoMMupAzjeQk5WdfmsUYaql/C+63/gb+mvjZtK6YVmtRVrZcwHpvslx+qb088SPe9X9Oqwrs47+57Q4ViGniGqs9mwknGnWwHxdL8oM30SXOVWMXLKBw/2RUY/+AzdX426cN5M+l83/wQBQ5LM7OCA+lEFggfYVfKoKXW0Dea0gW6V/bfWYKfIvXz7lu5X+Atj7iN6F+UImV3FswIDAQAB")
class GatewayApplicationTests {

  @Test
  void contextLoads() {}
}
