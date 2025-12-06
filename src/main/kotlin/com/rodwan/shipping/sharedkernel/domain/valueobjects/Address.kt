package com.rodwan.sharedkernel.domain.valueobjects

data class Address(
    val street: String,
    val city: String,
    val state: String,
    val country: String,
    val postalCode: String,
) {
    init {
        require(street.isNotBlank()) { "Street cannot be blank" }
        require(city.isNotBlank()) { "City cannot be blank" }
        require(country.isNotBlank()) { "Country cannot be blank" }
        require(postalCode.isNotBlank()) { "Postal code cannot be blank" }
    }

    fun isSameCountry(other: Address): Boolean = country == other.country
}
