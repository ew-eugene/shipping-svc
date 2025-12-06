package com.rodwan.shipping.infrastructure.persistence.repositories

import com.rodwan.shipping.domain.model.aggregates.Carrier
import com.rodwan.shipping.domain.repositories.CarrierRepository
import com.rodwan.shipping.infrastructure.persistence.mappers.CarrierPersistenceMapper
import org.springframework.stereotype.Repository
import org.springframework.transaction.annotation.Transactional

@Repository
@Transactional
class CarrierRepositoryImpl(
    private val jpaRepository: JpaCarrierEntityRepository,
    private val mapper: CarrierPersistenceMapper,
) : CarrierRepository {
    override fun save(carrier: Carrier): Carrier {
        val entity = mapper.toEntity(carrier)
        val savedEntity = jpaRepository.save(entity)
        return mapper.toDomain(savedEntity)
    }

    override fun findById(carrierId: Long): Carrier? =
        jpaRepository
            .findById(carrierId)
            .map { mapper.toDomain(it) }
            .orElse(null)

    override fun findByCode(code: String): Carrier? =
        jpaRepository
            .findByCode(code)
            ?.let { mapper.toDomain(it) }

    override fun findActive(): List<Carrier> =
        jpaRepository
            .findByIsActive(true)
            .map { mapper.toDomain(it) }

    override fun findAll(): List<Carrier> =
        jpaRepository
            .findAll()
            .map { mapper.toDomain(it) }

    override fun delete(carrierId: Long) {
        jpaRepository.deleteById(carrierId)
    }
}
