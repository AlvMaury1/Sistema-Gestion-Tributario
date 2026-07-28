package com.tributario.grupo10.modules.administracion.mapper;

import com.tributario.grupo10.modules.administracion.dto.response.AlicuotaResponse;
import com.tributario.grupo10.modules.administracion.entity.Alicuota;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface AlicuotaMapper {

    @Mapping(target = "impuestoId", source = "impuesto.id")
    @Mapping(target = "impuestoCodigo", source = "impuesto.codigo")
    AlicuotaResponse toResponse(Alicuota alicuota);

    List<AlicuotaResponse> toResponseList(List<Alicuota> alicuotas);
}
