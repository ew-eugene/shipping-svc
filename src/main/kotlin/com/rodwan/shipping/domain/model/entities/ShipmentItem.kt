package com.rodwan.shipping.domain.model.entities

import java.util.UUID

class ShipmentItem(
    val shipmentItemId: Long? = null,
    val productId: UUID,
    val quantity: Int,
    val description: String,
) {
    init {
        require(quantity > 0) { "Quantity must be positive" }
        require(description.isNotBlank()) { "Description cannot be blank" }
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is ShipmentItem) return false
        return shipmentItemId == other.shipmentItemId
    }

    override fun hashCode(): Int = shipmentItemId.hashCode()
}
