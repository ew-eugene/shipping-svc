package com.rodwan.shipping.infrastructure.persistence.mappers

import com.rodwan.sharedkernel.domain.valueobjects.Money
import com.rodwan.shipping.domain.model.aggregates.Carrier
import com.rodwan.shipping.infrastructure.persistence.entities.CarrierEntity
import org.springframework.stereotype.Component
import java.util.Currency

@Component
class CarrierPersistenceMapper {
    fun toEntity(carrier: Carrier): CarrierEntity =
        CarrierEntity(
            carrierId = if (carrier.carrierId == 0L) null else carrier.carrierId,
            name = carrier.name,
            code = carrier.code,
            supportedRegions = carrier.supportedRegions.toTypedArray(),
            baseRate = carrier.baseRate.amount,
            baseRateCurrency = carrier.baseRate.currency.currencyCode,
            isActive = carrier.isActive,
            version = carrier.version,
        )

    fun toDomain(entity: CarrierEntity): Carrier =
        Carrier(
            carrierId = entity.carrierId ?: 0L,
            name = entity.name,
            code = entity.code,
            supportedRegions = entity.supportedRegions.toList(),
            baseRate = Money(entity.baseRate, Currency.getInstance(entity.baseRateCurrency)),
            isActive = entity.isActive,
            version = entity.version,
        )
}
