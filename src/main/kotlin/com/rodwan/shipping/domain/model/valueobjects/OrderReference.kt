package com.rodwan.shipping.domain.model.valueobjects

// Anti-corruption layer - reference to Order without tight coupling
data class OrderReference(
    val orderNumber: String,
) {
    init {
        require(orderNumber.isNotBlank()) { "Order number cannot be blank" }
    }
}
