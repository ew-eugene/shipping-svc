package com.rodwan.shipping.domain.services

import com.rodwan.sharedkernel.domain.valueobjects.Address
import com.rodwan.shipping.domain.model.aggregates.Carrier
import com.rodwan.shipping.domain.model.valueobjects.Dimensions
import com.rodwan.shipping.domain.model.valueobjects.Weight
import org.springframework.stereotype.Service

@Service
class CarrierSelector {
    fun selectBestCarrier(
        weight: Weight,
        destination: Address,
        availableCarriers: List<Carrier>,
        calculator: ShippingCostCalculator,
        dimensions: Dimensions,
    ): Carrier {
        val activeCarriers = availableCarriers.filter { it.isActive }

        require(activeCarriers.isNotEmpty()) { "No active carriers available" }

        // Filter by supported regions
        val supportingCarriers =
            activeCarriers.filter {
                it.supportsRegion(destination.country)
            }

        require(supportingCarriers.isNotEmpty()) {
            "No carriers support destination: ${destination.country}"
        }

        // Select cheapest carrier
        return supportingCarriers.minByOrNull { carrier ->
            calculator.calculateShippingCost(weight, dimensions, destination, carrier).amount
        }!!
    }
}
