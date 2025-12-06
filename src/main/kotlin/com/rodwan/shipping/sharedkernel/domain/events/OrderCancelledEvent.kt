package com.rodwan.shipping.sharedkernel.domain.events

import java.time.LocalDateTime
import java.util.UUID

data class OrderCancelledEvent(
    override val eventId: UUID = UUID.randomUUID(),
    override val occurredOn: LocalDateTime = LocalDateTime.now(),
    val orderNumber: String,
    val customerId: String,
    val reason: String,
) : DomainEvent
