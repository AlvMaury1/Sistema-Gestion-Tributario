package com.tributario.grupo10.modules.administracion.service;

import com.tributario.grupo10.modules.administracion.dto.request.CrearAlicuotaRequest;
import com.tributario.grupo10.modules.administracion.dto.response.AlicuotaResponse;
import com.tributario.grupo10.modules.administracion.entity.Alicuota;
import com.tributario.grupo10.modules.administracion.entity.Impuesto;
import com.tributario.grupo10.modules.administracion.mapper.AlicuotaMapper;
import com.tributario.grupo10.modules.administracion.repository.AlicuotaRepository;
import com.tributario.grupo10.shared.exception.ConflictoRecursoException;
import com.tributario.grupo10.shared.exception.RecursoNoEncontradoException;
import com.tributario.grupo10.shared.exception.ReglaNegocioException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AlicuotaService {

    private final AlicuotaRepository alicuotaRepository;
    private final ImpuestoService impuestoService;
    private final AlicuotaMapper alicuotaMapper;

    @Transactional
    public AlicuotaResponse crear(CrearAlicuotaRequest request) {
        if (request.fechaFin() != null && request.fechaFin().isBefore(request.fechaInicio())) {
            throw new ReglaNegocioException("fechaFin no puede ser anterior a fechaInicio");
        }

        Impuesto imp = impuestoService.obtenerEntidad(request.impuestoId());

        List<Alicuota> solapadas = alicuotaRepository.findSolapadas(
            request.impuestoId(), request.fechaInicio(), request.fechaFin(), null
        );
        if (!solapadas.isEmpty()) {
            throw new ConflictoRecursoException(
                "La vigencia de la alicuota se solapa con otra existente"
            ).con("impuestoId", request.impuestoId())
             .con("alicuotasSolapadas", solapadas.stream().map(Alicuota::getId).toList());
        }

        Alicuota alicuota = new Alicuota();
        alicuota.setImpuesto(imp);
        alicuota.setPorcentaje(request.porcentaje());
        alicuota.setFechaInicio(request.fechaInicio());
        alicuota.setFechaFin(request.fechaFin());

        return alicuotaMapper.toResponse(alicuotaRepository.save(alicuota));
    }

    @Transactional(readOnly = true)
    public List<AlicuotaResponse> listarPorImpuesto(Long impuestoId) {
        return alicuotaMapper.toResponseList(
            alicuotaRepository.findByImpuestoIdOrderByFechaInicioDesc(impuestoId)
        );
    }

    @Transactional(readOnly = true)
    public AlicuotaResponse obtenerVigente(Long impuestoId, LocalDate fecha) {
        Alicuota alicuota = alicuotaRepository.findVigenteEnFecha(impuestoId, fecha)
            .orElseThrow(() -> RecursoNoEncontradoException.de(
                "Alicuota vigente para impuesto " + impuestoId, fecha
            ));
        return alicuotaMapper.toResponse(alicuota);
    }
}
