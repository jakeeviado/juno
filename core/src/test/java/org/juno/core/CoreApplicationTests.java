/*
 * Juno Core: Digital Wallet and Payment Microservice
 * Copyright (C) 2026 Jake Viado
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
