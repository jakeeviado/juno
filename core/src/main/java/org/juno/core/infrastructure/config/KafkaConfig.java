/*
 * Juno: E-Wallet and Payments Processing Platform
 * Copyright (C) 2026 Jake Viado
 * Licensed under the GNU AGPLv3. Source: https://github.com/jakeeviado/juno
 */
package org.juno.core.infrastructure.config;

import java.util.HashMap;
import java.util.Map;
import org.apache.kafka.clients.admin.NewTopic;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.common.serialization.StringSerializer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.kafka.core.DefaultKafkaProducerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.core.ProducerFactory;
import org.springframework.kafka.support.serializer.JsonSerializer;

@Configuration
public class KafkaConfig {

  public static final String PAYMENT_COMPLETED_TOPIC = "payment.completed";

  /** Published by the auth service when an account is created. Consumed to open the wallet. */
  public static final String USER_REGISTERED_TOPIC = "user.registered";

  @Value("${spring.kafka.bootstrap-servers}")
  private String bootstrapServers;

  // TODO: Work on this 'org.springframework.kafka.support.serializer.JsonSerializer' is deprecated
  // since version 4.0 and marked for removal
  @Bean
  public ProducerFactory<String, Object> producerFactory() {
    Map<String, Object> config = new HashMap<>();
    config.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers);
    config.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class);
    config.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, JsonSerializer.class);
    config.put(JsonSerializer.ADD_TYPE_INFO_HEADERS, false);
    return new DefaultKafkaProducerFactory<>(config);
  }

  @Bean
  public KafkaTemplate<String, Object> kafkaTemplate() {
    return new KafkaTemplate<>(producerFactory());
  }

  @Bean
  public NewTopic paymentCompletedTopic() {
    return TopicBuilder.name(PAYMENT_COMPLETED_TOPIC).partitions(3).replicas(1).build();
  }

  // Declared here too so the consumer never starts before the topic exists.
  @Bean
  public NewTopic userRegisteredTopic() {
    return TopicBuilder.name(USER_REGISTERED_TOPIC).partitions(3).replicas(1).build();
  }
}
