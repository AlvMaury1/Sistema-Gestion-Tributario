import { Layout } from "antd";
import { BellOutlined, CalendarOutlined, DownOutlined } from "@ant-design/icons";
import { useLocation } from "react-router-dom";

const { Header } = Layout;

const routeLabels: Record<string, string> = {
  "/": "Inicio",
  "/contribuyentes": "Contribuyentes",
  "/obligaciones": "Obligaciones",
  "/impuestos": "Impuestos",
  "/alicuotas": "Alícuotas",
  "/calendarios": "Calendarios",
  "/feriados": "Feriados",
  "/usuarios": "Usuarios",
};

function currentLabel(pathname: string) {
  const match = Object.keys(routeLabels)
    .filter((k) => k !== "/" && pathname.startsWith(k))
    .sort((a, b) => b.length - a.length)[0];
  return match ? routeLabels[match] : routeLabels["/"];
}

export function AppHeader() {
  const location = useLocation();
  const label = currentLabel(location.pathname);
  const periodo = new Intl.DateTimeFormat("es-BO", { month: "long", year: "numeric" })
    .format(new Date());

  return (
    <Header
      style={{
        background: "#FFFEFA",
        borderBottom: "1px solid #DEDBD1",
        display: "flex",
        alignItems: "center",
        justifyContent: "space-between",
        padding: "0 32px",
      }}
    >
      <div className="topbar-breadcrumb">
        <span>SGTREF</span>
        <span>›</span>
        <strong>{label}</strong>
      </div>

      <div style={{ display: "flex", alignItems: "center", gap: 12 }}>
        <button className="topbar-chip">
          <CalendarOutlined />
          <span style={{ textTransform: "capitalize" }}>{periodo}</span>
          <DownOutlined style={{ fontSize: 10 }} />
        </button>
        <button className="topbar-icon-button" aria-label="Notificaciones">
          <BellOutlined />
          <span className="topbar-icon-button__dot" />
        </button>
      </div>
    </Header>
  );
}
