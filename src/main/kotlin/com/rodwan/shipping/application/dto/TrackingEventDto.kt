package com.rodwan.shipping.application.dto

data class TrackingEventDto(
    val location: String,
    val status: String,
    val description: String,
    val timestamp: String,
)
