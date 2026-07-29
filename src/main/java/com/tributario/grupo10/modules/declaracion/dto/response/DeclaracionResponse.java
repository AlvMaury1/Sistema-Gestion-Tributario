package com.tributario.grupo10.modules.declaracion.dto.response;

import com.tributario.grupo10.modules.declaracion.entity.EstadoDeclaracion;
import com.tributario.grupo10.modules.declaracion.entity.TipoDeclaracion;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record DeclaracionResponse(
    Long id,
    Long contribuyenteId,
    String contribuyenteNit,
    Long impuestoId,
    String impuestoCodigo,
    TipoDeclaracion tipo,
    String formulario,
    Long periodoObligacionId,
    Short anio,
    Short numeroPeriodo,
    String numeroOrden,
    BigDecimal totalVentasGravadas,
    BigDecimal totalVentasExentas,
    BigDecimal totalComprasGravadas,
    BigDecimal debitoFiscal,
    BigDecimal creditoFiscal,
    BigDecimal saldoAFavorAnterior,
    BigDecimal impuestoDeterminado,
    BigDecimal saldoAFavorPeriodo,
    BigDecimal iueCompensable,
    BigDecimal ingresosBrutos,
    BigDecimal costosGastosDeducibles,
    BigDecimal utilidadContable,
    BigDecimal ajustesGastosNoDeducibles,
    BigDecimal ajustesIngresosNoGravados,
    BigDecimal utilidadNetaImponible,
    BigDecimal perdidasCompensables,
    BigDecimal baseImponible,
    BigDecimal alicuotaAplicada,
    EstadoDeclaracion estado,
    LocalDateTime fechaPresentacion,
    Long declaracionRectificaId,
    List<Long> facturasVenta,
    List<Long> facturasCompra
) {}
