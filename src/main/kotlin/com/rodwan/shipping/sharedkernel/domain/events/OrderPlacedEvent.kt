package com.rodwan.shipping.sharedkernel.domain.events

import com.rodwan.sharedkernel.domain.valueobjects.Address
import java.time.LocalDateTime
import java.util.UUID

data class OrderPlacedEvent(
    override val eventId: UUID = UUID.randomUUID(),
    override val occurredOn: LocalDateTime = LocalDateTime.now(),
    val orderNumber: String,
    val customerId: String,
    val shippingAddress: Address,
    val items: List<OrderItemData>,
) : DomainEvent

data class OrderItemData(
    val productId: String,
    val productName: String,
    val quantity: Int,
)
