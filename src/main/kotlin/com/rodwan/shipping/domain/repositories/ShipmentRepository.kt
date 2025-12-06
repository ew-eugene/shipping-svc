package com.rodwan.shipping.domain.repositories

import com.rodwan.shipping.domain.model.aggregates.Shipment
import com.rodwan.shipping.domain.model.valueobjects.OrderReference
import com.rodwan.shipping.domain.model.valueobjects.ShipmentId
import com.rodwan.shipping.domain.model.valueobjects.ShipmentStatus
import com.rodwan.shipping.domain.model.valueobjects.TrackingNumber

interface ShipmentRepository {
    fun save(shipment: Shipment): Shipment

    fun findById(shipmentId: ShipmentId): Shipment?

    fun findByTrackingNumber(trackingNumber: TrackingNumber): Shipment?

    fun findByOrderReference(orderReference: OrderReference): Shipment?

    fun findByStatus(status: ShipmentStatus): List<Shipment>

    fun findAll(): List<Shipment>

    fun delete(shipmentId: ShipmentId)
}
