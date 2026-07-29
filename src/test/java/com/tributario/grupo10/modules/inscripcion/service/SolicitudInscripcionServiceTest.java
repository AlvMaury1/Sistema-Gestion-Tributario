package com.tributario.grupo10.modules.inscripcion.service;

import com.tributario.grupo10.modules.administracion.repository.UsuarioRepository;
import com.tributario.grupo10.modules.contribuyente.repository.ContribuyenteRepository;
import com.tributario.grupo10.modules.inscripcion.dto.request.SolicitudCreateRequest;
import com.tributario.grupo10.modules.inscripcion.dto.request.SolicitudDocumentoRequest;
import com.tributario.grupo10.modules.inscripcion.dto.request.SolicitudObservacionRequest;
import com.tributario.grupo10.modules.inscripcion.dto.request.SolicitudRechazoRequest;
import com.tributario.grupo10.modules.inscripcion.dto.response.SolicitudResponse;
import com.tributario.grupo10.modules.inscripcion.entity.EstadoSolicitud;
import com.tributario.grupo10.modules.inscripcion.entity.SolicitudInscripcion;
import com.tributario.grupo10.modules.inscripcion.mapper.SolicitudMapper;
import com.tributario.grupo10.modules.inscripcion.repository.SolicitudInscripcionRepository;
import com.tributario.grupo10.modules.inscripcion.util.NumeroTramiteGenerator;
import com.tributario.grupo10.shared.audit.AuditoriaService;
import com.tributario.grupo10.shared.enums.TipoDocumento;
import com.tributario.grupo10.shared.enums.TipoPersona;
import com.tributario.grupo10.shared.exception.ReglaNegocioException;
import com.tributario.grupo10.shared.exception.SolicitudEstadoInvalidoException;
import com.tributario.grupo10.shared.exception.SolicitudNoEncontradaException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SolicitudInscripcionServiceTest {

    @Mock private SolicitudInscripcionRepository solicitudRepository;
    @Mock private UsuarioRepository usuarioRepository;
    @Mock private ContribuyenteRepository contribuyenteRepository;
    @Mock private NumeroTramiteGenerator numeroTramiteGenerator;
    @Mock private AuditoriaService auditoriaService;

    private final SolicitudMapper solicitudMapper = new SolicitudMapper() {};

    private SolicitudInscripcionService buildService() {
        return new SolicitudInscripcionService(
            solicitudRepository, usuarioRepository, contribuyenteRepository,
            numeroTramiteGenerator, solicitudMapper, auditoriaService
        );
    }

    private SolicitudCreateRequest requestNatural(String nombres, String apellidoPaterno) {
        return new SolicitudCreateRequest(
            TipoPersona.NATURAL,
            TipoDocumento.CI, "8901234", "LP",
            null, nombres, apellidoPaterno, "Lopez",
            "Av. Buenos Aires 123",
            "juan@example.com", "70011122",
            LocalDate.of(2020, 1, 1),
            List.of(new SolicitudDocumentoRequest("CI", "ci-juan.pdf"))
        );
    }

    @Test
    void crearGeneraNumeroTramiteConFormatoEsperadoYQuedaPendienteSinNit() {
        SolicitudInscripcionService svc = buildService();
        when(numeroTramiteGenerator.siguiente()).thenReturn("SOL-2026-000001");
        when(solicitudRepository.save(any(SolicitudInscripcion.class))).thenAnswer(inv -> {
            SolicitudInscripcion s = inv.getArgument(0);
            s.setId(77L);
            return s;
        });

        SolicitudResponse resp = svc.crear(requestNatural("Juan", "Perez"));

        assertThat(resp.numeroTramite()).matches("SOL-\\d{4}-\\d{6}");
        assertThat(resp.numeroTramite()).isEqualTo("SOL-2026-000001");
        assertThat(resp.estado()).isEqualTo(EstadoSolicitud.PENDIENTE);
        assertThat(resp.denominacion()).isEqualTo("Juan Perez Lopez");
        assertThat(resp.nitSolicitado()).isNull();
        assertThat(resp.regimenId()).isNull();
        assertThat(resp.categoriaId()).isNull();
        assertThat(resp.cierreGestion()).isNull();
        assertThat(resp.gerenciaDistrital()).isNull();
        assertThat(resp.documentos()).hasSize(1);
    }

    @Test
    void crearJuridicaSinRazonSocialFallaConReglaNegocio() {
        SolicitudInscripcionService svc = buildService();

        SolicitudCreateRequest req = new SolicitudCreateRequest(
            TipoPersona.JURIDICA,
            TipoDocumento.CI, "1234567", null,
            null, null, null, null,
            "Dom", "empresa@example.com", null,
            LocalDate.of(2020, 1, 1),
            null
        );

        assertThatThrownBy(() -> svc.crear(req))
            .isInstanceOf(ReglaNegocioException.class)
            .hasMessageContaining("razon social");
    }

    @Test
    void consultarPorNumeroTramiteDevuelveLaSolicitud() {
        SolicitudInscripcionService svc = buildService();
        SolicitudInscripcion s = new SolicitudInscripcion();
        s.setId(10L);
        s.setNumeroTramite("SOL-2026-000010");
        s.setTipoPersona(TipoPersona.NATURAL);
        s.setDenominacion("Juan Perez");
        s.setDomicilioFiscal("Dom");
        s.setEmail("j@example.com");
        s.setFechaInicioActividades(LocalDate.of(2020, 1, 1));
        s.setEstado(EstadoSolicitud.PENDIENTE);
        when(solicitudRepository.findByNumeroTramite("SOL-2026-000010")).thenReturn(Optional.of(s));

        SolicitudResponse resp = svc.consultarPorNumeroTramite("SOL-2026-000010");

        assertThat(resp.id()).isEqualTo(10L);
        assertThat(resp.numeroTramite()).isEqualTo("SOL-2026-000010");
    }

    @Test
    void consultarPorNumeroTramiteInexistenteLanza404() {
        SolicitudInscripcionService svc = buildService();
        when(solicitudRepository.findByNumeroTramite("SOL-2026-999999")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> svc.consultarPorNumeroTramite("SOL-2026-999999"))
            .isInstanceOf(SolicitudNoEncontradaException.class);
    }

    @Test
    void observarCambiaEstadoYGuardaObservaciones() {
        SolicitudInscripcionService svc = buildService();
        SolicitudInscripcion s = new SolicitudInscripcion();
        s.setId(1L);
        s.setEstado(EstadoSolicitud.PENDIENTE);
        s.setTipoPersona(TipoPersona.NATURAL);
        s.setDenominacion("X");
        s.setDomicilioFiscal("D");
        s.setEmail("x@example.com");
        s.setFechaInicioActividades(LocalDate.of(2020, 1, 1));
        when(solicitudRepository.findById(1L)).thenReturn(Optional.of(s));
        when(solicitudRepository.save(any(SolicitudInscripcion.class))).thenAnswer(inv -> inv.getArgument(0));

        SolicitudResponse resp = svc.observar(1L, new SolicitudObservacionRequest("faltan docs"));

        assertThat(resp.estado()).isEqualTo(EstadoSolicitud.OBSERVADA);
        assertThat(resp.observaciones()).isEqualTo("faltan docs");
        assertThat(s.getFechaResolucion()).isNotNull();
    }

    @Test
    void observarSobreAprobadaLanzaEstadoInvalido() {
        SolicitudInscripcionService svc = buildService();
        SolicitudInscripcion s = new SolicitudInscripcion();
        s.setId(1L);
        s.setEstado(EstadoSolicitud.APROBADA);
        when(solicitudRepository.findById(1L)).thenReturn(Optional.of(s));

        assertThatThrownBy(() -> svc.observar(1L, new SolicitudObservacionRequest("faltan docs")))
            .isInstanceOf(SolicitudEstadoInvalidoException.class);
    }

    @Test
    void rechazarCambiaEstadoYGuardaMotivo() {
        SolicitudInscripcionService svc = buildService();
        SolicitudInscripcion s = new SolicitudInscripcion();
        s.setId(2L);
        s.setEstado(EstadoSolicitud.OBSERVADA);
        s.setTipoPersona(TipoPersona.NATURAL);
        s.setDenominacion("X");
        s.setDomicilioFiscal("D");
        s.setEmail("x@example.com");
        s.setFechaInicioActividades(LocalDate.of(2020, 1, 1));
        when(solicitudRepository.findById(2L)).thenReturn(Optional.of(s));
        when(solicitudRepository.save(any(SolicitudInscripcion.class))).thenAnswer(inv -> inv.getArgument(0));

        SolicitudResponse resp = svc.rechazar(2L, new SolicitudRechazoRequest("documentacion insuficiente"));

        assertThat(resp.estado()).isEqualTo(EstadoSolicitud.RECHAZADA);
        assertThat(resp.observaciones()).isEqualTo("documentacion insuficiente");
    }

    @Test
    void rechazarSobreYaResueltaLanzaEstadoInvalido() {
        SolicitudInscripcionService svc = buildService();
        SolicitudInscripcion s = new SolicitudInscripcion();
        s.setId(3L);
        s.setEstado(EstadoSolicitud.APROBADA);
        when(solicitudRepository.findById(3L)).thenReturn(Optional.of(s));

        assertThatThrownBy(() -> svc.rechazar(3L, new SolicitudRechazoRequest("motivo")))
            .isInstanceOf(SolicitudEstadoInvalidoException.class);
    }
}
