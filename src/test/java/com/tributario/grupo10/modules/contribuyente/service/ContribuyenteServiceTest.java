package com.tributario.grupo10.modules.contribuyente.service;

import com.tributario.grupo10.modules.administracion.repository.ActividadEconomicaRepository;
import com.tributario.grupo10.modules.administracion.repository.CategoriaContribuyenteRepository;
import com.tributario.grupo10.modules.administracion.repository.RegimenTributarioRepository;
import com.tributario.grupo10.modules.administracion.repository.TipoContribuyenteRepository;
import com.tributario.grupo10.modules.contribuyente.dto.request.CrearContribuyenteRequest;
import com.tributario.grupo10.modules.contribuyente.entity.Contribuyente;
import com.tributario.grupo10.modules.contribuyente.mapper.ContribuyenteMapper;
import com.tributario.grupo10.modules.contribuyente.mapper.ObligacionMapper;
import com.tributario.grupo10.modules.contribuyente.repository.ContribuyenteRepository;
import com.tributario.grupo10.modules.contribuyente.repository.ObligacionRepository;
import com.tributario.grupo10.modules.contribuyente.repository.PeriodoObligacionRepository;
import com.tributario.grupo10.shared.exception.ConflictoRecursoException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ContribuyenteServiceTest {

    @Mock private ContribuyenteRepository contribuyenteRepository;
    @Mock private TipoContribuyenteRepository tipoRepository;
    @Mock private ActividadEconomicaRepository actividadRepository;
    @Mock private RegimenTributarioRepository regimenRepository;
    @Mock private CategoriaContribuyenteRepository categoriaRepository;
    @Mock private ObligacionRepository obligacionRepository;
    @Mock private PeriodoObligacionRepository periodoRepository;
    @Mock private ContribuyenteMapper contribuyenteMapper;
    @Mock private ObligacionMapper obligacionMapper;

    @InjectMocks
    private ContribuyenteService contribuyenteService;

    @Test
    void nitDuplicadoDevuelveConflictoConDenominacionExistente() {
        Contribuyente existente = new Contribuyente();
        existente.setId(42L);
        existente.setNit("12345678");
        existente.setDenominacion("Empresa XYZ SRL");

        when(contribuyenteRepository.findByNit("12345678")).thenReturn(Optional.of(existente));

        CrearContribuyenteRequest req = new CrearContribuyenteRequest(
            "12345678", 1L, "Otra empresa", null, null, null,
            "Av. Siempre Viva 123", 1L, 1L, 1L,
            null, null, LocalDate.of(2020, 1, 1)
        );

        assertThatThrownBy(() -> contribuyenteService.crear(req))
            .isInstanceOf(ConflictoRecursoException.class)
            .satisfies(ex -> {
                ConflictoRecursoException c = (ConflictoRecursoException) ex;
                assertThat(c.getPropiedades())
                    .containsEntry("nit", "12345678")
                    .containsEntry("denominacionExistente", "Empresa XYZ SRL")
                    .containsEntry("contribuyenteId", 42L);
            });
    }
}
