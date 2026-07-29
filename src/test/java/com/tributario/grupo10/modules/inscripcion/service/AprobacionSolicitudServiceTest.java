package com.tributario.grupo10.modules.inscripcion.service;

import com.tributario.grupo10.modules.administracion.entity.ActividadEconomica;
import com.tributario.grupo10.modules.administracion.entity.CategoriaContribuyente;
import com.tributario.grupo10.modules.administracion.entity.Impuesto;
import com.tributario.grupo10.modules.administracion.entity.PeriodicidadImpuesto;
import com.tributario.grupo10.modules.administracion.entity.RegimenTributario;
import com.tributario.grupo10.modules.administracion.entity.Rol;
import com.tributario.grupo10.modules.administracion.entity.TipoContribuyente;
import com.tributario.grupo10.modules.administracion.entity.Usuario;
import com.tributario.grupo10.modules.administracion.repository.ActividadEconomicaRepository;
import com.tributario.grupo10.modules.administracion.repository.CategoriaContribuyenteRepository;
import com.tributario.grupo10.modules.administracion.repository.ImpuestoRepository;
import com.tributario.grupo10.modules.administracion.repository.RegimenTributarioRepository;
import com.tributario.grupo10.modules.administracion.repository.RolRepository;
import com.tributario.grupo10.modules.administracion.repository.TipoContribuyenteRepository;
import com.tributario.grupo10.modules.administracion.repository.UsuarioRepository;
import com.tributario.grupo10.modules.contribuyente.entity.Contribuyente;
import com.tributario.grupo10.modules.contribuyente.entity.ContribuyenteActividad;
import com.tributario.grupo10.modules.contribuyente.entity.Obligacion;
import com.tributario.grupo10.modules.contribuyente.repository.ContribuyenteActividadRepository;
import com.tributario.grupo10.modules.contribuyente.repository.ContribuyenteRepository;
import com.tributario.grupo10.modules.contribuyente.repository.ObligacionRepository;
import com.tributario.grupo10.modules.contribuyente.service.PeriodoObligacionService;
import com.tributario.grupo10.modules.inscripcion.dto.request.SolicitudActividadRequest;
import com.tributario.grupo10.modules.inscripcion.dto.request.SolicitudAprobacionRequest;
import com.tributario.grupo10.modules.inscripcion.dto.response.AprobacionResponse;
import com.tributario.grupo10.modules.inscripcion.entity.EstadoSolicitud;
import com.tributario.grupo10.modules.inscripcion.entity.SolicitudInscripcion;
import com.tributario.grupo10.modules.inscripcion.repository.SolicitudInscripcionRepository;
import com.tributario.grupo10.modules.inscripcion.util.PasswordGenerator;
import com.tributario.grupo10.shared.audit.AuditoriaService;
import com.tributario.grupo10.shared.enums.CierreGestion;
import com.tributario.grupo10.shared.enums.GerenciaDistrital;
import com.tributario.grupo10.shared.enums.TipoPersona;
import com.tributario.grupo10.shared.exception.ConflictoRecursoException;
import com.tributario.grupo10.shared.exception.ReglaNegocioException;
import com.tributario.grupo10.shared.exception.SolicitudEstadoInvalidoException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AprobacionSolicitudServiceTest {

    @Mock private SolicitudInscripcionRepository solicitudRepository;
    @Mock private ContribuyenteRepository contribuyenteRepository;
    @Mock private ContribuyenteActividadRepository contribuyenteActividadRepository;
    @Mock private ObligacionRepository obligacionRepository;
    @Mock private UsuarioRepository usuarioRepository;
    @Mock private RolRepository rolRepository;
    @Mock private TipoContribuyenteRepository tipoContribuyenteRepository;
    @Mock private ImpuestoRepository impuestoRepository;
    @Mock private RegimenTributarioRepository regimenRepository;
    @Mock private CategoriaContribuyenteRepository categoriaRepository;
    @Mock private ActividadEconomicaRepository actividadRepository;
    @Mock private PeriodoObligacionService periodoObligacionService;
    @Mock private PasswordEncoder passwordEncoder;
    @Mock private PasswordGenerator passwordGenerator;
    @Mock private AuditoriaService auditoriaService;
    @Mock private SolicitudInscripcionService solicitudInscripcionService;

    @InjectMocks
    private AprobacionSolicitudService service;

    private SolicitudInscripcion solicitud;
    private RegimenTributario regimen;
    private CategoriaContribuyente categoria;
    private ActividadEconomica actividad;

    @BeforeEach
    void setUp() {
        regimen = new RegimenTributario();
        regimen.setId(1L); regimen.setCodigo("GENERAL"); regimen.setNombre("General"); regimen.setEspecial(false);

        categoria = new CategoriaContribuyente();
        categoria.setId(3L); categoria.setCodigo("RESTO"); categoria.setNombre("Resto");

        actividad = new ActividadEconomica();
        actividad.setId(9L); actividad.setCodigo("COMERCIO"); actividad.setDescripcion("Comercio"); actividad.setActivo(true);

        solicitud = new SolicitudInscripcion();
        solicitud.setId(77L);
        solicitud.setNumeroTramite("SOL-2026-000042");
        solicitud.setTipoPersona(TipoPersona.NATURAL);
        solicitud.setDenominacion("Juan Perez");
        solicitud.setNombres("Juan");
        solicitud.setApellidoPaterno("Perez");
        solicitud.setDomicilioFiscal("Av. Buenos Aires 123");
        solicitud.setEmail("juan@example.com");
        solicitud.setFechaInicioActividades(LocalDate.of(2020, 1, 1));
        solicitud.setEstado(EstadoSolicitud.PENDIENTE);
    }

    private SolicitudAprobacionRequest requestValido() {
        return new SolicitudAprobacionRequest(
            "12345678",
            1L,
            3L,
            CierreGestion.DICIEMBRE,
            GerenciaDistrital.LA_PAZ,
            List.of(new SolicitudActividadRequest(9L, true)),
            null,
            null
        );
    }

    @Test
    void aprobarCaminoFelizGeneraContribuyenteUsuarioObligacionesYActividades() {
        when(solicitudInscripcionService.obtenerEntidad(77L)).thenReturn(solicitud);
        when(contribuyenteRepository.findByNit("12345678")).thenReturn(Optional.empty());
        when(regimenRepository.findById(1L)).thenReturn(Optional.of(regimen));
        when(categoriaRepository.findById(3L)).thenReturn(Optional.of(categoria));
        when(actividadRepository.findById(9L)).thenReturn(Optional.of(actividad));
        when(usuarioRepository.existsByUsername("12345678")).thenReturn(false);

        Rol rolContrib = new Rol();
        rolContrib.setId(2L); rolContrib.setCodigo("CONTRIBUYENTE"); rolContrib.setDescripcion("Contrib");
        when(rolRepository.findByCodigo("CONTRIBUYENTE")).thenReturn(Optional.of(rolContrib));

        TipoContribuyente tipo = new TipoContribuyente();
        tipo.setId(1L); tipo.setCodigo("PERSONA_NATURAL"); tipo.setNombre("Persona natural");
        when(tipoContribuyenteRepository.findByCodigo("PERSONA_NATURAL")).thenReturn(Optional.of(tipo));

        Impuesto iva = impuesto("IVA", PeriodicidadImpuesto.MENSUAL);
        Impuesto it = impuesto("IT", PeriodicidadImpuesto.MENSUAL);
        Impuesto iue = impuesto("IUE", PeriodicidadImpuesto.ANUAL);
        when(impuestoRepository.findByCodigo("IVA")).thenReturn(Optional.of(iva));
        when(impuestoRepository.findByCodigo("IT")).thenReturn(Optional.of(it));
        when(impuestoRepository.findByCodigo("IUE")).thenReturn(Optional.of(iue));

        when(contribuyenteRepository.save(any(Contribuyente.class))).thenAnswer(inv -> {
            Contribuyente c = inv.getArgument(0);
            c.setId(500L);
            return c;
        });
        when(usuarioRepository.save(any(Usuario.class))).thenAnswer(inv -> {
            Usuario u = inv.getArgument(0);
            u.setId(600L);
            return u;
        });
        when(obligacionRepository.save(any(Obligacion.class))).thenAnswer(inv -> {
            Obligacion o = inv.getArgument(0);
            o.setId(700L + (long) o.getImpuesto().getCodigo().hashCode() % 100);
            return o;
        });
        lenient().when(contribuyenteActividadRepository.save(any(ContribuyenteActividad.class)))
            .thenAnswer(inv -> inv.getArgument(0));
        when(solicitudRepository.save(any(SolicitudInscripcion.class))).thenAnswer(inv -> inv.getArgument(0));

        when(passwordEncoder.encode(anyString())).thenReturn("$2a$fake-hash");
        when(passwordGenerator.generar()).thenReturn("Xy9!aB2fQz");

        AprobacionResponse resp = service.aprobar(77L, requestValido());

        assertThat(resp.username()).isEqualTo("12345678");
        assertThat(resp.passwordTemporal()).isNotNull();
        assertThat(resp.passwordTemporal().length()).isGreaterThanOrEqualTo(8);
        assertThat(resp.passwordTemporal()).isEqualTo("Xy9!aB2fQz");
        assertThat(resp.nit()).isEqualTo("12345678");
        assertThat(resp.contribuyenteId()).isEqualTo(500L);
        assertThat(resp.usuarioId()).isEqualTo(600L);
        assertThat(resp.obligacionesGeneradasIds()).hasSize(3);

        ArgumentCaptor<Contribuyente> contribCaptor = ArgumentCaptor.forClass(Contribuyente.class);
        verify(contribuyenteRepository).save(contribCaptor.capture());
        Contribuyente cGuardado = contribCaptor.getValue();
        assertThat(cGuardado.getNit()).isEqualTo("12345678");
        assertThat(cGuardado.getRegimen()).isEqualTo(regimen);
        assertThat(cGuardado.getCategoria()).isEqualTo(categoria);
        assertThat(cGuardado.getCierreGestion()).isEqualTo(CierreGestion.DICIEMBRE);
        assertThat(cGuardado.getGerenciaDistrital()).isEqualTo(GerenciaDistrital.LA_PAZ);
        assertThat(cGuardado.getActividadEconomica()).isEqualTo(actividad);

        ArgumentCaptor<Usuario> usuarioCaptor = ArgumentCaptor.forClass(Usuario.class);
        verify(usuarioRepository).save(usuarioCaptor.capture());
        Usuario uGuardado = usuarioCaptor.getValue();
        assertThat(uGuardado.getRol()).isEqualTo(rolContrib);
        assertThat(uGuardado.getContribuyente()).isNotNull();

        verify(contribuyenteActividadRepository, times(1)).save(any(ContribuyenteActividad.class));
        verify(obligacionRepository, times(3)).save(any(Obligacion.class));
        verify(periodoObligacionService, times(3)).generarPeriodosExigibles(any(Obligacion.class));

        assertThat(solicitud.getEstado()).isEqualTo(EstadoSolicitud.APROBADA);
        assertThat(solicitud.getContribuyenteGenerado()).isNotNull();
        assertThat(solicitud.getUsuarioGenerado()).isNotNull();
        assertThat(solicitud.getNitSolicitado()).isEqualTo("12345678");
    }

    @Test
    void aprobarConNitYaEnPadronLanzaConflicto409() {
        when(solicitudInscripcionService.obtenerEntidad(77L)).thenReturn(solicitud);
        Contribuyente existente = new Contribuyente();
        existente.setId(999L);
        existente.setNit("12345678");
        when(contribuyenteRepository.findByNit("12345678")).thenReturn(Optional.of(existente));

        assertThatThrownBy(() -> service.aprobar(77L, requestValido()))
            .isInstanceOf(ConflictoRecursoException.class)
            .hasMessageContaining("padron");
    }

    @Test
    void aprobarSobreSolicitudYaAprobadaLanzaEstadoInvalido() {
        solicitud.setEstado(EstadoSolicitud.APROBADA);
        when(solicitudInscripcionService.obtenerEntidad(77L)).thenReturn(solicitud);
        Mockito.doThrow(new SolicitudEstadoInvalidoException(
            "No se puede APROBAR una solicitud en estado APROBADA", "APROBADA", "PENDIENTE"))
            .when(solicitudInscripcionService).exigirEstado(solicitud, EstadoSolicitud.PENDIENTE, "APROBAR");

        assertThatThrownBy(() -> service.aprobar(77L, requestValido()))
            .isInstanceOf(SolicitudEstadoInvalidoException.class);
    }

    @Test
    void aprobarSinActividadPrincipalLanzaReglaNegocio() {
        when(solicitudInscripcionService.obtenerEntidad(77L)).thenReturn(solicitud);

        SolicitudAprobacionRequest req = new SolicitudAprobacionRequest(
            "12345678", 1L, 3L,
            CierreGestion.DICIEMBRE, GerenciaDistrital.LA_PAZ,
            List.of(new SolicitudActividadRequest(9L, false)),
            null, null
        );

        assertThatThrownBy(() -> service.aprobar(77L, req))
            .isInstanceOf(ReglaNegocioException.class)
            .hasMessageContaining("principal");
    }

    @Test
    void aprobarConMasDeUnaActividadPrincipalLanzaReglaNegocio() {
        when(solicitudInscripcionService.obtenerEntidad(77L)).thenReturn(solicitud);

        SolicitudAprobacionRequest req = new SolicitudAprobacionRequest(
            "12345678", 1L, 3L,
            CierreGestion.DICIEMBRE, GerenciaDistrital.LA_PAZ,
            List.of(
                new SolicitudActividadRequest(9L, true),
                new SolicitudActividadRequest(10L, true)
            ),
            null, null
        );

        assertThatThrownBy(() -> service.aprobar(77L, req))
            .isInstanceOf(ReglaNegocioException.class)
            .hasMessageContaining("principal");
    }

    private Impuesto impuesto(String codigo, PeriodicidadImpuesto p) {
        Impuesto imp = new Impuesto();
        imp.setId((long) Math.abs(codigo.hashCode()) % 1000);
        imp.setCodigo(codigo);
        imp.setNombre(codigo);
        imp.setFormulario("F-000");
        imp.setPeriodicidad(p);
        imp.setActivo(true);
        return imp;
    }
}
