package com.tributario.grupo10.shared.audit;

import com.tributario.grupo10.config.AuditProvider;
import com.tributario.grupo10.modules.administracion.entity.Usuario;
import com.tributario.grupo10.modules.administracion.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * Registro de bitacora. Se invoca desde los servicios de escritura dentro de la
 * misma transaccion (Propagation.MANDATORY) para cumplir la regla 7 de la
 * arquitectura. Sprint 2 solo cubre inscripcion; el resto se completa cuando
 * cada modulo pase por su HU de auditoria.
 */
@Service
@RequiredArgsConstructor
public class AuditoriaService {

    private final AuditoriaRepository auditoriaRepository;
    private final UsuarioRepository usuarioRepository;

    @Transactional(propagation = Propagation.MANDATORY)
    public void registrar(AccionAuditoria accion, String entidad, Object entidadId,
                          String valoresPrevios, String valoresNuevos) {
        Long usuarioId = AuditProvider.getCurrentAuditorId();
        Usuario usuario = null;
        String username = "sistema";
        if (usuarioId != null && usuarioId > 0L) {
            usuario = usuarioRepository.findById(usuarioId).orElse(null);
            if (usuario != null) {
                username = usuario.getUsername();
            }
        } else if (usuarioId != null && usuarioId == 0L) {
            username = "publico";
        }

        Auditoria a = new Auditoria();
        a.setUsuario(usuario);
        a.setUsername(username);
        a.setAccion(accion);
        a.setEntidad(entidad);
        a.setEntidadId(entidadId == null ? null : String.valueOf(entidadId));
        a.setValoresPrevios(valoresPrevios);
        a.setValoresNuevos(valoresNuevos);
        a.setFecha(LocalDateTime.now());
        auditoriaRepository.save(a);
    }

    @Transactional(propagation = Propagation.MANDATORY)
    public void registrar(AccionAuditoria accion, String entidad, Object entidadId, String detalle) {
        registrar(accion, entidad, entidadId, null, detalle);
    }
}
