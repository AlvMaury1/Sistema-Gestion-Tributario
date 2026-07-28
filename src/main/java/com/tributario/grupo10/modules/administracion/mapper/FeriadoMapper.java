package com.tributario.grupo10.modules.administracion.mapper;

import com.tributario.grupo10.modules.administracion.dto.response.FeriadoResponse;
import com.tributario.grupo10.modules.administracion.entity.Feriado;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface FeriadoMapper {

    FeriadoResponse toResponse(Feriado feriado);

    List<FeriadoResponse> toResponseList(List<Feriado> feriados);
}
