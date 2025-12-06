CREATE TABLE tracking_events (
    tracking_event_id BIGSERIAL PRIMARY KEY,
    shipment_id UUID NOT NULL,

    location VARCHAR(255) NOT NULL,
    status VARCHAR(100) NOT NULL,
    description TEXT,
    timestamp TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    -- Foreign Key with CASCADE delete (part of aggregate)
    CONSTRAINT fk_tracking_events_shipment FOREIGN KEY (shipment_id)
        REFERENCES shipments(shipment_id) ON DELETE CASCADE,

    -- Check Constraints
    CONSTRAINT chk_tracking_event_location CHECK (location <> ''),
    CONSTRAINT chk_tracking_event_status CHECK (status <> '')
);

-- Indexes for Tracking Events
CREATE INDEX idx_tracking_events_shipment_id ON tracking_events(shipment_id);
CREATE INDEX idx_tracking_events_timestamp ON tracking_events(timestamp);
CREATE INDEX idx_tracking_events_status ON tracking_events(status);
CREATE INDEX idx_tracking_events_shipment_timestamp ON tracking_events(shipment_id, timestamp DESC);

-- Comments
COMMENT ON TABLE tracking_events IS 'Tracking events - audit trail of shipment movements';
COMMENT ON COLUMN tracking_events.timestamp IS 'When the tracking event occurred';
