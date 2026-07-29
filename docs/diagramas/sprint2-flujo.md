# Sprint 2 — Diagramas de flujo (v2)

Flujo funcional del Sprint 2 tras el rediseño de la inscripción pública. Cambios clave respecto a v1:

- La solicitud pública ya **NO pide NIT ni régimen** — el ciudadano solo entrega datos personales + de la empresa.
- El **administrador tributario** es quien asigna al momento de aprobar: **NIT**, **régimen**, **categoría fiscal**, **cierre de gestión**, **gerencia distrital** y **actividades económicas** (principal + secundarias).
- La bitácora de auditoría acepta ahora mensajes de texto planos (columnas `valores_previos`/`valores_nuevos` cambiaron de `JSONB` a `TEXT`).

## Diagrama A — Inscripción pública + aprobación (v2)

```mermaid
flowchart TD
    classDef ciudadano fill:#DBEAFE,stroke:#2563EB,color:#1E3A5F
    classDef admin fill:#FEF3C7,stroke:#B45309,color:#78350F
    classDef sistema fill:#E5E7EB,stroke:#374151,color:#111827
    classDef decision fill:#FCE7F3,stroke:#BE185D,color:#831843
    classDef exito fill:#D1FAE5,stroke:#059669,color:#064E3B
    classDef error fill:#FEE2E2,stroke:#DC2626,color:#7F1D1D

    Start([Ciudadano entra a /solicitud-inscripcion]):::ciudadano
    W1[Paso 1 - Datos personales<br/>tipoPersona, nombres, apellidos,<br/>email, telefono]:::ciudadano
    W2[Paso 2 - Datos de la empresa<br/>denominacion, razon social,<br/>domicilio fiscal, fecha inicio actividades]:::ciudadano
    W3[Paso 3 - Revision y envio]:::ciudadano

    Val{Validaciones basicas:<br/>email, campos requeridos}:::decision
    ValErr[Devolver 400 con errores<br/>al wizard]:::error

    Crea[(INSERT solicitud_inscripcion<br/>estado=PENDIENTE<br/>NIT/regimen/categoria/cierre = NULL<br/>datos personales y empresa completos)]:::sistema
    Tramite[Genera numero tramite<br/>SOL-2026-000123]:::sistema
    Pantalla1[Pantalla publica:<br/>Su tramite es SOL-...<br/>El administrador tributario<br/>asignara NIT y regimen]:::exito

    Bandeja[Admin abre bandeja<br/>/solicitudes]:::admin
    Revisa[Admin abre detalle solicitud]:::admin
    Decide{Decision admin}:::decision

    Obs[Registra observaciones<br/>estado=OBSERVADA<br/>+ motivo]:::admin
    ObsFin([Ciudadano puede consultar<br/>y reenviar]):::ciudadano

    Rec[Motivo de rechazo<br/>estado=RECHAZADA]:::admin
    RecFin([Solicitud archivada]):::error

    AprobarForm[Modal de aprobacion:<br/>asigna NIT + regimen +<br/>categoria + cierre gestion +<br/>gerencia distrital + actividades]:::admin

    ValNit{NIT asignado<br/>es unico?}:::decision
    NitErr[409 NIT ya existe<br/>en padron]:::error

    Trans[TRANSACCION unica:<br/>1 UPDATE solicitud con valores asignados<br/>2 INSERT contribuyente con NIT + regimen<br/>3 INSERT contribuyente_actividad por cada<br/>4 Genera username + password temporal<br/>5 INSERT usuario rol=CONTRIBUYENTE<br/>6 INSERT obligacion segun impuestos del regimen<br/>7 Genera periodo_obligacion iniciales<br/>8 UPDATE solicitud estado=APROBADA<br/>9 INSERT auditoria]:::sistema
    Creds[Modal al admin:<br/>username=NIT<br/>password=Xy9!aB2f<br/>Copie y entregue al ciudadano]:::exito
    HookMail[[Hook futuro:<br/>enviar email/SMS<br/>hoy solo log]]:::sistema

    Start --> W1 --> W2 --> W3 --> Val
    Val -->|invalido| ValErr --> W1
    Val -->|OK| Crea --> Tramite --> Pantalla1
    Pantalla1 -.notifica.-> Bandeja
    Bandeja --> Revisa --> Decide
    Decide -->|Observar| Obs --> ObsFin
    Decide -->|Rechazar| Rec --> RecFin
    Decide -->|Aprobar| AprobarForm --> ValNit
    ValNit -->|Duplicado| NitErr --> AprobarForm
    ValNit -->|OK| Trans --> Creds --> HookMail
```

## Diagrama B — Operación del contribuyente (facturar → consolidar → declarar)

Sin cambios respecto a v1 — se conserva el flujo operativo del contribuyente ya autenticado.

```mermaid
flowchart TD
    classDef contrib fill:#DBEAFE,stroke:#2563EB,color:#1E3A5F
    classDef publico fill:#F5F3FF,stroke:#7C3AED,color:#4C1D95
    classDef sistema fill:#E5E7EB,stroke:#374151,color:#111827
    classDef decision fill:#FCE7F3,stroke:#BE185D,color:#831843
    classDef pago fill:#FEF3C7,stroke:#B45309,color:#78350F

    Login([Contribuyente hace login]):::contrib
    Portal[Portal /mi-cuenta<br/>bandeja Mis Obligaciones]:::contrib

    Emitir[Emitir factura de venta<br/>datos comprador + detalle]:::contrib
    Calc[(Calculo:<br/>subtotal, descuento,<br/>IVA 13% incluido,<br/>total)]:::sistema
    Cuf[(Genera CUF simulado<br/>+ QR<br/>+ URL /verificar-factura/CUF<br/>estado=VIGENTE)]:::sistema
    Pdf[Muestra factura PDF/HTML<br/>lista para imprimir]:::contrib

    Escanea([Receptor escanea QR]):::publico
    Verif[Pagina publica sin login<br/>muestra emisor, receptor,<br/>importe, CUF, fecha]:::publico

    Compras[Cargar factura de compra<br/>manual: NIT emisor, numero,<br/>fecha, importes]:::contrib
    ValComp{Validacion:<br/>periodo abierto,<br/>NIT emisor OK}:::decision
    GuardaC[(INSERT compra_factura<br/>estado=REGISTRADA)]:::sistema

    Consolidar[Consolidar periodo<br/>seleccionar mes/anio]:::contrib
    ConsCalc[(Suma ventas del periodo<br/>Suma compras del periodo<br/>Resuelve alicuota por fecha<br/>Calcula IVA determinado<br/>Calcula IT determinado)]:::sistema

    Presenta[Presentar declaracion]:::contrib
    Guarda[(INSERT declaracion IVA F-200<br/>INSERT declaracion IT F-400<br/>+ declaracion_detalle_venta<br/>+ declaracion_detalle_compra<br/>estado=PRESENTADA<br/>UPDATE periodo_obligacion=DECLARADO)]:::sistema

    Impuesto{Impuesto<br/>determinado > 0?}:::decision
    Boleta[(Hook Sprint 3:<br/>INSERT boleta_pago<br/>estado=PENDIENTE)]:::pago
    SinBol[Declaracion sin saldo]:::sistema

    Iue{Cierre gestion<br/>alcanzado?}:::decision
    IueDecl[Declarar IUE F-500<br/>usa ingresos/gastos anuales<br/>segun cierreGestion]:::contrib
    IueGuarda[(INSERT declaracion IUE F-500<br/>alicuota 25%)]:::sistema

    Bandeja[Actualiza bandeja<br/>Mis Obligaciones:<br/>al dia / proxima / vencida]:::contrib

    Login --> Portal
    Portal --> Emitir --> Calc --> Cuf --> Pdf
    Cuf -.QR imprimible.-> Escanea --> Verif

    Portal --> Compras --> ValComp
    ValComp -->|error| Compras
    ValComp -->|OK| GuardaC

    Portal --> Consolidar --> ConsCalc --> Presenta --> Guarda --> Impuesto
    Impuesto -->|Si| Boleta --> Bandeja
    Impuesto -->|No| SinBol --> Bandeja

    Portal --> Iue
    Iue -->|Si| IueDecl --> IueGuarda --> Impuesto
    Iue -->|No| Bandeja
```

## Diagrama C — Autoría del NIT y régimen (nuevo en v2)

Explicita quién asigna qué en el ciclo de vida de la solicitud.

```mermaid
flowchart LR
    classDef ciudadano fill:#DBEAFE,stroke:#2563EB,color:#1E3A5F
    classDef admin fill:#FEF3C7,stroke:#B45309,color:#78350F
    classDef sistema fill:#E5E7EB,stroke:#374151,color:#111827

    subgraph CI[Ciudadano - anonimo]
        C1[tipo persona]:::ciudadano
        C2[nombres y apellidos]:::ciudadano
        C3[razon social / denominacion]:::ciudadano
        C4[domicilio fiscal]:::ciudadano
        C5[email + telefono]:::ciudadano
        C6[fecha inicio actividades]:::ciudadano
    end

    subgraph AD[Administrador tributario]
        A1[NIT asignado]:::admin
        A2[Regimen tributario]:::admin
        A3[Categoria fiscal - PRICO/GRACO/RESTO]:::admin
        A4[Cierre de gestion - MARZO/JUNIO/SEP/DIC]:::admin
        A5[Gerencia distrital]:::admin
        A6[Actividad economica principal + secundarias]:::admin
    end

    subgraph SI[Sistema - automatico]
        S1[numero de tramite SOL-YYYY-NNNNNN]:::sistema
        S2[username = NIT]:::sistema
        S3[password temporal segura]:::sistema
        S4[obligaciones por impuestos del regimen]:::sistema
        S5[periodo_obligacion iniciales]:::sistema
        S6[fila en auditoria]:::sistema
    end

    CI --> S1
    CI --> AD
    AD --> S2
    AD --> S3
    AD --> S4
    AD --> S5
    AD --> S6
```
