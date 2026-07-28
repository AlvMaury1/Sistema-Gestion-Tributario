# Sistema de Gestión Tributaria y Recaudación Fiscal — Grupo 10

Proyecto Final de **Taller Técnico Superior** (INF-266). Sistema para automatizar declaraciones, pagos y fiscalización tributaria en el marco de la Ley 843 y el Código Tributario Boliviano (Ley 2492).

**Stack:** Java 17 · Spring Boot · Spring Data JPA · Spring Security + JWT · PostgreSQL 16 · React + Vite · Docker

**Base package:** `com.tributario.grupo10`

---

## Sprint 1 — Padrón operativo (en curso)

**Objetivo:** Un administrador se autentica, parametriza impuestos con sus alícuotas y calendario de vencimientos, y registra contribuyentes con sus obligaciones — quedando los periodos exigibles generados con su fecha de vencimiento calculada.

**Historias de Usuario del Sprint 1:**

| # | HU | Épica |
|---|---|---|
| 1 | Iniciar y cerrar sesión | Administración |
| 2 | Gestionar usuarios y roles | Administración |
| 3 | Configurar impuestos y alícuotas | Administración |
| 4 | Registrar contribuyente en el padrón | Contribuyentes |
| 5 | Asignar régimen tributario y categoría | Contribuyentes |
| 6 | Asignar obligaciones tributarias | Contribuyentes |
| 7 | Buscar y consultar contribuyentes | Contribuyentes |
| 8 | Dar de baja o reactivar un contribuyente | Contribuyentes |

---

## Estado actual

### ✅ Completado

- **Estructura de paquetes** por módulo (`administracion/`, `contribuyente/`, `shared/`, `security/`, `config/`).
- **Modelo de datos Sprint 1**: 14 tablas documentadas en:
  - `docs/db/sprint1.dbml` — modelo relacional (dbdiagram.io)
  - `docs/db/diccionario_datos.md` — diccionario de datos por tabla/columna
- **Config JPA + Postgres**: `application.yaml` con `ddl-auto=update` (Opción B: Hibernate genera schema en dev, se congela en Flyway al cierre del Sprint).
- **Infraestructura de auditoría**:
  - `shared/audit/AuditableEntity` (@MappedSuperclass con `created_in`, `created_by`, `updated_in`, `updated_by`, `deleted_in`, `deleted_by`, `deleted`)
  - `config/AuditProvider` (implementa `AuditorAware<Long>`)
  - `config/JpaAuditingConfig` (@EnableJpaAuditing)
- **14 entidades JPA + 5 enums** creadas:
  - **Catálogos (sin AuditableEntity):** `Rol`, `RegimenTributario`, `CategoriaContribuyente`, `TipoContribuyente`, `ActividadEconomica`, `Impuesto`, `CalendarioVencimiento`, `Feriado`
  - **Transaccionales (con AuditableEntity):** `Alicuota`, `Usuario`, `Contribuyente`, `Obligacion`
  - **Sistema:** `PeriodoObligacion`, `Auditoria`

### ⏳ Pendiente por HU

#### Transversal (bloquea al resto)

- [ ] **Excepciones**: `shared/exception/`
  - `AppException` (base)
  - `RecursoNoEncontradoException` → 404
  - `ConflictoRecursoException` → 409
  - `ReglaNegocioException` → 400
  - `AccesoDenegadoException` → 403
  - `ParametroNoConfiguradoException` → 500
  - `GlobalExceptionHandler` con `@RestControllerAdvice` que traduce a `ProblemDetail` (RFC 7807)
- [ ] **DTOs compartidos**: `shared/dto/PageResponse`, `shared/dto/ApiError`
- [ ] **Validadores custom**: `shared/validation/NitValido` (regex `^[0-9]{5,15}$`), `shared/validation/PeriodoValido`
- [ ] **Motor de cálculo de vencimientos**: `shared/calculo/CalculadoraVencimiento` — resuelve fecha desde `calendario_vencimiento` + último dígito NIT y corre a día hábil si cae en `feriado`. **Sin dependencias de Spring/JPA. Testeable con JUnit puro.**

#### HU 1 — Iniciar y cerrar sesión

- [ ] `security/SecurityConfig` (STATELESS, cadena de filtros, `@EnableMethodSecurity`)
- [ ] `security/JwtService` (emisión/validación de token)
- [ ] `security/JwtAuthenticationFilter`
- [ ] `security/CustomUserDetailsService` + `CustomUserDetails` (implementa `AuditProvider.AuditablePrincipal`)
- [ ] `security/JwtAuthenticationEntryPoint` (401) + `CustomAccessDeniedHandler` (403)
- [ ] `BCryptPasswordEncoder` como bean
- [ ] `administracion/dto/auth/LoginRequest`, `AuthResponse`, `UsuarioAutenticadoResponse`
- [ ] `administracion/controller/AuthController` (`POST /api/auth/login`, `POST /api/auth/logout`)
- [ ] `administracion/service/AuthService`
- [ ] Bloqueo por intentos fallidos (incrementa `intentos_fallidos`, setea `fecha_bloqueo`)

#### HU 2 — Gestionar usuarios y roles

- [ ] `administracion/repository/UsuarioRepository`, `RolRepository`
- [ ] `administracion/dto/request/CrearUsuarioRequest`, `ActualizarUsuarioRequest`
- [ ] `administracion/dto/response/UsuarioResponse` (sin `passwordHash`)
- [ ] `administracion/mapper/UsuarioMapper`
- [ ] `administracion/service/UsuarioService`
- [ ] `administracion/controller/UsuarioController` (CRUD con `@PreAuthorize("hasRole('ADMINISTRADOR')")`)

#### HU 3 — Configurar impuestos y alícuotas

- [ ] `administracion/repository/`: `ImpuestoRepository`, `AlicuotaRepository`, `CalendarioVencimientoRepository`, `FeriadoRepository`
- [ ] DTOs: `CrearImpuestoRequest`, `CrearAlicuotaRequest`, `CalendarioRequest`, `ImpuestoResponse`, `AlicuotaResponse`
- [ ] Mappers: `ImpuestoMapper`, `AlicuotaMapper`
- [ ] Services:
  - `ImpuestoService`
  - `AlicuotaService` — **validar que no haya solape de vigencias** (se hace en Service porque el EXCLUDE se agregará solo en Flyway al cierre)
  - `CalendarioVencimientoService` — carga en bloque por año
  - `FeriadoService`
- [ ] Controllers correspondientes
- [ ] Seed inicial (script SQL en `resources/db/seed/` o en `data.sql`): roles, impuestos IVA/IT/IUE con sus alícuotas, regímenes, categorías, tipos de contribuyente

#### HU 4 — Registrar contribuyente

- [ ] `contribuyente/repository/ContribuyenteRepository`
- [ ] `administracion/repository/`: `TipoContribuyenteRepository`, `ActividadEconomicaRepository`
- [ ] `contribuyente/dto/request/CrearContribuyenteRequest` (con `@NitValido`)
- [ ] `contribuyente/dto/response/ContribuyenteResponse`
- [ ] `contribuyente/mapper/ContribuyenteMapper`
- [ ] `contribuyente/service/ContribuyenteService`:
  - `crear()` — verifica NIT único, valida coherencia tipo/nombres
  - Si NIT duplicado → 409 con denominación existente
- [ ] `contribuyente/controller/ContribuyenteController`
- [ ] `administracion/controller/CatalogoController` — expone catálogos (regímenes, categorías, tipos, actividades) para el frontend

#### HU 5 — Asignar régimen y categoría

- [ ] `administracion/repository/`: `RegimenTributarioRepository`, `CategoriaContribuyenteRepository`
- [ ] `contribuyente/service/ContribuyenteService.cambiarRegimen(id, nuevoRegimenId, fechaEfecto)`:
  - Valida que régimen especial (RTS/STI/RAU) no tenga obligaciones IVA/IT/IUE
  - No altera obligaciones de periodos anteriores
- [ ] Registrar `fecha_efecto_estado` en cada cambio

#### HU 6 — Asignar obligaciones (**la más compleja**)

- [ ] `contribuyente/repository/`: `ObligacionRepository`, `PeriodoObligacionRepository`
- [ ] `contribuyente/dto/`: `AsignarObligacionRequest`, `ObligacionResponse`
- [ ] `contribuyente/mapper/ObligacionMapper`
- [ ] `contribuyente/service/ObligacionService`:
  - Verifica compatibilidad `impuesto` ↔ `regimen`
  - Verifica que no exista otra obligación VIGENTE del mismo impuesto (índice parcial `WHERE deleted = false`)
  - No permite si `contribuyente.deleted = true`
- [ ] `contribuyente/service/PeriodoObligacionService`:
  - **Generador de periodos exigibles**: desde `fecha_inicio` hasta el mes actual (para mensuales) o gestiones (para anuales)
  - Usa `CalculadoraVencimiento` para resolver fecha por calendario + dígito NIT + feriados
- [ ] Al **cesar** una obligación (`deleted=true` + `fecha_fin`): no generar periodos posteriores, mantener los anteriores

#### HU 7 — Buscar y consultar contribuyentes

- [ ] `ContribuyenteRepository` con `Specification` para filtros dinámicos (NIT, denominación, régimen, categoría, estado)
- [ ] `ContribuyenteController.buscar(...)` devolviendo `PageResponse<ContribuyenteResponse>`
- [ ] `ContribuyenteController.obtener(id)` — ficha con obligaciones vigentes

#### HU 8 — Baja / reactivar contribuyente

- [ ] `ContribuyenteService.darDeBaja(id, fechaEfecto)`:
  - `deleted = true`, `deletedIn = now()`, `deletedBy = usuarioActual`
  - Registra en `auditoria` con `valores_previos` y `accion = CAMBIO_ESTADO`
- [ ] `ContribuyenteService.reactivar(id, fechaEfecto)`:
  - `deleted = false`, `estado = ACTIVO`
- [ ] Endpoint `PATCH /api/contribuyentes/{id}/estado`

### 🔒 Cierre del Sprint 1 (migración a Flyway)

Al terminar el Sprint (Opción B):

1. Agregar dependencia `flyway-core` al `pom.xml`.
2. Ejecutar `pg_dump -s -h localhost -U tributario tributario > V1__sprint1_schema.sql` y limpiarlo.
3. Agregar manualmente a la migración:
   - `CREATE EXTENSION IF NOT EXISTS btree_gist`
   - Columna generada `vigencia daterange` en `alicuota`
   - `EXCLUDE USING gist (impuesto_id WITH =, vigencia WITH &&)` en `alicuota`
   - Índice parcial `WHERE deleted = false` en `obligacion(contribuyente_id, impuesto_id)`
   - `CHECK (nit ~ '^[0-9]{5,15}$')` en `contribuyente`
   - Otros CHECK de rangos (porcentaje 0..100, anio 2000..2100, etc.)
4. Colocar el archivo en `src/main/resources/db/migration/`.
5. Cambiar `spring.jpa.hibernate.ddl-auto` a `validate`.
6. Agregar `V2__seed_sprint1.sql` con roles, impuestos, alícuotas, calendarios y feriados 2026.

### 🧪 Testing mínimo (por doc de arquitectura)

- [ ] `CalculadoraVencimientoTest` — vencimiento por las 10 terminaciones de NIT + corrección por feriado.
- [ ] `ContribuyenteServiceTest` — NIT duplicado devuelve 409 con denominación existente.
- [ ] `ObligacionServiceTest` — obligación duplicada VIGENTE devuelve 409; incompatibilidad régimen/impuesto devuelve 400.
- [ ] `AlicuotaServiceTest` — solape de vigencias devuelve 409.

---

## Reglas de arquitectura no negociables

1. **`BigDecimal` en todo importe** con `precision = 14, scale = 2`. Nunca `double`/`float`. Comparar con `compareTo`, no con `equals`.
2. **Ninguna entidad JPA cruza el controlador** — solo DTOs (Java `record`).
3. **`@ManyToOne` siempre `FetchType.LAZY`** (ya aplicado en las 14 entidades).
4. **Alícuota y UFV se resuelven por la fecha del periodo declarado**, jamás por `LocalDate.now()`.
5. **Transacciones**: `@Transactional` en el método del **Service**. Nunca en el controlador ni en el repositorio.
6. **Autorización en tres niveles**:
   - Nivel 1 (rol): `@PreAuthorize("hasRole('...')")` en el controller.
   - Nivel 2 (propiedad): en el Service — un contribuyente solo ve sus datos.
   - Nivel 3 (alcance de orden): en el Service (llega en Sprint 3 con fiscalización).
7. **Toda operación de escritura registra en `auditoria`** dentro de la misma transacción.
8. **Módulos se comunican service → service**, nunca repository desde otro módulo. Dirección permitida:
   ```
   contribuyente → administracion
   administracion → (no depende de nadie)
   ```

---

## Comandos comunes

**Base de datos (Docker):**
```powershell
docker run -d --name tributario-db `
  -e POSTGRES_DB=tributario `
  -e POSTGRES_USER=tributario `
  -e POSTGRES_PASSWORD=tributario `
  -p 5432:5432 postgres:16

# Detener / arrancar
docker stop tributario-db
docker start tributario-db

# Consola psql
docker exec -it tributario-db psql -U tributario -d tributario
```

**Backend:**
```powershell
# Ejecutar
.\mvnw spring-boot:run

# Compilar
.\mvnw clean package

# Ejecutar tests
.\mvnw test
```

**Variables de entorno (opcional, hay defaults):**
```
DB_URL=jdbc:postgresql://localhost:5432/tributario
DB_USER=tributario
DB_PASS=tributario
SERVER_PORT=8080
```

---

## Estructura del proyecto

```
src/main/java/com/tributario/grupo10/
├── Grupo10Application.java
├── config/                          # Beans transversales
│   ├── AuditProvider.java
│   └── JpaAuditingConfig.java
├── security/                        # (pendiente) JWT + SecurityConfig
├── shared/
│   ├── audit/                       # AuditableEntity + Auditoria (entity)
│   ├── exception/                   # (pendiente)
│   ├── validation/                  # (pendiente) NitValido, PeriodoValido
│   ├── calculo/                     # (pendiente) CalculadoraVencimiento
│   ├── dto/                         # (pendiente) PageResponse, ApiError
│   └── util/
└── modules/
    ├── administracion/
    │   ├── entity/                  # ✅ 10 entidades + 2 enums
    │   ├── repository/              # (pendiente)
    │   ├── service/                 # (pendiente)
    │   ├── controller/              # (pendiente)
    │   ├── dto/{request,response,auth}/
    │   └── mapper/
    └── contribuyente/
        ├── entity/                  # ✅ 3 entidades + 2 enums
        ├── repository/              # (pendiente)
        ├── service/                 # (pendiente)
        ├── controller/              # (pendiente)
        ├── dto/{request,response}/
        └── mapper/
```

---

## Referencias

- **Diseño arquitectónico completo**: `C:\Users\Mauricio\Downloads\arquitectura-backend.md` (13 secciones, cubre capas, seguridad, DTOs, MapStruct, excepciones, validaciones, transacciones y SOLID).
- **Alcance del proyecto y backlog**: `C:\Users\Mauricio\Downloads\Proyecto Final Taller Tecnico.md` (visión, épicas, HUs, sprints, marco normativo).
- **Modelo relacional Sprint 1**: `docs/db/sprint1.dbml`
- **Diccionario de datos Sprint 1**: `docs/db/diccionario_datos.md`

---

## Equipo

| Integrante | Rol |
|---|---|
| Magali Flores | Product Owner + QA |
| Mauricio Flores | UX/UI + Scrum Master |
| Cristian Paredes | Backend + BD |
| Carla Enríquez | Frontend + Co-UX/UI |

**Cronograma:** Sprint 1 (2 días) → Sprint 2 (2 días) → Sprint 3 (1 día).
