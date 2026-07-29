package com.tributario.grupo10.modules.declaracion.mapper;

import com.tributario.grupo10.modules.declaracion.dto.response.DeclaracionResponse;
import com.tributario.grupo10.modules.declaracion.dto.response.DeclaracionResumenResponse;
import com.tributario.grupo10.modules.declaracion.entity.Declaracion;
import com.tributario.grupo10.modules.declaracion.entity.DeclaracionDetalleCompra;
import com.tributario.grupo10.modules.declaracion.entity.DeclaracionDetalleVenta;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface DeclaracionMapper {

    default DeclaracionResponse toResponse(Declaracion d,
                                           List<DeclaracionDetalleVenta> ventas,
                                           List<DeclaracionDetalleCompra> compras) {
        if (d == null) return null;
        return new DeclaracionResponse(
            d.getId(),
            d.getContribuyente() != null ? d.getContribuyente().getId() : null,
            d.getContribuyente() != null ? d.getContribuyente().getNit() : null,
            d.getImpuesto() != null ? d.getImpuesto().getId() : null,
            d.getImpuesto() != null ? d.getImpuesto().getCodigo() : null,
            d.getTipo(),
            d.getFormulario(),
            d.getPeriodoObligacion() != null ? d.getPeriodoObligacion().getId() : null,
            d.getAnio(),
            d.getNumeroPeriodo(),
            d.getNumeroOrden(),
            d.getTotalVentasGravadas(),
            d.getTotalVentasExentas(),
            d.getTotalComprasGravadas(),
            d.getDebitoFiscal(),
            d.getCreditoFiscal(),
            d.getSaldoAFavorAnterior(),
            d.getImpuestoDeterminado(),
            d.getSaldoAFavorPeriodo(),
            d.getIueCompensable(),
            d.getIngresosBrutos(),
            d.getCostosGastosDeducibles(),
            d.getUtilidadContable(),
            d.getAjustesGastosNoDeducibles(),
            d.getAjustesIngresosNoGravados(),
            d.getUtilidadNetaImponible(),
            d.getPerdidasCompensables(),
            d.getBaseImponible(),
            d.getAlicuotaAplicada(),
            d.getEstado(),
            d.getFechaPresentacion(),
            d.getDeclaracionRectifica() != null ? d.getDeclaracionRectifica().getId() : null,
            ventas == null ? List.of() : ventas.stream().map(v -> v.getFactura().getId()).toList(),
            compras == null ? List.of() : compras.stream().map(c -> c.getCompraFactura().getId()).toList()
        );
    }

    default DeclaracionResumenResponse toResumen(Declaracion d) {
        if (d == null) return null;
        return new DeclaracionResumenResponse(
            d.getId(),
            d.getNumeroOrden(),
            d.getTipo(),
            d.getFormulario(),
            d.getAnio(),
            d.getNumeroPeriodo(),
            d.getImpuestoDeterminado(),
            d.getEstado(),
            d.getFechaPresentacion()
        );
    }
}
