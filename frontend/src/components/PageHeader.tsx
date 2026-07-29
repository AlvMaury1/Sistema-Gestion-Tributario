import { Breadcrumb } from "antd";
import { Link } from "react-router-dom";
import { ReactNode } from "react";

interface Crumb {
  label: string;
  path?: string;
}

interface Props {
  eyebrow?: string;
  title: string;
  subtitle?: string;
  breadcrumbs?: Crumb[];
  extra?: ReactNode;
}

export function PageHeader({ eyebrow, title, subtitle, breadcrumbs, extra }: Props) {
  return (
    <div className="tributario-page-header">
      {breadcrumbs && breadcrumbs.length > 0 && (
        <Breadcrumb
          style={{ marginBottom: 10, fontSize: 12.5, letterSpacing: "0.02em" }}
          items={breadcrumbs.map((b) => ({
            title: b.path ? <Link to={b.path}>{b.label}</Link> : b.label,
          }))}
        />
      )}
      <header className="page-heading">
        <div>
          {eyebrow && <p className="eyebrow">{eyebrow}</p>}
          <h1>{title}</h1>
          {subtitle && <p>{subtitle}</p>}
        </div>
        {extra && <div className="page-heading__actions">{extra}</div>}
      </header>
    </div>
  );
}
