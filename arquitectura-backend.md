# Arquitectura del Backend — Sistema de Gestión Tributaria y Recaudación Fiscal

**INF-266 — Proyecto Final**
Stack: Java 21 · Spring Boot 3 · Spring Data JPA · Spring Security + JWT · PostgreSQL 16 · Flyway · React + Vite · Docker

---

## 1. Justificación de la arquitectura elegida

### Arquitectura en capas sobre un monolito modular

El sistema tiene seis módulos funcionales, 35 entidades y una lógica de negocio concentrada en cálculos tributarios con exigencia transaccional. Para ese perfil, una **arquitectura en capas** (Controller → Service → Repository) dentro de un **monolito modular** es la opción correcta:

* **La complejidad está en el dominio, no en la distribución.** El problema difícil es calcular correctamente el impuesto determinado y la deuda con mantenimiento de valor, no coordinar servicios remotos. Microservicios agregarían consistencia eventual y comunicación entre procesos sin resolver nada del problema real.
* **Las transacciones cruzan módulos.** Presentar una declaración modifica la declaración, el estado del periodo exigible y la consolidación, todo en un único commit. Un monolito lo resuelve con una anotación; una arquitectura distribuida requeriría compensaciones.
* **El plazo y el equipo.** Ocho días y un solo desarrollador de backend. Clean Architecture o Hexagonal exigirían escribir puertos, adaptadores y mapeos entre modelo de dominio y modelo de persistencia: una capa de indirección que solo se paga cuando hay que sustituir infraestructura, cosa que aquí no ocurre.
* **Es la arquitectura idiomática de Spring Boot.** Aprovecha `@RestController`, `@Service`, `@Repository`, `@Transactional` y las convenciones del framework sin luchar contra ellas.

### Desviación respecto al esquema de paquetes propuesto

El esquema convencional de Spring Boot organiza los paquetes **por capa**: `controller/`, `service/`, `repository/`, `entity/` en la raíz. Con 35 entidades y 6 módulos, ese esquema produce un paquete `controller/` con más de veinte clases sin relación entre sí, un `entity/` de 35 clases y ningún límite visible entre módulos. El resultado es un monolito, no un monolito **modular**.

Este proyecto invierte la jerarquía: **el módulo es el paquete de primer nivel y las capas viven dentro de cada módulo**.

| Criterio | Paquetes por capa | Paquetes por módulo *(elegido)* |
|----------|-------------------|-------------------------------|
| Cohesión | Baja: clases de módulos distintos conviven | Alta: todo lo de Declaraciones está junto |
| Acoplamiento | Invisible: cualquier clase puede usar cualquier repositorio | Explícito: las dependencias entre módulos se ven en los `import` |
| Navegación | Trabajar en una HU obliga a saltar entre 6 paquetes | Trabajar en una HU ocurre dentro de un paquete |
| Trazabilidad con el backlog | Ninguna | Directa: un paquete por épica |

Las capas del prompt se conservan íntegramente; lo que cambia es dónde viven. Esto responde además a *Separation of Concerns* en su dimensión vertical (por dominio), no solo horizontal (por capa técnica).

---

## 2. Diagrama general

```
┌──────────────────────────────────────────────────────────────────┐
│                        NAVEGADOR                                 │
│  React 18 + Vite · Redux Toolkit · Ant Design                    │
│  Guards de ruta por rol · Token JWT en cada petición             │
└───────────────────────────────┬──────────────────────────────────┘
                                │ HTTPS · JSON · Authorization: Bearer
                                ▼
┌──────────────────────────────────────────────────────────────────┐
│                    SPRING BOOT 3 — MONOLITO MODULAR              │
│                                                                  │
│  ┌────────────────────────────────────────────────────────────┐  │
│  │ SECURITY FILTER CHAIN                                      │  │
│  │ JwtAuthenticationFilter → valida token → SecurityContext   │  │
│  └───────────────────────────┬────────────────────────────────┘  │
│                              ▼                                   │
│  ┌────────────────────────────────────────────────────────────┐  │
│  │ CAPA CONTROLLER      @RestController                       │  │
│  │ HTTP · @Valid sobre Request DTO · @PreAuthorize por rol    │  │
│  └───────────────────────────┬────────────────────────────────┘  │
│                              ▼                                   │
│  ┌────────────────────────────────────────────────────────────┐  │
│  │ CAPA SERVICE         @Service · @Transactional             │  │
│  │ Reglas de negocio · Autorización por alcance y propiedad   │  │
│  │ Orquestación entre módulos · Escritura de bitácora         │  │
│  └───────────────────────────┬────────────────────────────────┘  │
│                              ▼                                   │
│  ┌────────────────────────────────────────────────────────────┐  │
│  │ CAPA REPOSITORY      @Repository · JpaRepository           │  │
│  │ Acceso a datos · Proyecciones para reportes                │  │
│  └───────────────────────────┬────────────────────────────────┘  │
│                              │                                   │
│  TRANSVERSALES: GlobalExceptionHandler · Bean Validation ·       │
│  Motor de cálculo puro (shared/calculo) · Auditoría · Config     │
└──────────────────────────────┼───────────────────────────────────┘
                               │ JDBC · HikariCP
                               ▼
┌──────────────────────────────────────────────────────────────────┐
│  PostgreSQL 16 — esquema versionado con Flyway                   │
│  Índices únicos parciales · EXCLUDE sobre daterange · DECIMAL    │
└──────────────────────────────────────────────────────────────────┘
```

---

## 3. Estructura de paquetes

```
src/main/java/bo/edu/umss/tributario/
│
├── TributarioApplication.java
│
├── config/                          # Configuración transversal
│   ├── OpenApiConfig.java
│   ├── JacksonConfig.java           # serialización de BigDecimal y fechas
│   ├── CorsConfig.java
│   └── AuditorAwareConfig.java      # usuario actual para @CreatedBy
│
├── security/                        # Infraestructura de seguridad
│   ├── SecurityConfig.java
│   ├── JwtAuthenticationFilter.java
│   ├── JwtService.java
│   ├── CustomUserDetailsService.java
│   ├── CustomUserDetails.java
│   ├── JwtAuthenticationEntryPoint.java   # 401
│   └── CustomAccessDeniedHandler.java     # 403
│
├── shared/                          # Compartido entre módulos
│   ├── exception/
│   │   ├── GlobalExceptionHandler.java
│   │   ├── RecursoNoEncontradoException.java
│   │   ├── ReglaNegocioException.java
│   │   ├── ConflictoRecursoException.java
│   │   ├── AccesoFueraDeAlcanceException.java
│   │   └── ParametroNoConfiguradoException.java
│   ├── validation/
│   │   ├── NitValido.java           # @Constraint personalizado
│   │   ├── NitValidoValidator.java
│   │   └── PeriodoValido.java
│   ├── calculo/                     # ★ MOTOR DE CÁLCULO — sin dependencias
│   │   ├── CalculadoraIva.java
│   │   ├── CalculadoraIt.java
│   │   ├── CalculadoraIue.java
│   │   ├── CalculadoraDeuda.java
│   │   ├── CalculadoraVencimiento.java
│   │   └── model/                   # value objects: ResultadoIva, DetalleDeuda...
│   ├── audit/
│   │   ├── Auditable.java           # @interface para AOP
│   │   └── AuditoriaAspect.java
│   ├── dto/
│   │   ├── PageResponse.java
│   │   └── ApiError.java
│   └── util/
│       ├── PeriodoUtils.java
│       └── MoneyUtils.java          # redondeo HALF_UP a 2 decimales
│
└── modules/
    │
    ├── administracion/
    │   ├── controller/   AuthController, UsuarioController, ImpuestoController,
    │   │                 AlicuotaController, CalendarioController,
    │   │                 ParametroFiscalController, CatalogoController
    │   ├── service/      AuthService, UsuarioService, ImpuestoService,
    │   │                 AlicuotaService, CalendarioVencimientoService,
    │   │                 ParametroFiscalService, CatalogoService
    │   ├── repository/   UsuarioRepository, RolRepository, ImpuestoRepository,
    │   │                 AlicuotaRepository, CalendarioVencimientoRepository,
    │   │                 FeriadoRepository, ValorUfvRepository,
    │   │                 TasaInteresRepository, ParametroMultaRepository,
    │   │                 RegimenTributarioRepository, CategoriaRepository,
    │   │                 TipoContribuyenteRepository, ActividadEconomicaRepository,
    │   │                 EntidadRecaudadoraRepository
    │   ├── entity/       Usuario, Rol, Impuesto, Alicuota, CalendarioVencimiento,
    │   │                 Feriado, ValorUfv, TasaInteres, ParametroMulta,
    │   │                 RegimenTributario, CategoriaContribuyente,
    │   │                 TipoContribuyente, ActividadEconomica, EntidadRecaudadora
    │   ├── dto/
    │   │   ├── request/  LoginRequest, CrearUsuarioRequest, CrearImpuestoRequest,
    │   │   │             CrearAlicuotaRequest, CalendarioRequest, CargaUfvRequest
    │   │   ├── response/ UsuarioResponse, ImpuestoResponse, AlicuotaResponse,
    │   │   │             CatalogoResponse
    │   │   └── auth/     AuthResponse, UsuarioAutenticadoResponse
    │   └── mapper/       UsuarioMapper, ImpuestoMapper, AlicuotaMapper
    │
    ├── contribuyente/
    │   ├── controller/   ContribuyenteController, ObligacionController,
    │   │                 ReceptorFrecuenteController
    │   ├── service/      ContribuyenteService, ObligacionService,
    │   │                 PeriodoObligacionService, ReceptorFrecuenteService
    │   ├── repository/   ContribuyenteRepository, ObligacionRepository,
    │   │                 PeriodoObligacionRepository, ReceptorFrecuenteRepository
    │   ├── entity/       Contribuyente, Obligacion, PeriodoObligacion,
    │   │                 ReceptorFrecuente
    │   ├── dto/          request/ · response/
    │   └── mapper/       ContribuyenteMapper, ObligacionMapper
    │
    ├── declaracion/
    │   ├── controller/   ProductoController, FacturaController,
    │   │                 ConsolidacionController, DeclaracionController
    │   ├── service/      ProductoService, FacturaService, ConsolidacionService,
    │   │                 DeclaracionService, DeclaracionIvaService,
    │   │                 DeclaracionItService, DeclaracionIueService
    │   ├── repository/   ProductoRepository, FacturaRepository,
    │   │                 FacturaDetalleRepository, ConsolidacionPeriodoRepository,
    │   │                 DeclaracionRepository, DeclaracionIvaRepository,
    │   │                 DeclaracionItRepository, DeclaracionIueRepository
    │   ├── entity/       Producto, Factura, FacturaDetalle, ConsolidacionPeriodo,
    │   │                 Declaracion, DeclaracionIva, DeclaracionIt, DeclaracionIue
    │   ├── dto/          request/ · response/
    │   └── mapper/       FacturaMapper, DeclaracionMapper, ProductoMapper
    │
    ├── pago/
    │   ├── controller/   BoletaPagoController, PagoController
    │   ├── service/      BoletaPagoService, PagoService, DeudaService
    │   ├── repository/   BoletaPagoRepository, PagoRepository
    │   ├── entity/       BoletaPago, Pago
    │   ├── dto/          request/ · response/
    │   └── mapper/       BoletaPagoMapper, PagoMapper
    │
    ├── fiscalizacion/
    │   ├── controller/   InconsistenciaController, OrdenVerificacionController,
    │   │                 VistaCargoController, AuditoriaController
    │   ├── service/      DeteccionOmisosService, DeteccionInconsistenciasService,
    │   │                 InconsistenciaService, OrdenVerificacionService,
    │   │                 AlcanceAutorizacionService, VistaCargoService,
    │   │                 AuditoriaService
    │   ├── repository/   InconsistenciaRepository, OrdenVerificacionRepository,
    │   │                 OrdenAlcanceRepository, VistaCargoRepository,
    │   │                 VistaCargoObservacionRepository, AuditoriaRepository
    │   ├── entity/       Inconsistencia, OrdenVerificacion, OrdenAlcance,
    │   │                 VistaCargo, VistaCargoObservacion, Auditoria
    │   ├── dto/          request/ · response/
    │   └── mapper/       OrdenVerificacionMapper, InconsistenciaMapper
    │
    └── reporte/
        ├── controller/   ReporteController
        ├── service/      ReporteRecaudacionService, ReporteOmisosService,
        │                 ExtractoTributarioService, ExportacionService
        ├── repository/   ReporteRepository        # consultas nativas/proyecciones
        └── dto/          response/                # sin entity ni mapper propios
```

### Regla de dependencia entre módulos

Los módulos se comunican **service → service**, nunca `repository` de un módulo desde otro. Dirección permitida:

```
reporte ─────────► todos (solo lectura)
fiscalizacion ───► declaracion, contribuyente, pago, administracion
pago ────────────► declaracion, administracion
declaracion ─────► contribuyente, administracion
contribuyente ───► administracion
administracion ──► (no depende de nadie)
```

`administracion` es la base y no conoce a los demás. `declaracion` no importa nada de `fiscalizacion`: el módulo fiscalizador lee al declarante, no al revés. Esta unidireccionalidad evita ciclos y hace el grafo de dependencias verificable con solo mirar los `import`.

---

## 4. Responsabilidad de cada capa

| Capa | Responsabilidad | Lo que NO debe hacer |
|------|----------------|----------------------|
| **Controller** | Exponer endpoints REST, recibir Request DTO, disparar `@Valid`, delegar al servicio, devolver Response DTO con su código HTTP. Autorización gruesa por rol con `@PreAuthorize`. | Contener reglas de negocio, acceder a repositorios, capturar excepciones de negocio (las maneja el handler global), devolver entidades. |
| **Service** | Reglas de negocio, orquestación, límites transaccionales, autorización fina por propiedad y alcance, invocación del motor de cálculo, registro en bitácora. | Conocer HTTP (nada de `HttpServletRequest`, `ResponseEntity` ni códigos de estado), construir SQL. |
| **Repository** | Acceso a datos mediante `JpaRepository`, consultas derivadas, `@Query` cuando haga falta, proyecciones para reportes. | Contener lógica de negocio, mapear a DTO. |
| **Entity** | Modelo de persistencia: mapeo JPA de las 35 tablas, relaciones y restricciones. | Salir del backend hacia la API, contener lógica de aplicación o dependencias de Spring. |
| **DTO** | Contrato con el frontend: qué entra y qué sale de la API. | Contener lógica; son estructuras de datos (`record` de Java). |
| **Mapper** | Traducir Entity ↔ DTO. | Consultar la base de datos o aplicar reglas de negocio. |
| **Security** | Autenticación, emisión y validación de JWT, cadena de filtros, resolución del usuario autenticado. | Autorizar por datos del dominio: eso pertenece al Service. |
| **Config** | Beans de configuración: CORS, Jackson, OpenAPI, auditoría. | Lógica de negocio. |
| **Exception** | Jerarquía de excepciones propias y traducción a respuestas HTTP estandarizadas. | — |
| **Validation** | Validadores personalizados de Bean Validation (formato de NIT, periodo válido). | Validar reglas de negocio que requieran consultar la base. |
| **Util / Calculo** | Funciones puras y reutilizables. El paquete `shared/calculo` contiene el motor tributario **sin ninguna dependencia de Spring, JPA ni repositorios**. | Acceder a datos. Recibe los parámetros ya resueltos. |

### El motor de cálculo como componente aislado

Los requerimientos no funcionales exigen que el motor de cálculo tributario esté aislado y cubierto por pruebas unitarias. El diseño lo cumple literalmente: `shared/calculo` contiene clases con métodos puros que reciben valores y devuelven resultados.

```java
// Sin Spring, sin JPA, sin base de datos: unitariamente testeable
public final class CalculadoraIva {

    public ResultadoIva determinar(BigDecimal debitoFiscal,
                                   BigDecimal creditoFiscal,
                                   BigDecimal creditoPeriodoAnterior) {
        BigDecimal creditoTotal = creditoFiscal.add(creditoPeriodoAnterior);
        BigDecimal diferencia   = debitoFiscal.subtract(creditoTotal);

        return diferencia.signum() > 0
            ? ResultadoIva.aFavorDelFisco(diferencia)
            : ResultadoIva.aFavorDelContribuyente(diferencia.negate());
    }
}
```

El servicio es quien resuelve la alícuota vigente y la UFV consultando los repositorios, y luego llama a la calculadora. Esta separación es lo que permite escribir pruebas de JUnit sin levantar el contexto de Spring ni una base de datos, y es la razón por la que las pruebas del componente más crítico son baratas de escribir.

---

## 5. Flujo completo de una petición

### Caso exitoso — presentar declaración de IVA

```
1. React                POST /api/declaraciones/iva
                        Authorization: Bearer <jwt>
                        Body: { periodoObligacionId, debitoFiscal, creditoFiscal }
        ↓
2. JwtAuthenticationFilter
                        Extrae y valida el token, carga UserDetails,
                        puebla el SecurityContext. Token inválido → 401.
        ↓
3. DeclaracionController
                        @PreAuthorize("hasRole('CONTRIBUYENTE')")
                        @Valid sobre PresentarDeclaracionIvaRequest → 400 si falla
        ↓
4. DeclaracionService   @Transactional
                        a. Verifica que el periodo pertenece al contribuyente
                           autenticado → 403 si no
                        b. Verifica que no exista declaración vigente del
                           periodo → 409 si existe
                        c. Verifica que el periodo esté consolidado → 409
                        d. Resuelve la alícuota vigente en el periodo
                           (AlicuotaService) → 500 si no está configurada
        ↓
5. shared/calculo       CalculadoraIva.determinar(...)  ← función pura
                        CalculadoraVencimiento.esFueraDePlazo(...)
        ↓
6. Repositories         declaracionRepository.save(...)
                        declaracionIvaRepository.save(...)
                        periodoObligacionRepository → estado = DECLARADO
                        auditoriaRepository.save(...)
                        ── todo dentro del MISMO commit ──
        ↓
7. PostgreSQL           COMMIT
        ↓
8. DeclaracionMapper    Entity → DeclaracionResponse
        ↓
9. Controller           201 Created + Location + DeclaracionResponse
        ↓
10. React               Redux Toolkit: thunk fulfilled → actualiza el store
```

### Flujo de error y validación

```
Excepción lanzada en cualquier capa
        ↓
Rollback automático de la transacción (excepciones no verificadas)
        ↓
GlobalExceptionHandler  @RestControllerAdvice
        ↓
Traducción a ProblemDetail (RFC 7807) con su código HTTP
        ↓
{ "type": "...", "title": "Declaración duplicada",
  "status": 409, "detail": "...", "numeroTramiteExistente": "..." }
        ↓
React: el thunk cae en rejected → Redux almacena el error → la UI lo muestra
```

**Ningún controlador captura excepciones de negocio.** El servicio lanza, el handler global traduce. Esto elimina bloques `try/catch` repetidos (DRY) y centraliza el contrato de errores de toda la API.

---

## 6. Seguridad — Spring Security y JWT

### Componentes

| Clase | Responsabilidad |
|-------|----------------|
| `SecurityConfig` | Cadena de filtros, sesión `STATELESS`, reglas por ruta, `@EnableMethodSecurity` |
| `JwtService` | Emisión y validación del token, extracción de claims |
| `JwtAuthenticationFilter` | Filtro que se ejecuta una vez por petición: lee el header, valida y puebla el `SecurityContext` |
| `CustomUserDetailsService` | Carga el usuario desde la base y verifica su estado activo |
| `CustomUserDetails` | Envuelve el `Usuario`; expone `contribuyenteId` para las verificaciones de propiedad |
| `JwtAuthenticationEntryPoint` | Devuelve 401 ante ausencia o invalidez del token |
| `CustomAccessDeniedHandler` | Devuelve 403 ante falta de permisos |

### Contraseñas

`BCryptPasswordEncoder` como bean de `SecurityConfig`. El hash nunca se expone en ningún DTO: los DTO de respuesta de usuario no incluyen el campo.

### Tres niveles de autorización

Este es el punto donde el diseño se aparta de un CRUD con roles, y donde importa la separación de responsabilidades.

**Nivel 1 — por rol (infraestructura, en Security).**
Autorización gruesa, resuelta por Spring Security:

```java
@PreAuthorize("hasRole('ADMINISTRADOR')")
public ResponseEntity<AlicuotaResponse> crearAlicuota(...)
```

**Nivel 2 — por propiedad (negocio, en Service).**
Un contribuyente solo accede a sus propios datos. No es una regla de rol: dos usuarios con el mismo rol tienen permisos distintos según a qué fila apunten. Vive en el servicio:

```java
if (!declaracion.getContribuyente().getId().equals(usuarioActual.getContribuyenteId())) {
    throw new AccesoDenegadoException("La declaración no pertenece al contribuyente");
}
```

**Nivel 3 — por alcance de orden (negocio, en Service).**
El fiscalizador accede al detalle de un contribuyente únicamente si tiene una orden de verificación vigente que comprenda ese impuesto y ese periodo. Es una decisión **dirigida por datos**: depende del contenido de la tabla `orden_alcance`, que cambia en tiempo de ejecución.

```java
@Service
@RequiredArgsConstructor
public class AlcanceAutorizacionService {

    private final OrdenAlcanceRepository ordenAlcanceRepository;

    public void verificarAcceso(Long fiscalizadorId, Long contribuyenteId,
                                Long impuestoId, Integer anio, Integer numeroPeriodo) {
        boolean autorizado = ordenAlcanceRepository.existeAlcanceVigente(
                fiscalizadorId, contribuyenteId, impuestoId, anio, numeroPeriodo);

        if (!autorizado) {
            throw new AccesoFueraDeAlcanceException(
                "Sin orden de verificación vigente para el impuesto y periodo solicitados");
        }
    }
}
```

**Por qué el nivel 3 no va en Spring Security.** `@PreAuthorize` con SpEL puede invocar beans, pero meter una consulta de dominio dentro de una expresión de anotación oculta lógica de negocio en la configuración de seguridad, la vuelve difícil de probar y rompe la separación de responsabilidades. La autenticación y la autorización por rol son infraestructura; **la autorización por datos del dominio es una regla de negocio y pertenece al servicio.**

Consecuencia práctica: es imposible saltarse la verificación accediendo por URL directa, porque no la aplica el enrutamiento sino el servicio, que se ejecuta siempre.

### Registro obligatorio en bitácora

Toda consulta al detalle bajo una orden escribe en `auditoria` indicando la orden que la habilitó. El registro ocurre en la misma transacción de lectura del servicio.

---

## 7. Estrategia de DTOs

### Por qué no exponer entidades JPA

1. **Fuga de datos sensibles.** `Usuario` contiene `passwordHash`. Serializar la entidad lo expone.
2. **Serialización de relaciones perezosas.** Jackson intenta serializar una relación `LAZY` fuera de la transacción y falla, o dispara consultas adicionales (problema N+1).
3. **Recursión infinita.** Relaciones bidireccionales como `Factura ↔ FacturaDetalle` producen bucles al serializar.
4. **Acoplamiento del contrato al esquema.** Renombrar una columna rompería el frontend. El DTO desacopla la API de la base de datos.
5. **Escrituras no deseadas.** Recibir una entidad como cuerpo de la petición permitiría que el cliente modifique campos que no debería tocar (por ejemplo, el estado de una declaración).

### Cuándo usar cada tipo

| Tipo | Ubicación | Uso | Ejemplo |
|------|-----------|-----|---------|
| **Request DTO** | `dto/request/` | Entrada de la API. Solo campos que el cliente puede enviar. Lleva las anotaciones de Bean Validation. | `PresentarDeclaracionIvaRequest` |
| **Response DTO** | `dto/response/` | Salida de la API. Solo campos que el cliente debe ver, ya calculados y aplanados. | `DeclaracionResponse` |
| **Auth DTO** | `dto/auth/` | Autenticación: credenciales, token e identidad del usuario. Se separa porque su ciclo de vida y su sensibilidad difieren del resto. | `LoginRequest`, `AuthResponse` |

Se implementan como `record` de Java 21: inmutables, concisos y sin necesidad de generar getters.

```java
public record PresentarDeclaracionIvaRequest(
    @NotNull(message = "El periodo es obligatorio")
    Long periodoObligacionId,

    @NotNull @PositiveOrZero @Digits(integer = 12, fraction = 2)
    BigDecimal debitoFiscal,

    @NotNull @PositiveOrZero @Digits(integer = 12, fraction = 2)
    BigDecimal creditoFiscal
) {}
```

**Un Request DTO por operación, no uno por entidad.** Registrar un contribuyente y darlo de baja son operaciones con campos y validaciones distintas; compartir un DTO obligaría a marcar todo como opcional y perder las validaciones.

---

## 8. Mappers — MapStruct

### Comparación

| | MapStruct | Mapeo manual |
|---|---|---|
| Ventajas | Genera el código en compilación (sin reflexión, sin costo en ejecución); errores de mapeo detectados al compilar; elimina decenas de métodos repetitivos | Cero configuración; control total; sin dependencias |
| Desventajas | Configuración del procesador de anotaciones; conflicto de orden con Lombok si no se declara el binding | Volumen: con 35 entidades y ~50 DTOs son cientos de líneas mecánicas propensas a olvidos al agregar un campo |

### Recomendación: MapStruct

Con este volumen de entidades, el mapeo manual consumiría horas en código sin valor y —lo más riesgoso— al agregar un campo nuevo es fácil olvidar actualizar el mapper, produciendo respuestas incompletas que no fallan en compilación. MapStruct convierte ese olvido en un error de compilación.

**Advertencia de configuración.** MapStruct y Lombok compiten por el orden del procesamiento de anotaciones. Si MapStruct se ejecuta antes de que Lombok genere los getters, produce mappers vacíos que compilan pero devuelven todos los campos en nulo. La solución es declarar `lombok-mapstruct-binding` en el `annotationProcessorPath`. Conviene resolverlo el primer día con una entidad de prueba, no descubrirlo con el proyecto avanzado.

```java
@Mapper(componentModel = "spring")
public interface DeclaracionMapper {

    @Mapping(target = "nitContribuyente", source = "contribuyente.nit")
    @Mapping(target = "codigoImpuesto",   source = "impuesto.codigo")
    DeclaracionResponse toResponse(Declaracion declaracion);

    List<DeclaracionResponse> toResponseList(List<Declaracion> declaraciones);
}
```

**Si en el primer día la configuración da problemas, el mapeo manual es un repliegue válido**: cuesta más código pero no bloquea el avance. La decisión no debe consumir más de una mañana.

---

## 9. Manejo de excepciones

### Jerarquía

```
RuntimeException
└── AppException (base del proyecto)
    ├── RecursoNoEncontradoException        → 404
    ├── ConflictoRecursoException           → 409
    ├── ReglaNegocioException               → 400
    ├── AccesoDenegadoException             → 403
    ├── AccesoFueraDeAlcanceException       → 403
    └── ParametroNoConfiguradoException     → 500
```

Todas extienden `RuntimeException`, lo que garantiza el rollback automático de la transacción sin configuración adicional.

### Manejador global con ProblemDetail

Spring Boot 3 incorpora `ProblemDetail` (RFC 7807), el estándar de respuestas de error HTTP. Se usa en lugar de una clase propia:

```java
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ConflictoRecursoException.class)
    public ProblemDetail handleConflicto(ConflictoRecursoException ex) {
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, ex.getMessage());
        pd.setTitle("Conflicto con el estado actual del recurso");
        pd.setProperty("timestamp", Instant.now());
        return pd;
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail handleValidacion(MethodArgumentNotValidException ex) {
        Map<String, String> errores = ex.getBindingResult().getFieldErrors().stream()
            .collect(Collectors.toMap(FieldError::getField,
                                      FieldError::getDefaultMessage,
                                      (a, b) -> a));
        ProblemDetail pd = ProblemDetail.forStatus(HttpStatus.BAD_REQUEST);
        pd.setTitle("Datos de entrada inválidos");
        pd.setProperty("errores", errores);
        return pd;
    }
}
```

### Códigos y casos del proyecto

| Código | Significado | Casos concretos |
|--------|-------------|-----------------|
| **400** | Entrada inválida o regla de negocio violada | NIT con formato incorrecto, alícuota fuera del rango 0–100, importe negativo, periodo inexistente |
| **401** | No autenticado | Token ausente, expirado o alterado; credenciales incorrectas; cuenta bloqueada por intentos fallidos |
| **403** | Autenticado pero sin permiso | Contribuyente accediendo a la declaración de otro; fiscalizador consultando un periodo fuera del alcance de su orden; rol insuficiente |
| **404** | Recurso inexistente | Contribuyente, declaración, boleta u orden con identificador no encontrado |
| **409** | Conflicto con el estado actual | NIT duplicado; segunda declaración del mismo impuesto y periodo; emisión de factura en un periodo consolidado; obligación duplicada; alícuota con vigencia solapada |
| **500** | Error interno | Falta el valor de UFV de una fecha requerida; alícuota no configurada para el periodo |

**El 403 distingue dos causas distintas** —falta de rol y falta de alcance— con mensajes diferentes. En la defensa esa distinción demuestra que la autorización es más fina que un simple control por rol.

**Ninguna excepción se traga en silencio.** Nunca un `catch` vacío ni un mensaje genérico: la falta del valor de UFV devuelve 500 con un mensaje explícito de parámetro no configurado, en lugar de calcular con un valor por defecto y producir un importe incorrecto.

---

## 10. Estrategia de validaciones

Las validaciones se distribuyen en tres niveles, cada uno con lo que le corresponde. La regla es simple: **una validación va en el nivel más bajo que pueda ejecutarla con la información disponible.**

### Nivel 1 — Bean Validation en los Request DTO

Formato y presencia. No requiere consultar la base de datos.

```java
public record CrearContribuyenteRequest(
    @NotBlank @NitValido
    String nit,

    @NotBlank @Size(max = 150)
    String denominacion,

    @NotBlank @Size(max = 200)
    String domicilioFiscal,

    @NotNull @Past
    LocalDate fechaInicioActividades,

    @NotNull
    Long tipoContribuyenteId,

    @NotNull
    Long regimenId,

    @Email
    String email
) {}
```

Anotaciones habituales del proyecto: `@NotNull`, `@NotBlank`, `@Email`, `@Pattern`, `@Positive`, `@PositiveOrZero`, `@Digits`, `@Size`, `@Past`, `@Min`, `@Max`. Se activan con `@Valid` en el parámetro del controlador.

Validadores personalizados en `shared/validation`: `@NitValido` para el formato del NIT y `@PeriodoValido` para la combinación año/número de periodo.

### Nivel 2 — Reglas de negocio en el Service

Toda validación que necesite consultar el estado del sistema. Bean Validation **no puede** expresarlas porque no tiene acceso a la base de datos:

* El NIT no debe existir en el padrón.
* No debe haber otra declaración vigente del mismo impuesto y periodo.
* El periodo debe estar consolidado antes de declarar.
* El impuesto debe ser compatible con el régimen del contribuyente.
* No se emiten facturas en un periodo ya consolidado.
* La nueva alícuota no debe solaparse con una vigencia existente.

### Nivel 3 — Restricciones en la base de datos

Última línea de defensa contra condiciones de carrera. Dos peticiones simultáneas pueden pasar ambas la validación del servicio y llegar juntas al `INSERT`; solo la restricción de base de datos lo impide:

* Índice único sobre `contribuyente.nit`.
* Índice único parcial: una sola obligación `VIGENTE` por contribuyente e impuesto.
* Índice único parcial: una sola declaración no rectificada por contribuyente, impuesto y periodo.
* Restricción `EXCLUDE` con `daterange` contra el solapamiento de alícuotas.
* `CHECK` de rangos: alícuota entre 0 y 100, importes no negativos, dígito de NIT entre 0 y 9.

**Validar en el servicio no exime de la restricción en la base.** El servicio produce el mensaje de error legible; la base garantiza la integridad.

---

## 11. Transacciones

### Reglas

| Situación | Anotación | Motivo |
|-----------|-----------|--------|
| Consulta (listar, buscar, obtener, reportes) | `@Transactional(readOnly = true)` | Evita el chequeo de cambios de Hibernate y permite optimizaciones del driver |
| Escritura simple (crear, actualizar, eliminar) | `@Transactional` | Atomicidad y rollback automático |
| Escritura que toca varias entidades | `@Transactional` en el método del servicio que orquesta | Todo el conjunto confirma o revierte junto |
| Métodos de controlador | Sin anotación | La transacción pertenece a la capa de servicio |

**El límite transaccional es el método público del servicio.** Nunca el controlador ni el repositorio.

### Transacciones críticas del proyecto

Estas tres son las que no pueden fallar parcialmente. Si alguna se rompe a la mitad, el sistema queda con datos inconsistentes que ninguna pantalla mostrará como error.

**1. Presentar una declaración**

```java
@Transactional
public DeclaracionResponse presentarIva(PresentarDeclaracionIvaRequest req, Long contribuyenteId) {
    // ... validaciones y cálculo ...
    Declaracion declaracion = declaracionRepository.save(nueva);
    declaracionIvaRepository.save(detalle);
    periodo.setEstado(EstadoPeriodo.DECLARADO);   // ← misma transacción
    periodoObligacionRepository.save(periodo);
    auditoriaService.registrar(...);              // ← misma transacción
    return declaracionMapper.toResponse(declaracion);
}
```

El estado del periodo es un dato derivado almacenado por rendimiento. Si se actualizara en un proceso posterior, un fallo intermedio dejaría periodos marcados como `PENDIENTE` con una declaración presentada, y el reporte de omisos acusaría a contribuyentes que sí declararon.

**2. Registrar un pago.** El pago, la actualización del saldo pendiente de la boleta y el cambio de estado de la declaración a `PAGADA` van en un único commit. Un pago acreditado con la boleta sin actualizar es un error contable.

**3. Consolidar un periodo.** El cálculo de totales y el bloqueo del periodo ocurren juntos; de lo contrario podrían emitirse facturas entre ambos pasos y los totales quedarían obsoletos.

### Rollback

Spring revierte automáticamente ante excepciones **no verificadas** (`RuntimeException` y sus derivadas). Como todas las excepciones del proyecto extienden `RuntimeException`, el rollback funciona sin configuración adicional. Ante una excepción verificada habría que declarar `@Transactional(rollbackFor = Exception.class)`; el diseño evita esa situación por completo.

### Dos advertencias de implementación

**Autoinvocación.** Llamar a un método `@Transactional` desde otro método de la misma clase no activa la transacción, porque Spring aplica la anotación mediante un proxy que la llamada interna no atraviesa. Si dos métodos transaccionales deben componerse, uno debe estar en otro bean.

**Transacciones de lectura largas.** Los reportes que recorren muchos periodos deben usar `readOnly = true` y proyecciones, no cargar entidades completas. Una transacción de lectura prolongada sobre entidades gestionadas consume memoria innecesariamente.

---

## 12. Principios de diseño aplicados

| Principio | Cómo se cumple |
|-----------|----------------|
| **Responsabilidad única (S)** | Cada capa tiene una razón para cambiar: el controlador cambia si cambia el contrato HTTP; el servicio, si cambia una regla tributaria; el repositorio, si cambia el acceso a datos. `AlcanceAutorizacionService` existe como clase propia porque autorizar por alcance es una responsabilidad distinta de gestionar órdenes. |
| **Abierto/cerrado (O)** | Agregar un impuesto nuevo significa agregar una calculadora en `shared/calculo` y una entidad subtipo, sin modificar el flujo de presentación de declaraciones. Las alícuotas y calendarios son datos, no código: cambiar la norma no cambia el sistema. |
| **Sustitución de Liskov (L)** | Los subtipos de declaración (`DeclaracionIva`, `DeclaracionIt`, `DeclaracionIue`) comparten el supertipo `Declaracion` y son intercambiables allí donde se opera con lo común: número de trámite, estado, vencimiento. |
| **Segregación de interfaces (I)** | Los repositorios exponen solo los métodos que cada módulo necesita; no existe un repositorio genérico con operaciones que nadie usa. Los DTO son específicos por operación, no contratos amplios con campos opcionales. |
| **Inversión de dependencias (D)** | Los servicios dependen de las abstracciones de `JpaRepository`, no de implementaciones JDBC. La inyección por constructor hace las dependencias explícitas y permite sustituirlas por dobles de prueba. |
| **DRY** | El motor de cálculo se escribe una vez y lo usan declaraciones, pagos y fiscalización. El manejo de errores se centraliza en el handler global en lugar de repetirse en cada controlador. Los mappers eliminan la conversión repetida. |
| **KISS** | Arquitectura en capas en lugar de Hexagonal; monolito en lugar de microservicios; JPA en lugar de una capa de abstracción propia; sin CQRS ni eventos. Cada elección descarta indirección que el problema no exige. |
| **Separation of Concerns** | Horizontal por capas y vertical por módulos. El controlador no sabe de SQL, el servicio no sabe de HTTP, el motor de cálculo no sabe de nada excepto aritmética. |
| **Alta cohesión** | Todo lo relativo a Declaraciones vive en un paquete: entidades, servicios, controladores y DTO. Trabajar en una historia de usuario no obliga a recorrer el proyecto entero. |
| **Bajo acoplamiento** | Los módulos se comunican service → service, nunca repositorio a repositorio. La dependencia es unidireccional y sin ciclos: `administracion` no conoce a ninguno de los demás. |

---

## 13. Buenas prácticas y recomendaciones de implementación

### Reglas no negociables

1. **`BigDecimal` en todo importe**, mapeado a `@Column(precision = 14, scale = 2)`. Nunca `double` ni `float`. Comparar con `compareTo`, jamás con `equals`: `new BigDecimal("1.0").equals(new BigDecimal("1.00"))` devuelve `false`.
2. **Redondeo explícito** con `RoundingMode.HALF_UP` a dos decimales, centralizado en `MoneyUtils`. El redondeo se aplica al importe final, no en cada operación intermedia.
3. **Ninguna entidad JPA cruza la frontera del controlador**, ni como entrada ni como salida.
4. **Relaciones `@ManyToOne` siempre `FetchType.LAZY`.** El valor por defecto es `EAGER` y provoca consultas innecesarias en cascada.
5. **Toda operación de escritura registra en bitácora** dentro de la misma transacción. Conviene resolverlo con un aspecto (`@Auditable`) desde el Sprint 1, no agregarlo módulo por módulo al final.
6. **La alícuota y la UFV se resuelven por la fecha del periodo declarado**, nunca por `LocalDate.now()`. Es el error más fácil de cometer y el más difícil de detectar sin una prueba específica.

### Orden de implementación sugerido

1. Proyecto base, Docker Compose con PostgreSQL, primera migración de Flyway.
2. Módulo `administracion` completo (seguridad, usuarios, impuestos, alícuotas, calendario). Todo lo demás depende de él.
3. **Motor de cálculo con sus pruebas de JUnit**, antes que las pantallas que lo consumen. Es el componente con mayor consecuencia de error y el más barato de probar.
4. Módulo `contribuyente`, incluida la generación de periodos exigibles.
5. Módulo `declaracion` (facturación, consolidación, declaraciones).
6. Módulos `pago`, `fiscalizacion` y `reporte`.

### Pruebas mínimas

* **Motor de cálculo:** determinación del IVA con saldo a favor del fisco y a favor del contribuyente; cálculo del IT; composición de la deuda; vencimiento resuelto para las diez terminaciones de NIT.
* **Autorización:** prueba negativa de que un fiscalizador sin orden vigente recibe 403, y de que con una orden que no cubre el periodo también lo recibe.
* **Integridad:** intento de declaración duplicada del mismo periodo devuelve 409.

### Riesgos técnicos identificados

| Riesgo | Mitigación |
|--------|------------|
| La configuración de MapStruct con Lombok produce mappers vacíos que compilan | Verificar con una entidad de prueba el primer día; si falla, replegarse a mapeo manual |
| Spring Security con JWT consume más tiempo del previsto en el Sprint 1 | Comenzar con autenticación básica funcionando y agregar JWT después; la autorización por alcance del Sprint 3 no se negocia |
| El estado derivado del periodo se desincroniza | Actualizarlo únicamente dentro de la transacción que lo provoca; nunca en un proceso posterior |
| Fallo del entorno durante la defensa | Levantar Docker Compose el primer día, no el último |
