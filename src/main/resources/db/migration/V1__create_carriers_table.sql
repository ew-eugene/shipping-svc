CREATE TABLE carriers (
    carrier_id BIGSERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    code VARCHAR(20) UNIQUE NOT NULL,

    -- Array of supported regions
    supported_regions TEXT[] NOT NULL DEFAULT '{}',

    -- Money Value Object for base rate
    base_rate DECIMAL(10, 2) NOT NULL,
    base_rate_currency VARCHAR(3) NOT NULL DEFAULT 'USD',

    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    version INT NOT NULL DEFAULT 0,

    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    -- Check Constraints
    CONSTRAINT chk_carrier_base_rate CHECK (base_rate >= 0),
    CONSTRAINT chk_carrier_name CHECK (name <> ''),
    CONSTRAINT chk_carrier_code CHECK (code <> '')
);

-- Indexes for Carriers
CREATE INDEX idx_carriers_code ON carriers(code);
CREATE INDEX idx_carriers_active ON carriers(is_active);
CREATE INDEX idx_carriers_name ON carriers(name);

-- Comments
COMMENT ON TABLE carriers IS 'Carrier aggregate root - manages shipping carriers and their rates';
COMMENT ON COLUMN carriers.supported_regions IS 'Array of country codes this carrier supports';
