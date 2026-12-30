package com.rodwan.shipping.application.dto

data class AddressDto(
    val street: String,
    val city: String,
    val state: String,
    val country: String,
    val postalCode: String,
    val apartmentNumber: String? = null,
)
