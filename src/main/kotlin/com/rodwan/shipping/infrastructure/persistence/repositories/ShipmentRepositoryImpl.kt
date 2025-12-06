package com.rodwan.shipping.infrastructure.persistence.repositories

import com.rodwan.shipping.domain.model.aggregates.Shipment
import com.rodwan.shipping.domain.model.valueobjects.OrderReference
import com.rodwan.shipping.domain.model.valueobjects.ShipmentId
import com.rodwan.shipping.domain.model.valueobjects.ShipmentStatus
import com.rodwan.shipping.domain.model.valueobjects.TrackingNumber
import com.rodwan.shipping.domain.repositories.ShipmentRepository
import com.rodwan.shipping.infrastructure.persistence.mappers.ShipmentPersistenceMapper
import org.springframework.stereotype.Repository
import org.springframework.transaction.annotation.Transactional

@Repository
@Transactional
class ShipmentRepositoryImpl(
    private val jpaRepository: JpaShipmentEntityRepository,
    private val mapper: ShipmentPersistenceMapper,
) : ShipmentRepository {
    override fun save(shipment: Shipment): Shipment {
        val entity = mapper.toEntity(shipment)
        val savedEntity = jpaRepository.save(entity)
        return mapper.toDomain(savedEntity)
    }

    override fun findById(shipmentId: ShipmentId): Shipment? =
        jpaRepository
            .findById(shipmentId.value)
            .map { mapper.toDomain(it) }
            .orElse(null)

    override fun findByTrackingNumber(trackingNumber: TrackingNumber): Shipment? =
        jpaRepository
            .findByTrackingNumber(trackingNumber.value)
            ?.let { mapper.toDomain(it) }

    override fun findByOrderReference(orderReference: OrderReference): Shipment? =
        jpaRepository
            .findByOrderReference(orderReference.orderNumber)
            ?.let { mapper.toDomain(it) }

    override fun findByStatus(status: ShipmentStatus): List<Shipment> =
        jpaRepository
            .findByShipmentStatus(status.name)
            .map { mapper.toDomain(it) }

    override fun findAll(): List<Shipment> =
        jpaRepository
            .findAll()
            .map { mapper.toDomain(it) }

    override fun delete(shipmentId: ShipmentId) {
        jpaRepository.deleteById(shipmentId.value)
    }
}
