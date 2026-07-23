-- ==================== IDENTITY MODULE ====================

CREATE TABLE users (
    id VARCHAR(36) NOT NULL,
    version BIGINT NOT NULL DEFAULT 0,
    created_at TIMESTAMP(6) NOT NULL,
    updated_at TIMESTAMP(6) NOT NULL,
    created_by VARCHAR(100),
    updated_by VARCHAR(100),
    deleted BOOLEAN NOT NULL DEFAULT FALSE,
    deleted_at TIMESTAMP(6) NULL,
    deleted_by VARCHAR(100) NULL,
    
    email VARCHAR(150) NOT NULL,
    phone_number VARCHAR(20) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    status VARCHAR(30) NOT NULL,
    email_verified BOOLEAN NOT NULL DEFAULT FALSE,
    phone_verified BOOLEAN NOT NULL DEFAULT FALSE,
    last_login_at TIMESTAMP(6) NULL,
    failed_login_attempts INT NOT NULL DEFAULT 0,
    locked_until TIMESTAMP(6) NULL,
    
    -- Profile Fields
    first_name VARCHAR(100) NOT NULL,
    last_name VARCHAR(100) NOT NULL,
    middle_name VARCHAR(100) NULL,
    date_of_birth DATE NULL,
    gender VARCHAR(10) NULL,
    nin VARCHAR(11) NULL,
    bvn VARCHAR(11) NULL,
    profile_photo_key VARCHAR(500) NULL,
    street_address VARCHAR(255) NULL,
    city VARCHAR(100) NULL,
    lga VARCHAR(100) NULL,
    state VARCHAR(100) NULL,
    
    PRIMARY KEY (id),
    CONSTRAINT uk_users_email UNIQUE (email)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE INDEX idx_users_email ON users(email);
CREATE INDEX idx_users_phone ON users(phone_number);
CREATE INDEX idx_users_status ON users(status);
CREATE INDEX idx_users_deleted ON users(deleted);

CREATE TABLE user_roles (
    user_id VARCHAR(36) NOT NULL,
    role VARCHAR(50) NOT NULL,
    PRIMARY KEY (user_id, role),
    CONSTRAINT fk_user_roles_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE refresh_tokens (
    id VARCHAR(36) NOT NULL,
    version BIGINT NOT NULL DEFAULT 0,
    created_at TIMESTAMP(6) NOT NULL,
    updated_at TIMESTAMP(6) NOT NULL,
    created_by VARCHAR(100),
    updated_by VARCHAR(100),
    deleted BOOLEAN NOT NULL DEFAULT FALSE,
    deleted_at TIMESTAMP(6) NULL,
    deleted_by VARCHAR(100) NULL,
    
    user_id VARCHAR(36) NOT NULL,
    token VARCHAR(512) NOT NULL,
    expires_at TIMESTAMP(6) NOT NULL,
    revoked BOOLEAN NOT NULL DEFAULT FALSE,
    revoked_at TIMESTAMP(6) NULL,
    device_info VARCHAR(255) NULL,
    ip_address VARCHAR(45) NULL,
    
    PRIMARY KEY (id),
    CONSTRAINT uk_refresh_tokens_token UNIQUE (token),
    CONSTRAINT fk_refresh_tokens_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE INDEX idx_refresh_tokens_user_id ON refresh_tokens(user_id);
CREATE INDEX idx_refresh_tokens_token ON refresh_tokens(token);
CREATE INDEX idx_refresh_tokens_expires_at ON refresh_tokens(expires_at);

CREATE TABLE email_verification_tokens (
    id VARCHAR(36) NOT NULL,
    version BIGINT NOT NULL DEFAULT 0,
    created_at TIMESTAMP(6) NOT NULL,
    updated_at TIMESTAMP(6) NOT NULL,
    created_by VARCHAR(100),
    updated_by VARCHAR(100),
    deleted BOOLEAN NOT NULL DEFAULT FALSE,
    deleted_at TIMESTAMP(6) NULL,
    deleted_by VARCHAR(100) NULL,
    
    user_id VARCHAR(36) NOT NULL,
    token VARCHAR(100) NOT NULL,
    expires_at TIMESTAMP(6) NOT NULL,
    used BOOLEAN NOT NULL DEFAULT FALSE,
    used_at TIMESTAMP(6) NULL,
    
    PRIMARY KEY (id),
    CONSTRAINT uk_email_verification_tokens_token UNIQUE (token),
    CONSTRAINT fk_email_verification_tokens_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE INDEX idx_evt_user_id ON email_verification_tokens(user_id);
CREATE INDEX idx_evt_token ON email_verification_tokens(token);

CREATE TABLE password_reset_tokens (
    id VARCHAR(36) NOT NULL,
    version BIGINT NOT NULL DEFAULT 0,
    created_at TIMESTAMP(6) NOT NULL,
    updated_at TIMESTAMP(6) NOT NULL,
    created_by VARCHAR(100),
    updated_by VARCHAR(100),
    deleted BOOLEAN NOT NULL DEFAULT FALSE,
    deleted_at TIMESTAMP(6) NULL,
    deleted_by VARCHAR(100) NULL,
    
    user_id VARCHAR(36) NOT NULL,
    token VARCHAR(100) NOT NULL,
    expires_at TIMESTAMP(6) NOT NULL,
    used BOOLEAN NOT NULL DEFAULT FALSE,
    
    PRIMARY KEY (id),
    CONSTRAINT uk_password_reset_tokens_token UNIQUE (token),
    CONSTRAINT fk_password_reset_tokens_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE INDEX idx_prt_user_id ON password_reset_tokens(user_id);
CREATE INDEX idx_prt_token ON password_reset_tokens(token);

-- ==================== PROPERTY MODULE ====================

CREATE TABLE properties (
    id VARCHAR(36) NOT NULL,
    version BIGINT NOT NULL DEFAULT 0,
    created_at TIMESTAMP(6) NOT NULL,
    updated_at TIMESTAMP(6) NOT NULL,
    created_by VARCHAR(100),
    updated_by VARCHAR(100),
    deleted BOOLEAN NOT NULL DEFAULT FALSE,
    deleted_at TIMESTAMP(6) NULL,
    deleted_by VARCHAR(100) NULL,
    
    owner_id VARCHAR(36) NOT NULL,
    title VARCHAR(255) NOT NULL,
    description TEXT NULL,
    property_type VARCHAR(30) NOT NULL,
    status VARCHAR(30) NOT NULL,
    
    -- Location Fields
    street_address VARCHAR(255) NOT NULL,
    city VARCHAR(100) NOT NULL,
    local_government_area VARCHAR(100) NULL,
    state VARCHAR(100) NOT NULL,
    country VARCHAR(100) NOT NULL,
    postal_code VARCHAR(20) NULL,
    
    -- Survey Metadata
    survey_plan_number VARCHAR(100) NULL,
    plot_number VARCHAR(100) NULL,
    block_number VARCHAR(100) NULL,
    land_area_sqm DECIMAL(12,4) NULL,
    land_use VARCHAR(100) NULL,
    gps_latitude DECIMAL(10,7) NULL,
    gps_longitude DECIMAL(10,7) NULL,
    gps_accuracy_meters DECIMAL(6,2) NULL,
    
    estimated_value DECIMAL(19,2) NULL,
    bedrooms INT NULL,
    bathrooms INT NULL,
    year_built INT NULL,
    verification_reference VARCHAR(50) NULL,
    trust_score INT NULL,
    
    PRIMARY KEY (id),
    CONSTRAINT uk_properties_verif_ref UNIQUE (verification_reference)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE INDEX idx_properties_owner_id ON properties(owner_id);
CREATE INDEX idx_properties_status ON properties(status);
CREATE INDEX idx_properties_type ON properties(property_type);
CREATE INDEX idx_properties_state ON properties(state);
CREATE INDEX idx_properties_deleted ON properties(deleted);

CREATE TABLE property_documents (
    id VARCHAR(36) NOT NULL,
    version BIGINT NOT NULL DEFAULT 0,
    created_at TIMESTAMP(6) NOT NULL,
    updated_at TIMESTAMP(6) NOT NULL,
    created_by VARCHAR(100),
    updated_by VARCHAR(100),
    deleted BOOLEAN NOT NULL DEFAULT FALSE,
    deleted_at TIMESTAMP(6) NULL,
    deleted_by VARCHAR(100) NULL,
    
    property_id VARCHAR(36) NOT NULL,
    document_type VARCHAR(50) NOT NULL,
    document_name VARCHAR(255) NOT NULL,
    file_key VARCHAR(500) NOT NULL,
    content_type VARCHAR(100) NULL,
    file_size_bytes BIGINT NULL,
    issue_date DATE NULL,
    expiry_date DATE NULL,
    issuing_authority VARCHAR(255) NULL,
    document_number VARCHAR(100) NULL,
    verified BOOLEAN NOT NULL DEFAULT FALSE,
    
    PRIMARY KEY (id),
    CONSTRAINT fk_property_documents_property FOREIGN KEY (property_id) REFERENCES properties(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE INDEX idx_prop_docs_property_id ON property_documents(property_id);
CREATE INDEX idx_prop_docs_type ON property_documents(document_type);

-- ==================== VERIFICATION MODULE ====================

CREATE TABLE verification_requests (
    id VARCHAR(36) NOT NULL,
    version BIGINT NOT NULL DEFAULT 0,
    created_at TIMESTAMP(6) NOT NULL,
    updated_at TIMESTAMP(6) NOT NULL,
    created_by VARCHAR(100),
    updated_by VARCHAR(100),
    deleted BOOLEAN NOT NULL DEFAULT FALSE,
    deleted_at TIMESTAMP(6) NULL,
    deleted_by VARCHAR(100) NULL,
    
    reference VARCHAR(30) NOT NULL,
    property_id VARCHAR(36) NOT NULL,
    owner_id VARCHAR(36) NOT NULL,
    status VARCHAR(40) NOT NULL,
    priority VARCHAR(20) NOT NULL,
    assigned_officer_id VARCHAR(36) NULL,
    assigned_at TIMESTAMP(6) NULL,
    due_date TIMESTAMP(6) NULL,
    completed_at TIMESTAMP(6) NULL,
    outcome_notes TEXT NULL,
    failure_reason TEXT NULL,
    survey_completed BOOLEAN NOT NULL DEFAULT FALSE,
    legal_review_completed BOOLEAN NOT NULL DEFAULT FALSE,
    registry_check_completed BOOLEAN NOT NULL DEFAULT FALSE,
    escalation_count INT NOT NULL DEFAULT 0,
    escalation_reason TEXT NULL,
    
    PRIMARY KEY (id),
    CONSTRAINT uk_verif_requests_ref UNIQUE (reference),
    CONSTRAINT fk_verif_requests_property FOREIGN KEY (property_id) REFERENCES properties(id) ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE INDEX idx_vr_property_id ON verification_requests(property_id);
CREATE INDEX idx_vr_status ON verification_requests(status);
CREATE INDEX idx_vr_reference ON verification_requests(reference);
CREATE INDEX idx_vr_assigned_officer ON verification_requests(assigned_officer_id);
CREATE INDEX idx_vr_due_date ON verification_requests(due_date);

CREATE TABLE verification_timeline (
    id VARCHAR(36) NOT NULL,
    version BIGINT NOT NULL DEFAULT 0,
    created_at TIMESTAMP(6) NOT NULL,
    updated_at TIMESTAMP(6) NOT NULL,
    created_by VARCHAR(100),
    updated_by VARCHAR(100),
    deleted BOOLEAN NOT NULL DEFAULT FALSE,
    deleted_at TIMESTAMP(6) NULL,
    deleted_by VARCHAR(100) NULL,
    
    verification_id VARCHAR(36) NOT NULL,
    status VARCHAR(40) NOT NULL,
    actor_id VARCHAR(36) NULL,
    actor_name VARCHAR(150) NULL,
    notes TEXT NULL,
    occurred_at TIMESTAMP(6) NOT NULL,
    
    PRIMARY KEY (id),
    CONSTRAINT fk_verif_timeline_request FOREIGN KEY (verification_id) REFERENCES verification_requests(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE INDEX idx_vt_verification_id ON verification_timeline(verification_id);
CREATE INDEX idx_vt_occurred_at ON verification_timeline(occurred_at);

-- ==================== SURVEY MODULE ====================

CREATE TABLE survey_inspections (
    id VARCHAR(36) NOT NULL,
    version BIGINT NOT NULL DEFAULT 0,
    created_at TIMESTAMP(6) NOT NULL,
    updated_at TIMESTAMP(6) NOT NULL,
    created_by VARCHAR(100),
    updated_by VARCHAR(100),
    deleted BOOLEAN NOT NULL DEFAULT FALSE,
    deleted_at TIMESTAMP(6) NULL,
    deleted_by VARCHAR(100) NULL,
    
    property_id VARCHAR(36) NOT NULL,
    verification_id VARCHAR(36) NOT NULL,
    surveyor_id VARCHAR(36) NOT NULL,
    status VARCHAR(20) NOT NULL,
    scheduled_date DATE NULL,
    inspection_date DATE NULL,
    gps_latitude DECIMAL(10,7) NULL,
    gps_longitude DECIMAL(10,7) NULL,
    gps_accuracy_meters DECIMAL(6,2) NULL,
    boundary_verified BOOLEAN NOT NULL DEFAULT FALSE,
    actual_area_sqm DECIMAL(12,4) NULL,
    survey_plan_number VARCHAR(100) NULL,
    inspection_findings TEXT NULL,
    recommendations TEXT NULL,
    photo_count INT NOT NULL DEFAULT 0,
    completed_at TIMESTAMP(6) NULL,
    
    PRIMARY KEY (id),
    CONSTRAINT fk_survey_inspections_verif FOREIGN KEY (verification_id) REFERENCES verification_requests(id) ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE INDEX idx_si_property_id ON survey_inspections(property_id);
CREATE INDEX idx_si_verification_id ON survey_inspections(verification_id);
CREATE INDEX idx_si_surveyor_id ON survey_inspections(surveyor_id);
CREATE INDEX idx_si_status ON survey_inspections(status);

-- ==================== LEGAL MODULE ====================

CREATE TABLE legal_reviews (
    id VARCHAR(36) NOT NULL,
    version BIGINT NOT NULL DEFAULT 0,
    created_at TIMESTAMP(6) NOT NULL,
    updated_at TIMESTAMP(6) NOT NULL,
    created_by VARCHAR(100),
    updated_by VARCHAR(100),
    deleted BOOLEAN NOT NULL DEFAULT FALSE,
    deleted_at TIMESTAMP(6) NULL,
    deleted_by VARCHAR(100) NULL,
    
    property_id VARCHAR(36) NOT NULL,
    verification_id VARCHAR(36) NOT NULL,
    reviewer_id VARCHAR(36) NULL,
    status VARCHAR(30) NOT NULL,
    ownership_valid BOOLEAN NULL,
    has_encumbrance BOOLEAN NOT NULL DEFAULT FALSE,
    encumbrance_details TEXT NULL,
    has_court_dispute BOOLEAN NOT NULL DEFAULT FALSE,
    court_dispute_details TEXT NULL,
    legal_remarks TEXT NULL,
    rejection_reason TEXT NULL,
    completed_at TIMESTAMP(6) NULL,
    
    PRIMARY KEY (id),
    CONSTRAINT fk_legal_reviews_verif FOREIGN KEY (verification_id) REFERENCES verification_requests(id) ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE INDEX idx_lr_property_id ON legal_reviews(property_id);
CREATE INDEX idx_lr_verification_id ON legal_reviews(verification_id);
CREATE INDEX idx_lr_reviewer_id ON legal_reviews(reviewer_id);
CREATE INDEX idx_lr_status ON legal_reviews(status);

CREATE TABLE legal_review_encumbrances (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    review_id VARCHAR(36) NOT NULL,
    encumbrance TEXT NOT NULL,
    CONSTRAINT fk_encumbrances_review FOREIGN KEY (review_id) REFERENCES legal_reviews(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ==================== REGISTRY MODULE ====================

CREATE TABLE registry_checks (
    id VARCHAR(36) NOT NULL,
    version BIGINT NOT NULL DEFAULT 0,
    created_at TIMESTAMP(6) NOT NULL,
    updated_at TIMESTAMP(6) NOT NULL,
    created_by VARCHAR(100),
    updated_by VARCHAR(100),
    deleted BOOLEAN NOT NULL DEFAULT FALSE,
    deleted_at TIMESTAMP(6) NULL,
    deleted_by VARCHAR(100) NULL,
    
    property_id VARCHAR(36) NOT NULL,
    verification_id VARCHAR(36) NOT NULL,
    officer_id VARCHAR(36) NULL,
    status VARCHAR(30) NOT NULL,
    registry_name VARCHAR(200) NULL,
    registry_reference VARCHAR(100) NULL,
    registered_owner_name VARCHAR(200) NULL,
    registered_owner_matches BOOLEAN NOT NULL DEFAULT FALSE,
    plot_number_verified BOOLEAN NOT NULL DEFAULT FALSE,
    has_government_acquisition BOOLEAN NOT NULL DEFAULT FALSE,
    discrepancy_notes TEXT NULL,
    manual_verification_notes TEXT NULL,
    completed_at TIMESTAMP(6) NULL,
    
    PRIMARY KEY (id),
    CONSTRAINT fk_registry_checks_verif FOREIGN KEY (verification_id) REFERENCES verification_requests(id) ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE INDEX idx_rc_property_id ON registry_checks(property_id);
CREATE INDEX idx_rc_verification_id ON registry_checks(verification_id);
CREATE INDEX idx_rc_status ON registry_checks(status);

-- ==================== TRUST SCORE MODULE ====================

CREATE TABLE trust_scores (
    id VARCHAR(36) NOT NULL,
    version BIGINT NOT NULL DEFAULT 0,
    created_at TIMESTAMP(6) NOT NULL,
    updated_at TIMESTAMP(6) NOT NULL,
    created_by VARCHAR(100),
    updated_by VARCHAR(100),
    deleted BOOLEAN NOT NULL DEFAULT FALSE,
    deleted_at TIMESTAMP(6) NULL,
    deleted_by VARCHAR(100) NULL,
    
    property_id VARCHAR(36) NOT NULL,
    verification_id VARCHAR(36) NOT NULL,
    owner_id VARCHAR(36) NOT NULL,
    score INT NOT NULL,
    risk_classification VARCHAR(20) NOT NULL,
    registry_score INT NOT NULL,
    legal_score INT NOT NULL,
    survey_score INT NOT NULL,
    document_score INT NOT NULL,
    history_score INT NOT NULL,
    insurance_eligible BOOLEAN NOT NULL,
    calculated_at TIMESTAMP(6) NOT NULL,
    notes TEXT NULL,
    
    PRIMARY KEY (id),
    CONSTRAINT uk_ts_property UNIQUE (property_id),
    CONSTRAINT fk_trust_scores_property FOREIGN KEY (property_id) REFERENCES properties(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE INDEX idx_ts_property_id ON trust_scores(property_id);
CREATE INDEX idx_ts_verification_id ON trust_scores(verification_id);
CREATE INDEX idx_ts_score ON trust_scores(score);
CREATE INDEX idx_ts_risk ON trust_scores(risk_classification);

-- ==================== INSURANCE MODULE ====================

CREATE TABLE insurance_policies (
    id VARCHAR(36) NOT NULL,
    version BIGINT NOT NULL DEFAULT 0,
    created_at TIMESTAMP(6) NOT NULL,
    updated_at TIMESTAMP(6) NOT NULL,
    created_by VARCHAR(100),
    updated_by VARCHAR(100),
    deleted BOOLEAN NOT NULL DEFAULT FALSE,
    deleted_at TIMESTAMP(6) NULL,
    deleted_by VARCHAR(100) NULL,
    
    policy_number VARCHAR(30) NOT NULL,
    property_id VARCHAR(36) NOT NULL,
    owner_id VARCHAR(36) NOT NULL,
    status VARCHAR(25) NOT NULL,
    property_value DECIMAL(19,2) NOT NULL,
    coverage_amount DECIMAL(19,2) NOT NULL,
    annual_premium DECIMAL(19,2) NOT NULL,
    coverage_percentage INT NOT NULL,
    risk_classification VARCHAR(20) NULL,
    trust_score INT NOT NULL,
    start_date DATE NULL,
    expiry_date DATE NULL,
    quote_valid_until TIMESTAMP(6) NULL,
    certificate_key VARCHAR(500) NULL,
    payment_reference VARCHAR(100) NULL,
    
    PRIMARY KEY (id),
    CONSTRAINT uk_ins_policies_number UNIQUE (policy_number),
    CONSTRAINT fk_ins_policies_property FOREIGN KEY (property_id) REFERENCES properties(id) ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE INDEX idx_ip_property_id ON insurance_policies(property_id);
CREATE INDEX idx_ip_owner_id ON insurance_policies(owner_id);
CREATE INDEX idx_ip_policy_number ON insurance_policies(policy_number);
CREATE INDEX idx_ip_status ON insurance_policies(status);
CREATE INDEX idx_ip_expiry ON insurance_policies(expiry_date);

-- ==================== CLAIMS MODULE ====================

CREATE TABLE insurance_claims (
    id VARCHAR(36) NOT NULL,
    version BIGINT NOT NULL DEFAULT 0,
    created_at TIMESTAMP(6) NOT NULL,
    updated_at TIMESTAMP(6) NOT NULL,
    created_by VARCHAR(100),
    updated_by VARCHAR(100),
    deleted BOOLEAN NOT NULL DEFAULT FALSE,
    deleted_at TIMESTAMP(6) NULL,
    deleted_by VARCHAR(100) NULL,
    
    claim_number VARCHAR(30) NOT NULL,
    policy_id VARCHAR(36) NOT NULL,
    property_id VARCHAR(36) NOT NULL,
    owner_id VARCHAR(36) NOT NULL,
    status VARCHAR(20) NOT NULL,
    claim_amount DECIMAL(19,2) NOT NULL,
    approved_amount DECIMAL(19,2) NULL,
    claim_description TEXT NOT NULL,
    incident_date DATE NOT NULL,
    reviewer_id VARCHAR(36) NULL,
    review_notes TEXT NULL,
    rejection_reason TEXT NULL,
    settlement_reference VARCHAR(100) NULL,
    resolved_at TIMESTAMP(6) NULL,
    
    PRIMARY KEY (id),
    CONSTRAINT uk_claims_number UNIQUE (claim_number),
    CONSTRAINT fk_claims_policy FOREIGN KEY (policy_id) REFERENCES insurance_policies(id) ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE INDEX idx_ic_policy_id ON insurance_claims(policy_id);
CREATE INDEX idx_ic_property_id ON insurance_claims(property_id);
CREATE INDEX idx_ic_owner_id ON insurance_claims(owner_id);
CREATE INDEX idx_ic_status ON insurance_claims(status);
CREATE INDEX idx_ic_claim_number ON insurance_claims(claim_number);

-- ==================== PAYMENTS MODULE ====================

CREATE TABLE payments (
    id VARCHAR(36) NOT NULL,
    version BIGINT NOT NULL DEFAULT 0,
    created_at TIMESTAMP(6) NOT NULL,
    updated_at TIMESTAMP(6) NOT NULL,
    created_by VARCHAR(100),
    updated_by VARCHAR(100),
    deleted BOOLEAN NOT NULL DEFAULT FALSE,
    deleted_at TIMESTAMP(6) NULL,
    deleted_by VARCHAR(100) NULL,
    
    payment_reference VARCHAR(50) NOT NULL,
    user_id VARCHAR(36) NOT NULL,
    entity_id VARCHAR(36) NULL,
    purpose VARCHAR(30) NOT NULL,
    status VARCHAR(25) NOT NULL,
    amount DECIMAL(19,2) NOT NULL,
    currency VARCHAR(3) NOT NULL DEFAULT 'NGN',
    provider VARCHAR(50) NULL,
    provider_reference VARCHAR(200) NULL,
    channel VARCHAR(30) NULL,
    customer_email VARCHAR(150) NULL,
    refund_amount DECIMAL(19,2) NULL,
    refund_reason VARCHAR(500) NULL,
    completed_at TIMESTAMP(6) NULL,
    expires_at TIMESTAMP(6) NULL,
    metadata TEXT NULL,
    
    PRIMARY KEY (id),
    CONSTRAINT uk_payments_ref UNIQUE (payment_reference)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE INDEX idx_pay_reference ON payments(payment_reference);
CREATE INDEX idx_pay_user_id ON payments(user_id);
CREATE INDEX idx_pay_entity_id ON payments(entity_id);
CREATE INDEX idx_pay_status ON payments(status);
CREATE INDEX idx_pay_purpose ON payments(purpose);
CREATE INDEX idx_pay_provider_ref ON payments(provider_reference);

-- ==================== NOTIFICATIONS MODULE ====================

CREATE TABLE notifications (
    id VARCHAR(36) NOT NULL,
    version BIGINT NOT NULL DEFAULT 0,
    created_at TIMESTAMP(6) NOT NULL,
    updated_at TIMESTAMP(6) NOT NULL,
    created_by VARCHAR(100),
    updated_by VARCHAR(100),
    deleted BOOLEAN NOT NULL DEFAULT FALSE,
    deleted_at TIMESTAMP(6) NULL,
    deleted_by VARCHAR(100) NULL,
    
    recipient_id VARCHAR(36) NULL,
    recipient_address VARCHAR(255) NOT NULL,
    channel VARCHAR(10) NOT NULL,
    status VARCHAR(15) NOT NULL,
    subject VARCHAR(255) NULL,
    template_key VARCHAR(100) NULL,
    body TEXT NULL,
    reference_id VARCHAR(36) NULL,
    sent_at TIMESTAMP(6) NULL,
    failure_reason VARCHAR(500) NULL,
    retry_count INT NOT NULL DEFAULT 0,
    
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE INDEX idx_notif_recipient_id ON notifications(recipient_id);
CREATE INDEX idx_notif_channel ON notifications(channel);
CREATE INDEX idx_notif_status ON notifications(status);
CREATE INDEX idx_notif_template ON notifications(template_key);

-- ==================== REPORTS MODULE ====================

CREATE TABLE generated_reports (
    id VARCHAR(36) NOT NULL,
    version BIGINT NOT NULL DEFAULT 0,
    created_at TIMESTAMP(6) NOT NULL,
    updated_at TIMESTAMP(6) NOT NULL,
    created_by VARCHAR(100),
    updated_by VARCHAR(100),
    deleted BOOLEAN NOT NULL DEFAULT FALSE,
    deleted_at TIMESTAMP(6) NULL,
    deleted_by VARCHAR(100) NULL,
    
    entity_id VARCHAR(36) NOT NULL,
    owner_id VARCHAR(36) NOT NULL,
    report_type VARCHAR(30) NOT NULL,
    file_key VARCHAR(500) NOT NULL,
    file_name VARCHAR(255) NOT NULL,
    qr_code_url VARCHAR(500) NULL,
    generated_at TIMESTAMP(6) NOT NULL,
    expires_at TIMESTAMP(6) NULL,
    
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE INDEX idx_gr_entity_id ON generated_reports(entity_id);
CREATE INDEX idx_gr_type ON generated_reports(report_type);
CREATE INDEX idx_gr_owner_id ON generated_reports(owner_id);

-- ==================== ADMINISTRATION MODULE ====================

CREATE TABLE audit_logs (
    id VARCHAR(36) NOT NULL,
    version BIGINT NOT NULL DEFAULT 0,
    created_at TIMESTAMP(6) NOT NULL,
    updated_at TIMESTAMP(6) NOT NULL,
    created_by VARCHAR(100),
    updated_by VARCHAR(100),
    deleted BOOLEAN NOT NULL DEFAULT FALSE,
    deleted_at TIMESTAMP(6) NULL,
    deleted_by VARCHAR(100) NULL,
    
    actor_id VARCHAR(36) NULL,
    actor_email VARCHAR(150) NULL,
    action VARCHAR(100) NOT NULL,
    resource VARCHAR(100) NOT NULL,
    resource_id VARCHAR(36) NULL,
    details TEXT NULL,
    ip_address VARCHAR(45) NULL,
    timestamp TIMESTAMP(6) NOT NULL,
    
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE INDEX idx_audit_actor_id ON audit_logs(actor_id);
CREATE INDEX idx_audit_action ON audit_logs(action);
CREATE INDEX idx_audit_resource ON audit_logs(resource);
CREATE INDEX idx_audit_created_at ON audit_logs(created_at);

CREATE TABLE platform_configs (
    id VARCHAR(36) NOT NULL,
    version BIGINT NOT NULL DEFAULT 0,
    created_at TIMESTAMP(6) NOT NULL,
    updated_at TIMESTAMP(6) NOT NULL,
    created_by VARCHAR(100),
    updated_by VARCHAR(100),
    deleted BOOLEAN NOT NULL DEFAULT FALSE,
    deleted_at TIMESTAMP(6) NULL,
    deleted_by VARCHAR(100) NULL,
    
    config_key VARCHAR(100) NOT NULL,
    config_value TEXT NOT NULL,
    description VARCHAR(255) NULL,
    category VARCHAR(50) NULL,
    
    PRIMARY KEY (id),
    CONSTRAINT uk_config_key UNIQUE (config_key)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE INDEX idx_config_key ON platform_configs(config_key);
CREATE INDEX idx_config_category ON platform_configs(category);
