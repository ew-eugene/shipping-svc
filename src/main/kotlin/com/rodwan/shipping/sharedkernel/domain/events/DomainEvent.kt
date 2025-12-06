package com.rodwan.shipping.sharedkernel.domain.events

import java.time.LocalDateTime
import java.util.UUID

interface DomainEvent {
    val eventId: UUID
    val occurredOn: LocalDateTime
}
