package com.rodwan.shipping.infrastructure.persistence.repositories

import com.rodwan.shipping.infrastructure.persistence.entities.ShipmentEntity
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import org.springframework.stereotype.Repository
import java.util.UUID

@Repository
interface JpaShipmentEntityRepository : JpaRepository<ShipmentEntity, UUID> {
    fun findByTrackingNumber(trackingNumber: String): ShipmentEntity?

    fun findByOrderReference(orderReference: String): ShipmentEntity?

    fun findByShipmentStatus(status: String): List<ShipmentEntity>

    fun findByCarrierId(carrierId: Long): List<ShipmentEntity>

    @Query("SELECT s FROM ShipmentEntity s WHERE s.carrierId = :carrierId AND s.shipmentStatus = :status")
    fun findByCarrierIdAndStatus(
        @Param("carrierId") carrierId: Long,
        @Param("status") status: String,
    ): List<ShipmentEntity>

    @Query("SELECT s FROM ShipmentEntity s WHERE s.createdDate >= :fromDate")
    fun findShipmentsCreatedAfter(
        @Param("fromDate") fromDate: java.time.LocalDateTime,
    ): List<ShipmentEntity>
}
