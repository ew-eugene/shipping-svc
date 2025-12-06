CREATE OR REPLACE VIEW carrier_shipment_stats AS
SELECT
    c.carrier_id,
    c.name AS carrier_name,
    c.code AS carrier_code,
    COUNT(s.shipment_id) AS total_shipments,
    COUNT(CASE WHEN s.shipment_status = 'DELIVERED' THEN 1 END) AS delivered_shipments,
    COUNT(CASE WHEN s.shipment_status = 'FAILED_DELIVERY' THEN 1 END) AS failed_shipments,
    ROUND(
        AVG(EXTRACT(EPOCH FROM (s.actual_delivery_date - s.created_date)) / 86400)::numeric,
        2
    ) AS avg_delivery_days,
    c.is_active
FROM carriers c
LEFT JOIN shipments s ON c.carrier_id = s.carrier_id
GROUP BY c.carrier_id, c.name, c.code, c.is_active;

-- View for recent tracking events
CREATE OR REPLACE VIEW recent_tracking_events AS
SELECT
    te.tracking_event_id,
    te.shipment_id,
    s.tracking_number,
    s.order_reference,
    te.location,
    te.status,
    te.description,
    te.timestamp
FROM tracking_events te
JOIN shipments s ON te.shipment_id = s.shipment_id
ORDER BY te.timestamp DESC
LIMIT 100;

-- Comments
COMMENT ON VIEW carrier_shipment_stats IS 'Statistics for each carrier including delivery performance';
COMMENT ON VIEW recent_tracking_events IS 'Most recent 100 tracking events across all shipments';
