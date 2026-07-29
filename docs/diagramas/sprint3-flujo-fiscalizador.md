# Sprint 3 — Flujo del Fiscalizador

Cómo trabaja el rol FISCALIZADOR: recibe alertas de inconsistencia generadas por el motor de reglas, decide si convertirlas en Orden de Verificación con alcance limitado, revisa las declaraciones/facturas del contribuyente dentro de ese alcance, registra hallazgos y cierra la orden (conforme / con deuda determinada). La autorización es de tres niveles: rol (`@PreAuthorize`), asignación de orden (solo ve sus órdenes) y alcance (solo ve periodos/impuestos incluidos en la orden).

## Diagrama A — Detección y triage de alertas

```mermaid
flowchart TD
    classDef fiscal fill:#E0E7FF,stroke:#4338CA,color:#312E81
    classDef sistema fill:#E5E7EB,stroke:#374151,color:#111827
    classDef decision fill:#FCE7F3,stroke:#BE185D,color:#831843
    classDef alerta fill:#FEE2E2,stroke:#DC2626,color:#7F1D1D
    classDef exito fill:#D1FAE5,stroke:#059669,color:#064E3B

    Job[[Job programado / trigger manual admin]]:::sistema
    Motor[(MotorReglasFiscalizacion:<br/>evalúa 4 reglas<br/>contra declaraciones,<br/>facturas y compras del período)]:::sistema

    R1[Regla 1: activo sin declarar<br/>periodo ya vencido]:::alerta
    R2[Regla 2: débito fiscal<br/>menor que ventas del RCV]:::alerta
    R3[Regla 3: crédito sin<br/>factura de compra respaldada]:::alerta
    R4[Regla 4: N períodos<br/>consecutivos en ceros]:::alerta

    Insert[(INSERT alerta_inconsistencia<br/>estado=ABIERTA<br/>severidad, regla,<br/>contribuyente, periodo)]:::sistema

    Login([Fiscalizador inicia sesión]):::fiscal
    Panel[Panel /fiscalizacion/alertas<br/>filtros: regla, severidad,<br/>gerencia, fecha]:::fiscal
    Abre[Abre detalle de alerta]:::fiscal
    Trg{Decisión<br/>fiscalizador}:::decision

    Desc[Descartar alerta<br/>+ motivo]:::fiscal
    Guarda1[(UPDATE alerta<br/>estado=DESCARTADA)]:::sistema

    EnRev[Marcar en revisión<br/>agrega notas]:::fiscal
    Guarda2[(UPDATE alerta<br/>estado=EN_REVISION)]:::sistema

    Convertir[Convertir en Orden<br/>de Verificación]:::fiscal
    IrOV([Flujo Diagrama B]):::exito

    Job --> Motor
    Motor --> R1 --> Insert
    Motor --> R2 --> Insert
    Motor --> R3 --> Insert
    Motor --> R4 --> Insert

    Insert -.notifica.-> Panel
    Login --> Panel --> Abre --> Trg
    Trg -->|Descartar| Desc --> Guarda1
    Trg -->|Marcar en revisión| EnRev --> Guarda2
    Trg -->|Convertir en OV| Convertir --> IrOV
```

## Diagrama B — Orden de Verificación y cierre con hallazgos

```mermaid
flowchart TD
    classDef fiscal fill:#E0E7FF,stroke:#4338CA,color:#312E81
    classDef admin fill:#FEF3C7,stroke:#B45309,color:#78350F
    classDef sistema fill:#E5E7EB,stroke:#374151,color:#111827
    classDef decision fill:#FCE7F3,stroke:#BE185D,color:#831843
    classDef contrib fill:#DBEAFE,stroke:#2563EB,color:#1E3A5F
    classDef exito fill:#D1FAE5,stroke:#059669,color:#064E3B
    classDef pago fill:#FEE2E2,stroke:#DC2626,color:#7F1D1D

    Origen([Origen: alerta convertida<br/>o creación directa por admin]):::fiscal
    Form[Formulario Orden de Verificación:<br/>contribuyente,<br/>alcance impuesto,<br/>alcance periodoDesde/Hasta,<br/>fiscalizador asignado]:::fiscal

    ValAdm{Autorización nivel 3<br/>admin aprueba asignación}:::decision
    Emi[(INSERT orden_verificacion<br/>numero=OV-YYYY-NNNN<br/>estado=EMITIDA<br/>+ INSERT auditoria)]:::sistema
    Notif[Notificar fiscalizador:<br/>nueva OV asignada]:::sistema

    Bandeja[Fiscalizador entra a<br/>/fiscalizacion/ordenes<br/>ve solo SUS OV]:::fiscal
    Abre[Abrir OV]:::fiscal
    Vista[Sistema muestra:<br/>declaraciones + facturas<br/>+ compras del contribuyente<br/>SOLO dentro del alcance]:::sistema

    Trabaja[Fiscalizador revisa<br/>documentación]:::fiscal
    Reg[Registrar hallazgo:<br/>tipo, descripción,<br/>monto sugerido]:::fiscal
    Guarda[(INSERT hallazgo<br/>ligado a la OV)]:::sistema

    Ready{Fiscalizador<br/>termina revisión}:::decision

    Confo[Cerrar CONFORME<br/>sin hallazgos]:::fiscal
    G1[(UPDATE OV<br/>estado=CERRADA_CONFORME<br/>fechaCierre<br/>+ auditoria)]:::sistema

    Deuda[Cerrar CON_DEUDA<br/>consolidar hallazgos<br/>en monto total]:::fiscal
    G2[(UPDATE OV<br/>estado=CERRADA_CON_DEUDA<br/>montoDeterminado<br/>+ auditoria)]:::sistema
    Emite[(Emite evento<br/>DeudaFiscalizacionDeterminadaEvent)]:::sistema
    BolFisc[(Hook Sprint 3 Pagos:<br/>INSERT boleta_pago tipo=FISCALIZACION<br/>+ deuda tributaria art. 47<br/>UFV + intereses + multa 60%)]:::pago

    Notif2[Notificar contribuyente:<br/>OV cerrada,<br/>ver boleta si aplica]:::contrib
    Portal([Contribuyente ve boleta<br/>en su portal de pagos]):::contrib

    Origen --> Form --> ValAdm
    ValAdm -->|Aprueba| Emi --> Notif --> Bandeja
    ValAdm -->|Rechaza| Bandeja
    Bandeja --> Abre --> Vista --> Trabaja --> Reg --> Guarda
    Guarda --> Ready
    Ready -->|otro hallazgo| Reg
    Ready -->|conforme| Confo --> G1 --> Notif2
    Ready -->|con deuda| Deuda --> G2 --> Emite --> BolFisc --> Notif2
    Notif2 --> Portal
```

## Autorización de 3 niveles (regla arq. 6.3)

| Nivel | Qué valida | Cómo se implementa |
|---|---|---|
| 1. Rol | Que el usuario tenga rol FISCALIZADOR | `@PreAuthorize("hasRole('FISCALIZADOR')")` en el controller |
| 2. Asignación | Que la OV consultada esté asignada a este fiscalizador | `SecurityUtils.getCurrentUserId()` + query `WHERE fiscalizador_asignado_id = :userId` |
| 3. Alcance | Que las declaraciones/facturas consultadas caigan dentro del `alcance` de alguna OV activa suya | Interceptor / método de dominio `OrdenService.puedeVer(userId, contribuyenteId, impuestoId, periodo)` |

## Entidades nuevas (Sprint 3, módulo `modules/fiscalizacion`)

- `AlertaInconsistencia` (regla, contribuyente_id, periodo_anio, periodo_mes, severidad, estado, detectada_en, notas)
- `OrdenVerificacion` (numero, fiscalizador_id, contribuyente_id, alcance_impuesto_id, alcance_periodo_desde, alcance_periodo_hasta, estado, fecha_emision, fecha_cierre, monto_determinado)
- `Hallazgo` (orden_id, tipo, descripcion, monto_sugerido, referencia_declaracion_id, referencia_factura_id)
- Enums: `ReglaInconsistencia`, `SeveridadAlerta`, `EstadoAlerta`, `EstadoOrdenVerificacion`, `TipoHallazgo`

## Relación con módulo de Pagos (Sprint 3)

Cuando una OV cierra con deuda, emite `DeudaFiscalizacionDeterminadaEvent`. El módulo `modules/pago` escucha ese evento y crea una `BoletaPago` tipo=FISCALIZACION con el desglose art. 47 CTB (Tributo Omitido en UFV + intereses tasa iUFV+3 + multa por omisión 60% ó 20% si es antes de Vista de Cargo). El contribuyente la ve en su portal de pagos junto a las boletas ordinarias.
