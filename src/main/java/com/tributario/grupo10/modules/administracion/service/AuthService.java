package com.tributario.grupo10.modules.administracion.service;

import com.tributario.grupo10.modules.administracion.dto.auth.AuthResponse;
import com.tributario.grupo10.modules.administracion.dto.auth.LoginRequest;
import com.tributario.grupo10.modules.administracion.dto.auth.UsuarioAutenticadoResponse;
import com.tributario.grupo10.modules.administracion.entity.Usuario;
import com.tributario.grupo10.modules.administracion.repository.UsuarioRepository;
import com.tributario.grupo10.security.CustomUserDetails;
import com.tributario.grupo10.security.JwtService;
import com.tributario.grupo10.shared.exception.AccesoDenegadoException;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    @Value("${app.security.login.max-intentos}")
    private int maxIntentos;

    @Value("${app.security.login.bloqueo-minutos}")
    private int bloqueoMinutos;

    @Transactional
    public AuthResponse login(LoginRequest request) {
        Usuario usuario = usuarioRepository.findByUsername(request.username())
            .orElseThrow(() -> new BadCredentialsException("Credenciales invalidas"));

        if (!usuario.isActivo() || usuario.isDeleted()) {
            throw new AccesoDenegadoException("La cuenta esta inactiva");
        }

        if (estaBloqueado(usuario)) {
            throw new AccesoDenegadoException(
                "Cuenta bloqueada temporalmente. Reintente en unos minutos"
            );
        }

        if (!passwordEncoder.matches(request.password(), usuario.getPasswordHash())) {
            registrarIntentoFallido(usuario);
            throw new BadCredentialsException("Credenciales invalidas");
        }

        // login exitoso
        usuario.setIntentosFallidos((short) 0);
        usuario.setFechaBloqueo(null);
        usuario.setUltimaSesion(LocalDateTime.now());
        usuarioRepository.save(usuario);

        CustomUserDetails principal = new CustomUserDetails(usuario, false);
        String token = jwtService.emitir(principal);

        UsuarioAutenticadoResponse info = new UsuarioAutenticadoResponse(
            usuario.getId(),
            usuario.getUsername(),
            usuario.getNombreCompleto(),
            usuario.getEmail(),
            usuario.getRol().getCodigo(),
            usuario.getContribuyente() == null ? null : usuario.getContribuyente().getId()
        );

        return AuthResponse.de(token, jwtService.getExpirationMinutes(), info);
    }

    @Transactional(readOnly = true)
    public void logout() {
        // JWT stateless: el cliente descarta el token. Un TokenBlacklist es Sprint 2+.
    }

    private boolean estaBloqueado(Usuario usuario) {
        if (usuario.getFechaBloqueo() == null) {
            return false;
        }
        LocalDateTime desbloqueo = usuario.getFechaBloqueo().plus(Duration.ofMinutes(bloqueoMinutos));
        if (LocalDateTime.now().isAfter(desbloqueo)) {
            // libera el bloqueo automaticamente
            usuario.setIntentosFallidos((short) 0);
            usuario.setFechaBloqueo(null);
            return false;
        }
        return true;
    }

    private void registrarIntentoFallido(Usuario usuario) {
        int intentos = usuario.getIntentosFallidos() == null ? 0 : usuario.getIntentosFallidos();
        intentos++;
        usuario.setIntentosFallidos((short) intentos);
        if (intentos >= maxIntentos) {
            usuario.setFechaBloqueo(LocalDateTime.now());
        }
        usuarioRepository.save(usuario);
    }
}
