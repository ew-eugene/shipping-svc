package com.rodwan.shipping.domain.repositories

import com.rodwan.shipping.domain.model.aggregates.Carrier

interface CarrierRepository {
    fun save(carrier: Carrier): Carrier

    fun findById(carrierId: Long): Carrier?

    fun findByCode(code: String): Carrier?

    fun findActive(): List<Carrier>

    fun findAll(): List<Carrier>

    fun delete(carrierId: Long)
}
