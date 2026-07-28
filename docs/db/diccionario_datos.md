# Diccionario de Datos — Sprint 1

**Sistema de Gestión Tributaria y Recaudación Fiscal — Grupo 10**
Modelo relacional del Sprint 1 (padrón operativo). Cubre las HU 1–8 de las épicas de Administración y Contribuyentes.

---

## Convenciones generales

| Convención | Valor |
|---|---|
| Motor | PostgreSQL 16 |
| Codificación | UTF-8 |
| Nombres | `snake_case`, singular, en español |
| Clave primaria | `id BIGSERIAL` en todas las tablas |
| Timestamps | `TIMESTAMPTZ` (con zona horaria) |
| Importes | `NUMERIC` con precisión explícita (nunca `float`/`double`) |
| Booleanos | `BOOLEAN` con `DEFAULT` explícito |
| Enums | `VARCHAR` + restricción `CHECK` (evita el `TYPE` de Postgres por portabilidad) |

**Notación de la columna "Restricción":**
- `PK` — Primary Key
- `FK → tabla.col` — Foreign Key
- `UK` — Unique Key (con nombre entre paréntesis si es compuesto)
- `CK` — Check constraint
- `NN` — Not Null
- `IDX` — Índice no único

---

## Auditoría heredada (`AuditableEntity`)

Las tablas `alicuota`, `contribuyente`, `usuario` y `obligacion` heredan las siguientes 7 columnas vía `@MappedSuperclass`. Se documentan una sola vez aquí y no se repiten en cada tabla.

| Columna | Tipo | Nulo | Default | Descripción |
|---|---|---|---|---|
| `created_in` | `TIMESTAMPTZ` | NO | `now()` | Fecha/hora en que se creó la fila. Rellenado por Spring Data JPA (`@CreatedDate`). |
| `created_by` | `BIGINT` | NO | — | ID del usuario que creó la fila. Rellenado por Spring Data JPA (`@CreatedBy`) desde `AuditorAware`. |
| `updated_in` | `TIMESTAMPTZ` | SÍ | — | Fecha/hora de la última modificación. `@LastModifiedDate`. |
| `updated_by` | `BIGINT` | SÍ | — | ID del último usuario que modificó. `@LastModifiedBy`. |
| `deleted_in` | `TIMESTAMPTZ` | SÍ | — | Fecha/hora del borrado lógico. Se llena en `@PreUpdate` cuando `deleted` pasa a `true`. |
| `deleted_by` | `BIGINT` | SÍ | — | ID del usuario que hizo el borrado lógico. |
| `deleted` | `BOOLEAN` | NO | `false` | Bandera de borrado lógico (soft delete). Filas con `deleted=true` se excluyen de las consultas de negocio. |

---

# 1. Módulo Administración — Catálogos

Tablas que se cargan por seed y prácticamente no se modifican en operación. **No** heredan de `AuditableEntity`.

## 1.1. `rol`

Roles del sistema para el control de acceso basado en roles (RBAC).

| Columna | Tipo | Nulo | Default | Restricción | Descripción |
|---|---|---|---|---|---|
| `id` | `BIGSERIAL` | NO | auto | PK | Identificador surrogate. |
| `codigo` | `VARCHAR(50)` | NO | — | UK (`rol_codigo_key`) | Código lógico del rol: `ADMINISTRADOR`, `CONTRIBUYENTE`, `FISCALIZADOR`. |
| `descripcion` | `VARCHAR(150)` | NO | — | — | Descripción legible del rol para pantallas de administración. |

**Valores semilla:** `ADMINISTRADOR`, `CONTRIBUYENTE`, `FISCALIZADOR`.

---

## 1.2. `regimen_tributario`

Regímenes tributarios bolivianos definidos por la Ley 843.

| Columna | Tipo | Nulo | Default | Restricción | Descripción |
|---|---|---|---|---|---|
| `id` | `BIGSERIAL` | NO | auto | PK | Identificador surrogate. |
| `codigo` | `VARCHAR(20)` | NO | — | UK (`regimen_codigo_key`) | Código: `GENERAL`, `RTS`, `STI`, `RAU`. |
| `nombre` | `VARCHAR(100)` | NO | — | — | Nombre completo del régimen. |
| `especial` | `BOOLEAN` | NO | `false` | — | `true` para RTS/STI/RAU (tributan por cuota fija y **no** admiten IVA/IT/IUE). Regla usada por el Service al asignar obligaciones. |
| `activo` | `BOOLEAN` | NO | `true` | — | Permite retirar un régimen del catálogo sin borrarlo. |

---

## 1.3. `categoria_contribuyente`

Categoría de administración del SIN.

| Columna | Tipo | Nulo | Default | Restricción | Descripción |
|---|---|---|---|---|---|
| `id` | `BIGSERIAL` | NO | auto | PK | Identificador surrogate. |
| `codigo` | `VARCHAR(20)` | NO | — | UK (`categoria_codigo_key`) | `PRICO`, `GRACO`, `RESTO`. |
| `nombre` | `VARCHAR(100)` | NO | — | — | Nombre completo (Principales/Grandes/Resto de Contribuyentes). |

---

## 1.4. `tipo_contribuyente`

Tipo jurídico del contribuyente.

| Columna | Tipo | Nulo | Default | Restricción | Descripción |
|---|---|---|---|---|---|
| `id` | `BIGSERIAL` | NO | auto | PK | Identificador surrogate. |
| `codigo` | `VARCHAR(30)` | NO | — | UK (`tipo_contribuyente_codigo_key`) | `PERSONA_NATURAL`, `PERSONA_JURIDICA`, `EMPRESA_UNIPERSONAL`. |
| `nombre` | `VARCHAR(100)` | NO | — | — | Nombre legible. |

---

## 1.5. `actividad_economica`

Catálogo CIIU Rev. 4 (Clasificación Industrial Internacional Uniforme).

| Columna | Tipo | Nulo | Default | Restricción | Descripción |
|---|---|---|---|---|---|
| `id` | `BIGSERIAL` | NO | auto | PK | Identificador surrogate. |
| `codigo` | `VARCHAR(20)` | NO | — | UK (`actividad_codigo_key`) | Código CIIU (ej. `6201`). |
| `descripcion` | `VARCHAR(200)` | NO | — | — | Descripción oficial de la actividad. |
| `activo` | `BOOLEAN` | NO | `true` | — | Permite retirar una actividad sin romper referencias históricas. |

---

## 1.6. `impuesto`

Catálogo de impuestos gestionados por el sistema.

| Columna | Tipo | Nulo | Default | Restricción | Descripción |
|---|---|---|---|---|---|
| `id` | `BIGSERIAL` | NO | auto | PK | Identificador surrogate. |
| `codigo` | `VARCHAR(20)` | NO | — | UK (`impuesto_codigo_key`) | `IVA`, `IT`, `IUE`. |
| `nombre` | `VARCHAR(100)` | NO | — | — | Nombre completo del impuesto. |
| `formulario` | `VARCHAR(20)` | NO | — | — | Formulario SIN asociado: `F-200`, `F-400`, `F-500`. |
| `periodicidad` | `VARCHAR(20)` | NO | — | CK: `MENSUAL` \| `ANUAL` | Frecuencia con la que se genera un `periodo_obligacion`. |
| `activo` | `BOOLEAN` | NO | `true` | — | Retira el impuesto de la parametrización sin borrar histórico. |

---

## 1.7. `calendario_vencimiento`

Fecha de vencimiento por impuesto/año/periodo/último dígito de NIT (D.S. 25619).

| Columna | Tipo | Nulo | Default | Restricción | Descripción |
|---|---|---|---|---|---|
| `id` | `BIGSERIAL` | NO | auto | PK | Identificador surrogate. |
| `impuesto_id` | `BIGINT` | NO | — | FK → `impuesto.id` | Impuesto al que aplica la fecha. |
| `anio` | `SMALLINT` | NO | — | CK: 2000–2100 | Año calendario. |
| `numero_periodo` | `SMALLINT` | NO | — | CK: 1–12 | Mes (mensuales) o `1` (anuales). |
| `digito_nit` | `SMALLINT` | NO | — | CK: 0–9 | Último dígito del NIT del contribuyente. |
| `fecha_vencimiento` | `DATE` | NO | — | — | Fecha en la que vence la obligación. |

**Restricciones:**
- UK `calendario_unico` sobre (`impuesto_id`, `anio`, `numero_periodo`, `digito_nit`) — una sola fecha por combinación.
- IDX `ix_calendario_impuesto_periodo` sobre (`impuesto_id`, `anio`, `numero_periodo`) — acelera la resolución del vencimiento.

---

## 1.8. `feriado`

Días no hábiles. El vencimiento se traslada al siguiente día hábil si cae en feriado.

| Columna | Tipo | Nulo | Default | Restricción | Descripción |
|---|---|---|---|---|---|
| `id` | `BIGSERIAL` | NO | auto | PK | Identificador surrogate. |
| `fecha` | `DATE` | NO | — | UK compuesto | Fecha del feriado. |
| `descripcion` | `VARCHAR(150)` | NO | — | — | Motivo/descripción legible. |
| `ambito` | `VARCHAR(20)` | NO | `'NACIONAL'` | CK: `NACIONAL` \| `DEPARTAMENTAL` | Alcance geográfico. |

**Restricciones:**
- UK `feriado_fecha_ambito_key` sobre (`fecha`, `ambito`) — permite un feriado departamental el mismo día que uno nacional.

---

# 2. Módulo Administración — Transaccional

Tablas cuyos datos se modifican en operación. **Heredan de `AuditableEntity`** (ver sección superior).

## 2.1. `alicuota`

Porcentaje del impuesto vigente en un rango de fechas. Es histórico: no se borra, se cierra con `fecha_fin`.

| Columna | Tipo | Nulo | Default | Restricción | Descripción |
|---|---|---|---|---|---|
| `id` | `BIGSERIAL` | NO | auto | PK | Identificador surrogate. |
| `impuesto_id` | `BIGINT` | NO | — | FK → `impuesto.id` | Impuesto al que aplica la alícuota. |
| `porcentaje` | `NUMERIC(5,2)` | NO | — | CK: 0–100 | Porcentaje aplicado (ej. 13.00 para el IVA). |
| `fecha_inicio` | `DATE` | NO | — | — | Fecha desde la que rige la alícuota (inclusive). |
| `fecha_fin` | `DATE` | SÍ | — | CK: > `fecha_inicio` | Fecha hasta la que rige (exclusive). `NULL` = vigente indefinidamente. |
| `vigencia` | `daterange` | — | generated | — | Columna generada `daterange(fecha_inicio, fecha_fin, '[)')`. Alimenta el `EXCLUDE`. |
| *(+ 7 columnas de `AuditableEntity`)* | | | | | ver sección superior |

**Restricciones:**
- CK `alicuota_no_solape` (`EXCLUDE USING gist (impuesto_id WITH =, vigencia WITH &&)`) — impide dos alícuotas del mismo impuesto con vigencias solapadas.

**Regla de negocio clave:** la alícuota se resuelve **por la fecha del periodo declarado**, nunca por `now()`.

---

# 3. Módulo Contribuyente — Transaccional

Tablas cuyos datos se modifican en operación. **Heredan de `AuditableEntity`**.

## 3.1. `contribuyente`

Padrón único de contribuyentes.

| Columna | Tipo | Nulo | Default | Restricción | Descripción |
|---|---|---|---|---|---|
| `id` | `BIGSERIAL` | NO | auto | PK | Identificador surrogate. |
| `nit` | `VARCHAR(15)` | NO | — | UK, CK regex `^[0-9]{5,15}$` | Número de identificación tributaria. Identidad de negocio, único e inmutable. |
| `tipo_contribuyente_id` | `BIGINT` | NO | — | FK → `tipo_contribuyente.id` | Persona natural, jurídica o unipersonal. |
| `denominacion` | `VARCHAR(200)` | NO | — | — | Razón social o nombre completo (usado para presentar en listados). |
| `razon_social` | `VARCHAR(200)` | SÍ | — | — | Obligatorio si `tipo = PERSONA_JURIDICA` (validado en Service). |
| `nombres` | `VARCHAR(100)` | SÍ | — | — | Obligatorio si `tipo = PERSONA_NATURAL`. |
| `apellido_paterno` | `VARCHAR(100)` | SÍ | — | — | Solo aplica a personas naturales. |
| `apellido_materno` | `VARCHAR(100)` | SÍ | — | — | Solo aplica a personas naturales. |
| `domicilio_fiscal` | `VARCHAR(250)` | NO | — | — | Domicilio declarado ante el SIN. |
| `actividad_economica_id` | `BIGINT` | NO | — | FK → `actividad_economica.id` | Actividad principal (CIIU). |
| `regimen_id` | `BIGINT` | NO | — | FK → `regimen_tributario.id` | Régimen tributario asignado. Determina qué impuestos puede declarar. |
| `categoria_id` | `BIGINT` | NO | — | FK → `categoria_contribuyente.id` | PRICO/GRACO/RESTO. |
| `email` | `VARCHAR(150)` | SÍ | — | — | Correo de contacto (para notificaciones futuras). |
| `telefono` | `VARCHAR(30)` | SÍ | — | — | Teléfono de contacto. |
| `fecha_inicio_actividades` | `DATE` | NO | — | — | Fecha declarada de inicio de actividades. |
| `estado` | `VARCHAR(20)` | NO | `'ACTIVO'` | CK: `ACTIVO` \| `INACTIVO` | Estado operativo. `BAJA` se representa con `deleted=true`. |
| `fecha_efecto_estado` | `DATE` | NO | — | — | Fecha desde la que rige el estado actual (exigida en cada cambio). |
| *(+ 7 columnas de `AuditableEntity`)* | | | | | |

**Índices:**
- `ix_contribuyente_denominacion` — búsqueda por nombre (case-insensitive con `LOWER`).
- `ix_contribuyente_regimen`, `ix_contribuyente_categoria`, `ix_contribuyente_estado`, `ix_contribuyente_deleted` — filtros del listado.

**Regla de baja:** un contribuyente con `deleted=true` no puede emitir facturas ni recibir nuevos `periodo_obligacion`, pero conserva sus declaraciones y deudas anteriores.

---

## 3.2. `usuario`

Cuentas de acceso al sistema.

| Columna | Tipo | Nulo | Default | Restricción | Descripción |
|---|---|---|---|---|---|
| `id` | `BIGSERIAL` | NO | auto | PK | Identificador surrogate. |
| `username` | `VARCHAR(60)` | NO | — | UK (`usuario_username_key`) | Nombre de usuario para login. |
| `password_hash` | `VARCHAR(120)` | NO | — | — | Hash BCrypt (10 rounds). **Nunca** se expone en ningún DTO. |
| `email` | `VARCHAR(150)` | SÍ | — | UK (`usuario_email_key`) | Correo del usuario. |
| `nombre_completo` | `VARCHAR(150)` | SÍ | — | — | Nombre a mostrar en la UI. |
| `rol_id` | `BIGINT` | NO | — | FK → `rol.id` | Rol del usuario (RBAC). |
| `contribuyente_id` | `BIGINT` | SÍ | — | FK → `contribuyente.id` | Enlace con el padrón. `NULL` para ADMINISTRADOR y FISCALIZADOR. |
| `activo` | `BOOLEAN` | NO | `true` | — | Cuenta habilitada. `false` suspende temporalmente (distinto de `deleted`). |
| `intentos_fallidos` | `SMALLINT` | NO | `0` | — | Contador para bloqueo por fuerza bruta. |
| `fecha_bloqueo` | `TIMESTAMPTZ` | SÍ | — | — | Momento del bloqueo automático. `NULL` si no está bloqueado. |
| `ultima_sesion` | `TIMESTAMPTZ` | SÍ | — | — | Timestamp del último login exitoso. |
| *(+ 7 columnas de `AuditableEntity`)* | | | | | |

**Índices:** `ix_usuario_rol`, `ix_usuario_contribuyente`, `ix_usuario_deleted`.

**Distinción `activo` vs `deleted`:**
- `activo=false` → suspensión temporal (intentos fallidos, vacaciones, revisión). Puede reactivarse.
- `deleted=true` → baja definitiva. Ya no aparece en ningún listado.

---

## 3.3. `obligacion`

Obligación tributaria vigente entre un contribuyente y un impuesto.

| Columna | Tipo | Nulo | Default | Restricción | Descripción |
|---|---|---|---|---|---|
| `id` | `BIGSERIAL` | NO | auto | PK | Identificador surrogate. |
| `contribuyente_id` | `BIGINT` | NO | — | FK → `contribuyente.id` | Contribuyente obligado. |
| `impuesto_id` | `BIGINT` | NO | — | FK → `impuesto.id` | Impuesto que debe declarar. |
| `fecha_inicio` | `DATE` | NO | — | — | Fecha desde la que rige la obligación. Genera los primeros periodos exigibles. |
| `fecha_fin` | `DATE` | SÍ | — | CK: ≥ `fecha_inicio` | Fecha del cese declarado. Si `NULL`, la obligación no tiene fecha límite. |
| *(+ 7 columnas de `AuditableEntity`)* | | | | | `deleted=true` equivale a CESADA. |

**Restricciones:**
- UK parcial `ux_obligacion_vigente` sobre (`contribuyente_id`, `impuesto_id`) `WHERE deleted = false` — un contribuyente no puede tener dos obligaciones vigentes del mismo impuesto (HU 6).
- IDX `ix_obligacion_contribuyente` — listado por contribuyente.

**Regla de negocio:** el Service verifica que el `impuesto` sea compatible con el `regimen` del contribuyente antes de guardar.

---

# 4. Sistema — Derivados y bitácora

Tablas cuyo contenido es generado por el sistema. **No** heredan de `AuditableEntity`.

## 4.1. `periodo_obligacion`

Periodo exigible generado a partir de una obligación. Cada mes/año genera una fila que representa "esta declaración debe presentarse antes de X fecha".

| Columna | Tipo | Nulo | Default | Restricción | Descripción |
|---|---|---|---|---|---|
| `id` | `BIGSERIAL` | NO | auto | PK | Identificador surrogate. |
| `obligacion_id` | `BIGINT` | NO | — | FK → `obligacion.id` `ON DELETE CASCADE` | Obligación de la que se generó el periodo. |
| `anio` | `SMALLINT` | NO | — | CK: 2000–2100 | Año del periodo. |
| `numero_periodo` | `SMALLINT` | NO | — | CK: 1–12 | Mes (mensuales) o `1` (anuales). |
| `fecha_vencimiento` | `DATE` | NO | — | — | Fecha límite para declarar. Resuelta desde `calendario_vencimiento` por el último dígito del NIT, corrida al siguiente día hábil si cae en `feriado`. |
| `estado` | `VARCHAR(20)` | NO | `'PENDIENTE'` | CK: `PENDIENTE` \| `DECLARADO` \| `OMISO` \| `PAGADO` | Estado del periodo. |
| `fecha_generacion` | `TIMESTAMPTZ` | NO | `now()` | — | Momento en que el sistema generó la fila. |

**Restricciones:**
- UK `periodo_obligacion_unico` sobre (`obligacion_id`, `anio`, `numero_periodo`) — un solo registro por periodo por obligación.
- IDX `ix_periodo_estado` — reportes de omisos.
- IDX `ix_periodo_vencimiento` — recordatorios de próximos vencimientos.

**Transición de estados:**
```
PENDIENTE  --(presentar declaración)-->  DECLARADO
PENDIENTE  --(vence sin declarar)---->   OMISO
DECLARADO  --(pago total)-------------->  PAGADO
```
Los cambios de estado se registran adicionalmente en `auditoria` con acción `CAMBIO_ESTADO`.

---

## 4.2. `auditoria`

Bitácora transversal. Registra toda operación relevante con sus valores anteriores y nuevos.

| Columna | Tipo | Nulo | Default | Restricción | Descripción |
|---|---|---|---|---|---|
| `id` | `BIGSERIAL` | NO | auto | PK | Identificador surrogate. |
| `usuario_id` | `BIGINT` | SÍ | — | FK → `usuario.id` `ON DELETE SET NULL` | Usuario que ejecutó la operación. `NULL` si el usuario fue borrado. |
| `username` | `VARCHAR(60)` | NO | — | — | Nombre de usuario denormalizado. Conserva el rastro si `usuario_id` se anula. |
| `accion` | `VARCHAR(30)` | NO | — | CK: `CREAR` \| `ACTUALIZAR` \| `ELIMINAR` \| `LOGIN` \| `LOGOUT` \| `CAMBIO_ESTADO` | Tipo de acción registrada. |
| `entidad` | `VARCHAR(60)` | NO | — | — | Nombre lógico de la entidad afectada (`Contribuyente`, `Obligacion`, `Alicuota`…). |
| `entidad_id` | `VARCHAR(60)` | SÍ | — | — | ID de la entidad. `VARCHAR` para soportar claves compuestas serializadas. |
| `valores_previos` | `JSONB` | SÍ | — | — | Snapshot de la fila antes del cambio. `NULL` para acciones de sesión. |
| `valores_nuevos` | `JSONB` | SÍ | — | — | Snapshot de la fila después del cambio. `NULL` para eliminaciones o sesiones. |
| `ip_origen` | `VARCHAR(45)` | SÍ | — | — | Dirección IP del cliente (soporta IPv6). |
| `fecha` | `TIMESTAMPTZ` | NO | `now()` | — | Momento del registro. |

**Índices:**
- `ix_auditoria_fecha` (DESC) — consultas recientes.
- `ix_auditoria_entidad` sobre (`entidad`, `entidad_id`) — "quién tocó esta fila".
- `ix_auditoria_usuario` — actividad por usuario.

**Regla de escritura:** el registro ocurre **en la misma transacción** de la operación auditada. Si la operación se revierte, la auditoría también.

---

# 5. Resumen de relaciones

```
rol ──┐
      ├──< usuario >── contribuyente ──> tipo_contribuyente
                        │             ──> actividad_economica
                        │             ──> regimen_tributario
                        │             ──> categoria_contribuyente
                        │
                        └──< obligacion >── impuesto ──< alicuota
                                     │
                                     └──< periodo_obligacion

impuesto ──< calendario_vencimiento
feriado (independiente)

auditoria ──> usuario (opcional)
```

**Leyenda:** `A ──< B` = "un A tiene muchos B" (relación 1:N).

---

# 6. Cardinalidades relevantes

| Relación | Cardinalidad | Restricción |
|---|---|---|
| `contribuyente` — `obligacion` | 1 : N | Solo 1 obligación **vigente** por impuesto (índice parcial `ux_obligacion_vigente`). |
| `obligacion` — `periodo_obligacion` | 1 : N | Al borrar la obligación se borran sus periodos (`CASCADE`). |
| `impuesto` — `alicuota` | 1 : N | Sin vigencias solapadas (`EXCLUDE`). |
| `impuesto` — `calendario_vencimiento` | 1 : N | Una fecha por combinación año/periodo/dígito NIT. |
| `usuario` — `contribuyente` | N : 1 | Opcional. Solo usuarios con rol `CONTRIBUYENTE` la usan. |
| `usuario` — `rol` | N : 1 | Obligatoria. |
| `auditoria` — `usuario` | N : 1 | Opcional (`ON DELETE SET NULL`). |

---

*Documento generado para el Sprint 1. Se actualiza en cada sprint con las nuevas tablas.*
