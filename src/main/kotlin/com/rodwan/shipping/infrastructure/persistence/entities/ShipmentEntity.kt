package com.rodwan.shipping.infrastructure.persistence.entities

import com.rodwan.shipping.domain.model.valueobjects.ShipmentStatus
import jakarta.persistence.AttributeOverride
import jakarta.persistence.AttributeOverrides
import jakarta.persistence.CascadeType
import jakarta.persistence.Column
import jakarta.persistence.Embedded
import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.FetchType
import jakarta.persistence.Id
import jakarta.persistence.OneToMany
import jakarta.persistence.Table
import jakarta.persistence.Version
import java.math.BigDecimal
import java.time.LocalDateTime
import java.util.UUID

@Entity
@Table(name = "shipments")
class ShipmentEntity(
    @Id
    @Column(name = "shipment_id")
    val shipmentId: UUID,
    @Column(name = "tracking_number", unique = true, nullable = false, length = 100)
    val trackingNumber: String,
    @Column(name = "order_reference", nullable = false, length = 20)
    val orderReference: String,
    @Column(name = "carrier_id", nullable = false)
    var carrierId: Long,
    // Shipping Address (Embedded)
    @Embedded
    @AttributeOverrides(
        AttributeOverride(name = "street", column = Column(name = "shipping_address_street")),
        AttributeOverride(name = "city", column = Column(name = "shipping_address_city")),
        AttributeOverride(name = "state", column = Column(name = "shipping_address_state")),
        AttributeOverride(name = "country", column = Column(name = "shipping_address_country")),
        AttributeOverride(name = "postalCode", column = Column(name = "shipping_address_postal_code")),
        AttributeOverride(
            name = "apartmentNumber",
            column = Column(name = "shipping_address_apartment_number", length = 50),
        ),
    )
    val shippingAddress: AddressEmbeddable,
    // Weight (Value Object)
    @Column(name = "weight_value", nullable = false, precision = 10, scale = 2)
    val weightValue: BigDecimal,
    @Column(name = "weight_unit", nullable = false, length = 10)
    val weightUnit: String,
    // Dimensions (Value Object)
    @Column(name = "length", nullable = false, precision = 10, scale = 2)
    val length: BigDecimal,
    @Column(name = "width", nullable = false, precision = 10, scale = 2)
    val width: BigDecimal,
    @Column(name = "height", nullable = false, precision = 10, scale = 2)
    val height: BigDecimal,
    @Column(name = "dimension_unit", nullable = false, length = 10)
    val dimensionUnit: String,
    @Enumerated(EnumType.STRING)
    @Column(name = "shipment_status", nullable = false, length = 50)
    var shipmentStatus: ShipmentStatus,
    @Column(name = "created_date", nullable = false)
    val createdDate: LocalDateTime = LocalDateTime.now(),
    @Column(name = "estimated_delivery_date")
    var estimatedDeliveryDate: LocalDateTime? = null,
    @Column(name = "actual_delivery_date")
    var actualDeliveryDate: LocalDateTime? = null,
    @Version
    @Column(name = "version", nullable = false)
    var version: Int = 0,
    @Column(name = "updated_at", nullable = false)
    var updatedAt: LocalDateTime = LocalDateTime.now(),
    // Relationships
    @OneToMany(mappedBy = "shipment", cascade = [CascadeType.ALL], orphanRemoval = true, fetch = FetchType.LAZY)
    val items: MutableList<ShipmentItemEntity> = mutableListOf(),
    @OneToMany(mappedBy = "shipment", cascade = [CascadeType.ALL], orphanRemoval = true, fetch = FetchType.LAZY)
    val trackingEvents: MutableList<TrackingEventEntity> = mutableListOf(),
) {
    // Helper method to maintain bidirectional relationship
    fun addItem(item: ShipmentItemEntity) {
        items.add(item)
        item.shipment = this
    }

    fun addTrackingEvent(event: TrackingEventEntity) {
        trackingEvents.add(event)
        event.shipment = this
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is ShipmentEntity) return false
        return shipmentId == other.shipmentId
    }

    override fun hashCode(): Int = shipmentId.hashCode()
}
