INSERT INTO carriers (
    name, code, supported_regions, base_rate, base_rate_currency, is_active
) VALUES
(
    'Express Delivery',
    'EXPRESS',
    ARRAY['USA', 'Canada', 'Mexico'],
    15.00,
    'USD',
    TRUE
),
(
    'Priority Shipping',
    'PRIORITY',
    ARRAY['USA', 'Canada', 'Mexico', 'Europe'],
    10.00,
    'USD',
    TRUE
),
(
    'Standard Shipping',
    'STANDARD',
    ARRAY['USA', 'Canada', 'Mexico', 'Europe', 'Asia'],
    5.00,
    'USD',
    TRUE
),
(
    'International Freight',
    'INTL',
    ARRAY['USA', 'Canada', 'Mexico', 'Europe', 'Asia', 'Australia', 'South America'],
    25.00,
    'USD',
    TRUE
),
(
    'Economy Shipping',
    'ECONOMY',
    ARRAY['USA', 'Canada'],
    3.00,
    'USD',
    TRUE
);
