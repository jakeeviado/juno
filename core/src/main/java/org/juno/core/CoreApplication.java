/*
 * Juno Core: Digital Wallet and Payment Microservice
 * Copyright (C) 2026 Jake Viado
 */
package org.juno.core;

import org.juno.core.infrastructure.config.FeeConfigurationProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@EnableConfigurationProperties(FeeConfigurationProperties.class)
@SpringBootApplication
public class JunoApplication {

  public static void main(String[] args) {
    SpringApplication.run(JunoApplication.class, args);
  }
}
