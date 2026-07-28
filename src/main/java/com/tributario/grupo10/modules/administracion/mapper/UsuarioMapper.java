package com.tributario.grupo10.modules.administracion.mapper;

import com.tributario.grupo10.modules.administracion.dto.response.UsuarioResponse;
import com.tributario.grupo10.modules.administracion.entity.Usuario;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface UsuarioMapper {

    @Mapping(target = "rolCodigo", source = "rol.codigo")
    @Mapping(target = "rolDescripcion", source = "rol.descripcion")
    @Mapping(target = "contribuyenteId", source = "contribuyente.id")
    UsuarioResponse toResponse(Usuario usuario);

    List<UsuarioResponse> toResponseList(List<Usuario> usuarios);
}
