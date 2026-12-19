package com.kiran.payment;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;
import org.apache.kafka.clients.admin.NewTopic;

@Configuration
public class KafkaTopics {
    @Bean NewTopic paymentEvents() { return TopicBuilder.name("payment-events").partitions(3).replicas(1).build(); }
    @Bean NewTopic paymentEventsDlt() { return TopicBuilder.name("payment-events.DLT").partitions(3).replicas(1).build(); }
}
