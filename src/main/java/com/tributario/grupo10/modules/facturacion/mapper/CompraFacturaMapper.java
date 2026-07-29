package com.tributario.grupo10.modules.facturacion.mapper;

import com.tributario.grupo10.modules.facturacion.dto.response.CompraFacturaResponse;
import com.tributario.grupo10.modules.facturacion.entity.CompraFactura;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface CompraFacturaMapper {

    default CompraFacturaResponse toResponse(CompraFactura c) {
        if (c == null) return null;
        return new CompraFacturaResponse(
            c.getId(),
            c.getContribuyente() != null ? c.getContribuyente().getId() : null,
            c.getEmisorNit(),
            c.getEmisorRazonSocial(),
            c.getNumeroFactura(),
            c.getAutorizacionExterna(),
            c.getFechaEmision(),
            c.getPeriodoAnio(),
            c.getPeriodoMes(),
            c.getImporteTotal(),
            c.getImporteExento(),
            c.getImporteBaseIva(),
            c.getImporteIva(),
            c.getEstado()
        );
    }
}
