package com.rodwan.shipping.domain.model.valueobjects

data class Dimensions(
    val length: Double,
    val width: Double,
    val height: Double,
    val unit: DimensionUnit,
) {
    init {
        require(length > 0 && width > 0 && height > 0) {
            "All dimensions must be positive"
        }
    }

    fun calculateVolume(): Double = length * width * height

    fun toCubicMeters(): Double {
        val volume = calculateVolume()
        return when (unit) {
            DimensionUnit.CM -> volume / 1_000_000
            DimensionUnit.INCH -> volume * 0.000016387
        }
    }
}

enum class DimensionUnit { CM, INCH }
