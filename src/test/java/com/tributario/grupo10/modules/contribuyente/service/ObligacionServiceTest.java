package com.tributario.grupo10.modules.contribuyente.service;

import com.tributario.grupo10.modules.administracion.entity.Impuesto;
import com.tributario.grupo10.modules.administracion.entity.PeriodicidadImpuesto;
import com.tributario.grupo10.modules.administracion.entity.RegimenTributario;
import com.tributario.grupo10.modules.administracion.service.ImpuestoService;
import com.tributario.grupo10.modules.contribuyente.dto.request.AsignarObligacionRequest;
import com.tributario.grupo10.modules.contribuyente.entity.Contribuyente;
import com.tributario.grupo10.modules.contribuyente.repository.ObligacionRepository;
import com.tributario.grupo10.shared.exception.ConflictoRecursoException;
import com.tributario.grupo10.shared.exception.ReglaNegocioException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ObligacionServiceTest {

    @Mock private ObligacionRepository obligacionRepository;
    @Mock private ContribuyenteService contribuyenteService;
    @Mock private ImpuestoService impuestoService;
    @Mock private PeriodoObligacionService periodoService;

    @InjectMocks
    private ObligacionService obligacionService;

    @Test
    void obligacionDuplicadaVigenteDevuelveConflicto() {
        Contribuyente c = contribuyenteGeneral(10L);
        Impuesto iva = impuesto(1L, "IVA");

        when(contribuyenteService.obtenerEntidad(10L)).thenReturn(c);
        when(impuestoService.obtenerEntidad(1L)).thenReturn(iva);
        when(obligacionRepository.existsByContribuyenteIdAndImpuestoIdAndDeletedFalse(10L, 1L))
            .thenReturn(true);

        AsignarObligacionRequest req = new AsignarObligacionRequest(10L, 1L, LocalDate.of(2026, 1, 1));

        assertThatThrownBy(() -> obligacionService.asignar(req))
            .isInstanceOf(ConflictoRecursoException.class)
            .hasMessageContaining("Ya existe una obligacion vigente");
    }

    @Test
    void regimenEspecialConImpuestoGeneralDevuelveReglaNegocio() {
        Contribuyente c = contribuyenteEspecial(20L, "RTS");
        Impuesto iva = impuesto(1L, "IVA");

        when(contribuyenteService.obtenerEntidad(20L)).thenReturn(c);
        when(impuestoService.obtenerEntidad(1L)).thenReturn(iva);

        AsignarObligacionRequest req = new AsignarObligacionRequest(20L, 1L, LocalDate.of(2026, 1, 1));

        assertThatThrownBy(() -> obligacionService.asignar(req))
            .isInstanceOf(ReglaNegocioException.class)
            .hasMessageContaining("no admite obligaciones");
    }

    private Contribuyente contribuyenteGeneral(long id) {
        Contribuyente c = new Contribuyente();
        c.setId(id);
        c.setNit("1234567");
        RegimenTributario r = new RegimenTributario();
        r.setCodigo("GENERAL");
        r.setEspecial(false);
        c.setRegimen(r);
        return c;
    }

    private Contribuyente contribuyenteEspecial(long id, String codigoRegimen) {
        Contribuyente c = new Contribuyente();
        c.setId(id);
        c.setNit("7654321");
        RegimenTributario r = new RegimenTributario();
        r.setCodigo(codigoRegimen);
        r.setEspecial(true);
        c.setRegimen(r);
        return c;
    }

    private Impuesto impuesto(long id, String codigo) {
        Impuesto i = new Impuesto();
        i.setId(id);
        i.setCodigo(codigo);
        i.setNombre(codigo);
        i.setPeriodicidad(PeriodicidadImpuesto.MENSUAL);
        return i;
    }
}
