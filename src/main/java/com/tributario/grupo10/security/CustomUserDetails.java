package com.tributario.grupo10.security;

import com.tributario.grupo10.config.AuditProvider;
import com.tributario.grupo10.modules.administracion.entity.Usuario;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

public class CustomUserDetails implements UserDetails, AuditProvider.AuditablePrincipal {

    private final Long usuarioId;
    private final String username;
    private final String passwordHash;
    private final String rolCodigo;
    private final Long contribuyenteId;
    private final boolean activo;
    private final boolean bloqueado;

    public CustomUserDetails(Usuario usuario, boolean bloqueado) {
        this.usuarioId = usuario.getId();
        this.username = usuario.getUsername();
        this.passwordHash = usuario.getPasswordHash();
        this.rolCodigo = usuario.getRol().getCodigo();
        this.contribuyenteId = usuario.getContribuyente() == null ? null : usuario.getContribuyente().getId();
        this.activo = usuario.isActivo() && !usuario.isDeleted();
        this.bloqueado = bloqueado;
    }

    @Override
    public Long getUsuarioId() {
        return usuarioId;
    }

    public String getRolCodigo() {
        return rolCodigo;
    }

    public Long getContribuyenteId() {
        return contribuyenteId;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + rolCodigo));
    }

    @Override
    public String getPassword() {
        return passwordHash;
    }

    @Override
    public String getUsername() {
        return username;
    }

    @Override
    public boolean isAccountNonLocked() {
        return !bloqueado;
    }

    @Override
    public boolean isEnabled() {
        return activo;
    }
}
