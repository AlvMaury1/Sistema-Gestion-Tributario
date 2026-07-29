"use client";

import {
  Activity,
  AlertTriangle,
  ArrowDownRight,
  ArrowRight,
  ArrowUpRight,
  BadgeCheck,
  Banknote,
  BarChart3,
  BookOpenCheck,
  Box,
  Building2,
  CalendarClock,
  CheckCircle2,
  CircleDollarSign,
  ClipboardCheck,
  Download,
  FileCheck2,
  FileClock,
  FileSearch,
  FileText,
  Fingerprint,
  Gauge,
  Landmark,
  ListChecks,
  PackagePlus,
  Plus,
  Receipt,
  RefreshCw,
  Search,
  ShieldAlert,
  ShieldCheck,
  Sparkles,
  Users,
  WalletCards,
} from "lucide-react";
import type { ReactNode } from "react";
import type {
  AlertRecord,
  AuditLog,
  DelinquencyReport,
  Invoice,
  Obligation,
  PaymentSlip,
  Product,
  RevenueReport,
  Role,
  TaxReturn,
  TaxStatement,
  TaxpayerSummary,
  UserProfile,
  UserRecord,
  VerificationOrder,
} from "@/lib/types";
import {
  EmptyState,
  MetricCard,
  PageHeading,
  Panel,
  StatusBadge,
  formatDate,
  formatMoney,
  periodName,
  titleCase,
} from "./ui";

export interface PortalData {
  obligations: Obligation[];
  products: Product[];
  invoices: Invoice[];
  returns: TaxReturn[];
  slips: PaymentSlip[];
  taxpayers: TaxpayerSummary[];
  users: UserRecord[];
  alerts: AlertRecord[];
  orders: VerificationOrder[];
  revenue?: RevenueReport;
  delinquency?: DelinquencyReport;
  statement?: TaxStatement;
  audit: AuditLog[];
}

export type ModalKind =
  | "product"
  | "invoice"
  | "return"
  | "payment"
  | "user"
  | "taxpayer"
  | "order"
  | "complete-order";

export interface CommonProps {
  profile: UserProfile;
  data: PortalData;
  demo: boolean;
  onNavigate: (view: string) => void;
  onModal: (kind: ModalKind, payload?: unknown) => void;
  onAction: (action: string, payload?: unknown) => Promise<void>;
  onDownload: (path: string, filename: string) => Promise<void>;
}

function Button({
  children,
  onClick,
  tone = "primary",
}: {
  children: ReactNode;
  onClick?: () => void;
  tone?: "primary" | "secondary" | "ghost";
}) {
  return (
    <button className={`button button--${tone}`} onClick={onClick}>
      {children}
    </button>
  );
}

export function OverviewView(props: CommonProps) {
  if (props.profile.role === "CONTRIBUYENTE") {
    return <TaxpayerOverview {...props} />;
  }
  if (props.profile.role === "FISCALIZADOR") {
    return <AuditorOverview {...props} />;
  }
  return <AdminOverview {...props} />;
}

function TaxpayerOverview({
  profile,
  data,
  onNavigate,
  onModal,
}: CommonProps) {
  const pendingPeriods = data.obligations.flatMap((item) =>
    item.periods.filter((period) => period.status === "PENDIENTE"),
  );
  const closest = [...pendingPeriods].sort(
    (a, b) => a.daysRemaining - b.daysRemaining,
  )[0];
  const paid = data.statement?.totalPaid ?? 0;
  const total = data.statement?.totalTax ?? paid;
  const compliance = total > 0 ? Math.min(100, Math.round((paid / total) * 100)) : 100;
  const currentSales =
    data.invoices
      .filter((invoice) => invoice.status === "EMITIDA")
      .reduce((sum, invoice) => sum + Number(invoice.total), 0) || 48250;

  return (
    <>
      <PageHeading
        eyebrow="Mi escritorio tributario"
        title={`Buen día, ${profile.fullName.split(" ")[0]}`}
        description={`${profile.taxpayerName ?? "Tu empresa"} · NIT ${profile.taxpayerNit ?? "—"}`}
        actions={
          <Button onClick={() => onModal("invoice")}>
            <Plus aria-hidden="true" />
            Emitir factura
          </Button>
        }
      />

      <section className="hero-grid">
        <article className="period-hero">
          <div className="period-hero__top">
            <div>
              <p className="eyebrow eyebrow--light">Período en curso</p>
              <h2>Julio · 2026</h2>
            </div>
            <span className="period-seal">
              <CheckCircle2 aria-hidden="true" />
              Al día
            </span>
          </div>
          <div className="period-hero__progress">
            <div>
              <span>Avance del cierre</span>
              <strong>{compliance}%</strong>
            </div>
            <div className="progress-track">
              <span style={{ width: `${compliance}%` }} />
            </div>
          </div>
          <div className="period-hero__steps">
            <div className="done">
              <span>01</span>
              <p>
                <strong>Facturación</strong>
                Ventas registradas
              </p>
            </div>
            <div>
              <span>02</span>
              <p>
                <strong>Consolidación</strong>
                Lista para revisar
              </p>
            </div>
            <div>
              <span>03</span>
              <p>
                <strong>Declaración</strong>
                Pendiente de envío
              </p>
            </div>
          </div>
          <button
            className="period-hero__action"
            onClick={() => onNavigate("returns")}
          >
            Continuar cierre de período
            <ArrowRight aria-hidden="true" />
          </button>
        </article>

        <article className="next-due-card">
          <div className="next-due-card__icon">
            <CalendarClock aria-hidden="true" />
          </div>
          <p className="eyebrow">Próximo vencimiento</p>
          <h2>{closest ? formatDate(closest.dueDate) : "Sin pendientes"}</h2>
          <p>
            {closest
              ? `${closest.daysRemaining} días para presentar el período`
              : "No tienes períodos vencidos"}
          </p>
          <div className="tax-pills">
            {data.obligations.slice(0, 3).map((obligation) => (
              <span key={obligation.id}>{obligation.taxCode}</span>
            ))}
          </div>
          <button onClick={() => onNavigate("profile")}>
            Ver calendario completo
            <ArrowRight aria-hidden="true" />
          </button>
        </article>
      </section>

      <section className="metrics-grid">
        <MetricCard
          label="Ventas del período"
          value={formatMoney(currentSales)}
          meta="+8,4% frente a junio"
          icon={<Receipt aria-hidden="true" />}
          tone="paper"
        />
        <MetricCard
          label="Impuesto pagado"
          value={formatMoney(paid || 4542.6)}
          meta="Gestión 2026"
          icon={<CircleDollarSign aria-hidden="true" />}
          tone="mint"
        />
        <MetricCard
          label="Obligaciones activas"
          value={String(data.obligations.length)}
          meta={`${pendingPeriods.length} períodos próximos`}
          icon={<ListChecks aria-hidden="true" />}
          tone="amber"
        />
        <MetricCard
          label="Deuda pendiente"
          value={formatMoney(data.statement?.totalOutstanding ?? 0)}
          meta="Sin mora registrada"
          icon={<ShieldCheck aria-hidden="true" />}
          tone="ink"
        />
      </section>

      <section className="content-grid content-grid--wide">
        <Panel
          title="Obligaciones próximas"
          subtitle="Fechas calculadas según el último dígito de tu NIT"
          action={
            <button className="text-link" onClick={() => onNavigate("profile")}>
              Ver todas <ArrowRight aria-hidden="true" />
            </button>
          }
        >
          <div className="obligation-list">
            {data.obligations.slice(0, 3).map((obligation, index) => {
              const period = obligation.periods[0];
              return (
                <button
                  key={obligation.id}
                  className="obligation-row"
                  onClick={() => onModal("return", obligation.taxCode)}
                >
                  <span
                    className={`tax-token tax-token--${["green", "amber", "clay"][index % 3]}`}
                  >
                    {obligation.taxCode}
                  </span>
                  <span>
                    <strong>{obligation.taxName}</strong>
                    <small>
                      Formulario {obligation.form} ·{" "}
                      {period ? periodName(period.period) : obligation.periodicity}
                    </small>
                  </span>
                  <span className="obligation-row__due">
                    <strong>{period ? formatDate(period.dueDate) : "—"}</strong>
                    <small>{period?.daysRemaining ?? 0} días</small>
                  </span>
                  <ArrowRight aria-hidden="true" />
                </button>
              );
            })}
          </div>
        </Panel>

        <Panel title="Acciones frecuentes" subtitle="Atajos para operar sin perder el contexto">
          <div className="quick-actions">
            <button onClick={() => onModal("invoice")}>
              <span>
                <Receipt aria-hidden="true" />
              </span>
              <strong>Emitir factura</strong>
              <small>Registrar una nueva venta</small>
            </button>
            <button onClick={() => onModal("return")}>
              <span>
                <FileCheck2 aria-hidden="true" />
              </span>
              <strong>Presentar declaración</strong>
              <small>IVA, IT o IUE</small>
            </button>
            <button onClick={() => onNavigate("payments")}>
              <span>
                <WalletCards aria-hidden="true" />
              </span>
              <strong>Pagar obligación</strong>
              <small>Consultar deuda actualizada</small>
            </button>
          </div>
        </Panel>
      </section>
    </>
  );
}

function AdminOverview({ data, onNavigate, onModal }: CommonProps) {
  const activeTaxpayers = data.taxpayers.filter(
    (taxpayer) => taxpayer.status === "ACTIVO",
  ).length;
  const activeUsers = data.users.filter((user) => user.active).length;
  const revenue = data.revenue?.total ?? 1261610;
  const maxRevenue = Math.max(
    ...((data.revenue?.rows ?? []).map((row) => Number(row.collected))),
    1,
  );

  return (
    <>
      <PageHeading
        eyebrow="Control institucional"
        title="Panorama de recaudación"
        description="Indicadores operativos y normativos de la gestión 2026."
        actions={
          <Button onClick={() => onModal("taxpayer")}>
            <Plus aria-hidden="true" />
            Registrar contribuyente
          </Button>
        }
      />
      <section className="admin-lead-grid">
        <article className="revenue-lead">
          <div>
            <p className="eyebrow eyebrow--light">Recaudación acumulada</p>
            <h2>{formatMoney(revenue)}</h2>
            <span>
              <ArrowUpRight aria-hidden="true" />
              12,8% sobre la gestión anterior
            </span>
          </div>
          <div className="revenue-spark" aria-label="Tendencia de recaudación">
            {(data.revenue?.rows ?? []).slice(-6).map((row) => (
              <span
                key={`${row.year}-${row.period}-${row.taxCode}`}
                style={{ height: `${Math.max(18, (row.collected / maxRevenue) * 100)}%` }}
                title={`${periodName(row.period)}: ${formatMoney(row.collected)}`}
              />
            ))}
          </div>
        </article>
        <article className="institution-card">
          <div className="institution-card__seal">
            <Landmark aria-hidden="true" />
          </div>
          <div>
            <p className="eyebrow">Estado institucional</p>
            <h2>Operación normal</h2>
            <p>Parámetros normativos vigentes y servicios disponibles.</p>
          </div>
          <span className="live-badge">
            <span />
            En línea
          </span>
        </article>
      </section>

      <section className="metrics-grid">
        <MetricCard
          label="Contribuyentes activos"
          value={String(activeTaxpayers || 2847)}
          meta="Padrón tributario"
          icon={<Building2 aria-hidden="true" />}
        />
        <MetricCard
          label="Usuarios habilitados"
          value={String(activeUsers || 38)}
          meta="3 perfiles de acceso"
          icon={<Users aria-hidden="true" />}
          tone="mint"
        />
        <MetricCard
          label="Alertas abiertas"
          value={String(data.alerts.filter((alert) => alert.status === "ABIERTA").length)}
          meta="Requieren priorización"
          icon={<ShieldAlert aria-hidden="true" />}
          tone="amber"
        />
        <MetricCard
          label="Deuda identificada"
          value={formatMoney(data.delinquency?.totalDebt ?? 22620.5)}
          meta={`${data.delinquency?.affectedTaxpayers ?? 2} contribuyentes`}
          icon={<Gauge aria-hidden="true" />}
          tone="ink"
        />
      </section>

      <section className="content-grid content-grid--wide">
        <Panel
          title="Recaudación por período"
          subtitle="Importes consolidados de IVA"
          action={
            <button className="text-link" onClick={() => onNavigate("reports")}>
              Abrir reporte <ArrowRight aria-hidden="true" />
            </button>
          }
        >
          <RevenueBars report={data.revenue} />
        </Panel>
        <Panel title="Actividad reciente" subtitle="Últimos eventos registrados">
          <div className="activity-list">
            {(data.audit.length ? data.audit : []).slice(0, 4).map((entry) => (
              <div key={entry.id}>
                <span className="activity-list__icon">
                  <Activity aria-hidden="true" />
                </span>
                <p>
                  <strong>{titleCase(entry.action)}</strong>
                  {entry.entity} · {entry.username}
                </p>
                <time>{formatDate(entry.timestamp, true)}</time>
              </div>
            ))}
            {!data.audit.length ? (
              <div>
                <span className="activity-list__icon">
                  <Fingerprint aria-hidden="true" />
                </span>
                <p>
                  <strong>Bitácora protegida</strong>
                  Los eventos aparecerán al operar el sistema
                </p>
              </div>
            ) : null}
          </div>
        </Panel>
      </section>
    </>
  );
}

function AuditorOverview({ data, onNavigate, onAction }: CommonProps) {
  const openAlerts = data.alerts.filter((alert) => alert.status === "ABIERTA");
  const reviewOrders = data.orders.filter((order) => order.status === "EN_REVISION");
  return (
    <>
      <PageHeading
        eyebrow="Mesa de fiscalización"
        title="Riesgo y verificación"
        description="Señales priorizadas, órdenes activas y deuda preliminar."
        actions={
          <Button onClick={() => onAction("detect")}>
            <RefreshCw aria-hidden="true" />
            Ejecutar detección
          </Button>
        }
      />
      <section className="audit-hero">
        <div className="audit-hero__copy">
          <p className="eyebrow eyebrow--light">Bandeja priorizada</p>
          <h2>{openAlerts.length} señales abiertas</h2>
          <p>
            El motor compara obligaciones, facturación y declaraciones para
            orientar la revisión.
          </p>
          <button onClick={() => onNavigate("alerts")}>
            Revisar alertas
            <ArrowRight aria-hidden="true" />
          </button>
        </div>
        <div className="risk-rings">
          <div>
            <span>{openAlerts.length}</span>
            <small>Abiertas</small>
          </div>
          <div>
            <span>{reviewOrders.length}</span>
            <small>En revisión</small>
          </div>
          <div>
            <span>
              {formatMoney(
                data.alerts.reduce(
                  (sum, alert) => sum + Number(alert.difference),
                  0,
                ),
              )}
            </span>
            <small>Diferencia observada</small>
          </div>
        </div>
      </section>
      <section className="metrics-grid">
        <MetricCard
          label="Omisos detectados"
          value={String(
            data.alerts.filter((alert) => alert.rule === "OMISO").length,
          )}
          meta="Períodos vencidos"
          icon={<FileClock aria-hidden="true" />}
        />
        <MetricCard
          label="Órdenes activas"
          value={String(reviewOrders.length)}
          meta="Dentro de alcance"
          icon={<FileSearch aria-hidden="true" />}
          tone="mint"
        />
        <MetricCard
          label="Hallazgos"
          value={String(
            data.orders.reduce((sum, order) => sum + order.findings.length, 0),
          )}
          meta="Gestión en curso"
          icon={<ClipboardCheck aria-hidden="true" />}
          tone="amber"
        />
        <MetricCard
          label="Deuda preliminar"
          value={formatMoney(
            data.orders.reduce(
              (sum, order) => sum + Number(order.preliminaryDebt ?? 0),
              0,
            ),
          )}
          meta="Órdenes concluidas"
          icon={<Banknote aria-hidden="true" />}
          tone="ink"
        />
      </section>
      <section className="content-grid content-grid--wide">
        <Panel
          title="Alertas de mayor diferencia"
          subtitle="Priorizadas por exposición tributaria"
          action={
            <button className="text-link" onClick={() => onNavigate("alerts")}>
              Ver bandeja <ArrowRight aria-hidden="true" />
            </button>
          }
        >
          <AlertList alerts={data.alerts.slice(0, 4)} compact />
        </Panel>
        <Panel title="Órdenes en curso" subtitle="Alcances asignados a tu perfil">
          <div className="order-stack">
            {data.orders.slice(0, 3).map((order) => (
              <button key={order.id} onClick={() => onNavigate("orders")}>
                <span>
                  <strong>{order.number}</strong>
                  <small>{order.taxpayerName}</small>
                </span>
                <StatusBadge value={order.status} />
                <ArrowRight aria-hidden="true" />
              </button>
            ))}
          </div>
        </Panel>
      </section>
    </>
  );
}

export function ProductsView({ data, onModal, onAction }: CommonProps) {
  return (
    <>
      <PageHeading
        eyebrow="Facturación"
        title="Catálogo de productos"
        description="Conceptos reutilizables para emitir facturas consistentes."
        actions={
          <Button onClick={() => onModal("product")}>
            <PackagePlus aria-hidden="true" />
            Nuevo producto
          </Button>
        }
      />
      <Panel
        title={`${data.products.length} conceptos registrados`}
        subtitle="Precios expresados en bolivianos"
      >
        {data.products.length ? (
          <div className="card-table">
            <div className="card-table__head">
              <span>Código y descripción</span>
              <span>Unidad</span>
              <span>Precio</span>
              <span>Estado</span>
              <span />
            </div>
            {data.products.map((product) => (
              <div className="card-table__row" key={product.id}>
                <div className="product-cell">
                  <span className="product-cell__icon">
                    <Box aria-hidden="true" />
                  </span>
                  <span>
                    <strong>{product.description}</strong>
                    <small>{product.code}</small>
                  </span>
                </div>
                <span>{titleCase(product.unit)}</span>
                <strong>{formatMoney(product.unitPrice)}</strong>
                <StatusBadge value={product.active ? "ACTIVO" : "INACTIVO"} />
                <button
                  className="text-link"
                  onClick={() => onAction("toggle-product", product)}
                >
                  {product.active ? "Desactivar" : "Activar"}
                </button>
              </div>
            ))}
          </div>
        ) : (
          <EmptyState
            title="Tu catálogo está vacío"
            description="Agrega el primer producto o servicio para comenzar a facturar."
            action={
              <Button onClick={() => onModal("product")}>
                <Plus aria-hidden="true" />
                Crear producto
              </Button>
            }
          />
        )}
      </Panel>
    </>
  );
}

export function InvoicesView({
  data,
  onModal,
  onAction,
  onNavigate,
}: CommonProps) {
  const total = data.invoices.reduce(
    (sum, invoice) =>
      sum + (invoice.status === "EMITIDA" ? Number(invoice.total) : 0),
    0,
  );
  const vat = data.invoices.reduce(
    (sum, invoice) =>
      sum + (invoice.status === "EMITIDA" ? Number(invoice.vat) : 0),
    0,
  );
  return (
    <>
      <PageHeading
        eyebrow="Facturación"
        title="Ventas del período"
        description="Documentos emitidos y base para el débito fiscal."
        actions={
          <>
            <Button tone="ghost" onClick={() => onNavigate("products")}>
              <Box aria-hidden="true" />
              Productos
            </Button>
            <Button onClick={() => onModal("invoice")}>
              <Plus aria-hidden="true" />
              Emitir factura
            </Button>
          </>
        }
      />
      <section className="summary-strip">
        <div>
          <span>Total facturado</span>
          <strong>{formatMoney(total)}</strong>
        </div>
        <div>
          <span>IVA contenido</span>
          <strong>{formatMoney(vat)}</strong>
        </div>
        <div>
          <span>Documentos</span>
          <strong>{data.invoices.length}</strong>
        </div>
        <div>
          <span>Período</span>
          <strong>Julio 2026</strong>
        </div>
      </section>
      <Panel
        title="Comprobantes emitidos"
        subtitle="Cada factura mantiene su detalle y alícuota aplicada"
        action={
          <button className="button button--secondary" onClick={() => onAction("consolidate")}>
            <BookOpenCheck aria-hidden="true" />
            Consolidar julio
          </button>
        }
      >
        {data.invoices.length ? (
          <div className="card-table">
            <div className="card-table__head card-table__head--invoice">
              <span>Factura</span>
              <span>Receptor</span>
              <span>Emisión</span>
              <span>Total</span>
              <span>Estado</span>
              <span />
            </div>
            {data.invoices.map((invoice) => (
              <div
                className="card-table__row card-table__row--invoice"
                key={invoice.id}
              >
                <span className="document-number">
                  <ReceiptTextIcon />
                  <span>
                    <strong>N.º {invoice.number}</strong>
                    <small>{invoice.lines.length} conceptos</small>
                  </span>
                </span>
                <span>
                  <strong>{invoice.receiverName}</strong>
                  <small>
                    {invoice.receiverDocumentType}{" "}
                    {invoice.receiverDocumentNumber}
                  </small>
                </span>
                <span>{formatDate(invoice.emissionDate)}</span>
                <strong>{formatMoney(invoice.total)}</strong>
                <StatusBadge value={invoice.status} />
                {invoice.status === "EMITIDA" ? (
                  <button
                    className="text-link text-link--danger"
                    onClick={() => onAction("cancel-invoice", invoice)}
                  >
                    Anular
                  </button>
                ) : (
                  <span />
                )}
              </div>
            ))}
          </div>
        ) : (
          <EmptyState
            title="Aún no hay facturas en julio"
            description="Los documentos que emitas aparecerán aquí y alimentarán la consolidación."
            action={
              <Button onClick={() => onModal("invoice")}>
                <Plus aria-hidden="true" />
                Emitir la primera
              </Button>
            }
          />
        )}
      </Panel>
    </>
  );
}

function ReceiptTextIcon() {
  return (
    <span className="document-number__icon">
      <Receipt aria-hidden="true" />
    </span>
  );
}

export function ReturnsView({
  data,
  onModal,
  onAction,
  onDownload,
}: CommonProps) {
  return (
    <>
      <PageHeading
        eyebrow="Declaraciones juradas"
        title="Historial y presentación"
        description="IVA, IT e IUE con cálculo trazable y constancia descargable."
        actions={
          <Button onClick={() => onModal("return")}>
            <FileCheck2 aria-hidden="true" />
            Presentar declaración
          </Button>
        }
      />
      <section className="tax-summary-grid">
        {data.obligations.map((obligation, index) => {
          const lastReturn = data.returns.find(
            (item) => item.taxCode === obligation.taxCode,
          );
          return (
            <article key={obligation.id}>
              <span
                className={`tax-token tax-token--${["green", "amber", "clay"][index % 3]}`}
              >
                {obligation.taxCode}
              </span>
              <div>
                <p>{obligation.taxName}</p>
                <strong>
                  {lastReturn
                    ? formatMoney(lastReturn.taxDue)
                    : "Sin presentación"}
                </strong>
                <small>
                  {lastReturn
                    ? `${periodName(lastReturn.period)} · ${lastReturn.status}`
                    : `Formulario ${obligation.form}`}
                </small>
              </div>
              <button onClick={() => onModal("return", obligation.taxCode)}>
                <Plus aria-hidden="true" />
              </button>
            </article>
          );
        })}
      </section>
      <Panel title="Declaraciones presentadas" subtitle="Ordenadas por fecha de envío">
        {data.returns.length ? (
          <div className="card-table">
            <div className="card-table__head card-table__head--returns">
              <span>Trámite</span>
              <span>Impuesto</span>
              <span>Período</span>
              <span>Determinado</span>
              <span>Estado</span>
              <span />
            </div>
            {data.returns.map((item) => (
              <div
                className="card-table__row card-table__row--returns"
                key={item.id}
              >
                <span className="document-number">
                  <span className="document-number__icon">
                    <FileText aria-hidden="true" />
                  </span>
                  <span>
                    <strong>{item.procedureNumber}</strong>
                    <small>{titleCase(item.type)}</small>
                  </span>
                </span>
                <span className="tax-inline">{item.taxCode}</span>
                <span>
                  {periodName(item.period)} {item.year}
                </span>
                <strong>{formatMoney(item.taxDue)}</strong>
                <StatusBadge value={item.status} />
                <span className="row-actions">
                  <button
                    className="icon-button"
                    aria-label={`Descargar constancia ${item.procedureNumber}`}
                    onClick={() =>
                      onDownload(
                        `/api/returns/${item.id}/certificate`,
                        `constancia-${item.procedureNumber}.pdf`,
                      )
                    }
                  >
                    <Download aria-hidden="true" />
                  </button>
                  {item.status === "PRESENTADA" ? (
                    <button
                      className="text-link"
                      onClick={() => onAction("generate-slip", item)}
                    >
                      Generar boleta
                    </button>
                  ) : null}
                </span>
              </div>
            ))}
          </div>
        ) : (
          <EmptyState
            title="No existen declaraciones"
            description="Selecciona un impuesto para presentar el primer período."
          />
        )}
      </Panel>
    </>
  );
}

export function PaymentsView({
  data,
  onModal,
  onDownload,
}: CommonProps) {
  const pending = data.slips.reduce(
    (sum, slip) => sum + Number(slip.debt?.total ?? 0),
    0,
  );
  return (
    <>
      <PageHeading
        eyebrow="Pagos y deuda"
        title="Boletas de pago"
        description="Consulta el saldo actualizado y registra pagos totales o parciales."
      />
      <section className="payment-balance">
        <div>
          <span className="payment-balance__icon">
            <WalletCards aria-hidden="true" />
          </span>
          <div>
            <p>Saldo tributario pendiente</p>
            <h2>{formatMoney(pending)}</h2>
            <small>Actualizado al {formatDate(new Date().toISOString())}</small>
          </div>
        </div>
        <span className={pending ? "debt-state debt-state--pending" : "debt-state"}>
          {pending ? "Con obligaciones" : "Sin deuda exigible"}
        </span>
      </section>
      <Panel title="Boletas generadas" subtitle="Mantenimiento de valor, interés y multa incluidos">
        {data.slips.length ? (
          <div className="slip-list">
            {data.slips.map((slip) => (
              <article key={slip.id}>
                <div className="slip-list__main">
                  <span className="document-number__icon">
                    <Landmark aria-hidden="true" />
                  </span>
                  <div>
                    <p className="eyebrow">{slip.orderNumber}</p>
                    <h3>
                      {slip.taxCode} · {periodName(slip.period)} {slip.year}
                    </h3>
                    <small>
                      Vence {formatDate(slip.dueDate)} ·{" "}
                      {slip.payments.length} pago(s)
                    </small>
                  </div>
                </div>
                <div className="slip-list__amount">
                  <small>Saldo actual</small>
                  <strong>{formatMoney(slip.debt?.total ?? 0)}</strong>
                  <StatusBadge value={slip.status} />
                </div>
                <div className="slip-list__actions">
                  <button
                    className="button button--ghost button--small"
                    onClick={() =>
                      onDownload(
                        `/api/payment-slips/${slip.id}/pdf`,
                        `boleta-${slip.orderNumber}.pdf`,
                      )
                    }
                  >
                    <Download aria-hidden="true" />
                    Boleta
                  </button>
                  {slip.status !== "PAGADA" ? (
                    <button
                      className="button button--primary button--small"
                      onClick={() => onModal("payment", slip)}
                    >
                      Registrar pago
                    </button>
                  ) : null}
                </div>
              </article>
            ))}
          </div>
        ) : (
          <EmptyState
            title="No hay boletas generadas"
            description="Después de presentar una declaración con importe a pagar podrás generar su boleta."
          />
        )}
      </Panel>
    </>
  );
}

export function ProfileView({ profile, data, onDownload }: CommonProps) {
  return (
    <>
      <PageHeading
        eyebrow="Mi perfil tributario"
        title={profile.taxpayerName ?? "Contribuyente"}
        description={`NIT ${profile.taxpayerNit ?? "—"} · Régimen General`}
        actions={
          <Button
            tone="ghost"
            onClick={() =>
              onDownload(
                "/api/reports/statement/export?year=2026&format=pdf",
                "extracto-tributario-2026.pdf",
              )
            }
          >
            <Download aria-hidden="true" />
            Extracto PDF
          </Button>
        }
      />
      <section className="profile-banner">
        <div className="profile-banner__identity">
          <span>{profile.taxpayerName?.slice(0, 2).toUpperCase() ?? "CT"}</span>
          <div>
            <p className="eyebrow eyebrow--light">Contribuyente activo</p>
            <h2>{profile.taxpayerName}</h2>
            <small>{profile.email ?? "Correo no registrado"}</small>
          </div>
        </div>
        <dl>
          <div>
            <dt>NIT</dt>
            <dd>{profile.taxpayerNit}</dd>
          </div>
          <div>
            <dt>Tipo</dt>
            <dd>Persona jurídica</dd>
          </div>
          <div>
            <dt>Categoría</dt>
            <dd>Resto</dd>
          </div>
        </dl>
      </section>
      <section className="content-grid content-grid--wide">
        <Panel title="Obligaciones vigentes" subtitle="Calendario por impuesto">
          <div className="obligation-detail-list">
            {data.obligations.map((obligation, index) => {
              const period = obligation.periods[0];
              return (
                <article key={obligation.id}>
                  <span
                    className={`tax-token tax-token--${["green", "amber", "clay"][index % 3]}`}
                  >
                    {obligation.taxCode}
                  </span>
                  <div>
                    <strong>{obligation.taxName}</strong>
                    <small>
                      Formulario {obligation.form} · {obligation.periodicity}
                    </small>
                  </div>
                  <div>
                    <small>Próximo vencimiento</small>
                    <strong>{period ? formatDate(period.dueDate) : "—"}</strong>
                  </div>
                  <StatusBadge value={period?.status ?? "VIGENTE"} />
                </article>
              );
            })}
          </div>
        </Panel>
        <Panel title="Resumen anual" subtitle="Declarado y pagado en 2026">
          <div className="statement-donut">
            <div
              className="donut"
              style={
                {
                  "--value": `${Math.round(
                    ((data.statement?.totalPaid ?? 0) /
                      Math.max(data.statement?.totalTax ?? 1, 1)) *
                      100,
                  )}%`,
                } as React.CSSProperties
              }
            >
              <span>
                <strong>
                  {Math.round(
                    ((data.statement?.totalPaid ?? 0) /
                      Math.max(data.statement?.totalTax ?? 1, 1)) *
                      100,
                  )}
                  %
                </strong>
                Cumplido
              </span>
            </div>
            <dl>
              <div>
                <dt>Determinado</dt>
                <dd>{formatMoney(data.statement?.totalTax)}</dd>
              </div>
              <div>
                <dt>Pagado</dt>
                <dd>{formatMoney(data.statement?.totalPaid)}</dd>
              </div>
              <div>
                <dt>Pendiente</dt>
                <dd>{formatMoney(data.statement?.totalOutstanding)}</dd>
              </div>
            </dl>
          </div>
        </Panel>
      </section>
    </>
  );
}

export function TaxpayersView({ data, onModal }: CommonProps) {
  return (
    <>
      <PageHeading
        eyebrow="Padrón tributario"
        title="Contribuyentes"
        description="Altas, regímenes, categorías y obligaciones en un único expediente."
        actions={
          <Button onClick={() => onModal("taxpayer")}>
            <Plus aria-hidden="true" />
            Registrar contribuyente
          </Button>
        }
      />
      <Panel
        title={`${data.taxpayers.length} registros encontrados`}
        subtitle="Consulta del padrón vigente"
        action={
          <label className="table-search">
            <Search aria-hidden="true" />
            <input placeholder="Buscar por NIT o denominación" aria-label="Buscar contribuyente" />
          </label>
        }
      >
        <div className="card-table">
          <div className="card-table__head card-table__head--taxpayers">
            <span>Contribuyente</span>
            <span>Tipo</span>
            <span>Régimen</span>
            <span>Categoría</span>
            <span>Estado</span>
          </div>
          {data.taxpayers.map((taxpayer) => (
            <div
              className="card-table__row card-table__row--taxpayers"
              key={taxpayer.id}
            >
              <div className="taxpayer-cell">
                <span>{taxpayer.denomination.slice(0, 2).toUpperCase()}</span>
                <div>
                  <strong>{taxpayer.denomination}</strong>
                  <small>NIT {taxpayer.nit}</small>
                </div>
              </div>
              <span>{titleCase(taxpayer.taxpayerType)}</span>
              <span>{titleCase(taxpayer.regime)}</span>
              <span>{taxpayer.category}</span>
              <StatusBadge value={taxpayer.status} />
            </div>
          ))}
        </div>
      </Panel>
    </>
  );
}

export function UsersView({ data, onModal, onAction }: CommonProps) {
  return (
    <>
      <PageHeading
        eyebrow="Administración de acceso"
        title="Usuarios y roles"
        description="Permisos trazables para administrar, fiscalizar y declarar."
        actions={
          <Button onClick={() => onModal("user")}>
            <Plus aria-hidden="true" />
            Crear usuario
          </Button>
        }
      />
      <section className="role-strip">
        {(["ADMINISTRADOR", "FISCALIZADOR", "CONTRIBUYENTE"] as Role[]).map(
          (role, index) => (
            <article key={role}>
              <span className={`role-icon role-icon--${index + 1}`}>
                {index === 0 ? (
                  <ShieldCheck aria-hidden="true" />
                ) : index === 1 ? (
                  <FileSearch aria-hidden="true" />
                ) : (
                  <Building2 aria-hidden="true" />
                )}
              </span>
              <div>
                <strong>
                  {data.users.filter((user) => user.role === role).length}
                </strong>
                <small>{titleCase(role)}</small>
              </div>
            </article>
          ),
        )}
      </section>
      <Panel title="Directorio de usuarios" subtitle="Última sesión y estado de acceso">
        <div className="card-table">
          <div className="card-table__head card-table__head--users">
            <span>Usuario</span>
            <span>Rol</span>
            <span>Última sesión</span>
            <span>Estado</span>
            <span />
          </div>
          {data.users.map((user) => (
            <div className="card-table__row card-table__row--users" key={user.id}>
              <div className="user-cell">
                <span>{user.fullName.slice(0, 2).toUpperCase()}</span>
                <div>
                  <strong>{user.fullName}</strong>
                  <small>
                    @{user.username} · {user.email}
                  </small>
                </div>
              </div>
              <span>{titleCase(user.role)}</span>
              <span>{formatDate(user.lastLogin, true)}</span>
              <StatusBadge value={user.active ? "ACTIVO" : "INACTIVO"} />
              <button
                className="text-link"
                onClick={() => onAction("toggle-user", user)}
              >
                {user.active ? "Suspender" : "Habilitar"}
              </button>
            </div>
          ))}
        </div>
      </Panel>
    </>
  );
}

export function ParametersView({ data }: CommonProps) {
  const parameters = [
    {
      title: "Impuestos y formularios",
      description: "IVA · F-200, IT · F-400, IUE · F-500",
      icon: <FileText aria-hidden="true" />,
      status: "Vigentes",
    },
    {
      title: "Alícuotas",
      description: "Vigencias sin superposición",
      icon: <Gauge aria-hidden="true" />,
      status: "3 activas",
    },
    {
      title: "Calendario",
      description: "Vencimientos por último dígito del NIT",
      icon: <CalendarClock aria-hidden="true" />,
      status: "2026 cargado",
    },
    {
      title: "UFV e intereses",
      description: "Valores diarios y tasa anual",
      icon: <BarChart3 aria-hidden="true" />,
      status: "Actualizado",
    },
    {
      title: "Multas",
      description: "Importes por tipo de contribuyente",
      icon: <AlertTriangle aria-hidden="true" />,
      status: "2 reglas",
    },
    {
      title: "Feriados",
      description: "Ajuste automático de vencimientos",
      icon: <Landmark aria-hidden="true" />,
      status: "Nacional",
    },
  ];
  return (
    <>
      <PageHeading
        eyebrow="Configuración normativa"
        title="Parámetros tributarios"
        description="Vigencias versionadas: el cálculo nunca depende de valores fijos en pantalla."
      />
      <section className="parameter-grid">
        {parameters.map((item) => (
          <article key={item.title}>
            <span>{item.icon}</span>
            <div>
              <h3>{item.title}</h3>
              <p>{item.description}</p>
            </div>
            <strong>{item.status}</strong>
            <button aria-label={`Abrir ${item.title}`}>
              <ArrowRight aria-hidden="true" />
            </button>
          </article>
        ))}
      </section>
      <Panel title="Controles de integridad" subtitle="Reglas activas en la base normativa">
        <div className="integrity-grid">
          {[
            "Alícuotas sin vigencias superpuestas",
            "Vencimientos ajustados por feriado",
            "UFV disponible para cada fecha",
            "Bitácora de parámetros inmutable",
          ].map((text) => (
            <div key={text}>
              <BadgeCheck aria-hidden="true" />
              <span>{text}</span>
            </div>
          ))}
        </div>
        <p className="parameter-note">
          <Sparkles aria-hidden="true" />
          {data.users.length
            ? "Los cambios normativos requieren perfil Administrador y quedan registrados."
            : "Conecta la API para consultar las vigencias cargadas."}
        </p>
      </Panel>
    </>
  );
}

export function AlertsView({ data, onModal, onAction }: CommonProps) {
  return (
    <>
      <PageHeading
        eyebrow="Motor de control"
        title="Alertas de fiscalización"
        description="Cruces automáticos que orientan el inicio de una verificación."
        actions={
          <Button onClick={() => onAction("detect")}>
            <RefreshCw aria-hidden="true" />
            Ejecutar detección
          </Button>
        }
      />
      <section className="rule-strip">
        {[
          ["OMISO", "Sin declaración", FileClock],
          ["VENTAS_SUBDECLARADAS", "Ventas subdeclaradas", ArrowDownRight],
          ["CREDITO_INFLADO", "Crédito inflado", ArrowUpRight],
        ].map(([code, label, Icon]) => (
          <article key={String(code)}>
            <span>
              <Icon aria-hidden="true" />
            </span>
            <div>
              <strong>
                {data.alerts.filter((alert) => alert.rule === code).length}
              </strong>
              <small>{String(label)}</small>
            </div>
          </article>
        ))}
      </section>
      <Panel title="Bandeja de señales" subtitle="Ordenada por fecha de detección">
        <AlertList
          alerts={data.alerts}
          onCreateOrder={(alert) => onModal("order", alert)}
        />
      </Panel>
    </>
  );
}

function AlertList({
  alerts,
  compact = false,
  onCreateOrder,
}: {
  alerts: AlertRecord[];
  compact?: boolean;
  onCreateOrder?: (alert: AlertRecord) => void;
}) {
  if (!alerts.length) {
    return (
      <EmptyState
        title="No hay alertas para mostrar"
        description="Ejecuta la detección para analizar períodos vencidos y diferencias."
      />
    );
  }
  return (
    <div className={`alert-list ${compact ? "alert-list--compact" : ""}`}>
      {alerts.map((alert) => (
        <article key={alert.id}>
          <span
            className={`alert-list__severity ${
              Number(alert.difference) > 10000 ? "is-high" : ""
            }`}
          >
            <ShieldAlert aria-hidden="true" />
          </span>
          <div className="alert-list__identity">
            <p className="eyebrow">
              {alert.taxCode} · {periodName(alert.period)} {alert.year}
            </p>
            <h3>{alert.taxpayerName}</h3>
            <small>NIT {alert.nit}</small>
          </div>
          <div className="alert-list__rule">
            <strong>{titleCase(alert.rule)}</strong>
            <p>{alert.detail}</p>
          </div>
          <div className="alert-list__amount">
            <small>Diferencia</small>
            <strong>{formatMoney(alert.difference)}</strong>
            <StatusBadge value={alert.status} />
          </div>
          {!compact && onCreateOrder && alert.status === "ABIERTA" ? (
            <button
              className="button button--secondary button--small"
              onClick={() => onCreateOrder(alert)}
            >
              Crear orden
            </button>
          ) : null}
        </article>
      ))}
    </div>
  );
}

export function OrdersView({ data, onModal }: CommonProps) {
  return (
    <>
      <PageHeading
        eyebrow="Verificación"
        title="Órdenes asignadas"
        description="Acceso limitado al impuesto y período autorizado en cada alcance."
      />
      <section className="order-board">
        {["EMITIDA", "EN_REVISION", "CONCLUIDA"].map((status) => {
          const orders = data.orders.filter((order) => order.status === status);
          return (
            <section key={status}>
              <header>
                <span>{titleCase(status)}</span>
                <strong>{orders.length}</strong>
              </header>
              <div>
                {orders.map((order) => (
                  <article key={order.id}>
                    <div className="order-card__top">
                      <span className="document-number__icon">
                        <FileSearch aria-hidden="true" />
                      </span>
                      <StatusBadge value={order.status} />
                    </div>
                    <p className="eyebrow">{order.number}</p>
                    <h3>{order.taxpayerName}</h3>
                    <small>NIT {order.nit}</small>
                    <div className="order-card__scopes">
                      {order.scopes.map((scope) => (
                        <span key={scope.id}>
                          {scope.taxCode} · {scope.periodFrom}
                          {scope.periodFrom !== scope.periodTo
                            ? `–${scope.periodTo}`
                            : ""}
                          /{scope.year}
                        </span>
                      ))}
                    </div>
                    <footer>
                      <span>{formatDate(order.issuedAt)}</span>
                      {order.status !== "CONCLUIDA" ? (
                        <button
                          onClick={() => onModal("complete-order", order)}
                        >
                          Concluir <ArrowRight aria-hidden="true" />
                        </button>
                      ) : (
                        <strong>{formatMoney(order.preliminaryDebt)}</strong>
                      )}
                    </footer>
                  </article>
                ))}
                {!orders.length ? (
                  <div className="order-column-empty">Sin órdenes</div>
                ) : null}
              </div>
            </section>
          );
        })}
      </section>
    </>
  );
}

export function ReportsView({ profile, data, onDownload }: CommonProps) {
  const isTaxpayer = profile.role === "CONTRIBUYENTE";
  if (isTaxpayer) {
    return <ProfileView profile={profile} data={data} demo={false} onNavigate={() => {}} onModal={() => {}} onAction={async () => {}} onDownload={onDownload} />;
  }
  return (
    <>
      <PageHeading
        eyebrow="Inteligencia tributaria"
        title="Reportes consolidados"
        description="Filtros reproducibles y exportaciones que respetan exactamente la consulta."
        actions={
          <>
            <Button
              tone="ghost"
              onClick={() =>
                onDownload(
                  "/api/reports/revenue/export?fromYear=2026&fromPeriod=1&toYear=2026&toPeriod=7&format=xlsx",
                  "recaudacion-2026.xlsx",
                )
              }
            >
              <Download aria-hidden="true" />
              XLSX
            </Button>
            <Button
              onClick={() =>
                onDownload(
                  "/api/reports/revenue/export?fromYear=2026&fromPeriod=1&toYear=2026&toPeriod=7&format=pdf",
                  "recaudacion-2026.pdf",
                )
              }
            >
              <Download aria-hidden="true" />
              PDF
            </Button>
          </>
        }
      />
      <section className="report-filter">
        <label>
          Desde
          <select defaultValue="1">
            <option value="1">Enero 2026</option>
          </select>
        </label>
        <label>
          Hasta
          <select defaultValue="7">
            <option value="7">Julio 2026</option>
          </select>
        </label>
        <label>
          Impuesto
          <select defaultValue="">
            <option value="">Todos</option>
            <option>IVA</option>
            <option>IT</option>
            <option>IUE</option>
          </select>
        </label>
        <button className="button button--secondary">
          <Search aria-hidden="true" />
          Aplicar filtros
        </button>
      </section>
      <section className="metrics-grid metrics-grid--three">
        <MetricCard
          label="Recaudación total"
          value={formatMoney(data.revenue?.total)}
          meta={`${data.revenue?.fromPeriod ?? "2026/1"} – ${data.revenue?.toPeriod ?? "2026/7"}`}
          icon={<BarChart3 aria-hidden="true" />}
          tone="ink"
        />
        <MetricCard
          label="Deuda identificada"
          value={formatMoney(data.delinquency?.totalDebt)}
          meta={`${data.delinquency?.affectedTaxpayers ?? 0} contribuyentes`}
          icon={<AlertTriangle aria-hidden="true" />}
          tone="amber"
        />
        <MetricCard
          label="Tendencia"
          value="+12,8%"
          meta="Frente al período anterior"
          icon={<ArrowUpRight aria-hidden="true" />}
          tone="mint"
        />
      </section>
      <section className="content-grid content-grid--wide">
        <Panel title="Evolución de la recaudación" subtitle="Importe mensual en bolivianos">
          <RevenueBars report={data.revenue} detailed />
        </Panel>
        <Panel title="Omisos y morosidad" subtitle="Mayor deuda actualizada">
          <div className="delinquency-list">
            {(data.delinquency?.rows ?? []).slice(0, 5).map((row) => (
              <article key={`${row.taxpayerId}-${row.taxCode}-${row.period}`}>
                <span>
                  <strong>{row.taxpayerName}</strong>
                  <small>
                    {row.taxCode} · {periodName(row.period)} {row.year}
                  </small>
                </span>
                <strong>{formatMoney(row.debt)}</strong>
              </article>
            ))}
            {!data.delinquency?.rows.length ? (
              <EmptyState
                title="Sin deuda en el filtro"
                description="Ajusta los criterios para consultar otros períodos."
              />
            ) : null}
          </div>
        </Panel>
      </section>
    </>
  );
}

function RevenueBars({
  report,
  detailed = false,
}: {
  report?: RevenueReport;
  detailed?: boolean;
}) {
  const rows = report?.rows ?? [];
  const fallback = [182450, 196780, 191200, 218900, 231450, 246830];
  const values = rows.length ? rows.map((row) => Number(row.collected)) : fallback;
  const max = Math.max(...values, 1);
  return (
    <div className={`bar-chart ${detailed ? "bar-chart--detailed" : ""}`}>
      <div className="bar-chart__plot">
        {values.map((value, index) => (
          <div key={`${value}-${index}`}>
            {detailed ? <strong>{formatMoney(value)}</strong> : null}
            <span style={{ height: `${Math.max(12, (value / max) * 100)}%` }} />
            <small>{periodName(rows[index]?.period ?? index + 1).slice(0, 3)}</small>
          </div>
        ))}
      </div>
    </div>
  );
}

export function AuditView({ data }: CommonProps) {
  return (
    <>
      <PageHeading
        eyebrow="Trazabilidad"
        title="Bitácora de auditoría"
        description="Registro de solo inserción con actor, entidad, valores e IP de origen."
      />
      <section className="audit-integrity">
        <span>
          <Fingerprint aria-hidden="true" />
        </span>
        <div>
          <strong>Integridad protegida</strong>
          <p>
            La base de datos rechaza actualizaciones y eliminaciones sobre esta
            bitácora.
          </p>
        </div>
        <BadgeCheck aria-hidden="true" />
      </section>
      <Panel title="Eventos del sistema" subtitle="Más recientes primero">
        <div className="audit-timeline">
          {data.audit.map((entry) => (
            <article key={entry.id}>
              <span className="audit-timeline__dot" />
              <time>{formatDate(entry.timestamp, true)}</time>
              <div>
                <strong>{titleCase(entry.action)}</strong>
                <p>
                  {entry.entity} {entry.entityId ? `#${entry.entityId}` : ""}
                </p>
              </div>
              <span>
                <strong>{entry.username}</strong>
                <small>{titleCase(entry.role)}</small>
              </span>
              <code>{entry.sourceIp ?? "—"}</code>
            </article>
          ))}
          {!data.audit.length ? (
            <EmptyState
              title="Sin eventos en el filtro"
              description="Los movimientos aparecerán en cuanto se utilice la API."
            />
          ) : null}
        </div>
      </Panel>
    </>
  );
}

export function UnknownView() {
  return (
    <EmptyState
      title="Sección no disponible"
      description="Selecciona una opción del menú principal."
    />
  );
}
