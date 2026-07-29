# Sistema de Gestión Tributaria y Recaudación Fiscal — Grupo 10

Proyecto Final de **Taller Técnico Superior** (INF-266). Sistema para automatizar declaraciones, pagos y fiscalización tributaria en el marco de la Ley 843 y el Código Tributario Boliviano (Ley 2492).

**Stack:** Java 21 · Spring Boot 4.1 · Spring Data JPA · Spring Security + JWT (jjwt 0.12.6) · MapStruct 1.6.3 · H2 (dev) / PostgreSQL 16 (prod) · React + Vite · Docker

**Base package:** `com.tributario.grupo10`

---

## Sprint 3 — Pagos, Fiscalizacion y Reportes (backend completo)

Modulos nuevos: `pago` (HU-S3-01..02), `fiscalizacion` (HU-S3-03..05), `reporte` (HU-S3-06..07), endpoints de auditoria y toggle usuario (HU-S3-08).

Cadena de eventos:
`Declaracion.presentar` -> `DeclaracionPresentadaEvent` -> `BoletaPagoService.generarDesdeDeclaracion` (si impuestoDeterminado>0).
`OrdenVerificacion.cerrar(!conforme)` -> `DeudaFiscalizacionDeterminadaEvent` -> `BoletaPagoService.generarDesdeFiscalizacion`.
Deuda tributaria calculada con `DeudaTributariaCalculator` (UFV por fecha, art. 47 CTB: TO en UFV + intereses tasa iUFV+3% + multa 60%).

Endpoints Sprint 3:
```
GET    /api/boletas                                     — ADMIN/FISCALIZADOR
GET    /api/boletas/mis                                 — CONTRIBUYENTE
GET    /api/boletas/{id}                                — ADMIN/FISCALIZADOR/CONTRIBUYENTE
POST   /api/pagos/boletas/{boletaId}                    — ADMIN/CONTRIBUYENTE

GET    /api/fiscalizacion/alertas                       — ADMIN/FISCALIZADOR
GET    /api/fiscalizacion/alertas/{id}                  — ADMIN/FISCALIZADOR
POST   /api/fiscalizacion/alertas/detectar              — ADMINISTRADOR
POST   /api/fiscalizacion/alertas/{id}/descartar        — ADMIN/FISCALIZADOR
POST   /api/fiscalizacion/alertas/{id}/en-revision      — ADMIN/FISCALIZADOR

POST   /api/fiscalizacion/ordenes                       — ADMINISTRADOR
GET    /api/fiscalizacion/ordenes                       — ADMIN/FISCALIZADOR
GET    /api/fiscalizacion/ordenes/mis                   — FISCALIZADOR
GET    /api/fiscalizacion/ordenes/{id}                  — ADMIN/FISCALIZADOR
POST   /api/fiscalizacion/ordenes/{id}/hallazgos        — FISCALIZADOR
POST   /api/fiscalizacion/ordenes/{id}/cerrar           — FISCALIZADOR

GET    /api/reportes/recaudacion                        — ADMINISTRADOR
GET    /api/reportes/recaudacion/export                 — ADMINISTRADOR (PDF)
GET    /api/reportes/morosidad                          — ADMINISTRADOR
GET    /api/reportes/morosidad/export                   — ADMINISTRADOR (XLSX)

GET    /api/audit-log                                   — ADMINISTRADOR
PATCH  /api/usuarios/{id}/estado                        — ADMINISTRADOR
```

Dependencias nuevas: `org.apache.poi:poi-ooxml:5.2.5`, `com.github.librepdf:openpdf:1.3.32`.

Autorizacion Nivel 3 (alcance): `AlcanceFiscalizacionUtil.puedeVer(...)` para restringir consultas del fiscalizador a los periodos incluidos en alguna OV EMITIDA/EN_REVISION suya.

Modelo relacional Sprint 3: `docs/db/sprint3.dbml`.

---

## Sprint 2 — Ciclo tributario operativo (en curso)

Módulos nuevos: `inscripcion` (HU-S2-01), `facturacion` (HU-S2-02), `declaracion` (HU-S2-03..05). HU-S2-06 vive en `contribuyente`.

Endpoints Sprint 2:
```
POST   /api/public/solicitudes                          — permitAll
GET    /api/public/solicitudes/{tramite}                — permitAll
GET    /api/solicitudes                                 — ADMINISTRADOR
GET    /api/solicitudes/{id}                            — ADMINISTRADOR
GET    /api/solicitudes/{id}/nit-sugerido               — ADMINISTRADOR
POST   /api/solicitudes/{id}/aprobar                    — ADMINISTRADOR
POST   /api/solicitudes/{id}/observar                   — ADMINISTRADOR
POST   /api/solicitudes/{id}/rechazar                   — ADMINISTRADOR

POST   /api/contribuyentes/{cid}/puntos-venta           — ADMIN/CONTRIBUYENTE
GET    /api/contribuyentes/{cid}/puntos-venta           — ADMIN/CONTRIBUYENTE

POST   /api/facturas?contribuyenteId=                   — ADMIN/CONTRIBUYENTE
GET    /api/facturas?contribuyenteId=&anio=&mes=        — ADMIN/CONTRIBUYENTE
GET    /api/facturas/{id}                               — ADMIN/CONTRIBUYENTE
POST   /api/facturas/{id}/anular                        — ADMIN/CONTRIBUYENTE
GET    /api/facturas/{id}/qr.png                        — ADMIN/CONTRIBUYENTE
GET    /api/public/verificar-factura/{cuf}              — permitAll

POST   /api/compras?contribuyenteId=                    — ADMIN/CONTRIBUYENTE
GET    /api/compras?contribuyenteId=&anio=&mes=         — ADMIN/CONTRIBUYENTE

POST   /api/declaraciones/iva/abrir                     — ADMIN/CONTRIBUYENTE
PUT    /api/declaraciones/iva/{id}/compras              — ADMIN/CONTRIBUYENTE
POST   /api/declaraciones/iva/{id}/calcular             — ADMIN/CONTRIBUYENTE
POST   /api/declaraciones/iva/{id}/presentar            — ADMIN/CONTRIBUYENTE
POST   /api/declaraciones/it/abrir                      — ADMIN/CONTRIBUYENTE
POST   /api/declaraciones/it/{id}/calcular              — ADMIN/CONTRIBUYENTE
POST   /api/declaraciones/it/{id}/presentar             — ADMIN/CONTRIBUYENTE
POST   /api/declaraciones/iue/abrir                     — ADMIN/CONTRIBUYENTE
POST   /api/declaraciones/iue/{id}/calcular             — ADMIN/CONTRIBUYENTE
POST   /api/declaraciones/iue/{id}/presentar            — ADMIN/CONTRIBUYENTE
GET    /api/declaraciones?contribuyenteId=&tipo=        — ADMIN/CONTRIBUYENTE
GET    /api/declaraciones/{id}                          — ADMIN/CONTRIBUYENTE

GET    /api/mis-periodos                                — CONTRIBUYENTE
```

Dependencias nuevas en pom.xml: `com.google.zxing:core:3.5.3` y `com.google.zxing:javase:3.5.3`.

Hook Sprint 3: `DeclaracionPresentadaEvent` (paquete `modules.declaracion.event`) — el listener por ahora solo loguea.

---

## Sprint 1 — Padrón operativo ✅ COMPLETADO

**Objetivo:** Un administrador se autentica, parametriza impuestos con sus alícuotas y calendario de vencimientos, y registra contribuyentes con sus obligaciones — quedando los periodos exigibles generados con su fecha de vencimiento calculada.

**Historias de Usuario del Sprint 1 — todas implementadas:**

| # | HU | Estado |
|---|---|---|
| 1 | Iniciar y cerrar sesión | ✅ |
| 2 | Gestionar usuarios y roles | ✅ |
| 3 | Configurar impuestos y alícuotas | ✅ |
| 4 | Registrar contribuyente en el padrón | ✅ |
| 5 | Asignar régimen tributario y categoría | ✅ |
| 6 | Asignar obligaciones tributarias | ✅ |
| 7 | Buscar y consultar contribuyentes | ✅ |
| 8 | Dar de baja o reactivar un contribuyente | ✅ |

---

## Endpoints REST disponibles

### Autenticación
```
POST   /api/auth/login                          — permitAll
POST   /api/auth/logout                         — autenticado
```
Body login: `{"username":"admin","password":"Admin123!"}` → devuelve `{token, tipo, expiraEnMinutos, usuario}`.

### Usuarios (Admin)
```
POST   /api/usuarios                            — ADMINISTRADOR
PUT    /api/usuarios/{id}                       — ADMINISTRADOR
PUT    /api/usuarios/{id}/password              — ADMINISTRADOR
DELETE /api/usuarios/{id}                       — ADMINISTRADOR
GET    /api/usuarios/{id}                       — ADMINISTRADOR
GET    /api/usuarios?page=&size=                — ADMINISTRADOR
```

### Impuestos / Alícuotas / Calendarios / Feriados (Admin)
```
POST   /api/impuestos                           — ADMINISTRADOR
PUT    /api/impuestos/{id}                      — ADMINISTRADOR
GET    /api/impuestos                           — autenticado
GET    /api/impuestos/{id}                      — autenticado

POST   /api/alicuotas                           — ADMINISTRADOR
GET    /api/alicuotas?impuestoId=               — autenticado
GET    /api/alicuotas/vigente?impuestoId=&fecha=— autenticado

POST   /api/calendarios                         — ADMINISTRADOR
POST   /api/calendarios/masivo                  — ADMINISTRADOR (carga en bloque)
GET    /api/calendarios?impuestoId=&anio=       — autenticado

POST   /api/feriados                            — ADMINISTRADOR
DELETE /api/feriados/{id}                       — ADMINISTRADOR
GET    /api/feriados?desde=&hasta=              — autenticado
```

### Catálogos (lectura para el frontend)
```
GET    /api/catalogos/regimenes                 — autenticado
GET    /api/catalogos/categorias                — autenticado
GET    /api/catalogos/tipos-contribuyente       — autenticado
GET    /api/catalogos/actividades-economicas    — autenticado
```

### Contribuyentes
```
POST   /api/contribuyentes                                  — ADMINISTRADOR
PUT    /api/contribuyentes/{id}                             — ADMINISTRADOR
PATCH  /api/contribuyentes/{id}/regimen                     — ADMINISTRADOR
PATCH  /api/contribuyentes/{id}/estado                      — ADMINISTRADOR
GET    /api/contribuyentes/{id}                             — ADMIN/FISCALIZADOR/CONTRIBUYENTE
GET    /api/contribuyentes?nit=&denominacion=&regimenId=
       &categoriaId=&estado=&page=&size=&sort=              — ADMIN/FISCALIZADOR
```

La ficha (`GET /{id}`) incluye las **obligaciones vigentes con próximo vencimiento** calculado.

### Obligaciones
```
POST   /api/obligaciones                        — ADMINISTRADOR (asigna + genera periodos)
DELETE /api/obligaciones/{id}   (body:fechaFin) — ADMINISTRADOR (cesa)
GET    /api/obligaciones?contribuyenteId=       — autenticado
GET    /api/obligaciones/{id}/periodos          — autenticado
```

---

## Estructura del proyecto

```
src/main/java/com/tributario/grupo10/
├── Grupo10Application.java
│
├── config/
│   ├── AuditProvider.java              — AuditorAware<Long>, resuelve usuario desde JWT
│   ├── JpaAuditingConfig.java          — @EnableJpaAuditing
│   └── DataSeeder.java                 — CommandLineRunner: roles, catálogos, IVA/IT/IUE, feriados 2026, admin
│
├── security/
│   ├── SecurityConfig.java             — STATELESS + @EnableMethodSecurity + CORS
│   ├── JwtService.java                 — jjwt 0.12.6, HS512
│   ├── JwtAuthenticationFilter.java
│   ├── JwtAuthenticationEntryPoint.java — 401 con ProblemDetail
│   ├── CustomAccessDeniedHandler.java  — 403 con ProblemDetail
│   ├── CustomUserDetails.java          — implementa AuditProvider.AuditablePrincipal
│   └── CustomUserDetailsService.java
│
├── shared/
│   ├── audit/
│   │   ├── AuditableEntity.java        — created_in/by, updated_in/by, deleted_in/by, deleted
│   │   ├── Auditoria.java              — bitácora (aún sin insertar filas)
│   │   └── AccionAuditoria.java        — CREAR/ACTUALIZAR/ELIMINAR/LOGIN/LOGOUT/CAMBIO_ESTADO
│   ├── exception/
│   │   ├── AppException.java
│   │   ├── RecursoNoEncontradoException.java     → 404
│   │   ├── ConflictoRecursoException.java        → 409  (con propiedades adicionales)
│   │   ├── ReglaNegocioException.java            → 400
│   │   ├── AccesoDenegadoException.java          → 403
│   │   ├── ParametroNoConfiguradoException.java  → 500
│   │   └── GlobalExceptionHandler.java           — RFC 7807 ProblemDetail
│   ├── validation/
│   │   ├── NitValido.java + NitValidoValidator.java         — regex ^[0-9]{5,15}$
│   │   └── PeriodoValido.java + PeriodoValidoValidator.java — anio 2000-2100, numero 1-12
│   ├── calculo/
│   │   └── CalculadoraVencimiento.java  — pura, corre fin de semana + feriados a día hábil
│   └── dto/
│       ├── PageResponse.java
│       └── ApiError.java
│
└── modules/
    ├── administracion/
    │   ├── entity/                     — 12 entidades (Usuario, Rol, Impuesto, Alicuota,
    │   │                                 CalendarioVencimiento, Feriado, RegimenTributario,
    │   │                                 CategoriaContribuyente, TipoContribuyente,
    │   │                                 ActividadEconomica) + enums PeriodicidadImpuesto,
    │   │                                 AmbitoFeriado
    │   ├── repository/                 — 10 repositorios
    │   ├── service/                    — Auth, Usuario, Impuesto, Alicuota (valida no-solape),
    │   │                                 CalendarioVencimiento, Feriado, Catalogo
    │   ├── controller/                 — Auth, Usuario, Impuesto, Alicuota, Calendario,
    │   │                                 Feriado, Catalogo
    │   ├── dto/{request,response,auth}/
    │   └── mapper/                     — Usuario, Impuesto, Alicuota, Calendario, Feriado
    │                                     (MapStruct)
    │
    └── contribuyente/
        ├── entity/                     — Contribuyente, Obligacion, PeriodoObligacion
        │                                 + enums EstadoContribuyente, EstadoPeriodo
        ├── repository/                 — Contribuyente (con Specifications), Obligacion,
        │                                 PeriodoObligacion + ContribuyenteSpecifications
        ├── service/                    — Contribuyente (crear/actualizar/cambiarRegimen/
        │                                 darDeBaja/reactivar/obtener/buscar),
        │                                 Obligacion, PeriodoObligacion (generador)
        ├── controller/                 — Contribuyente, Obligacion
        ├── dto/{request,response}/
        └── mapper/                     — Contribuyente (MapStruct), Obligacion

src/test/java/com/tributario/grupo10/
├── shared/calculo/CalculadoraVencimientoTest.java        — 10 terminaciones NIT + feriados
├── modules/administracion/service/AlicuotaServiceTest.java — solape → 409
└── modules/contribuyente/service/
    ├── ContribuyenteServiceTest.java                     — NIT duplicado → 409
    └── ObligacionServiceTest.java                        — duplicada vigente → 409, incompat. → 400
```

---

## Reglas de arquitectura no negociables

1. **`BigDecimal` en todo importe** con `precision = 14, scale = 2`. Nunca `double`/`float`. Comparar con `compareTo`.
2. **Ninguna entidad JPA cruza el controlador** — solo DTOs (Java `record`).
3. **`@ManyToOne` siempre `FetchType.LAZY`** (aplicado).
4. **Alícuota y UFV se resuelven por la fecha del periodo declarado**, jamás por `LocalDate.now()`.
5. **Transacciones**: `@Transactional` en el método del **Service**. Nunca en controlador ni repository.
6. **Autorización en tres niveles**:
   - Nivel 1 (rol): `@PreAuthorize("hasRole('...')")` en el controller.
   - Nivel 2 (propiedad): en el Service — un contribuyente solo ve sus datos.
   - Nivel 3 (alcance de orden): en el Service (llega en Sprint 3 con fiscalización).
7. **Toda operación de escritura debe registrar en `auditoria`** dentro de la misma transacción. ⚠️ **Pendiente** — ver sección "Pendiente" abajo.
8. **Módulos se comunican service → service**, nunca repository desde otro módulo.
   ```
   contribuyente → administracion
   administracion → (no depende de nadie)
   ```

---

## ⏳ Pendiente

### Bitácora (auditoría de operaciones de escritura)
La tabla `auditoria` y `AuditableEntity` existen pero **nadie inserta filas en `auditoria`**. Dos alternativas para cerrarlo:

- **A (rápido, 1 h):** `AuditoriaService.registrar(...)` invocado manualmente en cada método `crear/actualizar/eliminar/darDeBaja/cambiarRegimen/login/logout`.
- **B (recomendado, 2-3 h):** aspecto AOP `@Auditable(accion=..., entidad=...)` que intercepta con `@Around`, serializa args/retorno a JSON con Jackson y persiste dentro de la misma transacción.

### Migración a Flyway al cierre del Sprint (Opción B)
1. Agregar `flyway-core` al `pom.xml`.
2. `pg_dump -s ... > V1__sprint1_schema.sql` (contra Postgres real), limpiar.
3. Añadir manualmente:
   - `CREATE EXTENSION IF NOT EXISTS btree_gist`
   - Columna generada `vigencia daterange` en `alicuota` + `EXCLUDE USING gist (impuesto_id WITH =, vigencia WITH &&)`.
   - Índice parcial `WHERE deleted = false` en `obligacion(contribuyente_id, impuesto_id)`.
   - `CHECK (nit ~ '^[0-9]{5,15}$')` en `contribuyente`, resto de CHECK de rangos.
4. Colocar en `src/main/resources/db/migration/`.
5. Cambiar `spring.jpa.hibernate.ddl-auto` a `validate`.
6. `V2__seed_sprint1.sql` con roles, impuestos, alícuotas, calendarios y feriados 2026 (hoy en `DataSeeder`).

---

## Comandos comunes

### Base de datos H2 (default en dev)
No requiere instalación. Consola:
```
http://localhost:8080/h2-console
JDBC URL:  jdbc:h2:mem:tributario;MODE=PostgreSQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1
User:      sa
Password:  (vacío)
```

### Base de datos Postgres (Docker, para producción)
En `application.yaml` comentar el bloque H2 y descomentar el de Postgres. Luego:
```powershell
docker run -d --name tributario-db `
  -e POSTGRES_DB=tributario `
  -e POSTGRES_USER=tributario `
  -e POSTGRES_PASSWORD=tributario `
  -p 5432:5432 postgres:16

docker stop tributario-db
docker start tributario-db
docker exec -it tributario-db psql -U tributario -d tributario
```

### Backend
```powershell
.\mvnw spring-boot:run           # arranca en puerto 8080
.\mvnw clean package             # empaqueta
.\mvnw test                      # ejecuta tests
```

### Credenciales por defecto (DataSeeder)
```
username: admin
password: Admin123!
rol:      ADMINISTRADOR
```

---

## Configuración (application.yaml)

Variables sobrescribibles por entorno:
```
DB_URL, DB_USER, DB_PASS, SERVER_PORT     — solo si se activa el bloque Postgres
JWT_SECRET                                — clave HS512 (mínimo 64 chars). El default es solo para dev.
JWT_EXPIRATION_MINUTES                    — por defecto 480 (8 h)
```

Bloqueo de cuenta:
- 5 intentos fallidos → bloqueo por 15 min (se libera solo al pasar el tiempo)

---

## Equipo

| Integrante | Rol |
|---|---|
| Magali Flores | Product Owner + QA |
| Mauricio Flores | UX/UI + Scrum Master |
| Cristian Paredes | Backend + BD |
| Carla Enríquez | Frontend + Co-UX/UI |

**Cronograma:** Sprint 1 (2 días) → Sprint 2 (2 días) → Sprint 3 (1 día).

---

## Referencias

- Diseño arquitectónico completo: `arquitectura-backend.md`
- Alcance del proyecto y backlog: `Proyecto Final Taller Tecnico.md`
- Modelo relacional Sprint 1: `docs/db/sprint1.dbml`
- Diccionario de datos Sprint 1: `docs/db/diccionario_datos.md`

---

**Seed histórico 2026**: 20 contribuyentes activos con 6 meses de historial cruzado (feb-jul 2026), ~1.200 facturas emitidas + 1.200 compras registradas entre ellos. Usuarios CONTRIBUYENTE con password `Contribuyente123!`.
