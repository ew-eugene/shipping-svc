package com.rodwan.shipping.domain.model.entities

import java.time.LocalDateTime

class TrackingEvent(
    val trackingEventId: Long,
    val location: String,
    val status: String,
    val description: String,
    val timestamp: LocalDateTime = LocalDateTime.now(),
) {
    init {
        require(location.isNotBlank()) { "Location cannot be blank" }
        require(status.isNotBlank()) { "Status cannot be blank" }
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is TrackingEvent) return false
        return trackingEventId == other.trackingEventId
    }

    override fun hashCode(): Int = trackingEventId.hashCode()
}
