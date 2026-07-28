package com.tributario.grupo10.modules.administracion.service;

import com.tributario.grupo10.modules.administracion.dto.request.CrearFeriadoRequest;
import com.tributario.grupo10.modules.administracion.dto.response.FeriadoResponse;
import com.tributario.grupo10.modules.administracion.entity.Feriado;
import com.tributario.grupo10.modules.administracion.mapper.FeriadoMapper;
import com.tributario.grupo10.modules.administracion.repository.FeriadoRepository;
import com.tributario.grupo10.shared.exception.ConflictoRecursoException;
import com.tributario.grupo10.shared.exception.RecursoNoEncontradoException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class FeriadoService {

    private final FeriadoRepository feriadoRepository;
    private final FeriadoMapper feriadoMapper;

    @Transactional
    public FeriadoResponse crear(CrearFeriadoRequest request) {
        if (feriadoRepository.existsByFechaAndAmbito(request.fecha(), request.ambito())) {
            throw new ConflictoRecursoException("Ya existe un feriado en esa fecha y ambito")
                .con("fecha", request.fecha())
                .con("ambito", request.ambito());
        }
        Feriado feriado = new Feriado();
        feriado.setFecha(request.fecha());
        feriado.setDescripcion(request.descripcion());
        feriado.setAmbito(request.ambito());
        return feriadoMapper.toResponse(feriadoRepository.save(feriado));
    }

    @Transactional
    public void eliminar(Long id) {
        Feriado feriado = feriadoRepository.findById(id)
            .orElseThrow(() -> RecursoNoEncontradoException.de("Feriado", id));
        feriadoRepository.delete(feriado);
    }

    @Transactional(readOnly = true)
    public List<FeriadoResponse> listarEnRango(LocalDate desde, LocalDate hasta) {
        return feriadoMapper.toResponseList(feriadoRepository.findByFechaBetweenOrderByFechaAsc(desde, hasta));
    }

    @Transactional(readOnly = true)
    public Set<LocalDate> obtenerFechasEnRango(LocalDate desde, LocalDate hasta) {
        return feriadoRepository.findByFechaBetweenOrderByFechaAsc(desde, hasta).stream()
            .map(Feriado::getFecha)
            .collect(Collectors.toSet());
    }
}
