package com.mpva.security;

import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.security.authentication.event.*;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class SecurityAuditLogger {

    @EventListener
    public void onAuthenticationSuccess(AuthenticationSuccessEvent event) {
        Authentication auth = event.getAuthentication();
        log.info("[SECURITY] LOGIN SUCCESS | user={} | authorities={}",
                auth.getName(), auth.getAuthorities());
    }

    @EventListener
    public void onAuthenticationFailure(AbstractAuthenticationFailureEvent event) {
        log.warn("[SECURITY] LOGIN FAILURE | user={} | reason={}",
                event.getAuthentication().getName(),
                event.getException().getMessage());
    }

    @EventListener
    public void onLogout(LogoutSuccessEvent event) {
        log.info("[SECURITY] LOGOUT | user={}", event.getAuthentication().getName());
    }
}
