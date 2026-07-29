package com.tributario.grupo10.security;

import com.tributario.grupo10.modules.administracion.entity.Usuario;
import com.tributario.grupo10.modules.administracion.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final UsuarioRepository usuarioRepository;

    @Value("${app.security.login.bloqueo-minutos}")
    private int bloqueoMinutos;

    @Override
    @Transactional(readOnly = true)
    public CustomUserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        Usuario usuario = usuarioRepository.findByUsername(username)
            .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado: " + username));
        // Fuerza inicializacion de proxies LAZY dentro de la transaccion
        usuario.getRol().getCodigo();
        if (usuario.getContribuyente() != null) {
            usuario.getContribuyente().getId();
        }
        return new CustomUserDetails(usuario, estaBloqueado(usuario));
    }

    private boolean estaBloqueado(Usuario usuario) {
        if (usuario.getFechaBloqueo() == null) {
            return false;
        }
        LocalDateTime desbloqueo = usuario.getFechaBloqueo().plus(Duration.ofMinutes(bloqueoMinutos));
        return LocalDateTime.now().isBefore(desbloqueo);
    }
}
