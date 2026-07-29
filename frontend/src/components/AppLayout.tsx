import { Layout } from "antd";
import { Outlet } from "react-router-dom";
import { AppSider } from "./AppSider";
import { AppHeader } from "./AppHeader";
import { COLORS } from "../theme";

const { Content } = Layout;

export function AppLayout() {
  return (
    <Layout style={{ minHeight: "100vh" }}>
      <AppSider />
      <Layout style={{ background: COLORS.background }}>
        <AppHeader />
        <Content style={{ background: COLORS.background, minHeight: "calc(100vh - 64px)" }}>
          <Outlet />
        </Content>
      </Layout>
    </Layout>
  );
}
