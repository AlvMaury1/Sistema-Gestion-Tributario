# Sistema Tributario · Frontend

Frontend del Sprint 1 del **Sistema de Gestión Tributaria y Recaudación Fiscal** (Grupo 10, INF-266).

**Stack:** React 18 · Vite · TypeScript · Refine.dev · Ant Design 5 · Axios

---

## Instalación y arranque

**Requisitos:** Node.js 20+ y npm 10+, backend Spring Boot corriendo en `http://localhost:8080`.

```powershell
cd frontend
npm install
npm run dev
```

Abre **http://localhost:5173**. Las llamadas a `/api/*` se enrutan al backend por el proxy de Vite.

---

## Manual de usuario

### 1. Iniciar sesión

- Abre `http://localhost:5173`.
- Ingresa tu **usuario** y **contraseña**.
- El sistema recuerda tu sesión hasta que cierres el navegador o hagas clic en **Cerrar sesión**.
- Tras 5 intentos fallidos la cuenta se bloquea por 15 minutos.

**Cuenta inicial de prueba (solo desarrollo):**

| Usuario | Contraseña | Rol |
|---------|-----------|-----|
| `admin` | `Admin123!` | ADMINISTRADOR |

---

### 2. Roles del sistema

El menú lateral cambia según el rol de tu cuenta:

| Rol | Puede ver | Puede hacer |
|-----|-----------|-------------|
| **ADMINISTRADOR** | Todo el sistema | Crear/editar/eliminar en todos los módulos |
| **FISCALIZADOR** | Contribuyentes, Obligaciones, Impuestos, Alícuotas, Calendarios, Feriados | Solo consulta (lectura) |
| **CONTRIBUYENTE** | Su propia ficha y sus obligaciones | Consulta de sus datos |

Si intentas acceder a una URL que no te corresponde, verás una pantalla **403 – Acceso denegado**.

---

### 3. Panel principal (Dashboard)

- **Como administrador:** ves KPIs (contribuyentes registrados, impuestos, obligaciones, feriados) y accesos rápidos a las acciones más comunes.
- **Como contribuyente:** ves tu ficha resumida y tus obligaciones vigentes.

---

### 4. Gestionar impuestos y alícuotas *(admin)*

**Flujo recomendado al inicio del año fiscal:**

1. Ve al menú **Impuestos**. Ya vienen precargados **IVA, IT, IUE**. Si necesitas dar de alta un nuevo tributo, clic en **Nuevo impuesto** y completa código, nombre, formulario y periodicidad.
2. Ve al menú **Alícuotas**. Elige un impuesto en el filtro y verás su historial. Para agregar una nueva vigencia, clic en **Nueva alícuota**:
   - Selecciona el impuesto.
   - Ingresa el porcentaje (0 a 100).
   - Define **Vigencia desde** (obligatoria) y **Vigencia hasta** (opcional; vacío = indefinida).
   - El sistema **rechaza** vigencias que se solapen con otra existente.
3. Ve al menú **Calendarios**. Elige el impuesto y el año.
   - Clic en **Cargar calendario** para agregar una entrada.
   - Debes cargar una fecha por cada combinación de **año + periodo + último dígito del NIT** (10 fechas por período mensual).
4. Ve al menú **Feriados**. Ajusta el rango de fechas.
   - Los feriados 2026 ya vienen precargados.
   - Puedes agregar nuevos o eliminar los que no apliquen.
   - Estos feriados **corren automáticamente** las fechas de vencimiento al siguiente día hábil.

---

### 5. Registrar un contribuyente *(admin)*

1. Menú **Contribuyentes → Registrar contribuyente**.
2. **Identificación:**
   - NIT (5–15 dígitos numéricos).
   - Tipo de contribuyente (Persona natural / jurídica / empresa unipersonal).
   - Según el tipo, el formulario pide **Razón social** o **Nombres + Apellidos**.
3. **Clasificación tributaria:**
   - Régimen (General / RTS / STI / RAU).
   - Categoría (PRICO / GRACO / RESTO).
   - Actividad económica.
4. **Contacto y domicilio:** domicilio fiscal, email y teléfono.
5. Clic en **Registrar contribuyente**. Serás llevado a la ficha del contribuyente.

**Validaciones automáticas:**
- Si el NIT ya existe → se muestra la denominación del contribuyente existente.
- Persona jurídica sin razón social → error.
- Persona natural sin nombres o apellido paterno → error.

---

### 6. Buscar y consultar contribuyentes

Menú **Contribuyentes**:

- **Filtros disponibles:** NIT, denominación, régimen, categoría, estado.
- **Ordenación:** por columnas (clic en el encabezado).
- **Paginación:** 10, 20, 50 o 100 por página.
- Clic en **Ver** para abrir la ficha completa con sus obligaciones vigentes.
- Clic en **Editar** *(admin)* para modificar domicilio, actividad, email o teléfono.

---

### 7. Cambiar régimen tributario *(admin)*

Desde la ficha del contribuyente:

1. Clic en **Cambiar régimen** (arriba a la derecha).
2. Elige el nuevo régimen y opcionalmente una nueva categoría.
3. Ingresa la **fecha de efecto** del cambio.
4. Confirmar.

⚠ El sistema **rechaza** cambiar a un régimen especial (RTS/STI/RAU) si el contribuyente tiene obligaciones vigentes de **IVA/IT/IUE** — primero debes cesar esas obligaciones.

---

### 8. Dar de baja o reactivar contribuyente *(admin)*

Desde la ficha del contribuyente:

1. **Dar de baja:** botón rojo. Se pide fecha de efecto. Al confirmar:
   - El contribuyente queda **INACTIVO**.
   - No podrá emitir facturas ni generar nuevos periodos exigibles.
   - **Se conservan** sus declaraciones y deudas anteriores.
2. **Reactivar:** botón que aparece cuando el contribuyente está de baja. Se pide fecha de efecto.

---

### 9. Asignar obligaciones tributarias *(admin)*

Desde la ficha del contribuyente:

1. Clic en **Asignar obligación** (dentro de la tarjeta "Obligaciones vigentes").
2. En el formulario se precarga el contribuyente.
3. Elige el **impuesto** y la **fecha de inicio** de la obligación.
4. Clic en **Asignar obligación**.
5. El sistema:
   - Verifica que el impuesto sea compatible con el régimen del contribuyente.
   - Verifica que no exista otra obligación vigente del mismo impuesto para ese contribuyente.
   - **Genera automáticamente todos los periodos exigibles** desde la fecha de inicio hasta el mes actual, usando el calendario del SIN y el último dígito del NIT, corriendo por feriados.

**Cesar una obligación:** desde el detalle de la obligación, clic en **Cesar obligación** e ingresa la fecha de fin. Se conservan los periodos anteriores; no se generan nuevos.

---

### 10. Gestionar usuarios y roles *(solo admin)*

Menú **Usuarios → Crear usuario**:

1. Ingresa username (3–60 chars), contraseña (mínimo 8), nombre completo, email.
2. Elige el rol (ADMINISTRADOR / FISCALIZADOR / CONTRIBUYENTE).
3. **Si el rol es CONTRIBUYENTE**, aparece un buscador de contribuyentes:
   - Solo se listan **contribuyentes sin usuario asociado**.
   - Escribe la denominación o abre el desplegable para ver los disponibles.
   - Si el contribuyente aún no existe, primero regístralo en el módulo de Contribuyentes.
4. Clic en **Crear usuario**.

**Editar usuario:** cambia rol, email, nombre y estado (activo/inactivo). La contraseña se cambia en `Editar → Cambiar contraseña`.

---

### 11. Experiencia del CONTRIBUYENTE

Cuando un usuario CONTRIBUYENTE inicia sesión:

- **Menú lateral:** Panel principal · Mi ficha · Mis obligaciones.
- **Panel principal:** muestra su nombre y un resumen de sus obligaciones vigentes.
- **Mi ficha:** su información del padrón. **No** ve botones de editar, cambiar régimen o dar de baja.
- **Mis obligaciones:** lista de sus obligaciones vigentes con sus periodos exigibles.
- **No** ve los módulos de Impuestos, Alícuotas, Calendarios, Feriados ni Usuarios.
- **No** puede consultar la ficha de otro contribuyente aunque escriba la URL a mano (el backend rechaza con 403).

---

### 12. Cerrar sesión

Clic en tu nombre (arriba a la derecha) → **Cerrar sesión**. Vuelves al login.

---

## Design system

Los colores, tipografía y espaciado siguen la especificación institucional. Toda la configuración vive en `src/theme.ts`:

- **Primario** `#1E3A5F` · **Acción** `#2563EB` · **Éxito** `#16A34A` · **Advertencia** `#F59E0B` · **Error** `#DC2626`
- **Sidebar** fondo `#102A43`, hover `#1D4ED8`, activo `#2563EB`, texto blanco
- **Fuente** Inter, tamaños según spec (título página 28px, secciones 24px, texto 14/16px)
- **Escala de espaciado** múltiplos de 8px
- **Border radius** 8px botones/inputs, 12px cards, 16px modales
- **Sombras** `0 2px 8px rgba(0,0,0,0.06)`

## Estructura del proyecto

```
src/
├── main.tsx                    Punto de entrada
├── App.tsx                     Refine + rutas + RoleRoute
├── theme.ts                    ConfigProvider + paleta institucional
├── index.css                   Reset + fuente Inter
│
├── types/api.ts                Interfaces TypeScript de todos los DTOs del backend
│
├── providers/
│   ├── httpClient.ts           Axios con interceptor JWT
│   ├── authProvider.ts         Login/logout/check/permisos para Refine
│   └── dataProvider.ts         Adaptador Spring Pageable → Refine
│
├── hooks/
│   ├── useCatalogos.ts         Regímenes, categorías, tipos, actividades, roles
│   └── useIdentity.ts          Usuario autenticado + flags esAdmin/esContribuyente
│
├── components/
│   ├── AppLayout.tsx           Sider + Header + Outlet
│   ├── AppSider.tsx            Menú filtrado por rol (280px)
│   ├── AppHeader.tsx           Barra con dropdown de usuario + logout
│   ├── PageHeader.tsx          Encabezado consistente
│   └── RoleRoute.tsx           Guard de rutas por rol
│
└── pages/
    ├── Login.tsx               Split-screen institucional
    ├── Dashboard.tsx           Dos vistas: admin y contribuyente
    ├── NotFound.tsx            404
    ├── Forbidden.tsx           403
    ├── contribuyentes/         List, Create, Show, Edit (+ modales de régimen/estado)
    ├── impuestos/              List, Create, Edit
    ├── alicuotas/              List, Create
    ├── obligaciones/           Landing, Create, Show
    ├── usuarios/               List, Create, Edit
    ├── calendarios/            List, Create
    └── feriados/               List, Create
```

## Cómo se autentica

`src/providers/httpClient.ts` inyecta el header `Authorization: Bearer <token>` en cada petición leyendo `localStorage["tributario.token"]`. Si el backend responde `401`, el interceptor limpia el token y el `authProvider` redirige a `/login`.

## Autorización en tres niveles

1. **Frontend (UX):** `AppSider` oculta secciones que el rol no puede usar; los botones admin-only no se renderizan para otros roles.
2. **Frontend (routing):** `RoleRoute` muestra 403 si alguien navega a una URL sin permiso.
3. **Backend (seguridad real):** aunque el frontend fallase, el backend rechaza con 401/403. Un CONTRIBUYENTE nunca puede leer datos de otro contribuyente aunque manipule la URL o llame la API directamente.

## Build de producción

```powershell
npm run build
```

Genera `dist/` estático. Servir con nginx o dejar que Spring lo sirva como fallback SPA.

## Riesgos / pendientes

- No hay endpoint `GET /api/roles` — el select de roles hardcodea los 3 códigos base en `hooks/useCatalogos.ts`.
- El módulo Calendarios permite carga individual. La carga masiva (`POST /api/calendarios/masivo`) del backend existe pero sin UI aún.
- No hay pantalla de "Mi cuenta" para que el usuario cambie su propia contraseña — solo el admin puede hacerlo desde Usuarios → Editar.
