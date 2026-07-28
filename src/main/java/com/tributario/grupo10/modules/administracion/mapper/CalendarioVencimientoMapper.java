package com.tributario.grupo10.modules.administracion.mapper;

import com.tributario.grupo10.modules.administracion.dto.response.CalendarioVencimientoResponse;
import com.tributario.grupo10.modules.administracion.entity.CalendarioVencimiento;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface CalendarioVencimientoMapper {

    @Mapping(target = "impuestoId", source = "impuesto.id")
    @Mapping(target = "impuestoCodigo", source = "impuesto.codigo")
    CalendarioVencimientoResponse toResponse(CalendarioVencimiento calendario);

    List<CalendarioVencimientoResponse> toResponseList(List<CalendarioVencimiento> calendarios);
}
