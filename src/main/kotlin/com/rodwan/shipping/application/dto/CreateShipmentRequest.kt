package com.rodwan.shipping.application.dto

data class CreateShipmentRequest(
    val orderReference: String,
    val carrierId: Long,
    val shippingAddress: AddressDto,
    val items: List<ShipmentItemDto>,
    val weight: WeightDto,
    val dimensions: DimensionsDto,
)
