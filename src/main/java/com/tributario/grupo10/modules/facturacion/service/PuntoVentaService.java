package com.tributario.grupo10.modules.facturacion.service;

import com.tributario.grupo10.modules.contribuyente.entity.Contribuyente;
import com.tributario.grupo10.modules.contribuyente.repository.ContribuyenteRepository;
import com.tributario.grupo10.modules.facturacion.dto.request.CrearPuntoVentaRequest;
import com.tributario.grupo10.modules.facturacion.dto.response.PuntoVentaResponse;
import com.tributario.grupo10.modules.facturacion.entity.PuntoVenta;
import com.tributario.grupo10.modules.facturacion.mapper.FacturaMapper;
import com.tributario.grupo10.modules.facturacion.repository.PuntoVentaRepository;
import com.tributario.grupo10.security.SecurityUtils;
import com.tributario.grupo10.shared.audit.AccionAuditoria;
import com.tributario.grupo10.shared.audit.AuditoriaService;
import com.tributario.grupo10.shared.exception.AccesoDenegadoException;
import com.tributario.grupo10.shared.exception.ConflictoRecursoException;
import com.tributario.grupo10.shared.exception.RecursoNoEncontradoException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PuntoVentaService {

    private final PuntoVentaRepository puntoVentaRepository;
    private final ContribuyenteRepository contribuyenteRepository;
    private final FacturaMapper facturaMapper;
    private final AuditoriaService auditoriaService;

    @Transactional
    public PuntoVentaResponse crear(Long contribuyenteId, CrearPuntoVentaRequest req) {
        verificarPropiedad(contribuyenteId);
        Contribuyente c = contribuyenteRepository.findById(contribuyenteId)
            .orElseThrow(() -> RecursoNoEncontradoException.de("Contribuyente", contribuyenteId));
        puntoVentaRepository.findByContribuyenteIdAndNumero(contribuyenteId, req.numero())
            .ifPresent(pv -> {
                throw new ConflictoRecursoException("Ya existe un punto de venta con ese numero para el contribuyente")
                    .con("contribuyenteId", contribuyenteId)
                    .con("numero", req.numero());
            });
        PuntoVenta pv = new PuntoVenta();
        pv.setContribuyente(c);
        pv.setNumero(req.numero());
        pv.setNombre(req.nombre());
        pv.setDireccion(req.direccion());
        PuntoVenta guardado = puntoVentaRepository.save(pv);
        auditoriaService.registrar(AccionAuditoria.CREAR, "PuntoVenta", guardado.getId(),
            "Alta punto de venta %d para contribuyente %d".formatted(req.numero(), contribuyenteId));
        return facturaMapper.toPuntoVentaResponse(guardado);
    }

    @Transactional(readOnly = true)
    public List<PuntoVentaResponse> listar(Long contribuyenteId) {
        verificarPropiedad(contribuyenteId);
        return puntoVentaRepository.findByContribuyenteIdAndDeletedFalse(contribuyenteId).stream()
            .map(facturaMapper::toPuntoVentaResponse)
            .toList();
    }

    public PuntoVenta obtenerEntidadPropia(Long puntoVentaId, Long contribuyenteId) {
        PuntoVenta pv = puntoVentaRepository.findById(puntoVentaId)
            .orElseThrow(() -> RecursoNoEncontradoException.de("PuntoVenta", puntoVentaId));
        if (!pv.getContribuyente().getId().equals(contribuyenteId)) {
            throw new AccesoDenegadoException("El punto de venta no pertenece al contribuyente");
        }
        return pv;
    }

    private void verificarPropiedad(Long contribuyenteId) {
        if (SecurityUtils.isContribuyente()) {
            Long propio = SecurityUtils.getCurrentContribuyenteId();
            if (propio == null || !propio.equals(contribuyenteId)) {
                throw new AccesoDenegadoException("No puede operar puntos de venta de otro contribuyente");
            }
        }
    }
}
