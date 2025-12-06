package com.rodwan.shipping.domain.services

import com.rodwan.sharedkernel.domain.valueobjects.Address
import com.rodwan.sharedkernel.domain.valueobjects.Money
import com.rodwan.shipping.domain.model.aggregates.Carrier
import com.rodwan.shipping.domain.model.valueobjects.Dimensions
import com.rodwan.shipping.domain.model.valueobjects.Weight
import org.springframework.stereotype.Service
import java.math.BigDecimal
import java.math.RoundingMode

@Service
class ShippingCostCalculator {
    fun calculateShippingCost(
        weight: Weight,
        dimensions: Dimensions,
        destination: Address,
        carrier: Carrier,
    ): Money {
        val weightInKg = weight.toKilograms()
        val volumeInCubicMeters = dimensions.toCubicMeters()

        // Calculate dimensional weight (using 5000 as divisor - industry standard)
        val dimensionalWeight = volumeInCubicMeters * 5000

        // Use greater of actual weight or dimensional weight
        val chargeableWeight = maxOf(weightInKg, dimensionalWeight)

        // Base calculation
        var cost = carrier.baseRate.amount * BigDecimal(chargeableWeight)

        // Add distance factor (simplified - would use real distance calculation)
        cost =
            when (destination.country) {
                "USA" -> cost * BigDecimal("1.0")
                "Canada", "Mexico" -> cost * BigDecimal("1.2")
                else -> cost * BigDecimal("1.5")
            }

        // Add handling fee for heavy items
        if (chargeableWeight > 50) {
            cost = cost + BigDecimal("25.00")
        }

        return Money(cost.setScale(2, RoundingMode.HALF_UP), carrier.baseRate.currency)
    }

    fun estimateDeliveryDays(
        destination: Address,
        carrier: Carrier,
    ): Int {
        // Simplified estimation - would use real distance/route calculation
        return when (destination.country) {
            "USA" -> {
                when {
                    carrier.code == "EXPRESS" -> 1
                    carrier.code == "PRIORITY" -> 2
                    else -> 5
                }
            }

            "Canada", "Mexico" -> {
                7
            }

            else -> {
                14
            }
        }
    }
}
