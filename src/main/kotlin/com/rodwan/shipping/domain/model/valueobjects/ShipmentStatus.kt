package com.rodwan.shipping.domain.model.valueobjects

enum class ShipmentStatus {
    PENDING,
    DISPATCHED,
    IN_TRANSIT,
    OUT_FOR_DELIVERY,
    DELIVERED,
    FAILED_DELIVERY,
    RETURNED,
    ;

    fun canTransitionTo(newStatus: ShipmentStatus): Boolean =
        when (this) {
            PENDING -> newStatus in listOf(DISPATCHED, RETURNED)
            DISPATCHED -> newStatus in listOf(IN_TRANSIT, RETURNED)
            IN_TRANSIT -> newStatus in listOf(OUT_FOR_DELIVERY, FAILED_DELIVERY, RETURNED)
            OUT_FOR_DELIVERY -> newStatus in listOf(DELIVERED, FAILED_DELIVERY, RETURNED)
            DELIVERED, FAILED_DELIVERY, RETURNED -> false
        }
}
