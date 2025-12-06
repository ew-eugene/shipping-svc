CREATE OR REPLACE FUNCTION update_updated_at_column()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = CURRENT_TIMESTAMP;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

-- Trigger for carriers table
CREATE TRIGGER update_carriers_updated_at
    BEFORE UPDATE ON carriers
    FOR EACH ROW
    EXECUTE FUNCTION update_updated_at_column();

-- Trigger for shipments table
CREATE TRIGGER update_shipments_updated_at
    BEFORE UPDATE ON shipments
    FOR EACH ROW
    EXECUTE FUNCTION update_updated_at_column();

-- Function to automatically add tracking event when shipment status changes
CREATE OR REPLACE FUNCTION auto_create_tracking_event()
RETURNS TRIGGER AS $$
BEGIN
    IF OLD.shipment_status != NEW.shipment_status THEN
        INSERT INTO tracking_events (
            shipment_id,
            location,
            status,
            description,
            timestamp
        ) VALUES (
            NEW.shipment_id,
            NEW.shipping_address_city,
            NEW.shipment_status,
            'Status changed from ' || OLD.shipment_status || ' to ' || NEW.shipment_status,
            CURRENT_TIMESTAMP
        );
    END IF;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

-- Trigger to auto-create tracking events
CREATE TRIGGER auto_tracking_event
    AFTER UPDATE ON shipments
    FOR EACH ROW
    WHEN (OLD.shipment_status IS DISTINCT FROM NEW.shipment_status)
    EXECUTE FUNCTION auto_create_tracking_event();
