package com.rodwan.shipping.application.dto

data class ShipmentItemDto(
    val productId: String,
    val quantity: Int,
    val description: String,
)
