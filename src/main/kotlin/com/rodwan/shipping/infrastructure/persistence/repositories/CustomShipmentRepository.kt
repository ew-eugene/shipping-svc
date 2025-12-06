package com.rodwan.shipping.infrastructure.persistence.repositories

import com.rodwan.shipping.infrastructure.persistence.entities.ShipmentEntity
import org.springframework.stereotype.Repository
import java.time.LocalDateTime

interface CustomShipmentRepository {
    fun findShipmentsForDeliveryToday(): List<ShipmentEntity>

    fun findOverdueShipments(): List<ShipmentEntity>

    fun findShipmentsByCarrierAndDateRange(
        carrierId: Long,
        startDate: LocalDateTime,
        endDate: LocalDateTime,
    ): List<ShipmentEntity>
}

@Repository
class CustomShipmentRepositoryImpl(
    private val jpaRepository: JpaShipmentEntityRepository,
) : CustomShipmentRepository {
    override fun findShipmentsForDeliveryToday(): List<ShipmentEntity> {
        val today = LocalDateTime.now().toLocalDate()
        val startOfDay = today.atStartOfDay()
        val endOfDay = today.plusDays(1).atStartOfDay()

        return jpaRepository.findAll().filter { shipment ->
            shipment.estimatedDeliveryDate?.let { deliveryDate ->
                deliveryDate.isAfter(startOfDay) && deliveryDate.isBefore(endOfDay)
            } ?: false
        }
    }

    override fun findOverdueShipments(): List<ShipmentEntity> {
        val now = LocalDateTime.now()
        return jpaRepository.findAll().filter { shipment ->
            shipment.estimatedDeliveryDate?.let { deliveryDate ->
                deliveryDate.isBefore(now) &&
                    shipment.actualDeliveryDate == null &&
                    shipment.shipmentStatus.toString() != "DELIVERED"
            } ?: false
        }
    }

    override fun findShipmentsByCarrierAndDateRange(
        carrierId: Long,
        startDate: LocalDateTime,
        endDate: LocalDateTime,
    ): List<ShipmentEntity> =
        jpaRepository.findByCarrierId(carrierId).filter { shipment ->
            shipment.createdDate.isAfter(startDate) && shipment.createdDate.isBefore(endDate)
        }
}
