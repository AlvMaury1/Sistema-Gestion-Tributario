package com.tributario.grupo10.modules.declaracion.service;

import com.tributario.grupo10.modules.contribuyente.entity.Contribuyente;
import com.tributario.grupo10.modules.contribuyente.entity.PeriodoObligacion;
import com.tributario.grupo10.modules.contribuyente.repository.ContribuyenteRepository;
import com.tributario.grupo10.modules.contribuyente.repository.PeriodoObligacionRepository;
import com.tributario.grupo10.security.SecurityUtils;
import com.tributario.grupo10.shared.exception.AccesoDenegadoException;
import com.tributario.grupo10.shared.exception.RecursoNoEncontradoException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DeclaracionAccessHelper {

    private final ContribuyenteRepository contribuyenteRepository;
    private final PeriodoObligacionRepository periodoObligacionRepository;

    public Contribuyente obtenerContribuyentePropio(Long contribuyenteId) {
        verificarPropiedad(contribuyenteId);
        return contribuyenteRepository.findById(contribuyenteId)
            .orElseThrow(() -> RecursoNoEncontradoException.de("Contribuyente", contribuyenteId));
    }

    public PeriodoObligacion obtenerPeriodo(Long periodoObligacionId) {
        return periodoObligacionRepository.findById(periodoObligacionId)
            .orElseThrow(() -> RecursoNoEncontradoException.de("PeriodoObligacion", periodoObligacionId));
    }

    public Long resolverContribuyenteId(Long solicitado) {
        if (SecurityUtils.isContribuyente()) {
            Long propio = SecurityUtils.getCurrentContribuyenteId();
            if (propio == null) {
                throw new AccesoDenegadoException("Usuario CONTRIBUYENTE sin contribuyente asociado");
            }
            return propio;
        }
        if (solicitado == null) {
            throw new AccesoDenegadoException("El administrador debe indicar contribuyenteId");
        }
        return solicitado;
    }

    public void verificarPropiedad(Long contribuyenteId) {
        if (SecurityUtils.isContribuyente()) {
            Long propio = SecurityUtils.getCurrentContribuyenteId();
            if (propio == null || !propio.equals(contribuyenteId)) {
                throw new AccesoDenegadoException("Acceso denegado al contribuyente indicado");
            }
        }
    }
}
