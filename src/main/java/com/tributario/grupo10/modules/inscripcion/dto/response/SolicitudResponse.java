package com.tributario.grupo10.modules.inscripcion.dto.response;

import com.tributario.grupo10.modules.inscripcion.entity.EstadoSolicitud;
import com.tributario.grupo10.shared.enums.CierreGestion;
import com.tributario.grupo10.shared.enums.GerenciaDistrital;
import com.tributario.grupo10.shared.enums.TipoDocumento;
import com.tributario.grupo10.shared.enums.TipoPersona;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public record SolicitudResponse(
    Long id,
    String numeroTramite,
    String nitSolicitado,
    TipoPersona tipoPersona,
    TipoDocumento tipoDocumento,
    String numeroDocumento,
    String complementoCi,
    String denominacion,
    String razonSocial,
    String nombres,
    String apellidoPaterno,
    String apellidoMaterno,
    String domicilioFiscal,
    String email,
    String telefono,
    Long regimenId,
    String regimenCodigo,
    String regimenNombre,
    Long categoriaId,
    String categoriaCodigo,
    String categoriaNombre,
    CierreGestion cierreGestion,
    GerenciaDistrital gerenciaDistrital,
    LocalDate fechaInicioActividades,
    EstadoSolicitud estado,
    String observaciones,
    LocalDateTime fechaEnvio,
    LocalDateTime fechaResolucion,
    Long resueltoPorUsuarioId,
    String resueltoPorUsername,
    Long contribuyenteGeneradoId,
    Long usuarioGeneradoId,
    List<SolicitudActividadResponse> actividades,
    List<SolicitudDocumentoResponse> documentos
) {}
