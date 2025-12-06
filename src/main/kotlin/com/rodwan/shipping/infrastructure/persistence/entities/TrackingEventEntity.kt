package com.rodwan.shipping.infrastructure.persistence.entities

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.FetchType
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.JoinColumn
import jakarta.persistence.ManyToOne
import jakarta.persistence.Table
import java.time.LocalDateTime

@Entity
@Table(name = "tracking_events")
class TrackingEventEntity(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "tracking_event_id")
    val trackingEventId: Long? = null,
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "shipment_id", nullable = false)
    var shipment: ShipmentEntity? = null,
    @Column(name = "location", nullable = false, length = 255)
    val location: String,
    @Column(name = "status", nullable = false, length = 100)
    val status: String,
    @Column(name = "description", columnDefinition = "TEXT")
    val description: String,
    @Column(name = "timestamp", nullable = false)
    val timestamp: LocalDateTime,
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is TrackingEventEntity) return false
        return trackingEventId != null && trackingEventId == other.trackingEventId
    }

    override fun hashCode(): Int = trackingEventId?.hashCode() ?: 0
}
