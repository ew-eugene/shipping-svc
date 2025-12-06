CREATE TABLE shipment_items (
    shipment_item_id BIGSERIAL PRIMARY KEY,
    shipment_id UUID NOT NULL,

    product_id UUID NOT NULL,
    quantity INT NOT NULL,
    description VARCHAR(255) NOT NULL,

    version INT NOT NULL DEFAULT 0,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    -- Foreign Key with CASCADE delete (part of aggregate)
    CONSTRAINT fk_shipment_items_shipment FOREIGN KEY (shipment_id)
        REFERENCES shipments(shipment_id) ON DELETE CASCADE,

    -- Check Constraints
    CONSTRAINT chk_shipment_item_quantity CHECK (quantity > 0),
    CONSTRAINT chk_shipment_item_description CHECK (description <> '')
);

-- Indexes for Shipment Items
CREATE INDEX idx_shipment_items_shipment_id ON shipment_items(shipment_id);
CREATE INDEX idx_shipment_items_product_id ON shipment_items(product_id);

-- Comments
COMMENT ON TABLE shipment_items IS 'Shipment items - entities within the Shipment aggregate';
