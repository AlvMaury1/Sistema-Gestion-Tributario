package com.tributario.grupo10.modules.facturacion.mapper;

import com.tributario.grupo10.modules.facturacion.dto.response.DetalleFacturaResponse;
import com.tributario.grupo10.modules.facturacion.dto.response.FacturaResponse;
import com.tributario.grupo10.modules.facturacion.dto.response.FacturaResumenResponse;
import com.tributario.grupo10.modules.facturacion.dto.response.PuntoVentaResponse;
import com.tributario.grupo10.modules.facturacion.dto.response.VerificacionFacturaPublicaResponse;
import com.tributario.grupo10.modules.facturacion.entity.DetalleFactura;
import com.tributario.grupo10.modules.facturacion.entity.Factura;
import com.tributario.grupo10.modules.facturacion.entity.PuntoVenta;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface FacturaMapper {

    default FacturaResponse toResponse(Factura f) {
        if (f == null) return null;
        return new FacturaResponse(
            f.getId(),
            f.getContribuyente() != null ? f.getContribuyente().getId() : null,
            f.getContribuyente() != null ? f.getContribuyente().getNit() : null,
            f.getContribuyente() != null ? f.getContribuyente().getDenominacion() : null,
            f.getPuntoVenta() != null ? f.getPuntoVenta().getId() : null,
            f.getPuntoVenta() != null ? f.getPuntoVenta().getNumero() : null,
            f.getTipo(),
            f.getNumero(),
            f.getFechaEmision(),
            f.getPeriodoAnio(),
            f.getPeriodoMes(),
            f.getReceptorNit(),
            f.getReceptorRazonSocial(),
            f.getReceptorDocumento(),
            f.getMoneda(),
            f.getTipoCambio(),
            f.getSubtotal(),
            f.getDescuento(),
            f.getImporteBaseIva(),
            f.getImporteExento(),
            f.getImporteIva(),
            f.getTotal(),
            f.getCuf(),
            f.getQrUrl(),
            f.getEstado(),
            f.getFechaAnulacion(),
            f.getMotivoAnulacion(),
            toDetalleResponseList(f.getDetalles())
        );
    }

    default FacturaResumenResponse toResumen(Factura f) {
        if (f == null) return null;
        return new FacturaResumenResponse(
            f.getId(),
            f.getNumero(),
            f.getFechaEmision(),
            f.getPeriodoAnio(),
            f.getPeriodoMes(),
            f.getReceptorNit(),
            f.getReceptorRazonSocial(),
            f.getTotal(),
            f.getImporteIva(),
            f.getCuf(),
            f.getEstado()
        );
    }

    default DetalleFacturaResponse toDetalleResponse(DetalleFactura d) {
        if (d == null) return null;
        return new DetalleFacturaResponse(
            d.getId(),
            d.getNumeroLinea(),
            d.getDescripcion(),
            d.getUnidadMedida(),
            d.getCantidad(),
            d.getPrecioUnitario(),
            d.getSubtotal(),
            d.getDescuento(),
            d.isExento()
        );
    }

    default List<DetalleFacturaResponse> toDetalleResponseList(List<DetalleFactura> list) {
        if (list == null) return List.of();
        return list.stream().map(this::toDetalleResponse).toList();
    }

    default PuntoVentaResponse toPuntoVentaResponse(PuntoVenta pv) {
        if (pv == null) return null;
        return new PuntoVentaResponse(
            pv.getId(),
            pv.getContribuyente() != null ? pv.getContribuyente().getId() : null,
            pv.getNumero(),
            pv.getNombre(),
            pv.getDireccion()
        );
    }

    default VerificacionFacturaPublicaResponse toVerificacionPublica(Factura f) {
        if (f == null) return null;
        return new VerificacionFacturaPublicaResponse(
            f.getCuf(),
            f.getNumero(),
            f.getFechaEmision(),
            f.getContribuyente() != null ? f.getContribuyente().getNit() : null,
            f.getContribuyente() != null ? f.getContribuyente().getDenominacion() : null,
            f.getReceptorNit(),
            f.getReceptorRazonSocial(),
            f.getSubtotal(),
            f.getImporteBaseIva(),
            f.getImporteIva(),
            f.getTotal(),
            f.getMoneda(),
            f.getEstado()
        );
    }
}
