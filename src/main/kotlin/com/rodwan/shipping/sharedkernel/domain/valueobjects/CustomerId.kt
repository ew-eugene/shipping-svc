package com.rodwan.sharedkernel.domain.valueobjects

import java.util.UUID

data class CustomerId(
    val value: UUID = UUID.randomUUID(),
) {
    override fun toString(): String = value.toString()

    companion object {
        fun fromString(id: String): CustomerId = CustomerId(UUID.fromString(id))
    }
}
