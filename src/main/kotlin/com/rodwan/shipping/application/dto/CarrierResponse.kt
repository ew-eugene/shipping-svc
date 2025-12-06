package com.rodwan.shipping.application.dto

import java.math.BigDecimal

data class CarrierResponse(
    val carrierId: Long,
    val name: String,
    val code: String,
    val supportedRegions: List<String>,
    val baseRate: BigDecimal,
    val currency: String,
    val isActive: Boolean,
)
