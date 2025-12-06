package com.rodwan.shipping.domain.model.aggregates

import com.rodwan.sharedkernel.domain.valueobjects.Money

class Carrier(
    val carrierId: Long,
    var name: String,
    val code: String,
    var supportedRegions: List<String> = emptyList(),
    var baseRate: Money,
    var isActive: Boolean = true,
    var version: Int = 0,
) {
    init {
        require(name.isNotBlank()) { "Carrier name cannot be blank" }
        require(code.isNotBlank()) { "Carrier code cannot be blank" }
    }

    fun activate() {
        isActive = true
    }

    fun deactivate() {
        isActive = false
    }

    fun updateRates(newRate: Money) {
        require(newRate.amount > baseRate.amount * 0.toBigDecimal()) {
            "Rate must be positive"
        }
        baseRate = newRate
    }

    fun supportsRegion(region: String): Boolean = supportedRegions.any { it.equals(region, ignoreCase = true) }

    fun addRegion(region: String) {
        if (!supportsRegion(region)) {
            supportedRegions = supportedRegions + region
        }
    }

    fun removeRegion(region: String) {
        supportedRegions =
            supportedRegions.filter {
                !it.equals(region, ignoreCase = true)
            }
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is Carrier) return false
        return carrierId == other.carrierId
    }

    override fun hashCode(): Int = carrierId.hashCode()
}
