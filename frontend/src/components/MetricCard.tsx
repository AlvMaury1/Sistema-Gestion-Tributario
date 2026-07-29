import { Card, Space, Typography } from "antd";
import { ReactNode } from "react";
import { COLORS } from "../theme";

type Tone = "forest" | "amber" | "clay" | "ink";

interface Props {
  tone: Tone;
  icon: ReactNode;
  eyebrow: string;
  title: string;
  value: string | number;
  hint?: string;
  onClick?: () => void;
}

const toneStyles: Record<Tone, { bg: string; iconBg: string; iconColor: string; ring: string }> = {
  forest: { bg: COLORS.mint, iconBg: COLORS.forestSoft, iconColor: COLORS.forest, ring: COLORS.forest },
  amber: { bg: COLORS.amberSoft, iconBg: "#F1E1B8", iconColor: "#8B5E11", ring: COLORS.amber },
  clay: { bg: COLORS.claySoft, iconBg: "#EEBFA9", iconColor: "#8A3B1E", ring: COLORS.clay },
  ink: { bg: COLORS.paperDeep, iconBg: "#D4CFC0", iconColor: COLORS.ink, ring: COLORS.ink },
};

export function MetricCard({ tone, icon, eyebrow, title, value, hint, onClick }: Props) {
  const t = toneStyles[tone];
  return (
    <Card
      hoverable={!!onClick}
      onClick={onClick}
      style={{
        background: t.bg,
        border: `1px solid ${t.ring}22`,
        borderRadius: 18,
        cursor: onClick ? "pointer" : "default",
      }}
      styles={{ body: { padding: 22 } }}
    >
      <Space align="start" size={16} style={{ width: "100%" }}>
        <div
          style={{
            width: 52,
            height: 52,
            borderRadius: 14,
            background: t.iconBg,
            color: t.iconColor,
            display: "grid",
            placeItems: "center",
            fontSize: 22,
            flex: "0 0 auto",
          }}
        >
          {icon}
        </div>
        <div style={{ flex: 1, minWidth: 0 }}>
          <p
            style={{
              margin: 0,
              color: t.iconColor,
              fontSize: 11,
              fontWeight: 800,
              letterSpacing: "0.12em",
              textTransform: "uppercase",
            }}
          >
            {eyebrow}
          </p>
          <Typography.Title
            level={4}
            style={{ margin: "4px 0 6px", fontSize: 18, fontWeight: 600, color: COLORS.ink }}
          >
            {title}
          </Typography.Title>
          <div style={{ fontSize: 26, fontWeight: 700, color: COLORS.ink, lineHeight: 1.1 }}>
            {value}
          </div>
          {hint && (
            <div style={{ marginTop: 6, color: COLORS.textSecondary, fontSize: 12.5 }}>{hint}</div>
          )}
        </div>
      </Space>
    </Card>
  );
}
