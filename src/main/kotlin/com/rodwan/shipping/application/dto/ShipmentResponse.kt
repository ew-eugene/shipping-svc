package com.rodwan.shipping.application.dto

data class ShipmentResponse(
    val shipmentId: String,
    val trackingNumber: String,
    val orderReference: String,
    val status: String,
    val shippingAddress: AddressDto,
    val estimatedDeliveryDate: String?,
    val actualDeliveryDate: String?,
    val items: List<ShipmentItemDto>,
    val trackingEvents: List<TrackingEventDto>,
)
