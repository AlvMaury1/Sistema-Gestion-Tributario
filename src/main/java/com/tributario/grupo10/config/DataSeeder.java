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
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;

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
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        seedRoles();
        seedRegimenes();
        seedCategorias();
        seedTiposContribuyente();
        seedActividadesEconomicas();
        seedImpuestosYAlicuotas();
        seedFeriados2026();
        seedUsuarioAdmin();
        log.info("Seed inicial completado");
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
}
