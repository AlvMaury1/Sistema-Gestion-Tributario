import type { ThemeConfig } from "antd";

export const COLORS = {
  ink: "#12312F",
  ink2: "#1B4541",
  ink3: "#2E5F59",
  forest: "#36766E",
  forestSoft: "#DCEAE4",
  mint: "#EDF4EF",
  paper: "#F3F0E8",
  paperDeep: "#E8E3D8",
  card: "#FFFEFA",
  white: "#FFFFFF",
  amber: "#E4A84D",
  amberSoft: "#F7EAD1",
  clay: "#D9744F",
  claySoft: "#F6DED3",
  red: "#B84A40",
  redSoft: "#F8E3DF",
  text: "#1A2927",
  textMuted: "#687774",
  line: "#DEDBD1",

  primary: "#12312F",
  action: "#36766E",
  success: "#36766E",
  warning: "#E4A84D",
  error: "#B84A40",
  info: "#2E5F59",
  background: "#F3F0E8",
  surface: "#FFFEFA",
  border: "#DEDBD1",
  textPrimary: "#1A2927",
  textSecondary: "#687774",
  sidebarBg: "#12312F",
  sidebarHover: "rgba(255,255,255,0.06)",
  sidebarActive: "#36766E",
} as const;

export const tributarioTheme: ThemeConfig = {
  token: {
    colorPrimary: COLORS.forest,
    colorInfo: COLORS.ink3,
    colorSuccess: COLORS.forest,
    colorWarning: COLORS.amber,
    colorError: COLORS.red,
    colorTextBase: COLORS.text,
    colorBgBase: COLORS.card,
    colorBgLayout: COLORS.paper,
    colorBorder: COLORS.line,
    borderRadius: 13,
    borderRadiusLG: 18,
    borderRadiusSM: 10,
    fontFamily:
      '"Aptos", "Segoe UI Variable", "Segoe UI", "Inter", system-ui, -apple-system, sans-serif',
    fontSize: 15,
    controlHeight: 42,
    boxShadow: "0 8px 22px rgba(23, 48, 44, 0.08)",
    boxShadowSecondary: "0 18px 50px rgba(23, 48, 44, 0.09)",
  },
  components: {
    Layout: {
      siderBg: COLORS.ink,
      headerBg: COLORS.card,
      headerHeight: 72,
      headerPadding: "0 32px",
      bodyBg: COLORS.paper,
    },
    Menu: {
      darkItemBg: "transparent",
      darkSubMenuItemBg: "transparent",
      darkItemSelectedBg: COLORS.forest,
      darkItemHoverBg: "rgba(255,255,255,0.06)",
      darkItemColor: "rgba(255,255,255,0.78)",
      darkItemSelectedColor: COLORS.white,
      itemBorderRadius: 12,
    },
    Button: {
      borderRadius: 12,
      controlHeight: 42,
      fontWeight: 500,
      primaryShadow: "none",
    },
    Input: {
      borderRadius: 12,
      controlHeight: 42,
    },
    Select: {
      borderRadius: 12,
      controlHeight: 42,
    },
    DatePicker: {
      borderRadius: 12,
      controlHeight: 42,
    },
    Card: {
      borderRadiusLG: 18,
      boxShadowTertiary: "0 8px 22px rgba(23, 48, 44, 0.08)",
    },
    Table: {
      headerBg: COLORS.mint,
      headerColor: COLORS.ink,
      rowHoverBg: COLORS.forestSoft,
      borderColor: COLORS.line,
      fontSize: 14,
    },
    Modal: {
      borderRadiusLG: 22,
    },
    Statistic: {
      titleFontSize: 13,
    },
    Typography: {
      fontWeightStrong: 600,
    },
    Tag: {
      borderRadiusSM: 8,
    },
    Alert: {
      borderRadiusLG: 14,
    },
  },
};
