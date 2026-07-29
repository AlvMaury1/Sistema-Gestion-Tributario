# Diagrama de casos de uso — Sprint 1 + Sprint 2

Casos de uso agrupados por módulo. Azul = Sprint 1, verde = Sprint 2, gris punteado = Sprint 3 (deshabilitado en MVP).

```mermaid
flowchart LR
    classDef actor fill:#FEF3C7,stroke:#B45309,color:#78350F,font-weight:bold
    classDef uc fill:#DBEAFE,stroke:#2563EB,color:#1E3A5F
    classDef ucS2 fill:#D1FAE5,stroke:#059669,color:#064E3B
    classDef ucS3 fill:#F3F4F6,stroke:#9CA3AF,color:#6B7280,stroke-dasharray: 5 5

    Ciudadano(("Ciudadano<br/>no registrado")):::actor
    Receptor(("Receptor<br/>de factura")):::actor
    Contrib(("Contribuyente")):::actor
    Admin(("Administrador<br/>tributario")):::actor
    Fiscal(("Fiscalizador")):::actor

    subgraph SIS["Sistema de Gestión Tributaria"]

        subgraph M_PUB["Módulo público (sin login)"]
            UC_SOL(["Solicitar inscripción<br/>como contribuyente"]):::ucS2
            UC_CONS(["Consultar estado<br/>del trámite"]):::ucS2
            UC_VER(["Verificar factura<br/>por CUF/QR"]):::ucS2
        end

        subgraph M_AUTH["Autenticación (Sprint 1)"]
            UC_LOG(["Iniciar sesión"]):::uc
            UC_OUT(["Cerrar sesión"]):::uc
        end

        subgraph M_ADM["Administración padrón (Sprint 1)"]
            UC_USR(["Gestionar usuarios<br/>y roles"]):::uc
            UC_IMP(["Configurar impuestos<br/>y alícuotas"]):::uc
            UC_CAL(["Cargar calendario<br/>de vencimientos"]):::uc
            UC_FER(["Gestionar feriados"]):::uc
            UC_REG(["Registrar contribuyente<br/>manualmente"]):::uc
            UC_RRG(["Asignar régimen<br/>y categoría"]):::uc
            UC_OBL(["Asignar obligaciones"]):::uc
            UC_BUS(["Buscar contribuyentes"]):::uc
            UC_BAJ(["Dar de baja / reactivar"]):::uc
        end

        subgraph M_S2A["Admisión (Sprint 2)"]
            UC_BAN(["Ver bandeja<br/>solicitudes pendientes"]):::ucS2
            UC_APR(["Aprobar solicitud<br/>+ generar credenciales"]):::ucS2
            UC_OBS(["Observar solicitud"]):::ucS2
            UC_REC(["Rechazar solicitud"]):::ucS2
        end

        subgraph M_S2F["Facturación (Sprint 2)"]
            UC_EMI(["Emitir factura<br/>de venta"]):::ucS2
            UC_ANU(["Anular factura"]):::ucS2
            UC_CMP(["Registrar factura<br/>de compra"]):::ucS2
            UC_PVT(["Configurar punto<br/>de venta"]):::ucS2
        end

        subgraph M_S2D["Declaraciones (Sprint 2)"]
            UC_CONSOL(["Consolidar periodo<br/>mensual"]):::ucS2
            UC_IVA(["Declarar IVA (F-200)"]):::ucS2
            UC_IT(["Declarar IT (F-400)"]):::ucS2
            UC_IUE(["Declarar IUE (F-500)"]):::ucS2
            UC_MIS(["Ver Mis Obligaciones<br/>(vencidas/próximas)"]):::ucS2
        end

        subgraph M_S3["Sprint 3 (deshabilitado en MVP)"]
            UC_PAG(["Generar boleta y<br/>pagar"]):::ucS3
            UC_ORD(["Emitir orden<br/>de verificación"]):::ucS3
            UC_INC(["Detectar<br/>inconsistencias"]):::ucS3
            UC_REP(["Reportes tributarios"]):::ucS3
        end
    end

    Ciudadano --> UC_SOL
    Ciudadano --> UC_CONS
    Receptor --> UC_VER

    Contrib --> UC_LOG
    Contrib --> UC_OUT
    Contrib --> UC_EMI
    Contrib --> UC_ANU
    Contrib --> UC_CMP
    Contrib --> UC_PVT
    Contrib --> UC_CONSOL
    Contrib --> UC_IVA
    Contrib --> UC_IT
    Contrib --> UC_IUE
    Contrib --> UC_MIS
    Contrib --> UC_BUS
    Contrib -.-> UC_PAG

    Admin --> UC_LOG
    Admin --> UC_OUT
    Admin --> UC_USR
    Admin --> UC_IMP
    Admin --> UC_CAL
    Admin --> UC_FER
    Admin --> UC_REG
    Admin --> UC_RRG
    Admin --> UC_OBL
    Admin --> UC_BUS
    Admin --> UC_BAJ
    Admin --> UC_BAN
    Admin --> UC_APR
    Admin --> UC_OBS
    Admin --> UC_REC
    Admin -.-> UC_REP

    Fiscal --> UC_LOG
    Fiscal --> UC_OUT
    Fiscal --> UC_BUS
    Fiscal -.-> UC_ORD
    Fiscal -.-> UC_INC
    Fiscal -.-> UC_REP
```
