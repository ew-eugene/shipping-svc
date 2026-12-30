package com.rodwan.shipping

import com.rodwan.shipping.application.dto.AddressDto
import com.rodwan.shipping.application.dto.CreateShipmentRequest
import com.rodwan.shipping.application.dto.DimensionsDto
import com.rodwan.shipping.application.dto.ShipmentItemDto
import com.rodwan.shipping.application.dto.ShipmentResponse
import com.rodwan.shipping.application.dto.WeightDto
import com.rodwan.shipping.application.services.ShipmentApplicationService
import com.rodwan.shipping.infrastructure.messaging.OrderEventListener
import jakarta.persistence.EntityManager
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.kafka.support.Acknowledgment
import org.springframework.transaction.annotation.Transactional
import java.util.UUID
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

@SpringBootTest
@Transactional
class ShipmentApartmentNumberTests(
    @Autowired private val shipmentApplicationService: ShipmentApplicationService,
    @Autowired private val orderEventListener: OrderEventListener,
    @Autowired private val entityManager: EntityManager,
) {
    private val orderNumber = "ORD-${UUID.randomUUID().toString().take(12)}"

    @Test
    fun `shipment is stored and returned with its apartment number`() {
        val created = createShipment(apartmentNumber = "4B")

        assertEquals("4B", created.shippingAddress.apartmentNumber)
        assertEquals("4B", loadStoredShipment().shippingAddress.apartmentNumber)
    }

    @Test
    fun `blank apartment number is stored as null`() {
        createShipment(apartmentNumber = " ")

        assertNull(loadStoredShipment().shippingAddress.apartmentNumber)
    }

    @Test
    fun `order placed event with an apartment number creates a shipment that has it`() {
        receiveOrderPlaced(""", "apartmentNumber": "4B"""")

        assertEquals("4B", loadStoredShipment().shippingAddress.apartmentNumber)
    }

    @Test
    fun `order placed event without an apartment number still creates a shipment`() {
        receiveOrderPlaced(apartmentNumberJson = "")

        val shippingAddress = loadStoredShipment().shippingAddress
        assertEquals("1 Main St", shippingAddress.street)
        assertNull(shippingAddress.apartmentNumber)
    }

    private fun createShipment(apartmentNumber: String?): ShipmentResponse =
        shipmentApplicationService.createShipment(
            CreateShipmentRequest(
                orderReference = orderNumber,
                carrierId = 1L,
                shippingAddress = AddressDto("1 Main St", "Springfield", "IL", "US", "62701", apartmentNumber),
                items = listOf(ShipmentItemDto(UUID.randomUUID().toString(), 2, "Book")),
                weight = WeightDto(5.0, "KG"),
                dimensions = DimensionsDto(30.0, 20.0, 15.0, "CM"),
            ),
        )

    private fun receiveOrderPlaced(apartmentNumberJson: String) {
        val payload =
            """
            {
              "eventId": "${UUID.randomUUID()}",
              "occurredOn": "2025-12-01T10:15:30",
              "orderNumber": "$orderNumber",
              "customerId": "customer-1",
              "shippingAddress": {
                "street": "1 Main St",
                "city": "Springfield",
                "state": "IL",
                "country": "US",
                "postalCode": "62701"$apartmentNumberJson
              },
              "items": [{"productId": "${UUID.randomUUID()}", "productName": "Book", "quantity": 2}]
            }
            """.trimIndent()
        var acknowledged = false

        orderEventListener.handleOrderPlaced(
            payload = payload,
            key = orderNumber,
            topic = "order.placed",
            partition = 0,
            offset = 0L,
            ack = Acknowledgment { acknowledged = true },
        )

        assertTrue(acknowledged)
    }

    private fun loadStoredShipment(): ShipmentResponse {
        entityManager.flush()
        entityManager.clear()
        return shipmentApplicationService.getShipmentByOrder(orderNumber)
    }
}
