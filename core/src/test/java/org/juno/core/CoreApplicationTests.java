/*
 * Juno: E-Wallet and Payments Processing Platform
 * Copyright (C) 2026 Jake Viado
 * Licensed under the GNU AGPLv3. Source: https://github.com/jakeeviado/juno
 */
package org.juno.core;

import org.junit.jupiter.api.Test;
import org.juno.core.integration.PostgresIntegrationTest;

/**
 * Smoke test: the whole application context starts.
 *
 * <p>Extends {@link PostgresIntegrationTest} so it runs against the same Testcontainers PostgreSQL
 * and shares its cached context, instead of expecting a database on localhost:5432.
 */
class CoreApplicationTests extends PostgresIntegrationTest {

  @Test
  void contextLoads() {}
}
