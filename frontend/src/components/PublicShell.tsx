import { BankOutlined } from "@ant-design/icons";
import { ReactNode } from "react";
import { Link } from "react-router-dom";
import { COLORS } from "../theme";

interface Props {
  children: ReactNode;
  eyebrow?: string;
  narrow?: boolean;
}

export function PublicShell({ children, eyebrow, narrow }: Props) {
  return (
    <div
      style={{
        minHeight: "100vh",
        background: COLORS.paper,
        display: "flex",
        flexDirection: "column",
      }}
    >
      <header
        style={{
          background: COLORS.ink,
          color: COLORS.white,
          padding: "18px 40px",
          display: "flex",
          alignItems: "center",
          gap: 14,
        }}
      >
        <Link to="/login" style={{ display: "flex", alignItems: "center", gap: 14, color: COLORS.white, textDecoration: "none" }}>
          <span className="brand-mark">
            <BankOutlined />
          </span>
          <span style={{ display: "grid", gap: 2 }}>
            <strong style={{ fontSize: 17, letterSpacing: "0.14em", lineHeight: 1 }}>SGTREF</strong>
            <small style={{ color: "rgba(255,255,255,0.55)", fontSize: 11 }}>
              Servicios en línea al ciudadano
            </small>
          </span>
        </Link>
        {eyebrow && (
          <span
            style={{
              marginLeft: "auto",
              color: COLORS.amber,
              fontSize: 11,
              fontWeight: 800,
              letterSpacing: "0.12em",
              textTransform: "uppercase",
            }}
          >
            {eyebrow}
          </span>
        )}
      </header>
      <main
        style={{
          flex: 1,
          padding: "36px 24px 64px",
          display: "flex",
          justifyContent: "center",
        }}
      >
        <div style={{ width: "100%", maxWidth: narrow ? 620 : 960 }}>{children}</div>
      </main>
      <footer
        style={{
          borderTop: `1px solid ${COLORS.line}`,
          padding: "14px 40px",
          color: COLORS.textSecondary,
          fontSize: 12.5,
          textAlign: "center",
          background: COLORS.card,
        }}
      >
        Sistema de Gestión Tributaria y Recaudación Fiscal · Estado Plurinacional de Bolivia
      </footer>
    </div>
  );
}
