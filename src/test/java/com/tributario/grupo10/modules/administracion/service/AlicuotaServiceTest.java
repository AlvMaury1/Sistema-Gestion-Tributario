package com.tributario.grupo10.modules.administracion.service;

import com.tributario.grupo10.modules.administracion.dto.request.CrearAlicuotaRequest;
import com.tributario.grupo10.modules.administracion.entity.Alicuota;
import com.tributario.grupo10.modules.administracion.entity.Impuesto;
import com.tributario.grupo10.modules.administracion.mapper.AlicuotaMapper;
import com.tributario.grupo10.modules.administracion.repository.AlicuotaRepository;
import com.tributario.grupo10.shared.exception.ConflictoRecursoException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AlicuotaServiceTest {

    @Mock private AlicuotaRepository alicuotaRepository;
    @Mock private ImpuestoService impuestoService;
    @Mock private AlicuotaMapper alicuotaMapper;

    @InjectMocks
    private AlicuotaService alicuotaService;

    @Test
    void solapeDeVigenciasDevuelveConflicto() {
        Impuesto iva = new Impuesto();
        iva.setId(1L);
        iva.setCodigo("IVA");
        when(impuestoService.obtenerEntidad(1L)).thenReturn(iva);

        Alicuota existente = new Alicuota();
        existente.setId(99L);
        when(alicuotaRepository.findSolapadas(eq(1L), any(), any(), any()))
            .thenReturn(List.of(existente));

        CrearAlicuotaRequest req = new CrearAlicuotaRequest(
            1L, new BigDecimal("14.00"),
            LocalDate.of(2026, 1, 1),
            LocalDate.of(2026, 12, 31)
        );

        assertThatThrownBy(() -> alicuotaService.crear(req))
            .isInstanceOf(ConflictoRecursoException.class)
            .hasMessageContaining("se solapa");
    }
}
