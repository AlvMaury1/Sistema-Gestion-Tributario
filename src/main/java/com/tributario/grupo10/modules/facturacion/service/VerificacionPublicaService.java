package com.tributario.grupo10.modules.facturacion.service;

import com.tributario.grupo10.modules.facturacion.dto.response.VerificacionFacturaPublicaResponse;
import com.tributario.grupo10.modules.facturacion.entity.Factura;
import com.tributario.grupo10.modules.facturacion.mapper.FacturaMapper;
import com.tributario.grupo10.modules.facturacion.repository.FacturaRepository;
import com.tributario.grupo10.shared.exception.RecursoNoEncontradoException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class VerificacionPublicaService {

    private final FacturaRepository facturaRepository;
    private final FacturaMapper facturaMapper;

    @Transactional(readOnly = true)
    public VerificacionFacturaPublicaResponse verificarPorCuf(String cuf) {
        Factura factura = facturaRepository.findByCuf(cuf)
            .orElseThrow(() -> RecursoNoEncontradoException.de("Factura con CUF", cuf));
        return facturaMapper.toVerificacionPublica(factura);
    }
}
