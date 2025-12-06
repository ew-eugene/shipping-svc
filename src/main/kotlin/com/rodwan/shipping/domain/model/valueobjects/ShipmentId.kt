package com.rodwan.shipping.domain.model.valueobjects

import java.util.UUID

data class ShipmentId(
    val value: UUID = UUID.randomUUID(),
) {
    override fun toString(): String = value.toString()

    companion object {
        fun fromString(id: String): ShipmentId = ShipmentId(UUID.fromString(id))
    }
}
