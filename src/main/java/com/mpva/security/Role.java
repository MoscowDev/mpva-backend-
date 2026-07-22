package com.mpva.security;

import java.util.Set;

public enum Role {

    PROPERTY_OWNER(Set.of(
            Permission.PROPERTY_CREATE,
            Permission.PROPERTY_READ,
            Permission.PROPERTY_UPDATE,
            Permission.PROPERTY_DOCUMENTS_UPLOAD,
            Permission.VERIFICATION_REQUEST,
            Permission.TRUST_SCORE_VIEW,
            Permission.INSURANCE_QUOTE,
            Permission.INSURANCE_PURCHASE,
            Permission.CLAIM_SUBMIT,
            Permission.PAYMENT_VIEW,
            Permission.PAYMENT_PROCESS,
            Permission.REPORT_VIEW,
            Permission.REPORT_DOWNLOAD,
            Permission.USER_READ
    )),

    VERIFICATION_OFFICER(Set.of(
            Permission.PROPERTY_READ,
            Permission.VERIFICATION_ASSIGN,
            Permission.VERIFICATION_REVIEW,
            Permission.VERIFICATION_APPROVE,
            Permission.VERIFICATION_REJECT,
            Permission.SURVEY_CONDUCT,
            Permission.TRUST_SCORE_VIEW,
            Permission.REPORT_VIEW,
            Permission.USER_READ
    )),

    LEGAL_OFFICER(Set.of(
            Permission.PROPERTY_READ,
            Permission.VERIFICATION_REVIEW,
            Permission.LEGAL_REVIEW,
            Permission.LEGAL_APPROVE,
            Permission.TRUST_SCORE_VIEW,
            Permission.REPORT_VIEW,
            Permission.USER_READ
    )),

    REGISTRY_OFFICER(Set.of(
            Permission.PROPERTY_READ,
            Permission.REGISTRY_CHECK,
            Permission.REGISTRY_VERIFY,
            Permission.TRUST_SCORE_VIEW,
            Permission.REPORT_VIEW,
            Permission.USER_READ
    )),

    INSURANCE_OFFICER(Set.of(
            Permission.PROPERTY_READ,
            Permission.INSURANCE_QUOTE,
            Permission.INSURANCE_MANAGE,
            Permission.INSURANCE_CERTIFICATES,
            Permission.TRUST_SCORE_VIEW,
            Permission.CLAIM_REVIEW,
            Permission.CLAIM_APPROVE,
            Permission.CLAIM_REJECT,
            Permission.REPORT_VIEW,
            Permission.USER_READ
    )),

    SUPERVISOR(Set.of(
            Permission.PROPERTY_READ,
            Permission.VERIFICATION_ASSIGN,
            Permission.VERIFICATION_REVIEW,
            Permission.VERIFICATION_APPROVE,
            Permission.VERIFICATION_REJECT,
            Permission.VERIFICATION_ESCALATE,
            Permission.SURVEY_REVIEW,
            Permission.SURVEY_APPROVE,
            Permission.LEGAL_REVIEW,
            Permission.LEGAL_APPROVE,
            Permission.REGISTRY_CHECK,
            Permission.TRUST_SCORE_VIEW,
            Permission.TRUST_SCORE_CONFIGURE,
            Permission.REPORT_VIEW,
            Permission.REPORT_GENERATE,
            Permission.USER_READ
    )),

    ADMINISTRATOR(Set.of(Permission.values()));

    private final Set<Permission> permissions;

    Role(Set<Permission> permissions) {
        this.permissions = permissions;
    }

    public Set<Permission> getPermissions() {
        return permissions;
    }

    public String toAuthority() {
        return "ROLE_" + this.name();
    }
}
