package com.tributario.grupo10.config;

import org.springframework.data.domain.AuditorAware;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component("auditorAware")
public class AuditProvider implements AuditorAware<Long> {

    private static final Long SYSTEM_USER_ID = 0L;

    @Override
    public Optional<Long> getCurrentAuditor() {
        return Optional.of(getCurrentAuditorId());
    }

    public static Long getCurrentAuditorId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || "anonymousUser".equals(auth.getPrincipal())) {
            return SYSTEM_USER_ID;
        }
        Object principal = auth.getPrincipal();
        if (principal instanceof AuditablePrincipal ap) {
            return ap.getUsuarioId();
        }
        return SYSTEM_USER_ID;
    }

    public interface AuditablePrincipal {
        Long getUsuarioId();
    }
}
