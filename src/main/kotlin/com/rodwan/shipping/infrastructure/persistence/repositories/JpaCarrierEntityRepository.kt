package com.rodwan.shipping.infrastructure.persistence.repositories

import com.rodwan.shipping.infrastructure.persistence.entities.CarrierEntity
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import org.springframework.stereotype.Repository

@Repository
interface JpaCarrierEntityRepository : JpaRepository<CarrierEntity, Long> {
    fun findByCode(code: String): CarrierEntity?

    fun findByIsActive(isActive: Boolean): List<CarrierEntity>

    @Query(value = "SELECT c FROM CarrierEntity c WHERE :region = ANY(c.supportedRegions)", nativeQuery = true)
    fun findByRegion(
        @Param("region") region: String,
    ): List<CarrierEntity>

    @Query(
        value = "SELECT c FROM CarrierEntity c WHERE c.isActive = true AND :region = ANY(c.supportedRegions)",
        nativeQuery = true,
    )
    fun findActiveByRegion(
        @Param("region") region: String,
    ): List<CarrierEntity>
}
