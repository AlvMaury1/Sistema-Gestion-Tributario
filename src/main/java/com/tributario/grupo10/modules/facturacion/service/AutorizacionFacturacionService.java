package com.tributario.grupo10.modules.facturacion.service;

import com.tributario.grupo10.modules.contribuyente.entity.Contribuyente;
import com.tributario.grupo10.modules.facturacion.entity.AutorizacionFacturacion;
import com.tributario.grupo10.modules.facturacion.entity.ModalidadFacturacion;
import com.tributario.grupo10.modules.facturacion.entity.PuntoVenta;
import com.tributario.grupo10.modules.facturacion.repository.AutorizacionFacturacionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.HexFormat;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class AutorizacionFacturacionService {

    private static final long HORAS_VIGENCIA_CUFD = 24L;

    private final AutorizacionFacturacionRepository autorizacionRepository;
    private final SecureRandom random = new SecureRandom();

    @Transactional
    public AutorizacionFacturacion obtenerOEmitir(Contribuyente contribuyente, PuntoVenta puntoVenta) {
        LocalDateTime ahora = LocalDateTime.now();
        Optional<AutorizacionFacturacion> vigente = autorizacionRepository
            .findFirstByContribuyenteIdAndPuntoVentaIdAndActivaTrueOrderByFechaFinDesc(
                contribuyente.getId(), puntoVenta.getId()
            );
        if (vigente.isPresent() && vigente.get().getFechaFin().isAfter(ahora)) {
            return vigente.get();
        }
        if (vigente.isPresent()) {
            AutorizacionFacturacion anterior = vigente.get();
            anterior.setActiva(false);
            autorizacionRepository.save(anterior);
        }
        String cuis = vigente.map(AutorizacionFacturacion::getCuis).orElseGet(this::generarToken);
        AutorizacionFacturacion nueva = new AutorizacionFacturacion();
        nueva.setContribuyente(contribuyente);
        nueva.setPuntoVenta(puntoVenta);
        nueva.setModalidad(ModalidadFacturacion.MANUAL);
        nueva.setCuis(cuis);
        nueva.setCufd(generarToken());
        nueva.setFechaInicio(ahora);
        nueva.setFechaFin(ahora.plusHours(HORAS_VIGENCIA_CUFD));
        nueva.setActiva(true);
        return autorizacionRepository.save(nueva);
    }

    private String generarToken() {
        byte[] bytes = new byte[16];
        random.nextBytes(bytes);
        return HexFormat.of().withUpperCase().formatHex(bytes);
    }
}
