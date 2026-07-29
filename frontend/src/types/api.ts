// ─── Compartidos ─────────────────────────────────────────────────────

export interface PageResponse<T> {
  contenido: T[];
  pagina: number;
  tamanio: number;
  totalElementos: number;
  totalPaginas: number;
  primera: boolean;
  ultima: boolean;
}

export interface ProblemDetail {
  type?: string;
  title: string;
  status: number;
  detail: string;
  instance?: string;
  errores?: Record<string, string>;
  [key: string]: unknown;
}

// ─── Auth ────────────────────────────────────────────────────────────

export interface LoginRequest {
  username: string;
  password: string;
}

export interface UsuarioAutenticado {
  id: number;
  username: string;
  nombreCompleto: string | null;
  email: string | null;
  rol: string;
  contribuyenteId: number | null;
}

export interface AuthResponse {
  token: string;
  tipo: string;
  expiraEnMinutos: number;
  usuario: UsuarioAutenticado;
}

// ─── Usuarios ────────────────────────────────────────────────────────

export interface Usuario {
  id: number;
  username: string;
  email: string | null;
  nombreCompleto: string | null;
  rolCodigo: string;
  rolDescripcion: string;
  contribuyenteId: number | null;
  activo: boolean;
  ultimaSesion: string | null;
}

export interface CrearUsuarioRequest {
  username: string;
  password: string;
  email?: string;
  nombreCompleto?: string;
  rolId: number;
  contribuyenteId?: number;
}

export interface ActualizarUsuarioRequest {
  email?: string;
  nombreCompleto?: string;
  rolId: number;
  activo: boolean;
}

export interface Rol {
  id: number;
  codigo: string;
  descripcion: string;
}

// ─── Impuestos ───────────────────────────────────────────────────────

export type PeriodicidadImpuesto = "MENSUAL" | "ANUAL";

export interface Impuesto {
  id: number;
  codigo: string;
  nombre: string;
  formulario: string;
  periodicidad: PeriodicidadImpuesto;
  activo: boolean;
}

export interface CrearImpuestoRequest {
  codigo: string;
  nombre: string;
  formulario: string;
  periodicidad: PeriodicidadImpuesto;
}

export interface ActualizarImpuestoRequest {
  nombre: string;
  formulario: string;
  activo: boolean;
}

// ─── Alicuotas ───────────────────────────────────────────────────────

export interface Alicuota {
  id: number;
  impuestoId: number;
  impuestoCodigo: string;
  porcentaje: number;
  fechaInicio: string;
  fechaFin: string | null;
}

export interface CrearAlicuotaRequest {
  impuestoId: number;
  porcentaje: number;
  fechaInicio: string;
  fechaFin?: string;
}

// ─── Calendarios / Feriados ─────────────────────────────────────────

export interface CalendarioVencimiento {
  id: number;
  impuestoId: number;
  impuestoCodigo: string;
  anio: number;
  numeroPeriodo: number;
  digitoNit: number;
  fechaVencimiento: string;
}

export interface CalendarioVencimientoRequest {
  impuestoId: number;
  anio: number;
  numeroPeriodo: number;
  digitoNit: number;
  fechaVencimiento: string;
}

export type AmbitoFeriado = "NACIONAL" | "DEPARTAMENTAL";

export interface Feriado {
  id: number;
  fecha: string;
  descripcion: string;
  ambito: AmbitoFeriado;
}

export interface CrearFeriadoRequest {
  fecha: string;
  descripcion: string;
  ambito: AmbitoFeriado;
}

// ─── Catalogos ───────────────────────────────────────────────────────

export interface CatalogoItem {
  id: number;
  codigo: string;
  nombre: string;
}

// ─── Contribuyentes ─────────────────────────────────────────────────

export type EstadoContribuyente = "ACTIVO" | "INACTIVO";

export interface ContribuyenteResumen {
  id: number;
  nit: string;
  denominacion: string;
  regimenCodigo: string;
  categoriaCodigo: string;
  estado: EstadoContribuyente;
}

export interface ObligacionResumen {
  id: number;
  impuestoCodigo: string;
  impuestoNombre: string;
  periodicidad: string;
  fechaInicio: string;
  fechaFin: string | null;
  proximoVencimiento: string | null;
}

export interface Contribuyente {
  id: number;
  nit: string;
  tipoContribuyenteCodigo: string;
  tipoContribuyenteNombre: string;
  denominacion: string;
  razonSocial: string | null;
  nombres: string | null;
  apellidoPaterno: string | null;
  apellidoMaterno: string | null;
  domicilioFiscal: string;
  actividadEconomicaId: number;
  actividadEconomicaDescripcion: string;
  regimenId: number;
  regimenCodigo: string;
  regimenNombre: string;
  categoriaId: number;
  categoriaCodigo: string;
  categoriaNombre: string;
  email: string | null;
  telefono: string | null;
  fechaInicioActividades: string;
  estado: EstadoContribuyente;
  fechaEfectoEstado: string;
  obligacionesVigentes: ObligacionResumen[];
}

export interface CrearContribuyenteRequest {
  nit: string;
  tipoContribuyenteId: number;
  razonSocial?: string;
  nombres?: string;
  apellidoPaterno?: string;
  apellidoMaterno?: string;
  domicilioFiscal: string;
  actividadEconomicaId: number;
  regimenId: number;
  categoriaId: number;
  email?: string;
  telefono?: string;
  fechaInicioActividades: string;
}

export interface ActualizarContribuyenteRequest {
  domicilioFiscal: string;
  actividadEconomicaId: number;
  email?: string;
  telefono?: string;
}

export interface CambiarRegimenRequest {
  regimenId: number;
  categoriaId?: number;
  fechaEfecto: string;
}

export interface CambiarEstadoRequest {
  estado: EstadoContribuyente;
  fechaEfecto: string;
}

// ─── Obligaciones ────────────────────────────────────────────────────

export interface Obligacion {
  id: number;
  contribuyenteId: number;
  impuestoId: number;
  impuestoCodigo: string;
  impuestoNombre: string;
  periodicidad: PeriodicidadImpuesto;
  fechaInicio: string;
  fechaFin: string | null;
  vigente: boolean;
}

export interface AsignarObligacionRequest {
  contribuyenteId: number;
  impuestoId: number;
  fechaInicio: string;
}

export interface CesarObligacionRequest {
  fechaFin: string;
}

export type EstadoPeriodo = "PENDIENTE" | "DECLARADO" | "OMISO" | "PAGADO";

export interface PeriodoObligacion {
  id: number;
  obligacionId: number;
  anio: number;
  numeroPeriodo: number;
  fechaVencimiento: string;
  estado: EstadoPeriodo;
}

export interface MisPeriodoItem {
  periodoObligacionId: number;
  obligacionId: number;
  impuestoId: number;
  impuestoCodigo: string;
  impuestoNombre: string;
  formulario: string;
  anio: number;
  numeroPeriodo: number;
  fechaVencimiento: string;
  estado: EstadoPeriodo;
  diasParaVencer: number;
}

export interface MisPeriodosResponse {
  vencidas: MisPeriodoItem[];
  proximas: MisPeriodoItem[];
  alDia: MisPeriodoItem[];
}

export type TipoPersona = "NATURAL" | "JURIDICA" | "EMPRESA_UNIPERSONAL";
export type TipoDocumento = "CI" | "CI_EXTRANJERO" | "PASAPORTE";
export type CierreGestion = "MARZO" | "JUNIO" | "SEPTIEMBRE" | "DICIEMBRE";
export type GerenciaDistrital =
  | "LA_PAZ"
  | "EL_ALTO"
  | "COCHABAMBA"
  | "SANTA_CRUZ"
  | "ORURO"
  | "POTOSI"
  | "CHUQUISACA"
  | "TARIJA"
  | "BENI"
  | "PANDO"
  | "GRACO_NACIONAL";
export type EstadoSolicitud = "PENDIENTE" | "OBSERVADA" | "APROBADA" | "RECHAZADA";

export interface SolicitudActividadInput {
  actividadEconomicaId: number;
  esPrincipal: boolean;
}

export interface SolicitudDocumentoInput {
  tipo: "CI" | "POA" | "CROQUIS" | "SERVICIO_BASICO";
  nombreArchivo: string;
}

export interface SolicitudCreateRequest {
  tipoPersona: TipoPersona;
  tipoDocumento: TipoDocumento;
  numeroDocumento: string;
  complementoCi?: string;
  razonSocial?: string;
  nombres?: string;
  apellidoPaterno?: string;
  apellidoMaterno?: string;
  domicilioFiscal: string;
  email: string;
  telefono?: string;
  fechaInicioActividades: string;
  documentos?: SolicitudDocumentoInput[];
}

export interface NitSugeridoResponse {
  nitSugerido: string;
  numeroDocumento: string;
  prefijoTipo: string;
}

export interface SolicitudAprobacionRequest {
  nitAsignado: string;
  regimenId: number;
  categoriaId: number;
  cierreGestion: CierreGestion;
  gerenciaDistrital: GerenciaDistrital;
  actividades: SolicitudActividadInput[];
  usernameSugerido?: string;
  comentarioInterno?: string;
}

export interface SolicitudActividad {
  id: number;
  actividadEconomicaId: number;
  actividadCodigo: string;
  actividadDescripcion: string;
  esPrincipal: boolean;
}

export interface SolicitudDocumento {
  id: number;
  tipo: string;
  nombreArchivo: string;
  fechaCarga: string;
}

export interface SolicitudResponse {
  id: number;
  numeroTramite: string;
  nitSolicitado: string | null;
  tipoPersona: TipoPersona;
  tipoDocumento: TipoDocumento | null;
  numeroDocumento: string | null;
  complementoCi: string | null;
  denominacion: string;
  razonSocial: string | null;
  nombres: string | null;
  apellidoPaterno: string | null;
  apellidoMaterno: string | null;
  domicilioFiscal: string;
  email: string;
  telefono: string | null;
  regimenId: number | null;
  regimenCodigo: string | null;
  regimenNombre: string | null;
  categoriaId: number | null;
  categoriaCodigo: string | null;
  categoriaNombre: string | null;
  cierreGestion: CierreGestion | null;
  gerenciaDistrital: GerenciaDistrital | null;
  fechaInicioActividades: string;
  estado: EstadoSolicitud;
  observaciones: string | null;
  fechaEnvio: string;
  fechaResolucion: string | null;
  resueltoPorUsuarioId: number | null;
  resueltoPorUsername: string | null;
  contribuyenteGeneradoId: number | null;
  usuarioGeneradoId: number | null;
  actividades: SolicitudActividad[];
  documentos: SolicitudDocumento[];
}

export interface SolicitudSummary {
  id: number;
  numeroTramite: string;
  nitSolicitado: string | null;
  tipoPersona: TipoPersona;
  tipoDocumento: TipoDocumento | null;
  numeroDocumento: string | null;
  denominacion: string;
  regimenCodigo: string | null;
  estado: EstadoSolicitud;
  fechaEnvio: string;
  fechaResolucion: string | null;
}

export interface AprobacionResponse {
  solicitudId: number;
  numeroTramite: string;
  contribuyenteId: number;
  nit: string;
  denominacion: string;
  usuarioId: number;
  username: string;
  passwordTemporal: string;
  obligacionesGeneradasIds: number[];
}

export type EstadoFactura = "VIGENTE" | "ANULADA";
export type TipoFactura =
  | "COMPRA_VENTA"
  | "NOTA_CREDITO_DEBITO"
  | "RECIBO_ALQUILER"
  | "EXPORTACION";
export type EstadoCompraFactura = "REGISTRADA" | "DECLARADA" | "OBSERVADA";

export interface PuntoVenta {
  id: number;
  contribuyenteId: number;
  numero: number;
  nombre: string;
  direccion: string;
}

export interface CrearPuntoVentaRequest {
  numero: number;
  nombre: string;
  direccion: string;
}

export interface DetalleFacturaInput {
  descripcion: string;
  unidadMedida?: string;
  cantidad: number;
  precioUnitario: number;
  descuento?: number;
  exento?: boolean;
}

export interface EmitirFacturaRequest {
  puntoVentaId: number;
  tipo?: TipoFactura;
  fechaEmision?: string;
  receptorNit: string;
  receptorRazonSocial: string;
  receptorDocumento?: string;
  detalles: DetalleFacturaInput[];
}

export interface DetalleFacturaResponse {
  id: number;
  numeroLinea: number;
  descripcion: string;
  unidadMedida: string | null;
  cantidad: number;
  precioUnitario: number;
  subtotal: number;
  descuento: number;
  exento: boolean;
}

export interface FacturaResponse {
  id: number;
  contribuyenteId: number;
  contribuyenteNit: string;
  contribuyenteRazonSocial: string;
  puntoVentaId: number;
  puntoVentaNumero: number;
  tipo: TipoFactura;
  numero: number;
  fechaEmision: string;
  periodoAnio: number;
  periodoMes: number;
  receptorNit: string;
  receptorRazonSocial: string;
  receptorDocumento: string | null;
  moneda: string;
  tipoCambio: number;
  subtotal: number;
  descuento: number;
  importeBaseIva: number;
  importeExento: number;
  importeIva: number;
  total: number;
  cuf: string;
  qrUrl: string;
  estado: EstadoFactura;
  fechaAnulacion: string | null;
  motivoAnulacion: string | null;
  detalles: DetalleFacturaResponse[];
}

export interface FacturaResumen {
  id: number;
  numero: number;
  fechaEmision: string;
  periodoAnio: number;
  periodoMes: number;
  receptorNit: string;
  receptorRazonSocial: string;
  total: number;
  importeIva: number;
  cuf: string;
  estado: EstadoFactura;
}

export interface AnularFacturaRequest {
  motivo: string;
}

export interface RegistrarCompraRequest {
  emisorNit: string;
  emisorRazonSocial: string;
  numeroFactura: number;
  autorizacionExterna?: string;
  fechaEmision: string;
  importeTotal: number;
  importeExento?: number;
}

export interface CompraFacturaResponse {
  id: number;
  contribuyenteId: number;
  emisorNit: string;
  emisorRazonSocial: string;
  numeroFactura: number;
  autorizacionExterna: string | null;
  fechaEmision: string;
  periodoAnio: number;
  periodoMes: number;
  importeTotal: number;
  importeExento: number;
  importeBaseIva: number;
  importeIva: number;
  estado: EstadoCompraFactura;
}

export interface VerificacionFacturaPublica {
  cuf: string;
  numero: number;
  fechaEmision: string;
  emisorNit: string;
  emisorRazonSocial: string;
  receptorNit: string;
  receptorRazonSocial: string;
  subtotal: number;
  importeBaseIva: number;
  importeIva: number;
  total: number;
  moneda: string;
  estado: EstadoFactura;
}

export type EstadoDeclaracion = "BORRADOR" | "PRESENTADA" | "RECTIFICADA" | "ANULADA";
export type TipoDeclaracion = "IVA_MENSUAL" | "IT_MENSUAL" | "IUE_ANUAL";

export interface DeclaracionResumen {
  id: number;
  numeroOrden: string | null;
  tipo: TipoDeclaracion;
  formulario: string;
  anio: number;
  numeroPeriodo: number;
  impuestoDeterminado: number | null;
  estado: EstadoDeclaracion;
  fechaPresentacion: string | null;
}

export interface DeclaracionResponse {
  id: number;
  contribuyenteId: number;
  contribuyenteNit: string;
  impuestoId: number;
  impuestoCodigo: string;
  tipo: TipoDeclaracion;
  formulario: string;
  periodoObligacionId: number;
  anio: number;
  numeroPeriodo: number;
  numeroOrden: string | null;
  totalVentasGravadas: number | null;
  totalVentasExentas: number | null;
  totalComprasGravadas: number | null;
  debitoFiscal: number | null;
  creditoFiscal: number | null;
  saldoAFavorAnterior: number | null;
  impuestoDeterminado: number | null;
  saldoAFavorPeriodo: number | null;
  iueCompensable: number | null;
  ingresosBrutos: number | null;
  costosGastosDeducibles: number | null;
  utilidadContable: number | null;
  ajustesGastosNoDeducibles: number | null;
  ajustesIngresosNoGravados: number | null;
  utilidadNetaImponible: number | null;
  perdidasCompensables: number | null;
  baseImponible: number | null;
  alicuotaAplicada: number | null;
  estado: EstadoDeclaracion;
  fechaPresentacion: string | null;
  declaracionRectificaId: number | null;
  facturasVenta: number[];
  facturasCompra: number[];
}

export interface AbrirDeclaracionRequest {
  periodoObligacionId: number;
}

export interface AbrirDeclaracionItRequest {
  periodoObligacionId: number;
  iueCompensable?: number;
}

export interface AbrirDeclaracionIueRequest {
  anioCierre: number;
}

export interface ActualizarComprasRequest {
  compraFacturaIds: number[];
}

export interface CalcularItRequest {
  iueCompensable?: number;
}

export interface CalcularIueRequest {
  ingresosBrutos: number;
  costosGastosDeducibles: number;
  ajustesGastosNoDeducibles?: number;
  ajustesIngresosNoGravados?: number;
  perdidasCompensables?: number;
}

// ─── Sprint 3 · Pagos ─────────────────────────────────────────────────

export type EstadoBoleta = "PENDIENTE" | "PAGADA" | "ANULADA" | "VENCIDA";
export type TipoBoleta = "DECLARACION" | "FISCALIZACION";
export type MetodoPago = "QR_SIMULADO" | "TRANSFERENCIA" | "EFECTIVO";

export interface BoletaSummary {
  id: number;
  numeroBoleta: string;
  contribuyenteId: number;
  contribuyenteNit: string;
  tipoBoleta: TipoBoleta;
  impuestoCodigo: string;
  anio: number;
  numeroPeriodo: number;
  importeTotal: number;
  fechaVencimiento: string;
  estado: EstadoBoleta;
}

export interface BoletaResponse {
  id: number;
  numeroBoleta: string;
  contribuyenteId: number;
  contribuyenteNit: string;
  contribuyenteDenominacion: string;
  declaracionId: number | null;
  tipoBoleta: TipoBoleta;
  impuestoId: number;
  impuestoCodigo: string;
  anio: number;
  numeroPeriodo: number;
  importePrincipal: number;
  importeIntereses: number;
  importeMultas: number;
  importeTotal: number;
  fechaVencimiento: string;
  fechaGeneracion: string;
  estado: EstadoBoleta;
  ufvVencimiento: number | null;
  ufvPago: number | null;
  diasMora: number;
  qrData: string;
}

export interface PagoRequest {
  metodoPago: MetodoPago;
  referencia?: string;
}

export interface PagoResponse {
  id: number;
  boletaId: number;
  numeroBoleta: string;
  fechaPago: string;
  metodoPago: MetodoPago;
  referencia: string | null;
  importe: number;
  procesadoPor: number | null;
}

// ─── Sprint 3 · Fiscalización ────────────────────────────────────────

export type ReglaInconsistencia =
  | "OMISO_DECLARACION"
  | "DEBITO_INCONSISTENTE"
  | "CREDITO_SIN_RESPALDO"
  | "CEROS_CONSECUTIVOS";
export type SeveridadAlerta = "ALTA" | "MEDIA" | "BAJA";
export type EstadoAlerta = "ABIERTA" | "EN_REVISION" | "DESCARTADA" | "CONVERTIDA";
export type EstadoOrdenVerificacion =
  | "EMITIDA"
  | "EN_REVISION"
  | "CERRADA_CONFORME"
  | "CERRADA_CON_DEUDA";
export type TipoHallazgo =
  | "FACTURA_NO_DECLARADA"
  | "CREDITO_NO_RESPALDADO"
  | "MONTO_INCONSISTENTE"
  | "OTRO";

export interface AlertaResponse {
  id: number;
  regla: ReglaInconsistencia;
  contribuyenteId: number;
  contribuyenteNit: string;
  contribuyenteDenominacion: string;
  impuestoId: number | null;
  impuestoCodigo: string | null;
  anio: number | null;
  numeroPeriodo: number | null;
  severidad: SeveridadAlerta;
  diferencia: number | null;
  detalle: string | null;
  estado: EstadoAlerta;
  fechaDeteccion: string;
  notas: string | null;
}

export interface AlertaAccionRequest {
  notas?: string;
}

export interface MotorResultadoResponse {
  alertasCreadas: number;
  alertasExistentes: number;
  totalEvaluado: number;
}

export interface HallazgoResponse {
  id: number;
  ordenId: number;
  tipoHallazgo: TipoHallazgo;
  descripcion: string;
  montoSugerido: number;
  referenciaDeclaracionId: number | null;
  referenciaFacturaId: number | null;
}

export interface HallazgoRequest {
  tipoHallazgo: TipoHallazgo;
  descripcion: string;
  montoSugerido: number;
  referenciaDeclaracionId?: number;
  referenciaFacturaId?: number;
}

export interface OrdenResponse {
  id: number;
  numero: string;
  fiscalizadorId: number;
  fiscalizadorUsername: string;
  contribuyenteId: number;
  contribuyenteNit: string;
  contribuyenteDenominacion: string;
  alcanceImpuestoId: number;
  alcanceImpuestoCodigo: string;
  alcanceAnio: number;
  alcancePeriodoDesde: number;
  alcancePeriodoHasta: number;
  estado: EstadoOrdenVerificacion;
  fechaEmision: string;
  fechaCierre: string | null;
  conclusion: string | null;
  montoDeterminado: number | null;
  alertaOrigenId: number | null;
  hallazgos: HallazgoResponse[];
}

export interface OrdenEmisionRequest {
  fiscalizadorId: number;
  contribuyenteId: number;
  alcanceImpuestoId: number;
  alcanceAnio: number;
  alcancePeriodoDesde: number;
  alcancePeriodoHasta: number;
  alertaOrigenId?: number;
}

export interface OrdenCierreRequest {
  conforme: boolean;
  conclusion: string;
}

// ─── Sprint 3 · Reportes ─────────────────────────────────────────────

export interface RecaudacionFilaResponse {
  anio: number;
  numeroPeriodo: number;
  impuestoCodigo: string;
  recaudado: number;
  periodoAnterior: number | null;
  variacionPorcentual: number | null;
}

export interface MorosidadFilaResponse {
  boletaId: number;
  numeroBoleta: string;
  contribuyenteId: number;
  contribuyenteNit: string;
  contribuyenteDenominacion: string;
  impuestoCodigo: string;
  anio: number;
  numeroPeriodo: number;
  fechaVencimiento: string;
  diasMora: number;
  principalActualizado: number;
  intereses: number;
  multa: number;
  totalActualizado: number;
}

// ─── Sprint 3 · Auditoría ────────────────────────────────────────────

export type AccionAuditoria =
  | "CREAR"
  | "ACTUALIZAR"
  | "ELIMINAR"
  | "LOGIN"
  | "LOGOUT"
  | "CAMBIO_ESTADO";

export interface AuditoriaResponse {
  id: number;
  fecha: string;
  usuarioId: number | null;
  username: string | null;
  accion: AccionAuditoria;
  entidad: string;
  entidadId: string | null;
  valoresPrevios: string | null;
  valoresNuevos: string | null;
  ipOrigen: string | null;
}

export interface UsuarioEstadoRequest {
  active: boolean;
}
