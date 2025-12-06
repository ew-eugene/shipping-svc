package com.rodwan.sharedkernel.domain.exceptions

open class DomainException(
    message: String,
    cause: Throwable? = null,
) : RuntimeException(message, cause)
