package com.tributario.grupo10.modules.administracion.service;

import com.tributario.grupo10.modules.administracion.dto.request.CalendarioVencimientoRequest;
import com.tributario.grupo10.modules.administracion.dto.request.CargaCalendarioMasivaRequest;
import com.tributario.grupo10.modules.administracion.dto.response.CalendarioVencimientoResponse;
import com.tributario.grupo10.modules.administracion.entity.CalendarioVencimiento;
import com.tributario.grupo10.modules.administracion.entity.Impuesto;
import com.tributario.grupo10.modules.administracion.mapper.CalendarioVencimientoMapper;
import com.tributario.grupo10.modules.administracion.repository.CalendarioVencimientoRepository;
import com.tributario.grupo10.shared.exception.ConflictoRecursoException;
import com.tributario.grupo10.shared.exception.ParametroNoConfiguradoException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CalendarioVencimientoService {

    private final CalendarioVencimientoRepository calendarioRepository;
    private final ImpuestoService impuestoService;
    private final CalendarioVencimientoMapper calendarioMapper;

    @Transactional
    public CalendarioVencimientoResponse cargar(CalendarioVencimientoRequest request) {
        return calendarioMapper.toResponse(persistir(request));
    }

    @Transactional
    public List<CalendarioVencimientoResponse> cargarMasivo(CargaCalendarioMasivaRequest request) {
        return request.items().stream()
            .map(this::persistir)
            .map(calendarioMapper::toResponse)
            .toList();
    }

    @Transactional(readOnly = true)
    public List<CalendarioVencimientoResponse> listarPorImpuestoYAnio(Long impuestoId, Short anio) {
        return calendarioMapper.toResponseList(
            calendarioRepository.findByImpuestoIdAndAnioOrderByNumeroPeriodoAscDigitoNitAsc(impuestoId, anio)
        );
    }

    @Transactional(readOnly = true)
    public LocalDate resolverFechaCalendario(Long impuestoId, Short anio, Short numeroPeriodo, Short digitoNit) {
        return calendarioRepository
            .findByImpuestoIdAndAnioAndNumeroPeriodoAndDigitoNit(impuestoId, anio, numeroPeriodo, digitoNit)
            .map(CalendarioVencimiento::getFechaVencimiento)
            .orElseThrow(() -> new ParametroNoConfiguradoException(
                "Calendario no configurado para impuesto %d anio %d periodo %d digito %d"
                    .formatted(impuestoId, anio, numeroPeriodo, digitoNit)
            ));
    }

    private CalendarioVencimiento persistir(CalendarioVencimientoRequest request) {
        Impuesto imp = impuestoService.obtenerEntidad(request.impuestoId());

        calendarioRepository.findByImpuestoIdAndAnioAndNumeroPeriodoAndDigitoNit(
            request.impuestoId(), request.anio(), request.numeroPeriodo(), request.digitoNit()
        ).ifPresent(existente -> {
            throw new ConflictoRecursoException(
                "Ya existe calendario para esa combinacion impuesto/anio/periodo/digito"
            ).con("existenteId", existente.getId());
        });

        CalendarioVencimiento cal = new CalendarioVencimiento();
        cal.setImpuesto(imp);
        cal.setAnio(request.anio());
        cal.setNumeroPeriodo(request.numeroPeriodo());
        cal.setDigitoNit(request.digitoNit());
        cal.setFechaVencimiento(request.fechaVencimiento());
        return calendarioRepository.save(cal);
    }
}
