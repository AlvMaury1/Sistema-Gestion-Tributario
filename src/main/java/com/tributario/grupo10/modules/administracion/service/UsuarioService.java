package com.tributario.grupo10.modules.administracion.service;

import com.tributario.grupo10.modules.administracion.dto.request.ActualizarUsuarioRequest;
import com.tributario.grupo10.modules.administracion.dto.request.CambiarPasswordRequest;
import com.tributario.grupo10.modules.administracion.dto.request.CrearUsuarioRequest;
import com.tributario.grupo10.modules.administracion.dto.response.UsuarioResponse;
import com.tributario.grupo10.modules.administracion.entity.Rol;
import com.tributario.grupo10.modules.administracion.entity.Usuario;
import com.tributario.grupo10.modules.administracion.mapper.UsuarioMapper;
import com.tributario.grupo10.modules.administracion.repository.RolRepository;
import com.tributario.grupo10.modules.administracion.repository.UsuarioRepository;
import com.tributario.grupo10.modules.contribuyente.entity.Contribuyente;
import com.tributario.grupo10.modules.contribuyente.repository.ContribuyenteRepository;
import com.tributario.grupo10.shared.dto.PageResponse;
import com.tributario.grupo10.shared.exception.ConflictoRecursoException;
import com.tributario.grupo10.shared.exception.RecursoNoEncontradoException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final RolRepository rolRepository;
    private final ContribuyenteRepository contribuyenteRepository;
    private final PasswordEncoder passwordEncoder;
    private final UsuarioMapper usuarioMapper;

    @Transactional
    public UsuarioResponse crear(CrearUsuarioRequest request) {
        if (usuarioRepository.existsByUsername(request.username())) {
            throw new ConflictoRecursoException("El username ya existe").con("username", request.username());
        }
        if (request.email() != null && usuarioRepository.existsByEmail(request.email())) {
            throw new ConflictoRecursoException("El email ya esta registrado").con("email", request.email());
        }

        Rol rol = rolRepository.findById(request.rolId())
            .orElseThrow(() -> RecursoNoEncontradoException.de("Rol", request.rolId()));

        Contribuyente contribuyente = null;
        if (request.contribuyenteId() != null) {
            contribuyente = contribuyenteRepository.findById(request.contribuyenteId())
                .orElseThrow(() -> RecursoNoEncontradoException.de("Contribuyente", request.contribuyenteId()));
            if (usuarioRepository.existsByContribuyenteIdAndDeletedFalse(request.contribuyenteId())) {
                throw new ConflictoRecursoException(
                    "El contribuyente ya tiene un usuario asociado"
                ).con("contribuyenteId", request.contribuyenteId());
            }
        }

        Usuario usuario = new Usuario();
        usuario.setUsername(request.username());
        usuario.setPasswordHash(passwordEncoder.encode(request.password()));
        usuario.setEmail(request.email());
        usuario.setNombreCompleto(request.nombreCompleto());
        usuario.setRol(rol);
        usuario.setContribuyente(contribuyente);
        usuario.setActivo(true);
        usuario.setIntentosFallidos((short) 0);

        return usuarioMapper.toResponse(usuarioRepository.save(usuario));
    }

    @Transactional
    public UsuarioResponse actualizar(Long id, ActualizarUsuarioRequest request) {
        Usuario usuario = obtenerEntidad(id);

        if (request.email() != null
            && !request.email().equalsIgnoreCase(usuario.getEmail())
            && usuarioRepository.existsByEmail(request.email())) {
            throw new ConflictoRecursoException("El email ya esta registrado").con("email", request.email());
        }

        Rol rol = rolRepository.findById(request.rolId())
            .orElseThrow(() -> RecursoNoEncontradoException.de("Rol", request.rolId()));

        usuario.setEmail(request.email());
        usuario.setNombreCompleto(request.nombreCompleto());
        usuario.setRol(rol);
        usuario.setActivo(request.activo());

        return usuarioMapper.toResponse(usuarioRepository.save(usuario));
    }

    @Transactional
    public void cambiarPassword(Long id, CambiarPasswordRequest request) {
        Usuario usuario = obtenerEntidad(id);
        usuario.setPasswordHash(passwordEncoder.encode(request.password()));
        usuario.setIntentosFallidos((short) 0);
        usuario.setFechaBloqueo(null);
        usuarioRepository.save(usuario);
    }

    @Transactional
    public void eliminar(Long id) {
        Usuario usuario = obtenerEntidad(id);
        usuario.setActivo(false);
        usuario.setDeleted(true);
        usuarioRepository.save(usuario);
    }

    @Transactional
    public UsuarioResponse cambiarEstado(Long id, boolean active) {
        Usuario usuario = obtenerEntidad(id);
        usuario.setActivo(active);
        if (active) {
            usuario.setIntentosFallidos((short) 0);
            usuario.setFechaBloqueo(null);
        }
        return usuarioMapper.toResponse(usuarioRepository.save(usuario));
    }

    @Transactional(readOnly = true)
    public UsuarioResponse obtener(Long id) {
        return usuarioMapper.toResponse(obtenerEntidad(id));
    }

    @Transactional(readOnly = true)
    public PageResponse<UsuarioResponse> listar(Pageable pageable) {
        Page<Usuario> page = usuarioRepository.findAll(pageable);
        return PageResponse.desde(page.map(usuarioMapper::toResponse));
    }

    private Usuario obtenerEntidad(Long id) {
        return usuarioRepository.findById(id)
            .orElseThrow(() -> RecursoNoEncontradoException.de("Usuario", id));
    }
}
