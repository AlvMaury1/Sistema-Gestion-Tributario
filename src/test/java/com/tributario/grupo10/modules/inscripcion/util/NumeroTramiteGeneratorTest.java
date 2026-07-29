package com.tributario.grupo10.modules.inscripcion.util;

import com.tributario.grupo10.modules.inscripcion.entity.TramiteContador;
import com.tributario.grupo10.modules.inscripcion.repository.TramiteContadorRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class NumeroTramiteGeneratorTest {

    @Mock
    private TramiteContadorRepository contadorRepository;

    @InjectMocks
    private NumeroTramiteGenerator generator;

    @Test
    void formatoConAnioYSeisDigitos() {
        assertThat(NumeroTramiteGenerator.formatear(2026, 1L))
            .isEqualTo("SOL-2026-000001");
        assertThat(NumeroTramiteGenerator.formatear(2026, 123L))
            .isEqualTo("SOL-2026-000123");
        assertThat(NumeroTramiteGenerator.formatear(2027, 999999L))
            .isEqualTo("SOL-2027-999999");
    }

    @Test
    void generaCorrelativoPersistentePorAnio() {
        TramiteContador existente = new TramiteContador();
        existente.setAnio(2026);
        existente.setUltimoNumero(41L);

        when(contadorRepository.findByAnio(2026)).thenReturn(Optional.of(existente));
        when(contadorRepository.save(any(TramiteContador.class))).thenAnswer(inv -> inv.getArgument(0));

        String siguiente = generator.siguientePara(2026);

        assertThat(siguiente).isEqualTo("SOL-2026-000042");
        assertThat(existente.getUltimoNumero()).isEqualTo(42L);
    }

    @Test
    void creaContadorSiEsElPrimerTramiteDelAnio() {
        when(contadorRepository.findByAnio(2027)).thenReturn(Optional.empty());
        when(contadorRepository.save(any(TramiteContador.class))).thenAnswer(inv -> inv.getArgument(0));

        String siguiente = generator.siguientePara(2027);

        assertThat(siguiente).isEqualTo("SOL-2027-000001");
    }
}
