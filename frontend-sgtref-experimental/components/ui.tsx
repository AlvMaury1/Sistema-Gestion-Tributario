"use client";

import {
  AlertCircle,
  Check,
  ChevronLeft,
  ChevronRight,
  CircleAlert,
  Inbox,
  LoaderCircle,
  X,
} from "lucide-react";
import type { ReactNode } from "react";

export function formatMoney(value?: number | null) {
  return new Intl.NumberFormat("es-BO", {
    style: "currency",
    currency: "BOB",
    minimumFractionDigits: 2,
  }).format(Number(value ?? 0));
}

export function formatDate(value?: string | null, withTime = false) {
  if (!value) return "—";
  const date = new Date(value);
  if (Number.isNaN(date.getTime())) return value;
  return new Intl.DateTimeFormat("es-BO", {
    day: "2-digit",
    month: "short",
    year: "numeric",
    ...(withTime ? { hour: "2-digit", minute: "2-digit" } : {}),
  }).format(date);
}

export function periodName(period?: number | null) {
  if (!period) return "—";
  return new Intl.DateTimeFormat("es-BO", { month: "long" }).format(
    new Date(2026, period - 1, 1),
  );
}
export function titleCase(value: string) {
  return value
    .toLowerCase()
    .replaceAll("_", " ")
    .replace(/\b\p{L}/gu, (letter) => letter.toUpperCase());
}

export function StatusBadge({ value }: { value: string }) {
  const normalized = value.toUpperCase();
  const tone =
    normalized.includes("PAGAD") ||
    normalized.includes("ACTIV") ||
    normalized.includes("CONCLUID") ||
    normalized.includes("PRESENTAD")
      ? "success"
      : normalized.includes("PENDIENT") ||
          normalized.includes("REVISION") ||
          normalized.includes("PARCIAL")
        ? "warning"
        : normalized.includes("OMISO") ||
            normalized.includes("ANULAD") ||
            normalized.includes("INACTIV") ||
            normalized.includes("ABIERTA")
          ? "danger"
          : "neutral";
  return (
    <span className={`status status--${tone}`}>
      <span aria-hidden="true" />
      {titleCase(value)}
    </span>
  );
}

export function PageHeading({
  eyebrow,
  title,
  description,
  actions,
}: {
  eyebrow: string;
  title: string;
  description: string;
  actions?: ReactNode;
}) {
  return (
    <header className="page-heading">
      <div>
        <p className="eyebrow">{eyebrow}</p>
        <h1>{title}</h1>
        <p>{description}</p>
      </div>
      {actions ? <div className="page-heading__actions">{actions}</div> : null}
    </header>
  );
}

export function MetricCard({
  label,
  value,
  meta,
  icon,
  tone = "paper",
}: {
  label: string;
  value: string;
  meta: string;
  icon: ReactNode;
  tone?: "paper" | "ink" | "mint" | "amber";
}) {
  return (
    <article className={`metric-card metric-card--${tone}`}>
      <div className="metric-card__icon">{icon}</div>
      <p>{label}</p>
      <strong>{value}</strong>
      <small>{meta}</small>
    </article>
  );
}

export function Panel({
  title,
  subtitle,
  action,
  children,
  className = "",
}: {
  title: string;
  subtitle?: string;
  action?: ReactNode;
  children: ReactNode;
  className?: string;
}) {
  return (
    <section className={`panel ${className}`}>
      <div className="panel__header">
        <div>
          <h2>{title}</h2>
          {subtitle ? <p>{subtitle}</p> : null}
        </div>
        {action ? <div>{action}</div> : null}
      </div>
      {children}
    </section>
  );
}

export function EmptyState({
  title,
  description,
  action,
}: {
  title: string;
  description: string;
  action?: ReactNode;
}) {
  return (
    <div className="empty-state">
      <div className="empty-state__icon">
        <Inbox size={22} aria-hidden="true" />
      </div>
      <h3>{title}</h3>
      <p>{description}</p>
      {action}
    </div>
  );
}

export function LoadingState({ label = "Cargando información" }: { label?: string }) {
  return (
    <div className="loading-state" role="status">
      <LoaderCircle className="spin" aria-hidden="true" />
      <span>{label}</span>
    </div>
  );
}

export function ErrorState({
  message,
  onRetry,
}: {
  message: string;
  onRetry?: () => void;
}) {
  return (
    <div className="error-state" role="alert">
      <CircleAlert aria-hidden="true" />
      <div>
        <strong>No pudimos cargar esta sección</strong>
        <p>{message}</p>
      </div>
      {onRetry ? (
        <button className="button button--ghost button--small" onClick={onRetry}>
          Reintentar
        </button>
      ) : null}
    </div>
  );
}

export function Modal({
  open,
  title,
  description,
  children,
  onClose,
  size = "medium",
}: {
  open: boolean;
  title: string;
  description?: string;
  children: ReactNode;
  onClose: () => void;
  size?: "small" | "medium" | "large";
}) {
  if (!open) return null;
  return (
    <div className="modal-backdrop" role="presentation" onMouseDown={onClose}>
      <section
        className={`modal modal--${size}`}
        role="dialog"
        aria-modal="true"
        aria-labelledby="modal-title"
        onMouseDown={(event) => event.stopPropagation()}
      >
        <div className="modal__header">
          <div>
            <p className="eyebrow">Nueva operación</p>
            <h2 id="modal-title">{title}</h2>
            {description ? <p>{description}</p> : null}
          </div>
          <button
            className="icon-button"
            onClick={onClose}
            aria-label="Cerrar ventana"
          >
            <X aria-hidden="true" />
          </button>
        </div>
        <div className="modal__body">{children}</div>
      </section>
    </div>
  );
}

export function FormActions({
  onCancel,
  busy,
  submitLabel,
}: {
  onCancel: () => void;
  busy: boolean;
  submitLabel: string;
}) {
  return (
    <div className="form-actions">
      <button type="button" className="button button--ghost" onClick={onCancel}>
        Cancelar
      </button>
      <button className="button button--primary" type="submit" disabled={busy}>
        {busy ? <LoaderCircle className="spin" aria-hidden="true" /> : null}
        {busy ? "Procesando…" : submitLabel}
      </button>
    </div>
  );
}

export function Pagination({
  page,
  totalPages,
  onChange,
}: {
  page: number;
  totalPages: number;
  onChange: (page: number) => void;
}) {
  if (totalPages <= 1) return null;
  return (
    <nav className="pagination" aria-label="Paginación">
      <button
        className="icon-button"
        disabled={page === 0}
        onClick={() => onChange(page - 1)}
        aria-label="Página anterior"
      >
        <ChevronLeft aria-hidden="true" />
      </button>
      <span>
        Página <strong>{page + 1}</strong> de {totalPages}
      </span>
      <button
        className="icon-button"
        disabled={page + 1 >= totalPages}
        onClick={() => onChange(page + 1)}
        aria-label="Página siguiente"
      >
        <ChevronRight aria-hidden="true" />
      </button>
    </nav>
  );
}

export function Toast({
  message,
  tone,
  onClose,
}: {
  message: string;
  tone: "success" | "error";
  onClose: () => void;
}) {
  return (
    <div className={`toast toast--${tone}`} role="status">
      {tone === "success" ? (
        <Check aria-hidden="true" />
      ) : (
        <AlertCircle aria-hidden="true" />
      )}
      <span>{message}</span>
      <button onClick={onClose} aria-label="Cerrar notificación">
        <X aria-hidden="true" />
      </button>
    </div>
  );
}
