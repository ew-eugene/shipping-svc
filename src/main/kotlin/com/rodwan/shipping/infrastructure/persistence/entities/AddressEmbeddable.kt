package com.rodwan.shipping.infrastructure.persistence.entities

import jakarta.persistence.Column
import jakarta.persistence.Embeddable

@Embeddable
data class AddressEmbeddable(
    @Column(length = 255)
    val street: String,
    @Column(length = 100)
    val city: String,
    @Column(length = 100)
    val state: String,
    @Column(length = 100)
    val country: String,
    @Column(name = "postal_code", length = 20)
    val postalCode: String,
    @Column(name = "apartment_number", length = 50)
    val apartmentNumber: String? = null,
)
