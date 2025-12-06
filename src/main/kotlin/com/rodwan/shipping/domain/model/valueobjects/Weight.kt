package com.rodwan.shipping.domain.model.valueobjects

data class Weight(
    val value: Double,
    val unit: WeightUnit,
) {
    init {
        require(value > 0) { "Weight must be positive" }
    }

    fun toKilograms(): Double =
        when (unit) {
            WeightUnit.KG -> value
            WeightUnit.LB -> value * 0.453592
        }
}

enum class WeightUnit { KG, LB }
