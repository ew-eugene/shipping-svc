package com.rodwan.sharedkernel.domain.exceptions

class EntityNotFoundException(
    entityType: String,
    id: Any,
) : DomainException("$entityType with id $id not found")
