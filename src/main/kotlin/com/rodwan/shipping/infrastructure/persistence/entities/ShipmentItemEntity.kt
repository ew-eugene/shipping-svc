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
import jakarta.persistence.Version
import java.time.LocalDateTime
import java.util.UUID

@Entity
@Table(name = "shipment_items")
class ShipmentItemEntity(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "shipment_item_id")
    val shipmentItemId: Long? = null,
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "shipment_id", nullable = false)
    var shipment: ShipmentEntity? = null,
    @Column(name = "product_id", nullable = false)
    val productId: UUID,
    @Column(name = "quantity", nullable = false)
    val quantity: Int,
    @Column(name = "description", nullable = false, length = 255)
    val description: String,
    @Column(name = "created_at", nullable = false)
    val createdAt: LocalDateTime = LocalDateTime.now(),
    @Version
    @Column(name = "version")
    val version: Int = 0,
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is ShipmentItemEntity) return false
        return shipmentItemId != null && shipmentItemId == other.shipmentItemId
    }

    override fun hashCode(): Int = shipmentItemId?.hashCode() ?: 0
}
