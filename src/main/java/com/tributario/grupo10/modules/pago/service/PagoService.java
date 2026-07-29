package com.tributario.grupo10.modules.pago.service;

import com.tributario.grupo10.modules.administracion.entity.Usuario;
import com.tributario.grupo10.modules.administracion.repository.UsuarioRepository;
import com.tributario.grupo10.modules.pago.dto.request.PagoRequest;
import com.tributario.grupo10.modules.pago.dto.response.PagoResponse;
import com.tributario.grupo10.modules.pago.entity.BoletaPago;
import com.tributario.grupo10.modules.pago.entity.EstadoBoleta;
import com.tributario.grupo10.modules.pago.entity.Pago;
import com.tributario.grupo10.modules.pago.mapper.BoletaPagoMapper;
import com.tributario.grupo10.modules.pago.repository.BoletaPagoRepository;
import com.tributario.grupo10.modules.pago.repository.PagoRepository;
import com.tributario.grupo10.modules.pago.util.DeudaTributaria;
import com.tributario.grupo10.modules.pago.util.DeudaTributariaCalculator;
import com.tributario.grupo10.security.SecurityUtils;
import com.tributario.grupo10.shared.audit.AccionAuditoria;
import com.tributario.grupo10.shared.audit.AuditoriaService;
import com.tributario.grupo10.shared.exception.AccesoDenegadoException;
import com.tributario.grupo10.shared.exception.ConflictoRecursoException;
import com.tributario.grupo10.shared.exception.RecursoNoEncontradoException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class PagoService {

    private final BoletaPagoRepository boletaPagoRepository;
    private final PagoRepository pagoRepository;
    private final UsuarioRepository usuarioRepository;
    private final BoletaPagoMapper boletaPagoMapper;
    private final UfvService ufvService;
    private final DeudaTributariaCalculator deudaCalculator;
    private final AuditoriaService auditoriaService;

    @Transactional
    public PagoResponse pagar(Long boletaId, PagoRequest req) {
        BoletaPago boleta = boletaPagoRepository.findById(boletaId)
            .orElseThrow(() -> RecursoNoEncontradoException.de("BoletaPago", boletaId));

        if (SecurityUtils.isContribuyente()) {
            Long propio = SecurityUtils.getCurrentContribuyenteId();
            if (propio == null || !propio.equals(boleta.getContribuyente().getId())) {
                throw new AccesoDenegadoException("No puede pagar boletas de otro contribuyente");
            }
        }

        if (boleta.getEstado() != EstadoBoleta.PENDIENTE && boleta.getEstado() != EstadoBoleta.VENCIDA) {
            throw new ConflictoRecursoException("La boleta no admite pago")
                .con("estadoActual", boleta.getEstado().name());
        }

        LocalDate hoy = LocalDate.now();
        if (boleta.getFechaVencimiento() != null && hoy.isAfter(boleta.getFechaVencimiento())) {
            DeudaTributaria recalculada = deudaCalculator.calcular(
                boleta.getImportePrincipal(),
                boleta.getFechaVencimiento(),
                hoy,
                ufvService
            );
            boleta.setImportePrincipal(recalculada.principal());
            boleta.setImporteIntereses(recalculada.intereses());
            boleta.setImporteMultas(recalculada.multa());
            boleta.setImporteTotal(recalculada.total());
            boleta.setUfvPago(recalculada.ufvPago());
            boleta.setDiasMora((short) Math.min(recalculada.diasMora(), Short.MAX_VALUE));
        } else {
            boleta.setUfvPago(ufvService.obtenerValor(hoy));
        }

        boleta.setEstado(EstadoBoleta.PAGADA);
        boletaPagoRepository.save(boleta);

        Pago pago = new Pago();
        pago.setBoleta(boleta);
        pago.setFechaPago(LocalDateTime.now());
        pago.setMetodoPago(req.metodoPago());
        pago.setReferencia(req.referencia());
        pago.setImporte(boleta.getImporteTotal());
        Long usuarioId = SecurityUtils.getCurrentUser().map(u -> u.getUsuarioId()).orElse(null);
        if (usuarioId != null && usuarioId > 0L) {
            Usuario u = usuarioRepository.findById(usuarioId).orElse(null);
            pago.setProcesadoPor(u);
        }
        Pago guardado = pagoRepository.save(pago);

        auditoriaService.registrar(AccionAuditoria.CAMBIO_ESTADO, "BoletaPago", boleta.getId(),
            "PAGADA metodo=%s importe=%s referencia=%s".formatted(
                req.metodoPago().name(), boleta.getImporteTotal(), req.referencia()));

        return boletaPagoMapper.toPagoResponse(guardado);
    }
}
