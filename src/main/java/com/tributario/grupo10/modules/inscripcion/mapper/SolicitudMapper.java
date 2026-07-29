package com.tributario.grupo10.modules.inscripcion.mapper;

import com.tributario.grupo10.modules.inscripcion.dto.response.SolicitudActividadResponse;
import com.tributario.grupo10.modules.inscripcion.dto.response.SolicitudDocumentoResponse;
import com.tributario.grupo10.modules.inscripcion.dto.response.SolicitudResponse;
import com.tributario.grupo10.modules.inscripcion.dto.response.SolicitudSummary;
import com.tributario.grupo10.modules.inscripcion.entity.SolicitudActividad;
import com.tributario.grupo10.modules.inscripcion.entity.SolicitudDocumento;
import com.tributario.grupo10.modules.inscripcion.entity.SolicitudInscripcion;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface SolicitudMapper {

    default SolicitudResponse toResponse(SolicitudInscripcion s) {
        if (s == null) return null;
        return new SolicitudResponse(
            s.getId(),
            s.getNumeroTramite(),
            s.getNitSolicitado(),
            s.getTipoPersona(),
            s.getTipoDocumento(),
            s.getNumeroDocumento(),
            s.getComplementoCi(),
            s.getDenominacion(),
            s.getRazonSocial(),
            s.getNombres(),
            s.getApellidoPaterno(),
            s.getApellidoMaterno(),
            s.getDomicilioFiscal(),
            s.getEmail(),
            s.getTelefono(),
            s.getRegimen() != null ? s.getRegimen().getId() : null,
            s.getRegimen() != null ? s.getRegimen().getCodigo() : null,
            s.getRegimen() != null ? s.getRegimen().getNombre() : null,
            s.getCategoria() != null ? s.getCategoria().getId() : null,
            s.getCategoria() != null ? s.getCategoria().getCodigo() : null,
            s.getCategoria() != null ? s.getCategoria().getNombre() : null,
            s.getCierreGestion(),
            s.getGerenciaDistrital(),
            s.getFechaInicioActividades(),
            s.getEstado(),
            s.getObservaciones(),
            s.getFechaEnvio(),
            s.getFechaResolucion(),
            s.getResueltoPor() != null ? s.getResueltoPor().getId() : null,
            s.getResueltoPor() != null ? s.getResueltoPor().getUsername() : null,
            s.getContribuyenteGenerado() != null ? s.getContribuyenteGenerado().getId() : null,
            s.getUsuarioGenerado() != null ? s.getUsuarioGenerado().getId() : null,
            toActividadResponseList(s.getActividades()),
            toDocumentoResponseList(s.getDocumentos())
        );
    }

    default SolicitudSummary toSummary(SolicitudInscripcion s) {
        if (s == null) return null;
        return new SolicitudSummary(
            s.getId(),
            s.getNumeroTramite(),
            s.getNitSolicitado(),
            s.getTipoPersona(),
            s.getTipoDocumento(),
            s.getNumeroDocumento(),
            s.getDenominacion(),
            s.getRegimen() != null ? s.getRegimen().getCodigo() : null,
            s.getEstado(),
            s.getFechaEnvio(),
            s.getFechaResolucion()
        );
    }

    default SolicitudActividadResponse toActividadResponse(SolicitudActividad a) {
        if (a == null) return null;
        return new SolicitudActividadResponse(
            a.getId(),
            a.getActividad() != null ? a.getActividad().getId() : null,
            a.getActividad() != null ? a.getActividad().getCodigo() : null,
            a.getActividad() != null ? a.getActividad().getDescripcion() : null,
            a.isEsPrincipal()
        );
    }

    default SolicitudDocumentoResponse toDocumentoResponse(SolicitudDocumento d) {
        if (d == null) return null;
        return new SolicitudDocumentoResponse(
            d.getId(),
            d.getTipo(),
            d.getNombreArchivo(),
            d.getFechaCarga()
        );
    }

    default List<SolicitudActividadResponse> toActividadResponseList(List<SolicitudActividad> list) {
        if (list == null) return List.of();
        return list.stream().map(this::toActividadResponse).toList();
    }

    default List<SolicitudDocumentoResponse> toDocumentoResponseList(List<SolicitudDocumento> list) {
        if (list == null) return List.of();
        return list.stream().map(this::toDocumentoResponse).toList();
    }
}
