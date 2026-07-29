package com.tributario.grupo10.modules.declaracion.service;

import com.tributario.grupo10.modules.administracion.entity.Alicuota;
import com.tributario.grupo10.modules.administracion.entity.Impuesto;
import com.tributario.grupo10.modules.administracion.repository.AlicuotaRepository;
import com.tributario.grupo10.modules.administracion.repository.ImpuestoRepository;
import com.tributario.grupo10.modules.contribuyente.entity.Contribuyente;
import com.tributario.grupo10.modules.declaracion.dto.request.AbrirDeclaracionIueRequest;
import com.tributario.grupo10.modules.declaracion.dto.request.CalcularIueRequest;
import com.tributario.grupo10.modules.declaracion.dto.response.DeclaracionResponse;
import com.tributario.grupo10.modules.declaracion.entity.Declaracion;
import com.tributario.grupo10.modules.declaracion.entity.EstadoDeclaracion;
import com.tributario.grupo10.modules.declaracion.entity.TipoDeclaracion;
import com.tributario.grupo10.modules.declaracion.event.DeclaracionPresentadaEvent;
import com.tributario.grupo10.modules.declaracion.mapper.DeclaracionMapper;
import com.tributario.grupo10.modules.declaracion.repository.DeclaracionDetalleCompraRepository;
import com.tributario.grupo10.modules.declaracion.repository.DeclaracionDetalleVentaRepository;
import com.tributario.grupo10.modules.declaracion.repository.DeclaracionRepository;
import com.tributario.grupo10.modules.declaracion.util.CalculadoraVencimientoIue;
import com.tributario.grupo10.modules.declaracion.util.NumeroOrdenGenerator;
import com.tributario.grupo10.shared.audit.AccionAuditoria;
import com.tributario.grupo10.shared.audit.AuditoriaService;
import com.tributario.grupo10.shared.exception.ConflictoRecursoException;
import com.tributario.grupo10.shared.exception.DeclaracionEstadoInvalidoException;
import com.tributario.grupo10.shared.exception.ParametroNoConfiguradoException;
import com.tributario.grupo10.shared.exception.RecursoNoEncontradoException;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class DeclaracionIueService {

    private static final String CODIGO_IMPUESTO_IUE = "IUE";
    private static final String FORMULARIO_IUE = "F-500";
    private static final BigDecimal CIEN = new BigDecimal("100");

    private final DeclaracionRepository declaracionRepository;
    private final DeclaracionDetalleVentaRepository ventaRepository;
    private final DeclaracionDetalleCompraRepository compraRepository;
    private final DeclaracionMapper declaracionMapper;
    private final DeclaracionAccessHelper accessHelper;
    private final ImpuestoRepository impuestoRepository;
    private final AlicuotaRepository alicuotaRepository;
    private final NumeroOrdenGenerator numeroOrdenGenerator;
    private final CalculadoraVencimientoIue calculadoraVencimientoIue;
    private final AuditoriaService auditoriaService;
    private final ApplicationEventPublisher eventPublisher;

    @Transactional
    public DeclaracionResponse abrir(Long contribuyenteId, AbrirDeclaracionIueRequest req) {
        Long id = accessHelper.resolverContribuyenteId(contribuyenteId);
        Contribuyente c = accessHelper.obtenerContribuyentePropio(id);

        Impuesto iue = impuestoRepository.findByCodigo(CODIGO_IMPUESTO_IUE)
            .orElseThrow(() -> new ParametroNoConfiguradoException("Impuesto IUE no configurado"));

        short anio = req.anioCierre().shortValue();
        short numeroPeriodo = (short) 1;
        declaracionRepository.findByContribuyenteIdAndImpuestoIdAndAnioAndNumeroPeriodoAndEstadoNot(
            id, iue.getId(), anio, numeroPeriodo, EstadoDeclaracion.ANULADA
        ).ifPresent(existente -> {
            throw new ConflictoRecursoException("Ya existe una declaracion IUE para esa gestion")
                .con("declaracionId", existente.getId());
        });

        LocalDate fechaReferencia = LocalDate.of(req.anioCierre(), 12, 31);
        Alicuota alicuota = alicuotaRepository.findVigenteEnFecha(iue.getId(), fechaReferencia)
            .orElseThrow(() -> new ParametroNoConfiguradoException(
                "No hay alicuota IUE vigente para la gestion " + req.anioCierre()));

        LocalDate vencimiento = calculadoraVencimientoIue.resolver(c.getCierreGestion(), req.anioCierre());

        Declaracion d = new Declaracion();
        d.setContribuyente(c);
        d.setImpuesto(iue);
        d.setTipo(TipoDeclaracion.IUE_ANUAL);
        d.setAnio(anio);
        d.setNumeroPeriodo(numeroPeriodo);
        d.setFormulario(FORMULARIO_IUE);
        d.setAlicuotaAplicada(alicuota.getPorcentaje());
        d.setNumeroOrden(numeroOrdenGenerator.siguiente());
        d.setEstado(EstadoDeclaracion.BORRADOR);
        Declaracion guardada = declaracionRepository.save(d);

        auditoriaService.registrar(AccionAuditoria.CREAR, "Declaracion", guardada.getId(),
            "IUE BORRADOR abierta contribuyente=%d gestion=%d vencimiento=%s".formatted(
                id, req.anioCierre(), vencimiento));

        return construirResponse(guardada);
    }

    @Transactional
    public DeclaracionResponse calcular(Long declaracionId, CalcularIueRequest req) {
        Declaracion d = obtenerBorrador(declaracionId);
        BigDecimal ingresos = req.ingresosBrutos();
        BigDecimal costos = req.costosGastosDeducibles();
        BigDecimal ajustesGastos = req.ajustesGastosNoDeducibles() != null ? req.ajustesGastosNoDeducibles() : BigDecimal.ZERO;
        BigDecimal ajustesIngresos = req.ajustesIngresosNoGravados() != null ? req.ajustesIngresosNoGravados() : BigDecimal.ZERO;
        BigDecimal perdidas = req.perdidasCompensables() != null ? req.perdidasCompensables() : BigDecimal.ZERO;

        BigDecimal utilidadContable = ingresos.subtract(costos);
        BigDecimal utilidadNetaImponible = utilidadContable.add(ajustesGastos).subtract(ajustesIngresos);
        BigDecimal baseImponible = utilidadNetaImponible.subtract(perdidas);
        if (baseImponible.signum() < 0) {
            baseImponible = BigDecimal.ZERO;
        }
        BigDecimal factor = d.getAlicuotaAplicada().divide(CIEN, 6, RoundingMode.HALF_UP);
        BigDecimal determinado = baseImponible.multiply(factor).setScale(2, RoundingMode.HALF_UP);

        d.setIngresosBrutos(ingresos.setScale(2, RoundingMode.HALF_UP));
        d.setCostosGastosDeducibles(costos.setScale(2, RoundingMode.HALF_UP));
        d.setUtilidadContable(utilidadContable.setScale(2, RoundingMode.HALF_UP));
        d.setAjustesGastosNoDeducibles(ajustesGastos.setScale(2, RoundingMode.HALF_UP));
        d.setAjustesIngresosNoGravados(ajustesIngresos.setScale(2, RoundingMode.HALF_UP));
        d.setUtilidadNetaImponible(utilidadNetaImponible.setScale(2, RoundingMode.HALF_UP));
        d.setPerdidasCompensables(perdidas.setScale(2, RoundingMode.HALF_UP));
        d.setBaseImponible(baseImponible.setScale(2, RoundingMode.HALF_UP));
        d.setImpuestoDeterminado(determinado);
        d.setSaldoAFavorPeriodo(BigDecimal.ZERO);

        Declaracion guardada = declaracionRepository.save(d);
        return construirResponse(guardada);
    }

    @Transactional
    public DeclaracionResponse presentar(Long declaracionId) {
        Declaracion d = obtenerBorrador(declaracionId);
        if (d.getBaseImponible() == null) {
            throw new DeclaracionEstadoInvalidoException(
                "Debe calcular la declaracion antes de presentarla",
                d.getEstado().name(),
                "BORRADOR calculado"
            );
        }
        d.setEstado(EstadoDeclaracion.PRESENTADA);
        d.setFechaPresentacion(LocalDateTime.now());
        Declaracion guardada = declaracionRepository.save(d);

        auditoriaService.registrar(AccionAuditoria.CAMBIO_ESTADO, "Declaracion", guardada.getId(),
            "IUE PRESENTADA orden=%s determinado=%s".formatted(guardada.getNumeroOrden(), guardada.getImpuestoDeterminado()));

        eventPublisher.publishEvent(new DeclaracionPresentadaEvent(
            guardada.getId(),
            guardada.getContribuyente().getId(),
            guardada.getImpuesto().getId(),
            guardada.getTipo(),
            guardada.getAnio(),
            guardada.getNumeroPeriodo(),
            guardada.getNumeroOrden(),
            guardada.getImpuestoDeterminado(),
            guardada.getFechaPresentacion()
        ));

        return construirResponse(guardada);
    }

    private Declaracion obtenerBorrador(Long declaracionId) {
        Declaracion d = declaracionRepository.findById(declaracionId)
            .orElseThrow(() -> RecursoNoEncontradoException.de("Declaracion", declaracionId));
        accessHelper.verificarPropiedad(d.getContribuyente().getId());
        if (d.getEstado() != EstadoDeclaracion.BORRADOR) {
            throw new DeclaracionEstadoInvalidoException(
                "La declaracion no esta en BORRADOR",
                d.getEstado().name(),
                EstadoDeclaracion.BORRADOR.name()
            );
        }
        return d;
    }

    private DeclaracionResponse construirResponse(Declaracion d) {
        return declaracionMapper.toResponse(
            d,
            ventaRepository.findByDeclaracionId(d.getId()),
            compraRepository.findByDeclaracionId(d.getId())
        );
    }
}
