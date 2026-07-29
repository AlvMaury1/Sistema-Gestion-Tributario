"use client";

import {
  AlertTriangle,
  BarChart3,
  Bell,
  Box,
  Building2,
  CalendarDays,
  ChevronDown,
  FileCheck2,
  FileSearch,
  Fingerprint,
  Gauge,
  HelpCircle,
  Landmark,
  LayoutDashboard,
  LogOut,
  Menu,
  Receipt,
  Search,
  Settings2,
  ShieldCheck,
  Users,
  WalletCards,
  X,
} from "lucide-react";
import {
  useCallback,
  useEffect,
  useMemo,
  useState,
  type FormEvent,
  type ReactNode,
} from "react";
import { apiRequest, ApiRequestError, downloadFile, login } from "@/lib/api";
import {
  demoAlerts,
  demoAudit,
  demoDelinquency,
  demoObligations,
  demoOrders,
  demoProducts,
  demoProfiles,
  demoReturns,
  demoRevenue,
  demoSlips,
  demoStatement,
  demoTaxpayers,
  demoUsers,
} from "@/lib/demo";
import type {
  AlertRecord,
  AuthResponse,
  Invoice,
  PageResponse,
  PaymentSlip,
  Product,
  Role,
  TaxReturn,
  TaxpayerSummary,
  UserProfile,
  UserRecord,
  VerificationOrder,
} from "@/lib/types";
import { LoginScreen } from "./LoginScreen";
import {
  AlertsView,
  AuditView,
  InvoicesView,
  OrdersView,
  OverviewView,
  ParametersView,
  PaymentsView,
  ProductsView,
  ProfileView,
  ReportsView,
  ReturnsView,
  TaxpayersView,
  UnknownView,
  UsersView,
  type ModalKind,
  type PortalData,
  type CommonProps,
} from "./PortalViews";
import {
  ErrorState,
  FormActions,
  LoadingState,
  Modal,
  Toast,
  formatMoney,
  titleCase,
} from "./ui";

type Session = {
  token: string;
  profile: UserProfile;
  demo: boolean;
  expiresAt?: string;
};

type ToastState = {
  message: string;
  tone: "success" | "error";
};

type ModalState = {
  kind: ModalKind;
  payload?: unknown;
} | null;

type NavItem = {
  id: string;
  label: string;
  icon: ReactNode;
};

const initialData: PortalData = {
  obligations: [],
  products: [],
  invoices: [],
  returns: [],
  slips: [],
  taxpayers: [],
  users: [],
  alerts: [],
  orders: [],
  audit: [],
};

const fullDemoData: PortalData = {
  obligations: demoObligations,
  products: demoProducts,
  invoices: [
    {
      id: 1,
      number: 1042,
      emissionDate: "2026-07-24T14:30:00Z",
      issuerId: 1,
      issuerNit: "10000001",
      issuerName: "Servicios Andinos SRL",
      receiverDocumentType: "NIT",
      receiverDocumentNumber: "203847561",
      receiverName: "Comercial Valle Verde",
      total: 3500,
      vat: 455,
      appliedRate: 13,
      status: "EMITIDA",
      lines: [
        {
          productId: 1,
          code: "CONS-001",
          description: "Consultoría técnica mensual",
          unit: "SERVICIO",
          quantity: 1,
          unitPrice: 3500,
          amount: 3500,
        },
      ],
    },
    {
      id: 2,
      number: 1041,
      emissionDate: "2026-07-19T18:10:00Z",
      issuerId: 1,
      issuerNit: "10000001",
      issuerName: "Servicios Andinos SRL",
      receiverDocumentType: "CI",
      receiverDocumentNumber: "7654321",
      receiverName: "Natalia Quiroga",
      total: 2240,
      vat: 291.2,
      appliedRate: 13,
      status: "EMITIDA",
      lines: [
        {
          productId: 2,
          code: "SOP-002",
          description: "Soporte especializado",
          unit: "HORA",
          quantity: 8,
          unitPrice: 280,
          amount: 2240,
        },
      ],
    },
  ],
  returns: demoReturns,
  slips: demoSlips,
  taxpayers: demoTaxpayers,
  users: demoUsers,
  alerts: demoAlerts,
  orders: demoOrders,
  revenue: demoRevenue,
  delinquency: demoDelinquency,
  statement: demoStatement,
  audit: demoAudit,
};

const navByRole: Record<Role, NavItem[]> = {
  CONTRIBUYENTE: [
    { id: "overview", label: "Inicio", icon: <LayoutDashboard aria-hidden="true" /> },
    { id: "invoices", label: "Facturación", icon: <Receipt aria-hidden="true" /> },
    { id: "returns", label: "Declaraciones", icon: <FileCheck2 aria-hidden="true" /> },
    { id: "payments", label: "Pagos y deuda", icon: <WalletCards aria-hidden="true" /> },
    { id: "products", label: "Productos", icon: <Box aria-hidden="true" /> },
    { id: "profile", label: "Mi perfil tributario", icon: <Building2 aria-hidden="true" /> },
  ],
  ADMINISTRADOR: [
    { id: "overview", label: "Resumen", icon: <LayoutDashboard aria-hidden="true" /> },
    { id: "taxpayers", label: "Contribuyentes", icon: <Building2 aria-hidden="true" /> },
    { id: "users", label: "Usuarios", icon: <Users aria-hidden="true" /> },
    { id: "parameters", label: "Parámetros", icon: <Settings2 aria-hidden="true" /> },
    { id: "reports", label: "Reportes", icon: <BarChart3 aria-hidden="true" /> },
    { id: "audit", label: "Auditoría", icon: <Fingerprint aria-hidden="true" /> },
  ],
  FISCALIZADOR: [
    { id: "overview", label: "Resumen", icon: <LayoutDashboard aria-hidden="true" /> },
    { id: "alerts", label: "Alertas", icon: <AlertTriangle aria-hidden="true" /> },
    { id: "orders", label: "Órdenes", icon: <FileSearch aria-hidden="true" /> },
    { id: "reports", label: "Reportes", icon: <BarChart3 aria-hidden="true" /> },
    { id: "audit", label: "Auditoría", icon: <Fingerprint aria-hidden="true" /> },
  ],
};

const SESSION_KEY = "sgtref-session-v1";

export default function SgtrefApp() {
  const [session, setSession] = useState<Session | null>(null);
  const [hydrated, setHydrated] = useState(false);
  const [view, setView] = useState("overview");
  const [data, setData] = useState<PortalData>(initialData);
  const [loading, setLoading] = useState(false);
  const [loginBusy, setLoginBusy] = useState(false);
  const [loginError, setLoginError] = useState<string | null>(null);
  const [viewError, setViewError] = useState<string | null>(null);
  const [modal, setModal] = useState<ModalState>(null);
  const [mutationBusy, setMutationBusy] = useState(false);
  const [toast, setToast] = useState<ToastState | null>(null);
  const [mobileNav, setMobileNav] = useState(false);

  useEffect(() => {
    queueMicrotask(() => {
      const saved = sessionStorage.getItem(SESSION_KEY);
      if (saved) {
        try {
          const parsed = JSON.parse(saved) as Session;
          if (
            parsed.demo ||
            !parsed.expiresAt ||
            new Date(parsed.expiresAt).getTime() > Date.now()
          ) {
            setSession(parsed);
            setData(parsed.demo ? fullDemoData : initialData);
          } else {
            sessionStorage.removeItem(SESSION_KEY);
          }
        } catch {
          sessionStorage.removeItem(SESSION_KEY);
        }
      }
      setHydrated(true);
    });
  }, []);

  const notify = useCallback((message: string, tone: ToastState["tone"]) => {
    setToast({ message, tone });
  }, []);

  useEffect(() => {
    if (!toast) return;
    const timeout = window.setTimeout(() => setToast(null), 4200);
    return () => window.clearTimeout(timeout);
  }, [toast]);

  const loadView = useCallback(
    async (selectedView: string, activeSession: Session) => {
      if (activeSession.demo) {
        setData(fullDemoData);
        setViewError(null);
        return;
      }
      setLoading(true);
      setViewError(null);
      const token = activeSession.token;
      const role = activeSession.profile.role;
      try {
        if (role === "CONTRIBUYENTE") {
          if (selectedView === "overview" || selectedView === "profile") {
            const [obligations, returns, slips, statement, products, invoices] =
              await Promise.all([
              apiRequest<PortalData["obligations"]>("/api/me/obligations", {}, token),
              apiRequest<PageResponse<TaxReturn>>("/api/returns?size=30", {}, token),
              apiRequest<PaymentSlip[]>("/api/payment-slips", {}, token),
              apiRequest<PortalData["statement"]>("/api/reports/statement?year=2026", {}, token),
                apiRequest<Product[]>("/api/products", {}, token),
                apiRequest<{ invoices: Invoice[] }>(
                  "/api/invoices?type=SALES&year=2026&month=7",
                  {},
                  token,
                ),
              ]);
            setData((current) => ({
              ...current,
              obligations,
              returns: returns.content,
              slips,
              statement,
              products,
              invoices: invoices.invoices,
            }));
          }
          if (selectedView === "invoices") {
            const [products, invoices] = await Promise.all([
              apiRequest<Product[]>("/api/products", {}, token),
              apiRequest<{ invoices: Invoice[] }>(
                "/api/invoices?type=SALES&year=2026&month=7",
                {},
                token,
              ),
            ]);
            setData((current) => ({
              ...current,
              products,
              invoices: invoices.invoices,
            }));
          }
          if (selectedView === "products") {
            const products = await apiRequest<Product[]>("/api/products", {}, token);
            setData((current) => ({ ...current, products }));
          }
          if (selectedView === "returns") {
            const [returns, obligations] = await Promise.all([
              apiRequest<PageResponse<TaxReturn>>("/api/returns?size=50", {}, token),
              apiRequest<PortalData["obligations"]>("/api/me/obligations", {}, token),
            ]);
            setData((current) => ({
              ...current,
              returns: returns.content,
              obligations,
            }));
          }
          if (selectedView === "payments") {
            const slips = await apiRequest<PaymentSlip[]>("/api/payment-slips", {}, token);
            setData((current) => ({ ...current, slips }));
          }
        }

        if (role === "ADMINISTRADOR") {
          if (
            selectedView === "overview" ||
            selectedView === "taxpayers" ||
            selectedView === "users"
          ) {
            const [taxpayers, users, audit, alerts] = await Promise.all([
              apiRequest<PageResponse<TaxpayerSummary>>(
                "/api/taxpayers?size=50",
                {},
                token,
              ),
              apiRequest<PageResponse<UserRecord>>("/api/admin/users?size=50", {}, token),
              apiRequest<PageResponse<PortalData["audit"][number]>>(
                "/api/audit-log?size=12",
                {},
                token,
              ),
              apiRequest<PageResponse<AlertRecord>>(
                "/api/audits/alerts?size=20",
                {},
                token,
              ),
            ]);
            setData((current) => ({
              ...current,
              taxpayers: taxpayers.content,
              users: users.content,
              audit: audit.content,
              alerts: alerts.content,
            }));
          }
        }

        if (role === "FISCALIZADOR" || selectedView === "alerts" || selectedView === "orders") {
          if (role === "FISCALIZADOR") {
            const [alerts, orders, audit] = await Promise.all([
              apiRequest<PageResponse<AlertRecord>>(
                "/api/audits/alerts?size=50",
                {},
                token,
              ),
              apiRequest<PageResponse<VerificationOrder>>(
                "/api/audits/orders?size=50",
                {},
                token,
              ),
              apiRequest<PageResponse<PortalData["audit"][number]>>(
                "/api/audit-log?size=12",
                {},
                token,
              ),
            ]);
            setData((current) => ({
              ...current,
              alerts: alerts.content,
              orders: orders.content,
              audit: audit.content,
            }));
          }
        }

        if (
          selectedView === "reports" ||
          (selectedView === "overview" && role === "ADMINISTRADOR")
        ) {
          const [revenue, delinquency] = await Promise.all([
            apiRequest<PortalData["revenue"]>(
              "/api/reports/revenue?fromYear=2026&fromPeriod=1&toYear=2026&toPeriod=7",
              {},
              token,
            ),
            apiRequest<PortalData["delinquency"]>(
              "/api/reports/delinquency?calculationDate=2026-07-28",
              {},
              token,
            ),
          ]);
          setData((current) => ({ ...current, revenue, delinquency }));
        }

        if (selectedView === "audit") {
          const audit = await apiRequest<PageResponse<PortalData["audit"][number]>>(
            "/api/audit-log?size=50",
            {},
            token,
          );
          setData((current) => ({ ...current, audit: audit.content }));
        }
      } catch (error) {
        if (error instanceof ApiRequestError && error.status === 401) {
          sessionStorage.removeItem(SESSION_KEY);
          setSession(null);
          setLoginError("Tu sesión terminó. Ingresa nuevamente.");
          return;
        }
        setViewError(
          error instanceof Error
            ? error.message
            : "No pudimos cargar la información solicitada.",
        );
      } finally {
        setLoading(false);
      }
    },
    [],
  );

  useEffect(() => {
    if (!session) return;
    const timeout = window.setTimeout(() => {
      void loadView(view, session);
    }, 0);
    return () => window.clearTimeout(timeout);
  }, [session, view, loadView]);

  async function handleLogin(username: string, password: string) {
    setLoginBusy(true);
    setLoginError(null);
    try {
      const response: AuthResponse = await login(username, password);
      const nextSession: Session = {
        token: response.accessToken,
        profile: response.user,
        demo: false,
        expiresAt: response.expiresAt,
      };
      sessionStorage.setItem(SESSION_KEY, JSON.stringify(nextSession));
      setData(initialData);
      setView("overview");
      setSession(nextSession);
    } catch (error) {
      setLoginError(
        error instanceof Error
          ? error.message
          : "No fue posible iniciar sesión.",
      );
    } finally {
      setLoginBusy(false);
    }
  }

  function handleDemo(role: Role) {
    const nextSession: Session = {
      token: "demo",
      profile: demoProfiles[role],
      demo: true,
    };
    sessionStorage.setItem(SESSION_KEY, JSON.stringify(nextSession));
    setData(fullDemoData);
    setView("overview");
    setSession(nextSession);
  }

  async function logout() {
    if (session && !session.demo) {
      try {
        await apiRequest<void>(
          "/api/auth/logout",
          { method: "POST" },
          session.token,
        );
      } catch {
        // The local session is cleared even when the API is unreachable.
      }
    }
    sessionStorage.removeItem(SESSION_KEY);
    setSession(null);
    setData(initialData);
    setView("overview");
    setMobileNav(false);
  }

  function navigate(nextView: string) {
    setView(nextView);
    setMobileNav(false);
    window.scrollTo({ top: 0, behavior: "smooth" });
  }

  async function handleAction(action: string, payload?: unknown) {
    if (!session) return;
    if (session.demo) {
      if (action === "detect") {
        notify("Detección completada: 3 señales priorizadas.", "success");
      } else if (action === "consolidate") {
        notify("Período julio 2026 consolidado correctamente.", "success");
      } else {
        notify("Operación simulada en el modo demostración.", "success");
      }
      return;
    }
    try {
      if (action === "detect") {
        const result = await apiRequest<{ totalOpen: number }>(
          "/api/audits/detect?asOf=2026-07-28",
          { method: "POST" },
          session.token,
        );
        notify(
          `Detección completada: ${result.totalOpen} alertas abiertas.`,
          "success",
        );
      }
      if (action === "consolidate") {
        await apiRequest(
          "/api/consolidations/2026/7",
          { method: "POST" },
          session.token,
        );
        notify("Período julio 2026 consolidado.", "success");
      }
      if (action === "toggle-product") {
        const product = payload as Product;
        await apiRequest(
          `/api/products/${product.id}/status`,
          {
            method: "PATCH",
            body: JSON.stringify({ active: !product.active }),
          },
          session.token,
        );
        notify("Estado del producto actualizado.", "success");
      }
      if (action === "toggle-user") {
        const user = payload as UserRecord;
        await apiRequest(
          `/api/admin/users/${user.id}/status`,
          {
            method: "PATCH",
            body: JSON.stringify({ active: !user.active }),
          },
          session.token,
        );
        notify("Acceso del usuario actualizado.", "success");
      }
      if (action === "cancel-invoice") {
        const invoice = payload as Invoice;
        const reason = window.prompt(
          `Motivo de anulación de la factura N.º ${invoice.number}:`,
        );
        if (!reason) return;
        await apiRequest(
          `/api/invoices/${invoice.id}/cancel`,
          { method: "POST", body: JSON.stringify({ reason }) },
          session.token,
        );
        notify("Factura anulada correctamente.", "success");
      }
      if (action === "generate-slip") {
        const declaration = payload as TaxReturn;
        await apiRequest(
          `/api/payment-slips/returns/${declaration.id}`,
          { method: "POST" },
          session.token,
        );
        notify("Boleta de pago generada.", "success");
      }
      await loadView(view, session);
    } catch (error) {
      notify(
        error instanceof Error ? error.message : "No se pudo completar la operación.",
        "error",
      );
    }
  }

  async function handleDownload(path: string, filename: string) {
    if (!session) return;
    if (session.demo) {
      notify("La descarga estará disponible al conectar el backend.", "success");
      return;
    }
    try {
      await downloadFile(path, filename, session.token);
      notify("Archivo generado correctamente.", "success");
    } catch (error) {
      notify(
        error instanceof Error ? error.message : "No se pudo generar el archivo.",
        "error",
      );
    }
  }

  async function submitModal(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    if (!session || !modal) return;
    const form = new FormData(event.currentTarget);
    const text = (name: string) => String(form.get(name) ?? "").trim();
    const number = (name: string) => Number(form.get(name) ?? 0);
    setMutationBusy(true);
    try {
      if (session.demo) {
        if (modal.kind === "product") {
          setData((current) => ({
            ...current,
            products: [
              {
                id: Date.now(),
                code: text("code"),
                description: text("description"),
                unit: text("unit"),
                unitPrice: number("unitPrice"),
                active: true,
              },
              ...current.products,
            ],
          }));
        }
        notify("Operación guardada en la demostración.", "success");
        setModal(null);
        return;
      }

      let path = "";
      let body: Record<string, unknown> = {};
      if (modal.kind === "product") {
        path = "/api/products";
        body = {
          code: text("code"),
          description: text("description"),
          unit: text("unit"),
          unitPrice: number("unitPrice"),
        };
      }
      if (modal.kind === "invoice") {
        path = "/api/invoices";
        const selectedProduct = data.products.find(
          (product) => product.id === number("productId"),
        );
        body = {
          receiverDocumentType: text("receiverDocumentType"),
          receiverDocumentNumber: text("receiverDocumentNumber"),
          receiverName: text("receiverName"),
          emissionDate: new Date().toISOString(),
          lines: [
            {
              productId: number("productId"),
              quantity: number("quantity"),
              unitPrice: number("unitPrice") || selectedProduct?.unitPrice,
            },
          ],
        };
      }
      if (modal.kind === "return") {
        const taxCode = text("taxCode");
        path = `/api/returns/${taxCode}`;
        body = {
          year: number("year"),
          period: number("period"),
          declaredSales: number("declaredSales"),
          declaredPurchases: number("declaredPurchases"),
          netIncome: number("netIncome"),
          iueCompensation: number("iueCompensation"),
          noMovement: form.get("noMovement") === "on",
          observations: text("observations"),
        };
      }
      if (modal.kind === "payment") {
        const slip = modal.payload as PaymentSlip;
        path = `/api/payment-slips/${slip.id}/payments`;
        body = {
          collectingEntity: text("collectingEntity"),
          paymentDate: new Date().toISOString(),
          amount: number("amount"),
        };
      }
      if (modal.kind === "user") {
        path = "/api/admin/users";
        body = {
          username: text("username"),
          password: text("password"),
          email: text("email"),
          fullName: text("fullName"),
          roleCode: text("roleCode"),
          taxpayerId: number("taxpayerId") || null,
        };
      }
      if (modal.kind === "taxpayer") {
        path = "/api/taxpayers";
        body = {
          nit: text("nit"),
          taxpayerTypeCode: text("taxpayerTypeCode"),
          denomination: text("denomination"),
          businessName: text("businessName") || null,
          names: text("names") || null,
          paternalSurname: text("paternalSurname") || null,
          maternalSurname: text("maternalSurname") || null,
          taxAddress: text("taxAddress"),
          economicActivityCode: text("economicActivityCode"),
          regimeCode: text("regimeCode"),
          categoryCode: text("categoryCode"),
          email: text("email") || null,
          phone: text("phone") || null,
          activityStartDate: text("activityStartDate"),
        };
      }
      if (modal.kind === "order") {
        const alert = modal.payload as AlertRecord;
        path = "/api/audits/orders";
        body = {
          taxpayerId: alert.taxpayerId,
          sourceAlertId: alert.id,
          scopes: [
            {
              taxCode: alert.taxCode,
              year: alert.year,
              periodFrom: alert.period,
              periodTo: alert.period,
            },
          ],
        };
      }
      if (modal.kind === "complete-order") {
        const order = modal.payload as VerificationOrder;
        path = `/api/audits/orders/${order.id}/complete`;
        const hasFindings = form.get("hasFindings") === "on";
        body = {
          hasFindings,
          conclusion: text("conclusion"),
          findings: hasFindings
            ? [
                {
                  description: text("findingDescription"),
                  amount: number("findingAmount"),
                },
              ]
            : [],
        };
      }

      await apiRequest(
        path,
        { method: "POST", body: JSON.stringify(body) },
        session.token,
      );
      notify("Operación completada correctamente.", "success");
      setModal(null);
      await loadView(view, session);
    } catch (error) {
      notify(
        error instanceof Error ? error.message : "No se pudo guardar la información.",
        "error",
      );
    } finally {
      setMutationBusy(false);
    }
  }

  const commonProps = useMemo(
    () =>
      session
        ? {
            profile: session.profile,
            data,
            demo: session.demo,
            onNavigate: navigate,
            onModal: (kind: ModalKind, payload?: unknown) =>
              setModal({ kind, payload }),
            onAction: handleAction,
            onDownload: handleDownload,
          }
        : null,
    // eslint-disable-next-line react-hooks/exhaustive-deps
    [session, data],
  );

  if (!hydrated) {
    return (
      <main className="boot-screen">
        <span className="brand-mark">
          <Landmark aria-hidden="true" />
        </span>
        <strong>SGTREF</strong>
      </main>
    );
  }

  if (!session || !commonProps) {
    return (
      <LoginScreen
        onLogin={handleLogin}
        onDemo={handleDemo}
        busy={loginBusy}
        error={loginError}
      />
    );
  }

  const nav = navByRole[session.profile.role];
  const activeLabel = nav.find((item) => item.id === view)?.label ?? "Portal";

  return (
    <div className="portal-shell">
      <aside className={`sidebar ${mobileNav ? "is-open" : ""}`}>
        <div className="sidebar__top">
          <div className="brand-lockup brand-lockup--light">
            <span className="brand-mark">
              <Landmark aria-hidden="true" />
            </span>
            <span>
              <strong>SGTREF</strong>
              <small>Gestión tributaria</small>
            </span>
          </div>
          <button
            className="sidebar-close"
            onClick={() => setMobileNav(false)}
            aria-label="Cerrar menú"
          >
            <X aria-hidden="true" />
          </button>
        </div>

        <div className="sidebar__context">
          <p>{titleCase(session.profile.role)}</p>
          <strong>
            {session.profile.taxpayerName ?? "Administración tributaria"}
          </strong>
          <small>
            {session.profile.taxpayerNit
              ? `NIT ${session.profile.taxpayerNit}`
              : "Gestión 2026"}
          </small>
        </div>

        <nav className="sidebar__nav" aria-label="Navegación principal">
          <span className="sidebar__label">Principal</span>
          {nav.map((item) => (
            <button
              key={item.id}
              className={view === item.id ? "is-active" : ""}
              onClick={() => navigate(item.id)}
            >
              {item.icon}
              <span>{item.label}</span>
              {item.id === "alerts" && data.alerts.length ? (
                <small>{data.alerts.length}</small>
              ) : null}
            </button>
          ))}
        </nav>

        <div className="sidebar__help">
          <HelpCircle aria-hidden="true" />
          <div>
            <strong>¿Necesitas ayuda?</strong>
            <small>Consulta la guía del sistema</small>
          </div>
        </div>

        <div className="sidebar__user">
          <span>{session.profile.fullName.slice(0, 2).toUpperCase()}</span>
          <div>
            <strong>{session.profile.fullName}</strong>
            <small>@{session.profile.username}</small>
          </div>
          <button onClick={logout} aria-label="Cerrar sesión">
            <LogOut aria-hidden="true" />
          </button>
        </div>
      </aside>

      {mobileNav ? (
        <button
          className="sidebar-overlay"
          onClick={() => setMobileNav(false)}
          aria-label="Cerrar menú"
        />
      ) : null}

      <div className="portal-main">
        <header className="topbar">
          <div className="topbar__left">
            <button
              className="mobile-menu-button"
              onClick={() => setMobileNav(true)}
              aria-label="Abrir menú"
            >
              <Menu aria-hidden="true" />
            </button>
            <div>
              <span>SGTREF</span>
              <ChevronDown aria-hidden="true" />
              <strong>{activeLabel}</strong>
            </div>
          </div>
          <div className="topbar__actions">
            <label className="topbar-search">
              <Search aria-hidden="true" />
              <input placeholder="Buscar en el sistema" aria-label="Buscar en el sistema" />
              <kbd>⌘ K</kbd>
            </label>
            <button className="period-chip">
              <CalendarDays aria-hidden="true" />
              Julio 2026
              <ChevronDown aria-hidden="true" />
            </button>
            {session.demo ? (
              <select
                className="demo-role-select"
                value={session.profile.role}
                onChange={(event) => handleDemo(event.target.value as Role)}
                aria-label="Cambiar rol de demostración"
              >
                <option value="CONTRIBUYENTE">Contribuyente</option>
                <option value="FISCALIZADOR">Fiscalizador</option>
                <option value="ADMINISTRADOR">Administrador</option>
              </select>
            ) : null}
            <button className="notification-button" aria-label="Notificaciones">
              <Bell aria-hidden="true" />
              <span />
            </button>
          </div>
        </header>

        {session.demo ? (
          <div className="demo-banner">
            <Gauge aria-hidden="true" />
            <span>
              <strong>Modo demostración</strong>
              Las acciones se simulan; inicia sesión para operar contra la API.
            </span>
            <button onClick={logout}>Salir de la demo</button>
          </div>
        ) : null}

        <main className="portal-content">
          {viewError ? (
            <ErrorState
              message={viewError}
              onRetry={() => void loadView(view, session)}
            />
          ) : null}
          {loading && !viewError ? <LoadingState /> : null}
          {!loading ? renderView(view, commonProps) : null}
        </main>
      </div>

      <OperationModal
        state={modal}
        data={data}
        busy={mutationBusy}
        onClose={() => setModal(null)}
        onSubmit={submitModal}
      />

      {toast ? (
        <Toast
          message={toast.message}
          tone={toast.tone}
          onClose={() => setToast(null)}
        />
      ) : null}
    </div>
  );
}

function renderView(view: string, props: CommonProps) {
  switch (view) {
    case "overview":
      return <OverviewView {...props} />;
    case "products":
      return <ProductsView {...props} />;
    case "invoices":
      return <InvoicesView {...props} />;
    case "returns":
      return <ReturnsView {...props} />;
    case "payments":
      return <PaymentsView {...props} />;
    case "profile":
      return <ProfileView {...props} />;
    case "taxpayers":
      return <TaxpayersView {...props} />;
    case "users":
      return <UsersView {...props} />;
    case "parameters":
      return <ParametersView {...props} />;
    case "alerts":
      return <AlertsView {...props} />;
    case "orders":
      return <OrdersView {...props} />;
    case "reports":
      return <ReportsView {...props} />;
    case "audit":
      return <AuditView {...props} />;
    default:
      return <UnknownView />;
  }
}

function OperationModal({
  state,
  data,
  busy,
  onClose,
  onSubmit,
}: {
  state: ModalState;
  data: PortalData;
  busy: boolean;
  onClose: () => void;
  onSubmit: (event: FormEvent<HTMLFormElement>) => Promise<void>;
}) {
  if (!state) return null;
  const config = modalConfig(state.kind);
  const alert = state.payload as AlertRecord | undefined;
  const slip = state.payload as PaymentSlip | undefined;
  const order = state.payload as VerificationOrder | undefined;
  const preselectedTax =
    typeof state.payload === "string" ? state.payload : "IVA";

  return (
    <Modal
      open
      title={config.title}
      description={config.description}
      onClose={onClose}
      size={config.size}
    >
      <form className="operation-form" onSubmit={onSubmit}>
        {state.kind === "product" ? (
          <>
            <div className="form-grid form-grid--three">
              <label>
                Código
                <input name="code" placeholder="SERV-001" required maxLength={50} />
              </label>
              <label>
                Unidad de medida
                <select name="unit" defaultValue="SERVICIO">
                  <option value="SERVICIO">Servicio</option>
                  <option value="UNIDAD">Unidad</option>
                  <option value="HORA">Hora</option>
                  <option value="PAQUETE">Paquete</option>
                </select>
              </label>
              <label>
                Precio unitario
                <span className="money-input">
                  <small>Bs</small>
                  <input
                    name="unitPrice"
                    type="number"
                    step="0.01"
                    min="0"
                    required
                  />
                </span>
              </label>
            </div>
            <label>
              Descripción
              <input
                name="description"
                placeholder="Describe el producto o servicio"
                required
                maxLength={250}
              />
            </label>
          </>
        ) : null}

        {state.kind === "invoice" ? (
          <>
            <div className="form-section-title">
              <span>01</span>
              <div>
                <strong>Datos del receptor</strong>
                <small>Documento de la persona o empresa</small>
              </div>
            </div>
            <div className="form-grid form-grid--three">
              <label>
                Tipo de documento
                <select name="receiverDocumentType" defaultValue="NIT">
                  <option value="NIT">NIT</option>
                  <option value="CI">Cédula de identidad</option>
                  <option value="CEX">Cédula extranjera</option>
                  <option value="PASAPORTE">Pasaporte</option>
                </select>
              </label>
              <label>
                Número
                <input name="receiverDocumentNumber" required maxLength={30} />
              </label>
              <label>
                Nombre o razón social
                <input name="receiverName" required maxLength={200} />
              </label>
            </div>
            <div className="form-section-title">
              <span>02</span>
              <div>
                <strong>Concepto facturado</strong>
                <small>Producto, cantidad y precio aplicado</small>
              </div>
            </div>
            <div className="form-grid form-grid--three">
              <label>
                Producto
                <select name="productId" required defaultValue="">
                  <option value="" disabled>
                    Seleccionar…
                  </option>
                  {data.products
                    .filter((product) => product.active)
                    .map((product) => (
                      <option key={product.id} value={product.id}>
                        {product.code} · {product.description}
                      </option>
                    ))}
                </select>
              </label>
              <label>
                Cantidad
                <input
                  name="quantity"
                  type="number"
                  step="0.0001"
                  min="0.0001"
                  defaultValue="1"
                  required
                />
              </label>
              <label>
                Precio opcional
                <span className="money-input">
                  <small>Bs</small>
                  <input name="unitPrice" type="number" step="0.01" min="0" />
                </span>
              </label>
            </div>
            {!data.products.length ? (
              <div className="form-hint form-hint--warning">
                <AlertTriangle aria-hidden="true" />
                Debes crear al menos un producto antes de emitir la factura.
              </div>
            ) : null}
          </>
        ) : null}

        {state.kind === "return" ? (
          <>
            <div className="form-grid form-grid--three">
              <label>
                Impuesto
                <select name="taxCode" defaultValue={preselectedTax}>
                  <option value="IVA">IVA · Formulario 200</option>
                  <option value="IT">IT · Formulario 400</option>
                  <option value="IUE">IUE · Formulario 500</option>
                </select>
              </label>
              <label>
                Gestión
                <input name="year" type="number" defaultValue="2026" required />
              </label>
              <label>
                Período
                <select name="period" defaultValue="7">
                  {Array.from({ length: 12 }, (_, index) => (
                    <option key={index + 1} value={index + 1}>
                      {new Intl.DateTimeFormat("es-BO", { month: "long" }).format(
                        new Date(2026, index, 1),
                      )}
                    </option>
                  ))}
                </select>
              </label>
            </div>
            <div className="form-grid form-grid--two">
              <label>
                Ventas declaradas
                <span className="money-input">
                  <small>Bs</small>
                  <input
                    name="declaredSales"
                    type="number"
                    step="0.01"
                    min="0"
                    defaultValue="0"
                  />
                </span>
              </label>
              <label>
                Compras declaradas
                <span className="money-input">
                  <small>Bs</small>
                  <input
                    name="declaredPurchases"
                    type="number"
                    step="0.01"
                    min="0"
                    defaultValue="0"
                  />
                </span>
              </label>
              <label>
                Utilidad neta
                <span className="money-input">
                  <small>Bs</small>
                  <input
                    name="netIncome"
                    type="number"
                    step="0.01"
                    min="0"
                    defaultValue="0"
                  />
                </span>
              </label>
              <label>
                Compensación IUE
                <span className="money-input">
                  <small>Bs</small>
                  <input
                    name="iueCompensation"
                    type="number"
                    step="0.01"
                    min="0"
                    defaultValue="0"
                  />
                </span>
              </label>
            </div>
            <label className="check-field">
              <input type="checkbox" name="noMovement" />
              <span>
                <strong>Declaración sin movimiento</strong>
                No existieron operaciones durante el período
              </span>
            </label>
            <label>
              Observaciones
              <textarea
                name="observations"
                rows={3}
                placeholder="Información adicional para respaldar la presentación"
              />
            </label>
          </>
        ) : null}

        {state.kind === "payment" && slip ? (
          <>
            <div className="payment-modal-summary">
              <div>
                <span>{slip.taxCode}</span>
                <p>
                  <strong>{slip.orderNumber}</strong>
                  Saldo actualizado
                </p>
              </div>
              <strong>{formatMoney(slip.debt?.total ?? slip.originalAmount)}</strong>
            </div>
            <div className="form-grid form-grid--two">
              <label>
                Entidad recaudadora
                <select name="collectingEntity" defaultValue="Banco Unión">
                  <option>Banco Unión</option>
                  <option>Banco Nacional de Bolivia</option>
                  <option>Banco Mercantil Santa Cruz</option>
                  <option>Pago en línea</option>
                </select>
              </label>
              <label>
                Importe a pagar
                <span className="money-input">
                  <small>Bs</small>
                  <input
                    name="amount"
                    type="number"
                    step="0.01"
                    min="0.01"
                    max={slip.debt?.total ?? slip.originalAmount}
                    defaultValue={slip.debt?.total ?? slip.originalAmount}
                    required
                  />
                </span>
              </label>
            </div>
            <div className="form-hint">
              <ShieldCheck aria-hidden="true" />
              El pago se imputará primero a multa, luego a interés y finalmente a
              capital.
            </div>
          </>
        ) : null}

        {state.kind === "user" ? (
          <>
            <div className="form-grid form-grid--two">
              <label>
                Nombre completo
                <input name="fullName" required maxLength={150} />
              </label>
              <label>
                Correo
                <input name="email" type="email" maxLength={150} />
              </label>
              <label>
                Usuario
                <input name="username" required maxLength={60} autoComplete="off" />
              </label>
              <label>
                Contraseña temporal
                <input
                  name="password"
                  type="password"
                  required
                  minLength={8}
                  autoComplete="new-password"
                />
              </label>
              <label>
                Rol
                <select name="roleCode" defaultValue="CONTRIBUYENTE">
                  <option value="ADMINISTRADOR">Administrador</option>
                  <option value="FISCALIZADOR">Fiscalizador</option>
                  <option value="CONTRIBUYENTE">Contribuyente</option>
                </select>
              </label>
              <label>
                ID de contribuyente
                <input name="taxpayerId" type="number" min="1" />
              </label>
            </div>
          </>
        ) : null}

        {state.kind === "taxpayer" ? (
          <>
            <div className="form-section-title">
              <span>01</span>
              <div>
                <strong>Identificación</strong>
                <small>Datos principales del padrón</small>
              </div>
            </div>
            <div className="form-grid form-grid--three">
              <label>
                NIT
                <input name="nit" pattern="[0-9]{5,15}" required />
              </label>
              <label>
                Tipo de contribuyente
                <select name="taxpayerTypeCode" defaultValue="PERSONA_JURIDICA">
                  <option value="PERSONA_NATURAL">Persona natural</option>
                  <option value="PERSONA_JURIDICA">Persona jurídica</option>
                  <option value="EMPRESA_UNIPERSONAL">Empresa unipersonal</option>
                </select>
              </label>
              <label>
                Inicio de actividades
                <input
                  name="activityStartDate"
                  type="date"
                  defaultValue="2026-01-01"
                  required
                />
              </label>
            </div>
            <div className="form-grid form-grid--two">
              <label>
                Denominación
                <input name="denomination" required maxLength={200} />
              </label>
              <label>
                Razón social
                <input name="businessName" maxLength={200} />
              </label>
            </div>
            <div className="form-section-title">
              <span>02</span>
              <div>
                <strong>Clasificación tributaria</strong>
                <small>Actividad, régimen y categoría</small>
              </div>
            </div>
            <div className="form-grid form-grid--three">
              <label>
                Actividad económica
                <select name="economicActivityCode" defaultValue="6201">
                  <option value="6201">6201 · Programación informática</option>
                  <option value="4711">4711 · Comercio minorista</option>
                  <option value="0111">0111 · Cultivo de cereales</option>
                </select>
              </label>
              <label>
                Régimen
                <select name="regimeCode" defaultValue="GENERAL">
                  <option value="GENERAL">Régimen General</option>
                  <option value="RTS">Tributario Simplificado</option>
                  <option value="STI">Sistema Tributario Integrado</option>
                </select>
              </label>
              <label>
                Categoría
                <select name="categoryCode" defaultValue="RESTO">
                  <option value="RESTO">Resto</option>
                  <option value="PRICO">PRICO</option>
                  <option value="GRACO">GRACO</option>
                </select>
              </label>
            </div>
            <label>
              Domicilio fiscal
              <input name="taxAddress" required maxLength={250} />
            </label>
            <div className="form-grid form-grid--two">
              <label>
                Correo
                <input name="email" type="email" />
              </label>
              <label>
                Teléfono
                <input name="phone" maxLength={30} />
              </label>
            </div>
          </>
        ) : null}

        {state.kind === "order" && alert ? (
          <>
            <div className="alert-order-summary">
              <span>
                <AlertTriangle aria-hidden="true" />
              </span>
              <div>
                <p className="eyebrow">{titleCase(alert.rule)}</p>
                <h3>{alert.taxpayerName}</h3>
                <small>NIT {alert.nit}</small>
              </div>
              <strong>{formatMoney(alert.difference)}</strong>
            </div>
            <div className="form-grid form-grid--three">
              <label>
                Impuesto
                <input value={alert.taxCode} readOnly />
              </label>
              <label>
                Gestión
                <input value={alert.year} readOnly />
              </label>
              <label>
                Período autorizado
                <input value={alert.period} readOnly />
              </label>
            </div>
            <div className="form-hint">
              <FileSearch aria-hidden="true" />
              El fiscalizador solo podrá consultar documentos comprendidos en
              este alcance.
            </div>
          </>
        ) : null}

        {state.kind === "complete-order" && order ? (
          <>
            <div className="order-complete-summary">
              <span className="document-number__icon">
                <FileSearch aria-hidden="true" />
              </span>
              <div>
                <p className="eyebrow">{order.number}</p>
                <h3>{order.taxpayerName}</h3>
              </div>
            </div>
            <label className="check-field">
              <input type="checkbox" name="hasFindings" defaultChecked />
              <span>
                <strong>La verificación tiene hallazgos</strong>
                Se registrará deuda tributaria preliminar
              </span>
            </label>
            <label>
              Conclusión
              <textarea
                name="conclusion"
                rows={4}
                required
                placeholder="Resume los resultados de la verificación"
              />
            </label>
            <div className="form-grid form-grid--two">
              <label>
                Descripción del reparo
                <input name="findingDescription" placeholder="Concepto observado" />
              </label>
              <label>
                Importe
                <span className="money-input">
                  <small>Bs</small>
                  <input
                    name="findingAmount"
                    type="number"
                    step="0.01"
                    min="0"
                  />
                </span>
              </label>
            </div>
          </>
        ) : null}

        <FormActions
          onCancel={onClose}
          busy={busy}
          submitLabel={config.submitLabel}
        />
      </form>
    </Modal>
  );
}

function modalConfig(kind: ModalKind) {
  const values: Record<
    ModalKind,
    {
      title: string;
      description: string;
      submitLabel: string;
      size: "small" | "medium" | "large";
    }
  > = {
    product: {
      title: "Agregar producto",
      description: "Crea un concepto reutilizable para la facturación.",
      submitLabel: "Guardar producto",
      size: "medium",
    },
    invoice: {
      title: "Emitir factura",
      description: "Registra una venta y calcula el IVA contenido.",
      submitLabel: "Emitir factura",
      size: "large",
    },
    return: {
      title: "Presentar declaración",
      description: "Los importes se validarán contra el período consolidado.",
      submitLabel: "Presentar declaración",
      size: "large",
    },
    payment: {
      title: "Registrar pago",
      description: "Puedes realizar un pago total o parcial de la deuda.",
      submitLabel: "Confirmar pago",
      size: "medium",
    },
    user: {
      title: "Crear usuario",
      description: "Asigna el perfil mínimo necesario para su función.",
      submitLabel: "Crear usuario",
      size: "medium",
    },
    taxpayer: {
      title: "Registrar contribuyente",
      description: "El NIT será único e inmutable después del alta.",
      submitLabel: "Crear expediente",
      size: "large",
    },
    order: {
      title: "Crear orden de verificación",
      description: "El alcance se construye a partir de la alerta seleccionada.",
      submitLabel: "Emitir orden",
      size: "medium",
    },
    "complete-order": {
      title: "Concluir verificación",
      description: "Registra el resultado y los reparos encontrados.",
      submitLabel: "Concluir orden",
      size: "medium",
    },
  };
  return values[kind];
}
