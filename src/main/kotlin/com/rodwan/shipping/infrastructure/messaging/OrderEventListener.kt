package com.rodwan.shipping.infrastructure.messaging

import com.fasterxml.jackson.databind.ObjectMapper
import com.rodwan.sharedkernel.domain.events.OrderPlacedEvent
import com.rodwan.shipping.application.dto.AddressDto
import com.rodwan.shipping.application.dto.CreateShipmentRequest
import com.rodwan.shipping.application.dto.DimensionsDto
import com.rodwan.shipping.application.dto.ShipmentItemDto
import com.rodwan.shipping.application.dto.WeightDto
import com.rodwan.shipping.application.services.ShipmentApplicationService
import org.slf4j.LoggerFactory
import org.springframework.kafka.annotation.KafkaListener
import org.springframework.kafka.support.Acknowledgment
import org.springframework.kafka.support.KafkaHeaders
import org.springframework.messaging.handler.annotation.Header
import org.springframework.messaging.handler.annotation.Payload
import org.springframework.stereotype.Component

@Component
class OrderEventListener(
    private val shipmentApplicationService: ShipmentApplicationService,
    private val objectMapper: ObjectMapper,
) {
    private val logger = LoggerFactory.getLogger(javaClass)

    @KafkaListener(
        topics = ["order.placed"],
        groupId = "shipping-service",
        containerFactory = "kafkaListenerContainerFactory",
    )
    fun handleOrderPlaced(
        @Payload payload: String,
        @Header(KafkaHeaders.RECEIVED_KEY) key: String,
        @Header(KafkaHeaders.RECEIVED_TOPIC) topic: String,
        @Header(KafkaHeaders.RECEIVED_PARTITION) partition: Int,
        @Header(KafkaHeaders.OFFSET) offset: Long,
        ack: Acknowledgment,
    ) {
        logger.info("Received message from topic: $topic, partition: $partition, offset: $offset, key: $key")

        try {
            // Deserialize event
            val event = objectMapper.readValue(payload, OrderPlacedEvent::class.java)
            logger.debug(
                "Deserialized OrderPlacedEvent: orderNumber=${event.orderNumber}, customerId=${event.customerId}",
            )

            // Translate to shipping domain (Anti-Corruption Layer)
            val shipmentRequest = translateToShipmentRequest(event)

            // Create shipment
            val shipment = shipmentApplicationService.createShipment(shipmentRequest)
            logger.info("Successfully created shipment ${shipment.trackingNumber} for order ${event.orderNumber}")

            // Acknowledge message (only after successful processing)
            ack.acknowledge()
        } catch (e: Exception) {
            logger.error("Failed to process OrderPlacedEvent from offset $offset", e)
            // Don't acknowledge - message will be reprocessed
            // In production: implement retry logic with backoff or send to DLQ
            throw e // This will trigger the error handler
        }
    }

    private fun translateToShipmentRequest(event: OrderPlacedEvent): CreateShipmentRequest =
        CreateShipmentRequest(
            orderReference = event.orderNumber,
            carrierId = 1L, // Default carrier - would use carrier selection logic
            shippingAddress =
                AddressDto(
                    street = event.shippingAddress.street,
                    city = event.shippingAddress.city,
                    state = event.shippingAddress.state,
                    country = event.shippingAddress.country,
                    postalCode = event.shippingAddress.postalCode,
                    apartmentNumber = event.shippingAddress.apartmentNumber,
                ),
            items =
                event.items.map {
                    ShipmentItemDto(
                        productId = it.productId,
                        quantity = it.quantity,
                        description = it.productName,
                    )
                },
            // TODO: items should bring the weight and dimension info, this is dummy calculation
            weight = WeightDto(value = 5.0, unit = "KG"),
            dimensions =
                DimensionsDto(
                    length = 30.0,
                    width = 20.0,
                    height = 15.0,
                    unit = "CM",
                ),
        )
}
