package com.rodwan.shipping.application.mappers

import com.rodwan.shipping.application.dto.CarrierResponse
import com.rodwan.shipping.domain.model.aggregates.Carrier
import org.springframework.stereotype.Component

@Component
class CarrierMapper {
    fun toResponse(carrier: Carrier): CarrierResponse =
        CarrierResponse(
            carrierId = carrier.carrierId,
            name = carrier.name,
            code = carrier.code,
            supportedRegions = carrier.supportedRegions,
            baseRate = carrier.baseRate.amount,
            currency = carrier.baseRate.currency.currencyCode,
            isActive = carrier.isActive,
        )
}
