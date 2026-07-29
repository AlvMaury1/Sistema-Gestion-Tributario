package com.tributario.grupo10.modules.facturacion.dto.response;

public record PuntoVentaResponse(
    Long id,
    Long contribuyenteId,
    Short numero,
    String nombre,
    String direccion
) {}
