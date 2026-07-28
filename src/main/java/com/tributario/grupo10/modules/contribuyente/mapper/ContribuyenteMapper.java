package com.tributario.grupo10.modules.contribuyente.mapper;

import com.tributario.grupo10.modules.contribuyente.dto.response.ContribuyenteResponse;
import com.tributario.grupo10.modules.contribuyente.dto.response.ContribuyenteResumenResponse;
import com.tributario.grupo10.modules.contribuyente.dto.response.ObligacionResumenResponse;
import com.tributario.grupo10.modules.contribuyente.entity.Contribuyente;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface ContribuyenteMapper {

    @Mapping(target = "tipoContribuyenteCodigo",       source = "tipoContribuyente.codigo")
    @Mapping(target = "tipoContribuyenteNombre",       source = "tipoContribuyente.nombre")
    @Mapping(target = "actividadEconomicaId",          source = "actividadEconomica.id")
    @Mapping(target = "actividadEconomicaDescripcion", source = "actividadEconomica.descripcion")
    @Mapping(target = "regimenId",                     source = "regimen.id")
    @Mapping(target = "regimenCodigo",                 source = "regimen.codigo")
    @Mapping(target = "regimenNombre",                 source = "regimen.nombre")
    @Mapping(target = "categoriaId",                   source = "categoria.id")
    @Mapping(target = "categoriaCodigo",               source = "categoria.codigo")
    @Mapping(target = "categoriaNombre",               source = "categoria.nombre")
    @Mapping(target = "obligacionesVigentes",          ignore = true)
    ContribuyenteResponse toResponse(Contribuyente contribuyente);

    default ContribuyenteResponse toResponseConObligaciones(Contribuyente contribuyente,
                                                            List<ObligacionResumenResponse> obligaciones) {
        ContribuyenteResponse base = toResponse(contribuyente);
        return new ContribuyenteResponse(
            base.id(), base.nit(),
            base.tipoContribuyenteCodigo(), base.tipoContribuyenteNombre(),
            base.denominacion(), base.razonSocial(),
            base.nombres(), base.apellidoPaterno(), base.apellidoMaterno(),
            base.domicilioFiscal(),
            base.actividadEconomicaId(), base.actividadEconomicaDescripcion(),
            base.regimenId(), base.regimenCodigo(), base.regimenNombre(),
            base.categoriaId(), base.categoriaCodigo(), base.categoriaNombre(),
            base.email(), base.telefono(),
            base.fechaInicioActividades(),
            base.estado(), base.fechaEfectoEstado(),
            obligaciones
        );
    }

    @Mapping(target = "regimenCodigo",   source = "regimen.codigo")
    @Mapping(target = "categoriaCodigo", source = "categoria.codigo")
    ContribuyenteResumenResponse toResumen(Contribuyente contribuyente);
}
