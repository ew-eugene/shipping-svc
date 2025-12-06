package com.rodwan.shipping.domain.model.aggregates

import com.rodwan.sharedkernel.domain.valueobjects.Address
import com.rodwan.shipping.domain.model.entities.ShipmentItem
import com.rodwan.shipping.domain.model.entities.TrackingEvent
import com.rodwan.shipping.domain.model.valueobjects.Dimensions
import com.rodwan.shipping.domain.model.valueobjects.OrderReference
import com.rodwan.shipping.domain.model.valueobjects.ShipmentId
import com.rodwan.shipping.domain.model.valueobjects.ShipmentStatus
import com.rodwan.shipping.domain.model.valueobjects.TrackingNumber
import com.rodwan.shipping.domain.model.valueobjects.Weight
import java.time.LocalDateTime

class Shipment(
    val shipmentId: ShipmentId,
    val trackingNumber: TrackingNumber,
    val orderReference: OrderReference,
    var carrierId: Long,
    val shippingAddress: Address,
    private val items: MutableList<ShipmentItem> = mutableListOf(),
    val weight: Weight,
    val dimensions: Dimensions,
    var shipmentStatus: ShipmentStatus = ShipmentStatus.PENDING,
    val createdDate: LocalDateTime = LocalDateTime.now(),
    var estimatedDeliveryDate: LocalDateTime? = null,
    var actualDeliveryDate: LocalDateTime? = null,
    private val trackingEvents: MutableList<TrackingEvent> = mutableListOf(),
    var version: Int = 0,
) {
    fun getItems(): List<ShipmentItem> = items.toList()

    fun getTrackingEvents(): List<TrackingEvent> = trackingEvents.toList()

    fun addItem(item: ShipmentItem) {
        require(shipmentStatus == ShipmentStatus.PENDING) {
            "Cannot add items to non-pending shipment"
        }
        items.add(item)
    }

    fun dispatch(estimatedDelivery: LocalDateTime) {
        changeStatus(ShipmentStatus.DISPATCHED)
        this.estimatedDeliveryDate = estimatedDelivery
        addTrackingEvent(
            TrackingEvent(
                trackingEventId = trackingEvents.size.toLong() + 1,
                location = "Origin Facility",
                status = "DISPATCHED",
                description = "Package dispatched from origin facility",
            ),
        )
    }

    fun markInTransit(location: String) {
        changeStatus(ShipmentStatus.IN_TRANSIT)
        addTrackingEvent(
            TrackingEvent(
                trackingEventId = trackingEvents.size.toLong() + 1,
                location = location,
                status = "IN_TRANSIT",
                description = "Package in transit at $location",
            ),
        )
    }

    fun markOutForDelivery(location: String) {
        changeStatus(ShipmentStatus.OUT_FOR_DELIVERY)
        addTrackingEvent(
            TrackingEvent(
                trackingEventId = trackingEvents.size.toLong() + 1,
                location = location,
                status = "OUT_FOR_DELIVERY",
                description = "Package out for delivery",
            ),
        )
    }

    fun markDelivered() {
        changeStatus(ShipmentStatus.DELIVERED)
        this.actualDeliveryDate = LocalDateTime.now()
        addTrackingEvent(
            TrackingEvent(
                trackingEventId = trackingEvents.size.toLong() + 1,
                location = shippingAddress.city,
                status = "DELIVERED",
                description = "Package delivered successfully",
            ),
        )
    }

    fun markFailedDelivery(reason: String) {
        changeStatus(ShipmentStatus.FAILED_DELIVERY)
        addTrackingEvent(
            TrackingEvent(
                trackingEventId = trackingEvents.size.toLong() + 1,
                location = shippingAddress.city,
                status = "FAILED_DELIVERY",
                description = "Delivery failed: $reason",
            ),
        )
    }

    fun addTrackingEvent(event: TrackingEvent) {
        trackingEvents.add(event)
    }

    fun updateEstimatedDelivery(newDate: LocalDateTime) {
        require(shipmentStatus !in listOf(ShipmentStatus.DELIVERED, ShipmentStatus.RETURNED)) {
            "Cannot update delivery date for completed shipment"
        }
        this.estimatedDeliveryDate = newDate
    }

    private fun changeStatus(newStatus: ShipmentStatus) {
        require(shipmentStatus.canTransitionTo(newStatus)) {
            "Cannot transition from $shipmentStatus to $newStatus"
        }
        shipmentStatus = newStatus
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is Shipment) return false
        return shipmentId == other.shipmentId
    }

    override fun hashCode(): Int = shipmentId.hashCode()
}
