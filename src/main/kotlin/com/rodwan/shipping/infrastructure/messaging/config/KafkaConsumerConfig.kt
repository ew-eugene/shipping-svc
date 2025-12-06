package com.rodwan.shipping.infrastructure.messaging.config

import org.apache.kafka.clients.consumer.ConsumerConfig
import org.apache.kafka.common.serialization.StringDeserializer
import org.springframework.beans.factory.annotation.Value
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.kafka.annotation.EnableKafka
import org.springframework.kafka.config.ConcurrentKafkaListenerContainerFactory
import org.springframework.kafka.core.ConsumerFactory
import org.springframework.kafka.core.DefaultKafkaConsumerFactory
import org.springframework.kafka.listener.ContainerProperties

@Configuration
@EnableKafka
class KafkaConsumerConfig(
    @Value("\${spring.kafka.bootstrap-servers:localhost:9092}")
    private val bootstrapServers: String,
    @Value("\${spring.kafka.consumer.group-id:shipping-service}")
    private val groupId: String,
) {
    @Bean
    fun consumerFactory(): ConsumerFactory<String, String> {
        val props =
            mapOf(
                // Connection
                ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG to bootstrapServers,
                ConsumerConfig.GROUP_ID_CONFIG to groupId,
                // Deserializers
                ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG to StringDeserializer::class.java,
                ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG to StringDeserializer::class.java,
                // Offset management
                ConsumerConfig.AUTO_OFFSET_RESET_CONFIG to "earliest", // Process all messages from beginning
                ConsumerConfig.ENABLE_AUTO_COMMIT_CONFIG to false, // Manual acknowledgment
                // Performance tuning
                ConsumerConfig.MAX_POLL_RECORDS_CONFIG to 10,
                ConsumerConfig.MAX_POLL_INTERVAL_MS_CONFIG to 300000, // 5 minutes
                ConsumerConfig.SESSION_TIMEOUT_MS_CONFIG to 30000, // 30 seconds
                ConsumerConfig.HEARTBEAT_INTERVAL_MS_CONFIG to 10000, // 10 seconds
                // Reliability
                ConsumerConfig.ISOLATION_LEVEL_CONFIG to "read_committed",
                ConsumerConfig.ALLOW_AUTO_CREATE_TOPICS_CONFIG to false,
            )

        return DefaultKafkaConsumerFactory(props)
    }

    @Bean
    fun kafkaListenerContainerFactory(): ConcurrentKafkaListenerContainerFactory<String, String> {
        val factory = ConcurrentKafkaListenerContainerFactory<String, String>()
        factory.consumerFactory = consumerFactory()

        // Manual acknowledgment for better control
        factory.containerProperties.ackMode = ContainerProperties.AckMode.MANUAL

        // Concurrency (number of consumers per topic)
        factory.setConcurrency(3)

        // Error handling
        factory.setCommonErrorHandler(
            org.springframework.kafka.listener
                .DefaultErrorHandler(),
        )

        return factory
    }
}
