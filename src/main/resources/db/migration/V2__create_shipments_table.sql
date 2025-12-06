CREATE TABLE shipments (
    shipment_id UUID PRIMARY KEY,
    tracking_number VARCHAR(100) UNIQUE NOT NULL,

    -- Anti-corruption layer - reference to order without foreign key
    order_reference VARCHAR(20) NOT NULL,

    carrier_id BIGINT NOT NULL,

    -- Shipping Address (Embedded)
    shipping_address_street VARCHAR(255) NOT NULL,
    shipping_address_city VARCHAR(100) NOT NULL,
    shipping_address_state VARCHAR(100) NOT NULL,
    shipping_address_country VARCHAR(100) NOT NULL,
    shipping_address_postal_code VARCHAR(20) NOT NULL,

    -- Weight Value Object
    weight_value DECIMAL(10, 2) NOT NULL,
    weight_unit VARCHAR(10) NOT NULL,

    -- Dimensions Value Object
    length DECIMAL(10, 2) NOT NULL,
    width DECIMAL(10, 2) NOT NULL,
    height DECIMAL(10, 2) NOT NULL,
    dimension_unit VARCHAR(10) NOT NULL,

    shipment_status VARCHAR(50) NOT NULL DEFAULT 'PENDING',

    created_date TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    estimated_delivery_date TIMESTAMP,
    actual_delivery_date TIMESTAMP,

    version INT NOT NULL DEFAULT 0,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    -- Foreign Key
    CONSTRAINT fk_shipments_carrier FOREIGN KEY (carrier_id)
        REFERENCES carriers(carrier_id) ON DELETE RESTRICT,

    -- Check Constraints
    CONSTRAINT chk_shipment_status CHECK (shipment_status IN (
        'PENDING', 'DISPATCHED', 'IN_TRANSIT', 'OUT_FOR_DELIVERY',
        'DELIVERED', 'FAILED_DELIVERY', 'RETURNED'
    )),
    CONSTRAINT chk_shipment_weight CHECK (weight_value > 0),
    CONSTRAINT chk_shipment_dimensions CHECK (length > 0 AND width > 0 AND height > 0),
    CONSTRAINT chk_weight_unit CHECK (weight_unit IN ('KG', 'LB')),
    CONSTRAINT chk_dimension_unit CHECK (dimension_unit IN ('CM', 'INCH')),
    CONSTRAINT chk_delivery_dates CHECK (
        actual_delivery_date IS NULL OR
        actual_delivery_date >= created_date
    )
);

-- Indexes for Shipments
CREATE INDEX idx_shipments_tracking_number ON shipments(tracking_number);
CREATE INDEX idx_shipments_order_reference ON shipments(order_reference);
CREATE INDEX idx_shipments_status ON shipments(shipment_status);
CREATE INDEX idx_shipments_carrier_id ON shipments(carrier_id);
CREATE INDEX idx_shipments_created_date ON shipments(created_date);
CREATE INDEX idx_shipments_estimated_delivery ON shipments(estimated_delivery_date);
CREATE INDEX idx_shipments_carrier_status ON shipments(carrier_id, shipment_status);

-- Comments
COMMENT ON TABLE shipments IS 'Shipment aggregate root - manages shipment lifecycle and tracking';
COMMENT ON COLUMN shipments.order_reference IS 'Reference to order number (anti-corruption layer)';
COMMENT ON COLUMN shipments.tracking_number IS 'Unique tracking identifier for the shipment';
