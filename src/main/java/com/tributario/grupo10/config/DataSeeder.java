package com.tributario.grupo10.config;

import com.tributario.grupo10.modules.administracion.entity.ActividadEconomica;
import com.tributario.grupo10.modules.administracion.entity.Alicuota;
import com.tributario.grupo10.modules.administracion.entity.AmbitoFeriado;
import com.tributario.grupo10.modules.administracion.entity.CategoriaContribuyente;
import com.tributario.grupo10.modules.administracion.entity.Feriado;
import com.tributario.grupo10.modules.administracion.entity.Impuesto;
import com.tributario.grupo10.modules.administracion.entity.PeriodicidadImpuesto;
import com.tributario.grupo10.modules.administracion.entity.RegimenTributario;
import com.tributario.grupo10.modules.administracion.entity.Rol;
import com.tributario.grupo10.modules.administracion.entity.TipoContribuyente;
import com.tributario.grupo10.modules.administracion.entity.Usuario;
import com.tributario.grupo10.modules.administracion.repository.ActividadEconomicaRepository;
import com.tributario.grupo10.modules.administracion.repository.AlicuotaRepository;
import com.tributario.grupo10.modules.administracion.repository.CategoriaContribuyenteRepository;
import com.tributario.grupo10.modules.administracion.repository.FeriadoRepository;
import com.tributario.grupo10.modules.administracion.repository.ImpuestoRepository;
import com.tributario.grupo10.modules.administracion.repository.RegimenTributarioRepository;
import com.tributario.grupo10.modules.administracion.repository.RolRepository;
import com.tributario.grupo10.modules.administracion.repository.TipoContribuyenteRepository;
import com.tributario.grupo10.modules.administracion.repository.UsuarioRepository;
import com.tributario.grupo10.modules.contribuyente.entity.Contribuyente;
import com.tributario.grupo10.modules.contribuyente.entity.ContribuyenteActividad;
import com.tributario.grupo10.modules.contribuyente.entity.EstadoContribuyente;
import com.tributario.grupo10.modules.contribuyente.entity.Obligacion;
import com.tributario.grupo10.modules.contribuyente.repository.ContribuyenteActividadRepository;
import com.tributario.grupo10.modules.contribuyente.repository.ContribuyenteRepository;
import com.tributario.grupo10.modules.contribuyente.repository.ObligacionRepository;
import com.tributario.grupo10.modules.contribuyente.service.PeriodoObligacionService;
import com.tributario.grupo10.modules.facturacion.entity.AutorizacionFacturacion;
import com.tributario.grupo10.modules.facturacion.entity.CompraFactura;
import com.tributario.grupo10.modules.facturacion.entity.DetalleFactura;
import com.tributario.grupo10.modules.facturacion.entity.EstadoCompraFactura;
import com.tributario.grupo10.modules.facturacion.entity.EstadoFactura;
import com.tributario.grupo10.modules.facturacion.entity.Factura;
import com.tributario.grupo10.modules.facturacion.entity.ModalidadFacturacion;
import com.tributario.grupo10.modules.facturacion.entity.PuntoVenta;
import com.tributario.grupo10.modules.facturacion.entity.TipoFactura;
import com.tributario.grupo10.modules.facturacion.repository.AutorizacionFacturacionRepository;
import com.tributario.grupo10.modules.facturacion.repository.CompraFacturaRepository;
import com.tributario.grupo10.modules.facturacion.repository.FacturaRepository;
import com.tributario.grupo10.modules.facturacion.repository.PuntoVentaRepository;
import com.tributario.grupo10.modules.facturacion.util.CufGeneratorService;
import com.tributario.grupo10.modules.declaracion.entity.NumeroOrdenContador;
import com.tributario.grupo10.modules.declaracion.repository.NumeroOrdenContadorRepository;
import com.tributario.grupo10.modules.fiscalizacion.repository.AlertaInconsistenciaRepository;
import com.tributario.grupo10.modules.fiscalizacion.service.MotorReglasFiscalizacion;
import com.tributario.grupo10.modules.inscripcion.entity.TramiteContador;
import com.tributario.grupo10.modules.inscripcion.repository.TramiteContadorRepository;
import com.tributario.grupo10.modules.pago.entity.UfvValor;
import com.tributario.grupo10.modules.pago.repository.UfvValorRepository;
import com.tributario.grupo10.shared.enums.CategoriaFiscal;
import com.tributario.grupo10.shared.enums.CierreGestion;
import com.tributario.grupo10.shared.enums.EstadoNit;
import com.tributario.grupo10.shared.enums.GerenciaDistrital;
import com.tributario.grupo10.shared.enums.TipoPersona;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.security.SecureRandom;
import java.text.Normalizer;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

@Slf4j
@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private final RolRepository rolRepository;
    private final UsuarioRepository usuarioRepository;
    private final RegimenTributarioRepository regimenRepository;
    private final CategoriaContribuyenteRepository categoriaRepository;
    private final TipoContribuyenteRepository tipoRepository;
    private final ActividadEconomicaRepository actividadRepository;
    private final ImpuestoRepository impuestoRepository;
    private final AlicuotaRepository alicuotaRepository;
    private final FeriadoRepository feriadoRepository;
    private final ContribuyenteRepository contribuyenteRepository;
    private final ContribuyenteActividadRepository contribuyenteActividadRepository;
    private final ObligacionRepository obligacionRepository;
    private final PeriodoObligacionService periodoObligacionService;
    private final PuntoVentaRepository puntoVentaRepository;
    private final AutorizacionFacturacionRepository autorizacionRepository;
    private final FacturaRepository facturaRepository;
    private final CompraFacturaRepository compraFacturaRepository;
    private final CufGeneratorService cufGeneratorService;
    private final UfvValorRepository ufvValorRepository;
    private final MotorReglasFiscalizacion motorReglasFiscalizacion;
    private final AlertaInconsistenciaRepository alertaInconsistenciaRepository;
    private final NumeroOrdenContadorRepository numeroOrdenContadorRepository;
    private final TramiteContadorRepository tramiteContadorRepository;
    private final PasswordEncoder passwordEncoder;

    private static final SecureRandom RANDOM = new SecureRandom();

    @Override
    public void run(String... args) {
        seedRoles();
        seedRegimenes();
        seedCategorias();
        seedTiposContribuyente();
        seedActividadesEconomicas();
        seedImpuestosYAlicuotas();
        seedFeriados2026();
        seedUfv2026();
        seedUsuarioAdmin();
        seedUsuarioFiscalizador();
        seedContadoresCorrelativos();
        seedContribuyentesPrueba();
        ejecutarDeteccionInicial();
        log.info("Seed inicial completado");
    }

    private void seedContadoresCorrelativos() {
        for (int anio = 2025; anio <= 2027; anio++) {
            if (numeroOrdenContadorRepository.findById(anio).isEmpty()) {
                NumeroOrdenContador c = new NumeroOrdenContador();
                c.setAnio(anio);
                c.setUltimoNumero(0L);
                numeroOrdenContadorRepository.save(c);
            }
            if (tramiteContadorRepository.findById(anio).isEmpty()) {
                TramiteContador t = new TramiteContador();
                t.setAnio(anio);
                t.setUltimoNumero(0L);
                tramiteContadorRepository.save(t);
            }
        }
    }

    private void ejecutarDeteccionInicial() {
        if (alertaInconsistenciaRepository.count() > 0) {
            return;
        }
        var resultado = motorReglasFiscalizacion.detectar(java.time.LocalDate.now());
        log.info("Motor de fiscalizacion ejecutado en seed: {} alertas creadas, {} evaluadas",
            resultado.alertasCreadas(), resultado.totalEvaluado());
    }

    private void seedRoles() {
        crearRolSiNoExiste("ADMINISTRADOR", "Administrador tributario");
        crearRolSiNoExiste("CONTRIBUYENTE", "Contribuyente registrado");
        crearRolSiNoExiste("FISCALIZADOR", "Fiscalizador / Auditor");
    }

    private void crearRolSiNoExiste(String codigo, String descripcion) {
        rolRepository.findByCodigo(codigo).orElseGet(() -> {
            Rol rol = new Rol();
            rol.setCodigo(codigo);
            rol.setDescripcion(descripcion);
            return rolRepository.save(rol);
        });
    }

    private void seedRegimenes() {
        crearRegimenSiNoExiste("GENERAL", "Regimen General", false);
        crearRegimenSiNoExiste("RTS", "Regimen Tributario Simplificado", true);
        crearRegimenSiNoExiste("STI", "Sistema Tributario Integrado", true);
        crearRegimenSiNoExiste("RAU", "Regimen Agropecuario Unificado", true);
    }

    private void crearRegimenSiNoExiste(String codigo, String nombre, boolean especial) {
        regimenRepository.findByCodigo(codigo).orElseGet(() -> {
            RegimenTributario r = new RegimenTributario();
            r.setCodigo(codigo);
            r.setNombre(nombre);
            r.setEspecial(especial);
            r.setActivo(true);
            return regimenRepository.save(r);
        });
    }

    private void seedCategorias() {
        crearCategoriaSiNoExiste("PRICO", "Principales Contribuyentes");
        crearCategoriaSiNoExiste("GRACO", "Grandes Contribuyentes");
        crearCategoriaSiNoExiste("RESTO", "Resto de Contribuyentes");
    }

    private void crearCategoriaSiNoExiste(String codigo, String nombre) {
        categoriaRepository.findByCodigo(codigo).orElseGet(() -> {
            CategoriaContribuyente c = new CategoriaContribuyente();
            c.setCodigo(codigo);
            c.setNombre(nombre);
            return categoriaRepository.save(c);
        });
    }

    private void seedTiposContribuyente() {
        crearTipoSiNoExiste("PERSONA_NATURAL", "Persona natural");
        crearTipoSiNoExiste("PERSONA_JURIDICA", "Persona juridica");
        crearTipoSiNoExiste("EMPRESA_UNIPERSONAL", "Empresa unipersonal");
    }

    private void crearTipoSiNoExiste(String codigo, String nombre) {
        tipoRepository.findByCodigo(codigo).orElseGet(() -> {
            TipoContribuyente t = new TipoContribuyente();
            t.setCodigo(codigo);
            t.setNombre(nombre);
            return tipoRepository.save(t);
        });
    }

    private void seedActividadesEconomicas() {
        crearActividadSiNoExiste("COMERCIO", "Comercio al por mayor y menor");
        crearActividadSiNoExiste("SERVICIOS", "Servicios profesionales");
        crearActividadSiNoExiste("INDUSTRIA", "Industria manufacturera");
        crearActividadSiNoExiste("CONSTRUCCION", "Construccion");
        crearActividadSiNoExiste("AGROPECUARIA", "Agropecuaria");
    }

    private void crearActividadSiNoExiste(String codigo, String descripcion) {
        actividadRepository.findByCodigo(codigo).orElseGet(() -> {
            ActividadEconomica a = new ActividadEconomica();
            a.setCodigo(codigo);
            a.setDescripcion(descripcion);
            a.setActivo(true);
            return actividadRepository.save(a);
        });
    }

    private void seedImpuestosYAlicuotas() {
        crearImpuestoYAlicuota("IVA",  "Impuesto al Valor Agregado",      "F-200", PeriodicidadImpuesto.MENSUAL, new BigDecimal("13.00"));
        crearImpuestoYAlicuota("IT",   "Impuesto a las Transacciones",    "F-400", PeriodicidadImpuesto.MENSUAL, new BigDecimal("3.00"));
        crearImpuestoYAlicuota("IUE",  "Impuesto sobre Utilidades",       "F-500", PeriodicidadImpuesto.ANUAL,   new BigDecimal("25.00"));
    }

    private void crearImpuestoYAlicuota(String codigo, String nombre, String formulario,
                                        PeriodicidadImpuesto periodicidad, BigDecimal porcentaje) {
        Impuesto imp = impuestoRepository.findByCodigo(codigo).orElseGet(() -> {
            Impuesto n = new Impuesto();
            n.setCodigo(codigo);
            n.setNombre(nombre);
            n.setFormulario(formulario);
            n.setPeriodicidad(periodicidad);
            n.setActivo(true);
            return impuestoRepository.save(n);
        });

        if (alicuotaRepository.findByImpuestoIdOrderByFechaInicioDesc(imp.getId()).isEmpty()) {
            Alicuota a = new Alicuota();
            a.setImpuesto(imp);
            a.setPorcentaje(porcentaje);
            a.setFechaInicio(LocalDate.of(2000, 1, 1));
            a.setFechaFin(null);
            alicuotaRepository.save(a);
        }
    }

    private void seedFeriados2026() {
        crearFeriadoSiNoExiste(LocalDate.of(2026, 1, 1),  "Ano Nuevo");
        crearFeriadoSiNoExiste(LocalDate.of(2026, 1, 22), "Dia del Estado Plurinacional");
        crearFeriadoSiNoExiste(LocalDate.of(2026, 2, 16), "Carnaval - Lunes");
        crearFeriadoSiNoExiste(LocalDate.of(2026, 2, 17), "Carnaval - Martes");
        crearFeriadoSiNoExiste(LocalDate.of(2026, 4, 3),  "Viernes Santo");
        crearFeriadoSiNoExiste(LocalDate.of(2026, 5, 1),  "Dia del Trabajador");
        crearFeriadoSiNoExiste(LocalDate.of(2026, 6, 4),  "Corpus Christi");
        crearFeriadoSiNoExiste(LocalDate.of(2026, 6, 21), "Ano Nuevo Aymara");
        crearFeriadoSiNoExiste(LocalDate.of(2026, 8, 6),  "Dia de la Independencia");
        crearFeriadoSiNoExiste(LocalDate.of(2026, 11, 2), "Dia de los Difuntos");
        crearFeriadoSiNoExiste(LocalDate.of(2026, 12, 25),"Navidad");
    }

    private void crearFeriadoSiNoExiste(LocalDate fecha, String descripcion) {
        if (!feriadoRepository.existsByFechaAndAmbito(fecha, AmbitoFeriado.NACIONAL)) {
            Feriado f = new Feriado();
            f.setFecha(fecha);
            f.setDescripcion(descripcion);
            f.setAmbito(AmbitoFeriado.NACIONAL);
            feriadoRepository.save(f);
        }
    }

    private void seedUfv2026() {
        BigDecimal[] valores = {
            new BigDecimal("2.30000"), new BigDecimal("2.30500"), new BigDecimal("2.31000"),
            new BigDecimal("2.31500"), new BigDecimal("2.32000"), new BigDecimal("2.32500"),
            new BigDecimal("2.33000"), new BigDecimal("2.33500"), new BigDecimal("2.34000"),
            new BigDecimal("2.34500"), new BigDecimal("2.35000"), new BigDecimal("2.35500")
        };
        for (int mes = 1; mes <= 12; mes++) {
            LocalDate fecha = LocalDate.of(2026, mes, 1);
            if (ufvValorRepository.findById(fecha).isEmpty()) {
                ufvValorRepository.save(new UfvValor(fecha, valores[mes - 1]));
            }
        }
    }

    private void seedUsuarioAdmin() {
        if (usuarioRepository.existsByUsername("admin")) {
            return;
        }
        Rol admin = rolRepository.findByCodigo("ADMINISTRADOR")
            .orElseThrow(() -> new IllegalStateException("Rol ADMINISTRADOR no existe"));

        Usuario u = new Usuario();
        u.setUsername("admin");
        u.setPasswordHash(passwordEncoder.encode("Admin123!"));
        u.setEmail("admin@tributario.local");
        u.setNombreCompleto("Administrador del Sistema");
        u.setRol(admin);
        u.setActivo(true);
        u.setIntentosFallidos((short) 0);
        usuarioRepository.save(u);
        log.warn("Usuario admin/Admin123! creado. CAMBIAR EN PRODUCCION.");
    }

    private void seedUsuarioFiscalizador() {
        if (usuarioRepository.existsByUsername("fiscalizador")) {
            return;
        }
        Rol fisc = rolRepository.findByCodigo("FISCALIZADOR")
            .orElseThrow(() -> new IllegalStateException("Rol FISCALIZADOR no existe"));

        Usuario u = new Usuario();
        u.setUsername("fiscalizador");
        u.setPasswordHash(passwordEncoder.encode("Fiscal123!"));
        u.setEmail("fiscalizador@sin.gob.bo");
        u.setNombreCompleto("Roberto Fiscal Auditor");
        u.setRol(fisc);
        u.setActivo(true);
        u.setIntentosFallidos((short) 0);
        usuarioRepository.save(u);
    }

    private void seedContribuyentesPrueba() {
        RegimenTributario general = regimenRepository.findByCodigo("GENERAL")
            .orElseThrow(() -> new IllegalStateException("Regimen GENERAL no existe"));
        CategoriaContribuyente resto = categoriaRepository.findByCodigo("RESTO")
            .orElseThrow(() -> new IllegalStateException("Categoria RESTO no existe"));
        CategoriaContribuyente graco = categoriaRepository.findByCodigo("GRACO")
            .orElseThrow(() -> new IllegalStateException("Categoria GRACO no existe"));
        TipoContribuyente tipoJuridica = tipoRepository.findByCodigo("PERSONA_JURIDICA")
            .orElseThrow(() -> new IllegalStateException("Tipo PERSONA_JURIDICA no existe"));
        TipoContribuyente tipoNatural = tipoRepository.findByCodigo("PERSONA_NATURAL")
            .orElseThrow(() -> new IllegalStateException("Tipo PERSONA_NATURAL no existe"));

        ActividadEconomica actServicios = actividadRepository.findByCodigo("SERVICIOS")
            .orElseGet(() -> actividadRepository.findAll().stream().findFirst()
                .orElseThrow(() -> new IllegalStateException("No hay actividades economicas")));
        ActividadEconomica actComercio = actividadRepository.findByCodigo("COMERCIO")
            .orElse(actServicios);
        ActividadEconomica actAgro = actividadRepository.findByCodigo("AGROPECUARIA")
            .orElse(actServicios);

        Impuesto iva = impuestoRepository.findByCodigo("IVA")
            .orElseThrow(() -> new IllegalStateException("Impuesto IVA no existe"));
        Impuesto it = impuestoRepository.findByCodigo("IT")
            .orElseThrow(() -> new IllegalStateException("Impuesto IT no existe"));
        Impuesto iue = impuestoRepository.findByCodigo("IUE")
            .orElseThrow(() -> new IllegalStateException("Impuesto IUE no existe"));

        Rol rolContrib = rolRepository.findByCodigo("CONTRIBUYENTE")
            .orElseThrow(() -> new IllegalStateException("Rol CONTRIBUYENTE no existe"));

        Contribuyente serviciosAndinos = crearContribuyenteSiNoExiste(
            "1023456701",
            tipoJuridica,
            TipoPersona.JURIDICA,
            "SERVICIOS ANDINOS SRL",
            "SERVICIOS ANDINOS SRL",
            null, null, null,
            "Av. Arce 2345, La Paz",
            actServicios,
            general,
            resto,
            CategoriaFiscal.RESTO_A,
            "contacto@serviciosandinos.bo",
            LocalDate.of(2024, 1, 15),
            GerenciaDistrital.LA_PAZ,
            CierreGestion.DICIEMBRE,
            List.of(iva, it, iue),
            rolContrib,
            "servicios.andinos"
        );

        Contribuyente mariaFernanda = crearContribuyenteSiNoExiste(
            "4567890011",
            tipoNatural,
            TipoPersona.NATURAL,
            "MARIA FERNANDA QUISPE",
            null,
            "María Fernanda", "Quispe", "Mamani",
            "Calle Comercio 456, La Paz",
            actComercio,
            general,
            resto,
            CategoriaFiscal.RESTO_B,
            "mfquispe@correo.bo",
            LocalDate.of(2025, 3, 1),
            GerenciaDistrital.LA_PAZ,
            CierreGestion.DICIEMBRE,
            List.of(iva, it, iue),
            rolContrib,
            "maria.quispe"
        );

        Contribuyente valleVerde = crearContribuyenteSiNoExiste(
            "7890123021",
            tipoJuridica,
            TipoPersona.JURIDICA,
            "COMERCIAL VALLE VERDE SA",
            "COMERCIAL VALLE VERDE SA",
            null, null, null,
            "Av. Cañoto 789, Santa Cruz",
            actAgro,
            general,
            graco,
            CategoriaFiscal.GRACO,
            "admin@valleverde.bo",
            LocalDate.of(2023, 6, 1),
            GerenciaDistrital.SANTA_CRUZ,
            CierreGestion.MARZO,
            List.of(iva, it, iue),
            rolContrib,
            "valle.verde"
        );

        if (serviciosAndinos != null && mariaFernanda != null && valleVerde != null) {
            sembrarFacturasCruzadas(serviciosAndinos, mariaFernanda, valleVerde);
        }

        List<Contribuyente> universo = new ArrayList<>();
        universo.add(serviciosAndinos);
        universo.add(mariaFernanda);
        universo.add(valleVerde);
        universo.addAll(sembrarContribuyentesHistoricos(
            tipoJuridica, tipoNatural,
            general, resto, graco,
            List.of(iva, it, iue),
            rolContrib
        ));

        long emitidas = sembrarHistoricoFacturas2026(universo);

        log.info("Contribuyentes de prueba sembrados: 3 base + 17 historicos = 20, 1 FISCALIZADOR, {} facturas historicas emitidas (y {} compras cruzadas)",
            emitidas, emitidas);
    }

    private List<Contribuyente> sembrarContribuyentesHistoricos(TipoContribuyente tipoJuridica,
                                                                TipoContribuyente tipoNatural,
                                                                RegimenTributario general,
                                                                CategoriaContribuyente resto,
                                                                CategoriaContribuyente graco,
                                                                List<Impuesto> impuestos,
                                                                Rol rolContrib) {
        CategoriaContribuyente prico = categoriaRepository.findByCodigo("PRICO").orElse(graco);

        List<ActividadEconomica> actividades = actividadRepository.findAll();
        if (actividades.isEmpty()) {
            throw new IllegalStateException("Catalogo de actividades vacio");
        }

        Object[][] datos = {
            {"1123456701", tipoJuridica, TipoPersona.JURIDICA, "CONSTRUCTORA LOS ANDES SRL",
                "Av. Buenos Aires 1200, La Paz", GerenciaDistrital.LA_PAZ, CierreGestion.DICIEMBRE,
                CategoriaFiscal.RESTO_A, resto, "contacto@losandes.bo", LocalDate.of(2022, 4, 10)},
            {"1223456701", tipoJuridica, TipoPersona.JURIDICA, "TEXTILES BOLIVIANA SA",
                "Av. Blanco Galindo Km 4, Cochabamba", GerenciaDistrital.COCHABAMBA, CierreGestion.DICIEMBRE,
                CategoriaFiscal.GRACO, graco, "ventas@textilesbol.bo", LocalDate.of(2022, 8, 20)},
            {"1323456702", tipoJuridica, TipoPersona.JURIDICA, "MINERA DEL SUR SRL",
                "Av. Serrudo 45, Potosi", GerenciaDistrital.POTOSI, CierreGestion.SEPTIEMBRE,
                CategoriaFiscal.PRICO, prico, "operaciones@minerasur.bo", LocalDate.of(2023, 2, 15)},
            {"1423456701", tipoJuridica, TipoPersona.JURIDICA, "FARMACEUTICA NACIONAL SA",
                "Av. San Martin 890, Santa Cruz", GerenciaDistrital.SANTA_CRUZ, CierreGestion.DICIEMBRE,
                CategoriaFiscal.GRACO, graco, "contacto@farmanacional.bo", LocalDate.of(2023, 5, 1)},
            {"1523456702", tipoJuridica, TipoPersona.JURIDICA, "TRANSPORTES ILLIMANI SRL",
                "Av. Mario Mercado 3400, La Paz", GerenciaDistrital.LA_PAZ, CierreGestion.DICIEMBRE,
                CategoriaFiscal.RESTO_A, resto, "logistica@illimani.bo", LocalDate.of(2023, 9, 12)},
            {"1623456701", tipoJuridica, TipoPersona.JURIDICA, "DISTRIBUIDORA DEL ALTIPLANO SA",
                "Calle Bolivar 234, Oruro", GerenciaDistrital.ORURO, CierreGestion.DICIEMBRE,
                CategoriaFiscal.GRACO, graco, "ventas@altiplano.bo", LocalDate.of(2022, 11, 5)},
            {"1723456702", tipoJuridica, TipoPersona.JURIDICA, "EDITORIAL AMAZONICA SRL",
                "Calle 6 de Agosto 145, Trinidad", GerenciaDistrital.BENI, CierreGestion.DICIEMBRE,
                CategoriaFiscal.RESTO_A, resto, "editorial@amazonica.bo", LocalDate.of(2024, 3, 18)},
            {"1823456701", tipoJuridica, TipoPersona.JURIDICA, "CONSULTORES DEL CHACO SA",
                "Av. La Paz 567, Tarija", GerenciaDistrital.TARIJA, CierreGestion.DICIEMBRE,
                CategoriaFiscal.RESTO_A, resto, "consultores@chaco.bo", LocalDate.of(2023, 7, 22)},
            {"1923456702", tipoJuridica, TipoPersona.JURIDICA, "CAFE YUNGAS SRL",
                "Calle Sagarnaga 456, La Paz", GerenciaDistrital.LA_PAZ, CierreGestion.JUNIO,
                CategoriaFiscal.RESTO_B, resto, "gerencia@cafeyungas.bo", LocalDate.of(2024, 6, 30)},
            {"2023456701", tipoJuridica, TipoPersona.JURIDICA, "PETROLERA DEL ESTE SA",
                "Av. Roca y Coronado 2200, Santa Cruz", GerenciaDistrital.SANTA_CRUZ, CierreGestion.MARZO,
                CategoriaFiscal.PRICO, prico, "operaciones@petroeste.bo", LocalDate.of(2022, 1, 20)},
            {"5678901011", tipoNatural, TipoPersona.NATURAL, "JUAN CARLOS MAMANI CHOQUE",
                "Calle Illampu 250, La Paz", GerenciaDistrital.LA_PAZ, CierreGestion.DICIEMBRE,
                CategoriaFiscal.RESTO_B, resto, "jcmamani@correo.bo", LocalDate.of(2024, 2, 10)},
            {"5789012011", tipoNatural, TipoPersona.NATURAL, "ANA LUCIA ROJAS VEGA",
                "Av. Ballivian 3210, La Paz", GerenciaDistrital.LA_PAZ, CierreGestion.DICIEMBRE,
                CategoriaFiscal.RESTO_B, resto, "arojas@correo.bo", LocalDate.of(2024, 4, 5)},
            {"5890123011", tipoNatural, TipoPersona.NATURAL, "PEDRO ANTONIO VARGAS GUTIERREZ",
                "Calle Junin 220, Sucre", GerenciaDistrital.CHUQUISACA, CierreGestion.DICIEMBRE,
                CategoriaFiscal.RESTO_A, resto, "pvargas@correo.bo", LocalDate.of(2023, 10, 14)},
            {"5901234011", tipoNatural, TipoPersona.NATURAL, "SOFIA BEATRIZ CONDORI APAZA",
                "Av. 6 de Marzo 4400, El Alto", GerenciaDistrital.EL_ALTO, CierreGestion.DICIEMBRE,
                CategoriaFiscal.RESTO_B, resto, "scondori@correo.bo", LocalDate.of(2025, 1, 8)},
            {"6012345011", tipoNatural, TipoPersona.NATURAL, "RICARDO ANDRES CHAVEZ MOLINA",
                "Av. America 800, Cochabamba", GerenciaDistrital.COCHABAMBA, CierreGestion.DICIEMBRE,
                CategoriaFiscal.RESTO_A, resto, "rchavez@correo.bo", LocalDate.of(2023, 12, 1)},
            {"6123456011", tipoNatural, TipoPersona.NATURAL, "VERONICA ISABEL AGUILAR TORRES",
                "Calle Cochabamba 145, Tarija", GerenciaDistrital.TARIJA, CierreGestion.DICIEMBRE,
                CategoriaFiscal.RESTO_B, resto, "vaguilar@correo.bo", LocalDate.of(2025, 4, 22)},
            {"6234567011", tipoNatural, TipoPersona.NATURAL, "DIEGO ALEJANDRO NINA COLQUE",
                "Av. Bolivia 220, Oruro", GerenciaDistrital.ORURO, CierreGestion.DICIEMBRE,
                CategoriaFiscal.RESTO_A, resto, "dnina@correo.bo", LocalDate.of(2024, 9, 3)}
        };

        List<Contribuyente> creados = new ArrayList<>();
        int i = 0;
        for (Object[] fila : datos) {
            String nit = (String) fila[0];
            TipoContribuyente tipoC = (TipoContribuyente) fila[1];
            TipoPersona tipoP = (TipoPersona) fila[2];
            String denominacion = (String) fila[3];
            String domicilio = (String) fila[4];
            GerenciaDistrital gerencia = (GerenciaDistrital) fila[5];
            CierreGestion cierre = (CierreGestion) fila[6];
            CategoriaFiscal catFiscal = (CategoriaFiscal) fila[7];
            CategoriaContribuyente cat = (CategoriaContribuyente) fila[8];
            String email = (String) fila[9];
            LocalDate inicio = (LocalDate) fila[10];

            ActividadEconomica actividad = actividades.get(i % actividades.size());

            String razonSocial = tipoP == TipoPersona.JURIDICA ? denominacion : null;
            String nombres = null;
            String apPaterno = null;
            String apMaterno = null;
            if (tipoP == TipoPersona.NATURAL) {
                String[] partes = denominacion.split(" ");
                nombres = partes.length > 2 ? partes[0] + " " + partes[1] : partes[0];
                apPaterno = partes.length > 2 ? partes[partes.length - 2] : "";
                apMaterno = partes.length > 3 ? partes[partes.length - 1] : "";
            }

            String username = generarUsernameUnico(denominacion, tipoP);

            Contribuyente c = crearContribuyenteSiNoExiste(
                nit, tipoC, tipoP, denominacion, razonSocial,
                nombres, apPaterno, apMaterno, domicilio,
                actividad, general, cat, catFiscal, email,
                inicio, gerencia, cierre, impuestos, rolContrib, username
            );
            if (c != null) {
                creados.add(c);
            }
            i++;
        }
        return creados;
    }

    private String generarUsernameUnico(String denominacion, TipoPersona tipoP) {
        String base;
        String normalizado = Normalizer.normalize(denominacion, Normalizer.Form.NFD)
            .replaceAll("\\p{M}", "")
            .toLowerCase()
            .replaceAll("[^a-z0-9 ]", "");
        String[] partes = normalizado.trim().split("\\s+");
        if (tipoP == TipoPersona.NATURAL && partes.length >= 3) {
            base = partes[0] + "." + partes[partes.length - 2];
        } else if (partes.length >= 2) {
            base = partes[0] + "." + partes[1];
        } else {
            base = partes[0];
        }
        String candidato = base;
        int sufijo = 2;
        while (usuarioRepository.existsByUsername(candidato)) {
            candidato = base + sufijo;
            sufijo++;
        }
        return candidato;
    }

    private long sembrarHistoricoFacturas2026(List<Contribuyente> universo) {
        String[] conceptos = {
            "Consultoria tecnica", "Servicios de mantenimiento", "Venta de mercaderia",
            "Provision de insumos", "Alquiler de equipos", "Capacitacion empresarial",
            "Estudios tecnicos", "Suministro de materiales", "Servicios logisticos",
            "Asesoria contable", "Comercializacion de productos", "Instalacion de sistemas",
            "Mantenimiento preventivo", "Servicios de impresion", "Distribucion mayorista"
        };
        int[] meses = {2, 3, 4, 5, 6, 7};
        int facturasPorMes = 10;
        Random rnd = new Random(42L);
        long emitidas = 0L;

        for (Contribuyente emisor : universo) {
            PuntoVenta pv = obtenerOCrearPuntoVenta(emisor);
            AutorizacionFacturacion aut = obtenerOCrearAutorizacion(emisor, pv);

            for (int mes : meses) {
                long yaEmitidas = facturaRepository.countByContribuyenteIdAndPeriodoAnioAndPeriodoMes(
                    emisor.getId(), (short) 2026, (short) mes);
                if (yaEmitidas >= facturasPorMes) {
                    continue;
                }
                int diasMes = YearMonth.of(2026, mes).lengthOfMonth();

                for (int n = 0; n < facturasPorMes; n++) {
                    Contribuyente receptor;
                    int intentos = 0;
                    do {
                        receptor = universo.get(rnd.nextInt(universo.size()));
                        intentos++;
                    } while (receptor.getId().equals(emisor.getId()) && intentos < 5);
                    if (receptor.getId().equals(emisor.getId())) {
                        continue;
                    }

                    String descripcion = conceptos[rnd.nextInt(conceptos.length)];
                    BigDecimal cantidad = new BigDecimal(1 + rnd.nextInt(20));
                    int precioBase = 150 + rnd.nextInt(158) * 50;
                    if (precioBase > 8000) {
                        precioBase = 8000;
                    }
                    BigDecimal precio = new BigDecimal(precioBase);

                    int dia = 2 + rnd.nextInt(Math.min(26, diasMes - 2));
                    int hora = 8 + rnd.nextInt(10);
                    int minuto = rnd.nextInt(60);
                    LocalDateTime emision = LocalDateTime.of(2026, mes, dia, hora, minuto);

                    emitirFacturaConCompra(emisor, pv, aut, receptor, descripcion, cantidad, precio, emision);
                    emitidas++;
                }
            }
        }
        return emitidas;
    }

    private Contribuyente crearContribuyenteSiNoExiste(String nit,
                                                      TipoContribuyente tipoContrib,
                                                      TipoPersona tipoPersona,
                                                      String denominacion,
                                                      String razonSocial,
                                                      String nombres,
                                                      String apellidoPaterno,
                                                      String apellidoMaterno,
                                                      String domicilioFiscal,
                                                      ActividadEconomica actividad,
                                                      RegimenTributario regimen,
                                                      CategoriaContribuyente categoria,
                                                      CategoriaFiscal categoriaFiscal,
                                                      String email,
                                                      LocalDate fechaInicioActividades,
                                                      GerenciaDistrital gerencia,
                                                      CierreGestion cierre,
                                                      List<Impuesto> impuestos,
                                                      Rol rolContrib,
                                                      String username) {
        if (contribuyenteRepository.existsByNit(nit)) {
            return contribuyenteRepository.findByNit(nit).orElse(null);
        }

        Contribuyente c = new Contribuyente();
        c.setNit(nit);
        c.setTipoContribuyente(tipoContrib);
        c.setTipoPersona(tipoPersona);
        c.setDenominacion(denominacion);
        c.setRazonSocial(razonSocial);
        c.setNombres(nombres);
        c.setApellidoPaterno(apellidoPaterno);
        c.setApellidoMaterno(apellidoMaterno);
        c.setDomicilioFiscal(domicilioFiscal);
        c.setActividadEconomica(actividad);
        c.setRegimen(regimen);
        c.setCategoria(categoria);
        c.setCategoriaFiscal(categoriaFiscal);
        c.setEmail(email);
        c.setFechaInicioActividades(fechaInicioActividades);
        c.setEstado(EstadoContribuyente.ACTIVO);
        c.setFechaEfectoEstado(fechaInicioActividades);
        c.setGerenciaDistrital(gerencia);
        c.setCierreGestion(cierre);
        c.setEstadoNit(EstadoNit.ACTIVO);
        Contribuyente guardado = contribuyenteRepository.save(c);

        ContribuyenteActividad ca = new ContribuyenteActividad();
        ca.setContribuyente(guardado);
        ca.setActividad(actividad);
        ca.setEsPrincipal(true);
        contribuyenteActividadRepository.save(ca);

        for (Impuesto imp : impuestos) {
            Obligacion ob = new Obligacion();
            ob.setContribuyente(guardado);
            ob.setImpuesto(imp);
            ob.setFechaInicio(fechaInicioActividades);
            Obligacion obGuardada = obligacionRepository.save(ob);
            periodoObligacionService.generarPeriodosExigibles(obGuardada);
        }

        if (!usuarioRepository.existsByUsername(username)) {
            Usuario u = new Usuario();
            u.setUsername(username);
            u.setPasswordHash(passwordEncoder.encode("Contribuyente123!"));
            u.setEmail(email);
            u.setNombreCompleto(denominacion);
            u.setRol(rolContrib);
            u.setContribuyente(guardado);
            u.setActivo(true);
            u.setIntentosFallidos((short) 0);
            usuarioRepository.save(u);
        }

        return guardado;
    }

    private void sembrarFacturasCruzadas(Contribuyente serviciosAndinos,
                                         Contribuyente mariaFernanda,
                                         Contribuyente valleVerde) {
        PuntoVenta pvServicios = obtenerOCrearPuntoVenta(serviciosAndinos);
        PuntoVenta pvMaria = obtenerOCrearPuntoVenta(mariaFernanda);
        PuntoVenta pvValle = obtenerOCrearPuntoVenta(valleVerde);

        AutorizacionFacturacion autServicios = obtenerOCrearAutorizacion(serviciosAndinos, pvServicios);
        AutorizacionFacturacion autMaria = obtenerOCrearAutorizacion(mariaFernanda, pvMaria);
        AutorizacionFacturacion autValle = obtenerOCrearAutorizacion(valleVerde, pvValle);

        LocalDateTime emision = LocalDateTime.of(2026, 7, 15, 10, 0);

        emitirFacturaConCompra(
            serviciosAndinos, pvServicios, autServicios,
            mariaFernanda,
            "Consultoría técnica mensual",
            new BigDecimal("1"), new BigDecimal("3500.00"),
            emision
        );

        emitirFacturaConCompra(
            mariaFernanda, pvMaria, autMaria,
            valleVerde,
            "Venta de mercadería surtida",
            new BigDecimal("10"), new BigDecimal("240.00"),
            emision
        );

        emitirFacturaConCompra(
            valleVerde, pvValle, autValle,
            serviciosAndinos,
            "Provisión de insumos agrícolas",
            new BigDecimal("5"), new BigDecimal("800.00"),
            emision
        );
    }

    private PuntoVenta obtenerOCrearPuntoVenta(Contribuyente c) {
        return puntoVentaRepository.findByContribuyenteIdAndNumero(c.getId(), (short) 0)
            .orElseGet(() -> {
                PuntoVenta pv = new PuntoVenta();
                pv.setContribuyente(c);
                pv.setNumero((short) 0);
                pv.setNombre("Casa matriz");
                pv.setDireccion(c.getDomicilioFiscal());
                return puntoVentaRepository.save(pv);
            });
    }

    private AutorizacionFacturacion obtenerOCrearAutorizacion(Contribuyente c, PuntoVenta pv) {
        return autorizacionRepository
            .findFirstByContribuyenteIdAndPuntoVentaIdAndActivaTrueOrderByFechaFinDesc(c.getId(), pv.getId())
            .orElseGet(() -> {
                AutorizacionFacturacion a = new AutorizacionFacturacion();
                a.setContribuyente(c);
                a.setPuntoVenta(pv);
                a.setModalidad(ModalidadFacturacion.COMPUTARIZADA);
                a.setCuis(hexAleatorio(32));
                a.setCufd(hexAleatorio(32));
                LocalDateTime ahora = LocalDateTime.now();
                a.setFechaInicio(ahora);
                a.setFechaFin(ahora.plusDays(30));
                a.setActiva(true);
                return autorizacionRepository.save(a);
            });
    }

    private void emitirFacturaConCompra(Contribuyente emisor,
                                        PuntoVenta pv,
                                        AutorizacionFacturacion autorizacion,
                                        Contribuyente receptor,
                                        String descripcion,
                                        BigDecimal cantidad,
                                        BigDecimal precioUnitario,
                                        LocalDateTime fechaEmision) {
        Long siguiente = facturaRepository.findMaxNumeroByPuntoVenta(pv.getId()) + 1L;

        BigDecimal total = cantidad.multiply(precioUnitario).setScale(2, RoundingMode.HALF_UP);
        BigDecimal importeIva = total.multiply(new BigDecimal("0.13")).setScale(2, RoundingMode.HALF_UP);
        BigDecimal baseIva = total;

        if (compraFacturaRepository.existsByContribuyenteIdAndEmisorNitAndNumeroFactura(
                receptor.getId(), emisor.getNit(), siguiente)) {
            return;
        }

        Factura f = new Factura();
        f.setContribuyente(emisor);
        f.setPuntoVenta(pv);
        f.setAutorizacion(autorizacion);
        f.setTipo(TipoFactura.COMPRA_VENTA);
        f.setNumero(siguiente);
        f.setFechaEmision(fechaEmision);
        f.setPeriodoAnio((short) fechaEmision.getYear());
        f.setPeriodoMes((short) fechaEmision.getMonthValue());
        f.setReceptorNit(receptor.getNit());
        f.setReceptorRazonSocial(receptor.getDenominacion());
        f.setMoneda("BOB");
        f.setTipoCambio(new BigDecimal("1.0000"));
        f.setSubtotal(total);
        f.setDescuento(BigDecimal.ZERO);
        f.setImporteBaseIva(baseIva);
        f.setImporteExento(BigDecimal.ZERO);
        f.setImporteIva(importeIva);
        f.setTotal(total);

        String cuf = cufGeneratorService.generar(
            emisor.getNit(),
            fechaEmision,
            pv.getNumero(),
            autorizacion.getModalidad(),
            TipoFactura.COMPRA_VENTA,
            siguiente,
            pv.getNumero()
        );
        f.setCuf(cuf);
        f.setQrUrl("http://localhost:5173/verificar-factura/" + cuf);
        f.setEstado(EstadoFactura.VIGENTE);

        DetalleFactura det = new DetalleFactura();
        det.setNumeroLinea((short) 1);
        det.setDescripcion(descripcion);
        det.setUnidadMedida("UNIDAD");
        det.setCantidad(cantidad.setScale(4, RoundingMode.HALF_UP));
        det.setPrecioUnitario(precioUnitario.setScale(4, RoundingMode.HALF_UP));
        det.setSubtotal(total);
        det.setDescuento(BigDecimal.ZERO);
        det.setExento(false);
        f.agregarDetalle(det);

        facturaRepository.save(f);

        CompraFactura cf = new CompraFactura();
        cf.setContribuyente(receptor);
        cf.setEmisorNit(emisor.getNit());
        cf.setEmisorRazonSocial(emisor.getDenominacion());
        cf.setNumeroFactura(siguiente);
        cf.setAutorizacionExterna(cuf);
        cf.setFechaEmision(fechaEmision.toLocalDate());
        cf.setPeriodoAnio((short) fechaEmision.getYear());
        cf.setPeriodoMes((short) fechaEmision.getMonthValue());
        cf.setImporteTotal(total);
        cf.setImporteExento(BigDecimal.ZERO);
        cf.setImporteBaseIva(baseIva);
        cf.setImporteIva(importeIva);
        cf.setEstado(EstadoCompraFactura.REGISTRADA);
        compraFacturaRepository.save(cf);
    }

    private String hexAleatorio(int longitud) {
        byte[] bytes = new byte[longitud / 2];
        RANDOM.nextBytes(bytes);
        StringBuilder sb = new StringBuilder(longitud);
        for (byte b : bytes) {
            sb.append(String.format("%02X", b));
        }
        return sb.toString();
    }
}
