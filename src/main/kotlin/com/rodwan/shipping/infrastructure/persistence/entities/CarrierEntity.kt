package com.rodwan.shipping.infrastructure.persistence.entities

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import jakarta.persistence.Version
import java.math.BigDecimal
import java.time.LocalDateTime

@Entity
@Table(name = "carriers")
class CarrierEntity(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "carrier_id")
    val carrierId: Long? = null,
    @Column(name = "name", nullable = false, length = 100)
    var name: String,
    @Column(name = "code", unique = true, nullable = false, length = 20)
    val code: String,
    @Column(name = "supported_regions", columnDefinition = "TEXT[]")
    var supportedRegions: Array<String> = emptyArray(),
    @Column(name = "base_rate", nullable = false, precision = 10, scale = 2)
    var baseRate: BigDecimal,
    @Column(name = "base_rate_currency", nullable = false, length = 3)
    var baseRateCurrency: String,
    @Column(name = "is_active", nullable = false)
    var isActive: Boolean = true,
    @Version
    @Column(name = "version", nullable = false)
    var version: Int = 0,
    @Column(name = "created_at", nullable = false)
    val createdAt: LocalDateTime = LocalDateTime.now(),
    @Column(name = "updated_at", nullable = false)
    var updatedAt: LocalDateTime = LocalDateTime.now(),
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is CarrierEntity) return false
        return carrierId != null && carrierId == other.carrierId
    }

    override fun hashCode(): Int = carrierId?.hashCode() ?: 0
}
