package com.mpva.security;

public enum Permission {

    // ── Identity ─────────────────────────────────────────────────────────────
    USER_READ,
    USER_WRITE,
    USER_DELETE,
    ROLE_MANAGE,

    // ── Property ──────────────────────────────────────────────────────────────
    PROPERTY_CREATE,
    PROPERTY_READ,
    PROPERTY_UPDATE,
    PROPERTY_DELETE,
    PROPERTY_DOCUMENTS_UPLOAD,

    // ── Verification ──────────────────────────────────────────────────────────
    VERIFICATION_REQUEST,
    VERIFICATION_ASSIGN,
    VERIFICATION_REVIEW,
    VERIFICATION_APPROVE,
    VERIFICATION_REJECT,
    VERIFICATION_ESCALATE,

    // ── Survey ────────────────────────────────────────────────────────────────
    SURVEY_CONDUCT,
    SURVEY_REVIEW,
    SURVEY_APPROVE,

    // ── Legal ─────────────────────────────────────────────────────────────────
    LEGAL_REVIEW,
    LEGAL_APPROVE,

    // ── Registry ──────────────────────────────────────────────────────────────
    REGISTRY_CHECK,
    REGISTRY_VERIFY,

    // ── Trust Score ───────────────────────────────────────────────────────────
    TRUST_SCORE_VIEW,
    TRUST_SCORE_CONFIGURE,

    // ── Insurance ─────────────────────────────────────────────────────────────
    INSURANCE_QUOTE,
    INSURANCE_PURCHASE,
    INSURANCE_MANAGE,
    INSURANCE_CERTIFICATES,

    // ── Claims ────────────────────────────────────────────────────────────────
    CLAIM_SUBMIT,
    CLAIM_REVIEW,
    CLAIM_APPROVE,
    CLAIM_REJECT,

    // ── Payments ──────────────────────────────────────────────────────────────
    PAYMENT_VIEW,
    PAYMENT_PROCESS,
    PAYMENT_REFUND,
    
    // ── Escrow ────────────────────────────────────────────────────────────────
    ESCROW_RELEASE,

    // ── Reports ───────────────────────────────────────────────────────────────
    REPORT_GENERATE,
    REPORT_VIEW,
    REPORT_DOWNLOAD,

    // ── Notifications ─────────────────────────────────────────────────────────
    NOTIFICATION_SEND,
    NOTIFICATION_MANAGE,

    // ── Administration ────────────────────────────────────────────────────────
    ADMIN_DASHBOARD,
    ADMIN_ANALYTICS,
    ADMIN_AUDIT_LOGS,
    ADMIN_PLATFORM_CONFIG,
    ADMIN_USER_MANAGEMENT,
    ADMIN_TRUST_SCORE_CONFIG;

    public String toAuthority() {
        return "PERMISSION_" + this.name();
    }
}
