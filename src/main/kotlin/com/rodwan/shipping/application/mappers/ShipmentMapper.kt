package com.rodwan.shipping.application.mappers

import com.rodwan.sharedkernel.domain.valueobjects.Address
import com.rodwan.shipping.application.dto.AddressDto
import com.rodwan.shipping.application.dto.DimensionsDto
import com.rodwan.shipping.application.dto.ShipmentItemDto
import com.rodwan.shipping.application.dto.ShipmentResponse
import com.rodwan.shipping.application.dto.TrackingEventDto
import com.rodwan.shipping.application.dto.WeightDto
import com.rodwan.shipping.domain.model.aggregates.Shipment
import com.rodwan.shipping.domain.model.entities.ShipmentItem
import com.rodwan.shipping.domain.model.entities.TrackingEvent
import com.rodwan.shipping.domain.model.valueobjects.DimensionUnit
import com.rodwan.shipping.domain.model.valueobjects.Dimensions
import com.rodwan.shipping.domain.model.valueobjects.Weight
import com.rodwan.shipping.domain.model.valueobjects.WeightUnit
import org.springframework.stereotype.Component
import java.time.format.DateTimeFormatter

@Component
class ShipmentMapper {
    fun toResponse(shipment: Shipment): ShipmentResponse =
        ShipmentResponse(
            shipmentId = shipment.shipmentId.toString(),
            trackingNumber = shipment.trackingNumber.value,
            orderReference = shipment.orderReference.orderNumber,
            status = shipment.shipmentStatus.name,
            shippingAddress = toAddressDto(shipment.shippingAddress),
            estimatedDeliveryDate = shipment.estimatedDeliveryDate?.format(DateTimeFormatter.ISO_DATE_TIME),
            actualDeliveryDate = shipment.actualDeliveryDate?.format(DateTimeFormatter.ISO_DATE_TIME),
            items = shipment.getItems().map { toShipmentItemDto(it) },
            trackingEvents = shipment.getTrackingEvents().map { toTrackingEventDto(it) },
        )

    fun toAddress(dto: AddressDto): Address =
        Address(
            street = dto.street,
            city = dto.city,
            state = dto.state,
            country = dto.country,
            postalCode = dto.postalCode,
            apartmentNumber = dto.apartmentNumber?.takeIf { it.isNotBlank() },
        )

    fun toWeight(dto: WeightDto): Weight =
        Weight(
            value = dto.value,
            unit = WeightUnit.valueOf(dto.unit.uppercase()),
        )

    fun toDimensions(dto: DimensionsDto): Dimensions =
        Dimensions(
            length = dto.length,
            width = dto.width,
            height = dto.height,
            unit = DimensionUnit.valueOf(dto.unit.uppercase()),
        )

    private fun toAddressDto(address: Address): AddressDto =
        AddressDto(
            street = address.street,
            city = address.city,
            state = address.state,
            country = address.country,
            postalCode = address.postalCode,
            apartmentNumber = address.apartmentNumber,
        )

    private fun toShipmentItemDto(item: ShipmentItem): ShipmentItemDto =
        ShipmentItemDto(
            productId = item.productId.toString(),
            quantity = item.quantity,
            description = item.description,
        )

    private fun toTrackingEventDto(event: TrackingEvent): TrackingEventDto =
        TrackingEventDto(
            location = event.location,
            status = event.status,
            description = event.description,
            timestamp = event.timestamp.format(DateTimeFormatter.ISO_DATE_TIME),
        )
}
