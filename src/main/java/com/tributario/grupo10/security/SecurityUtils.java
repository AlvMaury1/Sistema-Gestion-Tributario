package com.tributario.grupo10.security;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Optional;

public final class SecurityUtils {

    public static final String ROL_ADMINISTRADOR = "ADMINISTRADOR";
    public static final String ROL_FISCALIZADOR = "FISCALIZADOR";
    public static final String ROL_CONTRIBUYENTE = "CONTRIBUYENTE";

    private SecurityUtils() {}

    public static Optional<CustomUserDetails> getCurrentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) return Optional.empty();
        if (auth.getPrincipal() instanceof CustomUserDetails cud) {
            return Optional.of(cud);
        }
        return Optional.empty();
    }

    public static String getCurrentRol() {
        return getCurrentUser().map(CustomUserDetails::getRolCodigo).orElse(null);
    }

    public static boolean isContribuyente() {
        return ROL_CONTRIBUYENTE.equals(getCurrentRol());
    }

    public static boolean isAdministrador() {
        return ROL_ADMINISTRADOR.equals(getCurrentRol());
    }

    public static Long getCurrentContribuyenteId() {
        return getCurrentUser().map(CustomUserDetails::getContribuyenteId).orElse(null);
    }
}
