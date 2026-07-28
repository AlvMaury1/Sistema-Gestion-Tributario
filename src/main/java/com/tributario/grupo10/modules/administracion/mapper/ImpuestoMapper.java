package com.tributario.grupo10.modules.administracion.mapper;

import com.tributario.grupo10.modules.administracion.dto.response.ImpuestoResponse;
import com.tributario.grupo10.modules.administracion.entity.Impuesto;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface ImpuestoMapper {

    ImpuestoResponse toResponse(Impuesto impuesto);

    List<ImpuestoResponse> toResponseList(List<Impuesto> impuestos);
}
