package com.tributario.grupo10.modules.contribuyente.dto.response;

import com.tributario.grupo10.modules.contribuyente.entity.EstadoContribuyente;

import java.time.LocalDate;
import java.util.List;

public record ContribuyenteResponse(
    Long id,
    String nit,
    String tipoContribuyenteCodigo,
    String tipoContribuyenteNombre,
    String denominacion,
    String razonSocial,
    String nombres,
    String apellidoPaterno,
    String apellidoMaterno,
    String domicilioFiscal,
    Long actividadEconomicaId,
    String actividadEconomicaDescripcion,
    Long regimenId,
    String regimenCodigo,
    String regimenNombre,
    Long categoriaId,
    String categoriaCodigo,
    String categoriaNombre,
    String email,
    String telefono,
    LocalDate fechaInicioActividades,
    EstadoContribuyente estado,
    LocalDate fechaEfectoEstado,
    List<ObligacionResumenResponse> obligacionesVigentes
) {}
