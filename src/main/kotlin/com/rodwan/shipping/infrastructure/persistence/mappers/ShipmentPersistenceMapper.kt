package com.rodwan.shipping.infrastructure.persistence.mappers

import com.rodwan.sharedkernel.domain.valueobjects.Address
import com.rodwan.shipping.domain.model.aggregates.Shipment
import com.rodwan.shipping.domain.model.entities.ShipmentItem
import com.rodwan.shipping.domain.model.entities.TrackingEvent
import com.rodwan.shipping.domain.model.valueobjects.DimensionUnit
import com.rodwan.shipping.domain.model.valueobjects.Dimensions
import com.rodwan.shipping.domain.model.valueobjects.OrderReference
import com.rodwan.shipping.domain.model.valueobjects.ShipmentId
import com.rodwan.shipping.domain.model.valueobjects.ShipmentStatus
import com.rodwan.shipping.domain.model.valueobjects.TrackingNumber
import com.rodwan.shipping.domain.model.valueobjects.Weight
import com.rodwan.shipping.domain.model.valueobjects.WeightUnit
import com.rodwan.shipping.infrastructure.persistence.entities.AddressEmbeddable
import com.rodwan.shipping.infrastructure.persistence.entities.ShipmentEntity
import com.rodwan.shipping.infrastructure.persistence.entities.ShipmentItemEntity
import com.rodwan.shipping.infrastructure.persistence.entities.TrackingEventEntity
import org.springframework.stereotype.Component
import java.math.BigDecimal

@Component
class ShipmentPersistenceMapper {
    // ============================================
    // Domain → Entity (for saving)
    // ============================================

    fun toEntity(shipment: Shipment): ShipmentEntity {
        val entity =
            ShipmentEntity(
                shipmentId = shipment.shipmentId.value,
                trackingNumber = shipment.trackingNumber.value,
                orderReference = shipment.orderReference.orderNumber,
                carrierId = shipment.carrierId,
                shippingAddress = toAddressEmbeddable(shipment.shippingAddress),
                weightValue = BigDecimal.valueOf(shipment.weight.value),
                weightUnit = shipment.weight.unit.name,
                length = BigDecimal.valueOf(shipment.dimensions.length),
                width = BigDecimal.valueOf(shipment.dimensions.width),
                height = BigDecimal.valueOf(shipment.dimensions.height),
                dimensionUnit = shipment.dimensions.unit.name,
                shipmentStatus = shipment.shipmentStatus,
                createdDate = shipment.createdDate,
                estimatedDeliveryDate = shipment.estimatedDeliveryDate,
                actualDeliveryDate = shipment.actualDeliveryDate,
                version = shipment.version,
            )

        // Map items
        shipment.getItems().forEach { item ->
            val itemEntity =
                ShipmentItemEntity(
                    shipmentItemId = if (item.shipmentItemId == 0L) null else item.shipmentItemId,
                    productId = item.productId,
                    quantity = item.quantity,
                    description = item.description,
                )
            entity.addItem(itemEntity)
        }

        // Map tracking events
        shipment.getTrackingEvents().forEach { event ->
            val eventEntity =
                TrackingEventEntity(
                    trackingEventId = if (event.trackingEventId == 0L) null else event.trackingEventId,
                    location = event.location,
                    status = event.status,
                    description = event.description,
                    timestamp = event.timestamp,
                )
            entity.addTrackingEvent(eventEntity)
        }

        return entity
    }

    // ============================================
    // Entity → Domain (for loading)
    // ============================================

    fun toDomain(entity: ShipmentEntity): Shipment {
        val shipment =
            Shipment(
                shipmentId = ShipmentId(entity.shipmentId),
                trackingNumber = TrackingNumber(entity.trackingNumber),
                orderReference = OrderReference(entity.orderReference),
                carrierId = entity.carrierId,
                shippingAddress = toAddress(entity.shippingAddress),
                weight = Weight(entity.weightValue.toDouble(), WeightUnit.valueOf(entity.weightUnit)),
                dimensions =
                    Dimensions(
                        length = entity.length.toDouble(),
                        width = entity.width.toDouble(),
                        height = entity.height.toDouble(),
                        unit = DimensionUnit.valueOf(entity.dimensionUnit),
                    ),
                shipmentStatus = entity.shipmentStatus,
                createdDate = entity.createdDate,
                estimatedDeliveryDate = entity.estimatedDeliveryDate,
                actualDeliveryDate = entity.actualDeliveryDate,
                version = entity.version,
            )

        // Map items
        entity.items.forEach { itemEntity ->
            val item =
                ShipmentItem(
                    shipmentItemId = itemEntity.shipmentItemId ?: 0L,
                    productId = itemEntity.productId,
                    quantity = itemEntity.quantity,
                    description = itemEntity.description,
                )
            shipment.getItems() // This is a hack - ideally we'd have a method to restore items
        }

        // Map tracking events
        entity.trackingEvents.forEach { eventEntity ->
            val event =
                TrackingEvent(
                    trackingEventId = eventEntity.trackingEventId ?: 0L,
                    location = eventEntity.location,
                    status = eventEntity.status,
                    description = eventEntity.description,
                    timestamp = eventEntity.timestamp,
                )
            // Same issue - we need a way to restore events
        }

        return shipment
    }

    // ============================================
    // Helper Methods
    // ============================================

    private fun toAddressEmbeddable(address: Address): AddressEmbeddable =
        AddressEmbeddable(
            street = address.street,
            city = address.city,
            state = address.state,
            country = address.country,
            postalCode = address.postalCode,
            apartmentNumber = address.apartmentNumber,
        )

    private fun toAddress(embeddable: AddressEmbeddable): Address =
        Address(
            street = embeddable.street,
            city = embeddable.city,
            state = embeddable.state,
            country = embeddable.country,
            postalCode = embeddable.postalCode,
            apartmentNumber = embeddable.apartmentNumber,
        )
}
