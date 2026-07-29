import { Layout, Menu } from "antd";
import {
  AlertOutlined,
  AuditOutlined,
  BankOutlined,
  BarChartOutlined,
  CalendarOutlined,
  DashboardOutlined,
  DollarOutlined,
  FieldTimeOutlined,
  FileProtectOutlined,
  FileSearchOutlined,
  FileTextOutlined,
  IdcardOutlined,
  InboxOutlined,
  LogoutOutlined,
  PercentageOutlined,
  ShopOutlined,
  SolutionOutlined,
  TeamOutlined,
  UserOutlined,
  WalletOutlined,
} from "@ant-design/icons";
import { useLocation, useNavigate } from "react-router-dom";
import { useGetIdentity, useLogout } from "@refinedev/core";
import { useIdentity, type RolCodigo } from "../hooks/useIdentity";

const { Sider } = Layout;

interface MenuItem {
  key: string;
  icon: React.ReactNode;
  label: string;
  roles: RolCodigo[];
}

interface Identity {
  id: number;
  name: string;
  username: string;
  email: string | null;
  rol: string;
}

const TODOS: RolCodigo[] = ["ADMINISTRADOR", "FISCALIZADOR", "CONTRIBUYENTE"];
const ADMIN_FISCAL: RolCodigo[] = ["ADMINISTRADOR", "FISCALIZADOR"];
const SOLO_ADMIN: RolCodigo[] = ["ADMINISTRADOR"];

const ITEMS_BASE: MenuItem[] = [
  { key: "/", icon: <DashboardOutlined />, label: "Panel principal", roles: TODOS },
  { key: "/fiscalizacion/alertas", icon: <AlertOutlined />, label: "Alertas", roles: ADMIN_FISCAL },
  { key: "/fiscalizacion/ordenes", icon: <FileSearchOutlined />, label: "Órdenes", roles: ADMIN_FISCAL },
  { key: "/solicitudes", icon: <SolutionOutlined />, label: "Solicitudes", roles: SOLO_ADMIN },
  { key: "/contribuyentes", icon: <IdcardOutlined />, label: "Contribuyentes", roles: ADMIN_FISCAL },
  { key: "/obligaciones", icon: <FileProtectOutlined />, label: "Obligaciones", roles: ADMIN_FISCAL },
  { key: "/impuestos", icon: <BankOutlined />, label: "Impuestos", roles: ADMIN_FISCAL },
  { key: "/alicuotas", icon: <PercentageOutlined />, label: "Alicuotas", roles: ADMIN_FISCAL },
  { key: "/calendarios", icon: <CalendarOutlined />, label: "Calendarios", roles: ADMIN_FISCAL },
  { key: "/feriados", icon: <FieldTimeOutlined />, label: "Feriados", roles: ADMIN_FISCAL },
  { key: "/usuarios", icon: <TeamOutlined />, label: "Usuarios", roles: SOLO_ADMIN },
  { key: "/reportes/recaudacion", icon: <BarChartOutlined />, label: "Reportes", roles: SOLO_ADMIN },
  { key: "/auditoria", icon: <AuditOutlined />, label: "Auditoría", roles: SOLO_ADMIN },
];

const rolLabel: Record<string, string> = {
  ADMINISTRADOR: "Administración tributaria",
  FISCALIZADOR: "Mesa de fiscalización",
  CONTRIBUYENTE: "Portal del contribuyente",
};

export function AppSider() {
  const navigate = useNavigate();
  const location = useLocation();
  const { rol, esContribuyente, contribuyenteId } = useIdentity();
  const { data: identity } = useGetIdentity<Identity>();
  const { mutate: logout } = useLogout();

  const items: MenuItem[] = [];
  if (esContribuyente) {
    items.push(
      { key: "/", icon: <DashboardOutlined />, label: "Panel principal", roles: TODOS },
      { key: "/mi-ficha", icon: <UserOutlined />, label: "Mi ficha", roles: TODOS },
      { key: "/mis-obligaciones", icon: <FileProtectOutlined />, label: "Mis obligaciones", roles: TODOS },
      { key: "/mis-boletas", icon: <WalletOutlined />, label: "Boletas y pagos", roles: TODOS },
      { key: "/declaraciones", icon: <FileTextOutlined />, label: "Declaraciones", roles: TODOS },
      { key: "/facturas", icon: <DollarOutlined />, label: "Facturas", roles: TODOS },
      { key: "/compras", icon: <InboxOutlined />, label: "Compras", roles: TODOS },
      { key: "/puntos-venta", icon: <ShopOutlined />, label: "Puntos de venta", roles: TODOS },
    );
  } else if (rol) {
    items.push(...ITEMS_BASE.filter((i) => i.roles.includes(rol)));
  } else {
    items.push({ key: "/", icon: <DashboardOutlined />, label: "Panel principal", roles: TODOS });
  }

  const selectedKey =
    items
      .map((i) => i.key)
      .filter((k) => k !== "/" && location.pathname.startsWith(k))
      .sort((a, b) => b.length - a.length)[0] ?? "/";

  const handleClick = (key: string) => {
    if (key === "/mi-ficha" && contribuyenteId) {
      navigate(`/contribuyentes/${contribuyenteId}`);
    } else {
      navigate(key);
    }
  };

  const initials = identity?.name?.slice(0, 2).toUpperCase() ?? "ST";
  const rolTitle = identity?.rol ? rolLabel[identity.rol] ?? "Portal tributario" : "Portal tributario";

  return (
    <Sider width={272} style={{ background: "#12312F", position: "relative", overflow: "hidden" }}>
      <div style={{ padding: "26px 22px 12px" }}>
        <div style={{ display: "flex", alignItems: "center", gap: 12, color: "#FFFFFF" }}>
          <span className="brand-mark">
            <BankOutlined />
          </span>
          <span style={{ display: "grid", gap: 2 }}>
            <strong style={{ fontSize: 17, letterSpacing: "0.14em", lineHeight: 1 }}>SGTREF</strong>
            <small style={{ color: "rgba(255,255,255,0.55)", fontSize: 11 }}>
              Gestión tributaria
            </small>
          </span>
        </div>
      </div>

      <div className="sider-context">
        <p>{rolTitle}</p>
        <strong>{identity?.name ?? "Sesión activa"}</strong>
        <small>{identity?.username ? `@${identity.username}` : "Gestión 2026"}</small>
      </div>

      <span className="sider-nav-label">Principal</span>
      <Menu
        theme="dark"
        mode="inline"
        className="tributario-sider-menu"
        selectedKeys={[selectedKey]}
        items={items.map((i) => ({ key: i.key, icon: i.icon, label: i.label }))}
        onClick={({ key }) => handleClick(key)}
        style={{ background: "transparent", borderRight: 0 }}
      />

      {identity && (
        <div className="sider-user-card">
          <span className="sider-user-card__avatar">{initials}</span>
          <div className="sider-user-card__body">
            <strong>{identity.name}</strong>
            <small>{identity.rol}</small>
          </div>
          <button
            className="sider-user-card__logout"
            onClick={() => logout()}
            aria-label="Cerrar sesión"
          >
            <LogoutOutlined />
          </button>
        </div>
      )}
    </Sider>
  );
}
