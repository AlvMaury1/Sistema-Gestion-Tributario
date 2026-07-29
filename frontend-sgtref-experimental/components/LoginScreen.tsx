"use client";

import {
  ArrowRight,
  Building2,
  CheckCircle2,
  Eye,
  EyeOff,
  Fingerprint,
  Landmark,
  LockKeyhole,
  ReceiptText,
  ShieldCheck,
} from "lucide-react";
import { useState, type FormEvent } from "react";
import type { Role } from "@/lib/types";

const quickAccounts = [
  {
    role: "ADMINISTRADOR" as Role,
    label: "Administración",
    user: "admin",
    password: "Admin123!",
  },
  {
    role: "FISCALIZADOR" as Role,
    label: "Fiscalización",
    user: "fiscalizador",
    password: "Fiscal123!",
  },
  {
    role: "CONTRIBUYENTE" as Role,
    label: "Contribuyente",
    user: "contribuyente",
    password: "Tributario123!",
  },
];

export function LoginScreen({
  onLogin,
  onDemo,
  busy,
  error,
}: {
  onLogin: (username: string, password: string) => Promise<void>;
  onDemo: (role: Role) => void;
  busy: boolean;
  error?: string | null;
}) {
  const [username, setUsername] = useState("contribuyente");
  const [password, setPassword] = useState("Tributario123!");
  const [showPassword, setShowPassword] = useState(false);

  async function submit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    await onLogin(username, password);
  }

  return (
    <main className="login-page">
      <section className="login-story">
        <div className="brand-lockup brand-lockup--light">
          <span className="brand-mark">
            <Landmark aria-hidden="true" />
          </span>
          <span>
            <strong>SGTREF</strong>
            <small>Gestión tributaria de Bolivia</small>
          </span>
        </div>

        <div className="login-story__content">
          <p className="eyebrow eyebrow--light">Una sola trazabilidad</p>
          <h1>
            Tributar con
            <br />
            <em>claridad.</em>
          </h1>
          <p className="login-story__lead">
            Registra, declara, paga y verifica cada obligación desde un
            expediente tributario conectado de principio a fin.
          </p>
          <div className="login-proof">
            <div>
              <ReceiptText aria-hidden="true" />
              <span>
                <strong>IVA · IT · IUE</strong>
                Declaraciones y pagos
              </span>
            </div>
            <div>
              <Fingerprint aria-hidden="true" />
              <span>
                <strong>Bitácora inmutable</strong>
                Cada movimiento respaldado
              </span>
            </div>
          </div>
        </div>

        <div className="login-story__footer">
          <span className="live-dot" />
          Servicios tributarios disponibles
          <span>·</span>
          Gestión 2026
        </div>
      </section>

      <section className="login-access">
        <div className="login-access__inner">
          <div className="login-mobile-brand">
            <div className="brand-lockup">
              <span className="brand-mark">
                <Landmark aria-hidden="true" />
              </span>
              <span>
                <strong>SGTREF</strong>
                <small>Gestión tributaria</small>
              </span>
            </div>
          </div>

          <div className="login-heading">
            <span className="login-heading__icon">
              <ShieldCheck aria-hidden="true" />
            </span>
            <div>
              <p className="eyebrow">Acceso seguro</p>
              <h2>Bienvenido de vuelta</h2>
              <p>Ingresa con el usuario asignado a tu perfil.</p>
            </div>
          </div>

          <form className="login-form" onSubmit={submit}>
            <label>
              Usuario
              <span className="input-shell">
                <Building2 aria-hidden="true" />
                <input
                  autoComplete="username"
                  value={username}
                  onChange={(event) => setUsername(event.target.value)}
                  placeholder="Tu usuario"
                  required
                />
              </span>
            </label>
            <label>
              Contraseña
              <span className="input-shell">
                <LockKeyhole aria-hidden="true" />
                <input
                  autoComplete="current-password"
                  type={showPassword ? "text" : "password"}
                  value={password}
                  onChange={(event) => setPassword(event.target.value)}
                  placeholder="Tu contraseña"
                  required
                />
                <button
                  type="button"
                  onClick={() => setShowPassword((value) => !value)}
                  aria-label={
                    showPassword ? "Ocultar contraseña" : "Mostrar contraseña"
                  }
                >
                  {showPassword ? (
                    <EyeOff aria-hidden="true" />
                  ) : (
                    <Eye aria-hidden="true" />
                  )}
                </button>
              </span>
            </label>

            {error ? (
              <div className="login-error" role="alert">
                {error}
              </div>
            ) : null}

            <button className="button button--primary login-submit" disabled={busy}>
              {busy ? "Verificando…" : "Ingresar al sistema"}
              {!busy ? <ArrowRight aria-hidden="true" /> : null}
            </button>
          </form>

          <div className="quick-access">
            <div className="section-divider">
              <span>Accesos de desarrollo</span>
            </div>
            <div className="quick-access__grid">
              {quickAccounts.map((account) => (
                <button
                  key={account.role}
                  onClick={() => {
                    setUsername(account.user);
                    setPassword(account.password);
                  }}
                >
                  <CheckCircle2 aria-hidden="true" />
                  <span>
                    <strong>{account.label}</strong>
                    Completar credenciales
                  </span>
                </button>
              ))}
            </div>
            <button
              className="demo-link"
              onClick={() => onDemo("CONTRIBUYENTE")}
            >
              ¿El backend no está disponible? Explorar demostración
              <ArrowRight aria-hidden="true" />
            </button>
          </div>

          <p className="login-legal">
            El acceso y todas las operaciones quedan registrados en la bitácora
            de auditoría del sistema.
          </p>
        </div>
      </section>
    </main>
  );
}
