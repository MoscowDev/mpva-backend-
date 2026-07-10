-- Add role and name columns to users
ALTER TABLE users ADD COLUMN role VARCHAR(50) NULL;
ALTER TABLE users ADD COLUMN name VARCHAR(255) NULL;

-- Create buyers table
CREATE TABLE buyers (
    id VARCHAR(36) NOT NULL,
    budget FLOAT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_buyers_users FOREIGN KEY (id) REFERENCES users(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Create sellers table
CREATE TABLE sellers (
    id VARCHAR(36) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_sellers_users FOREIGN KEY (id) REFERENCES users(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Add price column to properties
ALTER TABLE properties ADD COLUMN price FLOAT NULL;

-- Add payment_type column to payments
ALTER TABLE payments ADD COLUMN payment_type VARCHAR(50) NULL;

-- Update verification_requests to include buyer_id, payment_id, and trust_score
ALTER TABLE verification_requests ADD COLUMN buyer_id VARCHAR(36) NULL;
ALTER TABLE verification_requests ADD COLUMN payment_id VARCHAR(36) NULL;
ALTER TABLE verification_requests ADD COLUMN trust_score FLOAT NULL;

ALTER TABLE verification_requests ADD CONSTRAINT fk_vr_buyer FOREIGN KEY (buyer_id) REFERENCES buyers(id) ON DELETE RESTRICT;
ALTER TABLE verification_requests ADD CONSTRAINT fk_vr_payment FOREIGN KEY (payment_id) REFERENCES payments(id) ON DELETE SET NULL;

-- Add buyer_id column to insurance_policies
ALTER TABLE insurance_policies ADD COLUMN buyer_id VARCHAR(36) NULL;
ALTER TABLE insurance_policies ADD CONSTRAINT fk_ip_buyer FOREIGN KEY (buyer_id) REFERENCES buyers(id) ON DELETE RESTRICT;

-- Create documents table
CREATE TABLE documents (
    id VARCHAR(36) NOT NULL,
    version BIGINT NOT NULL DEFAULT 0,
    created_at TIMESTAMP(6) NOT NULL,
    updated_at TIMESTAMP(6) NOT NULL,
    created_by VARCHAR(100),
    updated_by VARCHAR(100),
    deleted BOOLEAN NOT NULL DEFAULT FALSE,
    deleted_at TIMESTAMP(6) NULL,
    deleted_by VARCHAR(100) NULL,
    
    document_type VARCHAR(50) NOT NULL,
    file_url VARCHAR(500) NOT NULL,
    is_verified BOOLEAN NOT NULL DEFAULT FALSE,
    
    property_id VARCHAR(36) NULL,
    verification_request_id VARCHAR(36) NULL,
    seller_id VARCHAR(36) NULL,
    
    PRIMARY KEY (id),
    CONSTRAINT fk_documents_property FOREIGN KEY (property_id) REFERENCES properties(id) ON DELETE CASCADE,
    CONSTRAINT fk_documents_verification FOREIGN KEY (verification_request_id) REFERENCES verification_requests(id) ON DELETE CASCADE,
    CONSTRAINT fk_documents_seller FOREIGN KEY (seller_id) REFERENCES sellers(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
