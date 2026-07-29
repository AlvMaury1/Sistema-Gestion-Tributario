package com.tributario.grupo10.modules.inscripcion.dto.response;

import java.util.List;

/**
 * Respuesta al aprobar una solicitud. Incluye las credenciales del contribuyente
 * generado en CLARO (segun decision: no hay envio por email). El admin debe
 * copiarlas y entregarlas por canal seguro al ciudadano.
 */
public record AprobacionResponse(
    Long solicitudId,
    String numeroTramite,
    Long contribuyenteId,
    String nit,
    String denominacion,
    Long usuarioId,
    String username,
    String passwordTemporal,
    List<Long> obligacionesGeneradasIds
) {}
