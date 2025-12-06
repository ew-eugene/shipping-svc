package com.rodwan.shipping.domain.model.valueobjects

import java.util.UUID

data class TrackingNumber(
    val value: String,
) {
    init {
        require(value.isNotBlank()) { "Tracking number cannot be blank" }
        require(value.length >= 10) { "Tracking number must be at least 10 characters" }
    }

    companion object {
        fun generate(): TrackingNumber {
            val randomPart =
                UUID
                    .randomUUID()
                    .toString()
                    .take(12)
                    .uppercase()
            return TrackingNumber("TRK-$randomPart")
        }
    }
}
