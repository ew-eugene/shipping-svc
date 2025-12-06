package com.rodwan.shipping.application.services

import com.rodwan.sharedkernel.domain.exceptions.BusinessRuleViolationException
import com.rodwan.sharedkernel.domain.exceptions.EntityNotFoundException
import com.rodwan.sharedkernel.domain.exceptions.ValidationException
import com.rodwan.shipping.application.dto.CreateShipmentRequest
import com.rodwan.shipping.application.dto.ShipmentResponse
import com.rodwan.shipping.application.mappers.ShipmentMapper
import com.rodwan.shipping.domain.model.aggregates.Shipment
import com.rodwan.shipping.domain.model.entities.ShipmentItem
import com.rodwan.shipping.domain.model.valueobjects.OrderReference
import com.rodwan.shipping.domain.model.valueobjects.ShipmentId
import com.rodwan.shipping.domain.model.valueobjects.TrackingNumber
import com.rodwan.shipping.domain.repositories.CarrierRepository
import com.rodwan.shipping.domain.repositories.ShipmentRepository
import com.rodwan.shipping.domain.services.ShippingCostCalculator
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDateTime
import java.util.UUID

@Service
@Transactional
class ShipmentApplicationService(
    private val shipmentRepository: ShipmentRepository,
    private val carrierRepository: CarrierRepository,
    private val shippingCostCalculator: ShippingCostCalculator,
    private val shipmentMapper: ShipmentMapper,
) {
    fun createShipment(request: CreateShipmentRequest): ShipmentResponse {
        // Verify carrier exists and is active
        val carrier =
            carrierRepository.findById(request.carrierId)
                ?: throw EntityNotFoundException("Carrier", request.carrierId)

        if (!carrier.isActive) {
            throw BusinessRuleViolationException("Carrier ${carrier.name} is not active")
        }

        // Create shipment
        val shipment =
            Shipment(
                shipmentId = ShipmentId(),
                trackingNumber = TrackingNumber.generate(),
                orderReference = OrderReference(request.orderReference),
                carrierId = carrier.carrierId,
                shippingAddress = shipmentMapper.toAddress(request.shippingAddress),
                weight = shipmentMapper.toWeight(request.weight),
                dimensions = shipmentMapper.toDimensions(request.dimensions),
            )

        // Add items
        request.items.forEachIndexed { index, itemDto ->
            val item =
                ShipmentItem(
//                    shipmentItemId = index.toLong() + 1,
                    productId = UUID.fromString(itemDto.productId),
                    quantity = itemDto.quantity,
                    description = itemDto.description,
                )
            shipment.addItem(item)
        }

        val savedShipment = shipmentRepository.save(shipment)
        return shipmentMapper.toResponse(savedShipment)
    }

    fun dispatchShipment(shipmentId: String): ShipmentResponse {
        val shipment = findShipmentById(shipmentId)
        val carrier =
            carrierRepository.findById(shipment.carrierId)
                ?: throw EntityNotFoundException("Carrier", shipment.carrierId)

        val deliveryDays =
            shippingCostCalculator.estimateDeliveryDays(
                shipment.shippingAddress,
                carrier,
            )
        val estimatedDelivery = LocalDateTime.now().plusDays(deliveryDays.toLong())

        shipment.dispatch(estimatedDelivery)
        val savedShipment = shipmentRepository.save(shipment)

        return shipmentMapper.toResponse(savedShipment)
    }

    fun updateShipmentStatus(
        shipmentId: String,
        newStatus: String,
        location: String,
    ): ShipmentResponse {
        val shipment = findShipmentById(shipmentId)

        when (newStatus.uppercase()) {
            "IN_TRANSIT" -> shipment.markInTransit(location)
            "OUT_FOR_DELIVERY" -> shipment.markOutForDelivery(location)
            "DELIVERED" -> shipment.markDelivered()
            "FAILED_DELIVERY" -> shipment.markFailedDelivery(location)
            else -> throw ValidationException("Invalid shipment status: $newStatus")
        }

        val savedShipment = shipmentRepository.save(shipment)
        return shipmentMapper.toResponse(savedShipment)
    }

    fun getShipment(shipmentId: String): ShipmentResponse {
        val shipment = findShipmentById(shipmentId)
        return shipmentMapper.toResponse(shipment)
    }

    fun trackShipment(trackingNumber: String): ShipmentResponse {
        val shipment =
            shipmentRepository.findByTrackingNumber(TrackingNumber(trackingNumber))
                ?: throw EntityNotFoundException("Shipment with tracking number", trackingNumber)

        return shipmentMapper.toResponse(shipment)
    }

    fun getShipmentByOrder(orderReference: String): ShipmentResponse {
        val shipment =
            shipmentRepository.findByOrderReference(OrderReference(orderReference))
                ?: throw EntityNotFoundException("Shipment for order", orderReference)

        return shipmentMapper.toResponse(shipment)
    }

    private fun findShipmentById(shipmentId: String): Shipment =
        shipmentRepository.findById(ShipmentId.fromString(shipmentId))
            ?: throw EntityNotFoundException("Shipment", shipmentId)
}
