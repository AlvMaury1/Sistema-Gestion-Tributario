import { Refine, Authenticated } from "@refinedev/core";
import routerBindings, { NavigateToResource } from "@refinedev/react-router-v6";
import { BrowserRouter, Navigate, Outlet, Route, Routes } from "react-router-dom";
import { ConfigProvider, App as AntdApp } from "antd";
import esES from "antd/locale/es_ES";
import dayjs from "dayjs";
import "dayjs/locale/es";

import { tributarioTheme } from "./theme";
import { authProvider } from "./providers/authProvider";
import { dataProvider } from "./providers/dataProvider";

import { AppLayout } from "./components/AppLayout";
import { RoleRoute } from "./components/RoleRoute";
import { Login } from "./pages/Login";
import { Dashboard } from "./pages/Dashboard";
import { NotFound } from "./pages/NotFound";
import { Forbidden } from "./pages/Forbidden";

import { ContribuyentesList } from "./pages/contribuyentes/ContribuyentesList";
import { ContribuyenteCreate } from "./pages/contribuyentes/ContribuyenteCreate";
import { ContribuyenteShow } from "./pages/contribuyentes/ContribuyenteShow";
import { ContribuyenteEdit } from "./pages/contribuyentes/ContribuyenteEdit";

import { ImpuestosList } from "./pages/impuestos/ImpuestosList";
import { ImpuestoCreate } from "./pages/impuestos/ImpuestoCreate";
import { ImpuestoEdit } from "./pages/impuestos/ImpuestoEdit";

import { AlicuotasList } from "./pages/alicuotas/AlicuotasList";
import { AlicuotaCreate } from "./pages/alicuotas/AlicuotaCreate";

import { ObligacionesLanding } from "./pages/obligaciones/ObligacionesLanding";
import { ObligacionCreate } from "./pages/obligaciones/ObligacionCreate";
import { ObligacionShow } from "./pages/obligaciones/ObligacionShow";

import { UsuariosList } from "./pages/usuarios/UsuariosList";
import { UsuarioCreate } from "./pages/usuarios/UsuarioCreate";
import { UsuarioEdit } from "./pages/usuarios/UsuarioEdit";

import { CalendariosList } from "./pages/calendarios/CalendariosList";
import { CalendarioCreate } from "./pages/calendarios/CalendarioCreate";

import { FeriadosList } from "./pages/feriados/FeriadosList";
import { FeriadoCreate } from "./pages/feriados/FeriadoCreate";

import { SolicitudInscripcionPublica } from "./pages/solicitudes/SolicitudInscripcionPublica";
import { ConsultaSolicitudPublica } from "./pages/solicitudes/ConsultaSolicitudPublica";
import { SolicitudList } from "./pages/solicitudes/SolicitudList";
import { SolicitudShow } from "./pages/solicitudes/SolicitudShow";

import { MisObligaciones } from "./pages/portal/MisObligaciones";

import { PuntoVentaList } from "./pages/facturas/PuntoVentaList";
import { PuntoVentaCreate } from "./pages/facturas/PuntoVentaCreate";
import { FacturaList } from "./pages/facturas/FacturaList";
import { FacturaCreate } from "./pages/facturas/FacturaCreate";
import { FacturaShow } from "./pages/facturas/FacturaShow";
import { VerificarFacturaPublica } from "./pages/facturas/VerificarFacturaPublica";

import { CompraList } from "./pages/compras/CompraList";
import { CompraCreate } from "./pages/compras/CompraCreate";

import { DeclaracionList } from "./pages/declaraciones/DeclaracionList";
import { DeclaracionShow } from "./pages/declaraciones/DeclaracionShow";
import { DeclaracionIvaCreate } from "./pages/declaraciones/DeclaracionIvaCreate";
import { DeclaracionItCreate } from "./pages/declaraciones/DeclaracionItCreate";
import { DeclaracionIueCreate } from "./pages/declaraciones/DeclaracionIueCreate";

import { BoletaList } from "./pages/pagos/BoletaList";
import { BoletaShow } from "./pages/pagos/BoletaShow";

import { AlertaList } from "./pages/fiscalizacion/AlertaList";
import { OrdenList } from "./pages/fiscalizacion/OrdenList";
import { OrdenShow } from "./pages/fiscalizacion/OrdenShow";

import { ReporteRecaudacion } from "./pages/reportes/ReporteRecaudacion";
import { ReporteMorosidad } from "./pages/reportes/ReporteMorosidad";

import { AuditoriaList } from "./pages/auditoria/AuditoriaList";

dayjs.locale("es");

const SOLO_ADMIN = ["ADMINISTRADOR"] as const;
const ADMIN_FISCAL = ["ADMINISTRADOR", "FISCALIZADOR"] as const;
const TODOS_AUTH = ["ADMINISTRADOR", "FISCALIZADOR", "CONTRIBUYENTE"] as const;
const CONTRIB_ADMIN = ["ADMINISTRADOR", "CONTRIBUYENTE"] as const;
const SOLO_CONTRIB = ["CONTRIBUYENTE"] as const;

export default function App() {
  return (
    <ConfigProvider theme={tributarioTheme} locale={esES}>
      <AntdApp>
        <BrowserRouter>
          <Refine
            dataProvider={dataProvider}
            authProvider={authProvider}
            routerProvider={routerBindings}
            resources={[
              { name: "contribuyentes", list: "/contribuyentes", create: "/contribuyentes/nuevo", show: "/contribuyentes/:id", edit: "/contribuyentes/:id/editar" },
              { name: "obligaciones",   list: "/obligaciones",   create: "/obligaciones/nueva",   show: "/obligaciones/:id" },
              { name: "impuestos",      list: "/impuestos",      create: "/impuestos/nuevo",      edit: "/impuestos/:id/editar" },
              { name: "alicuotas",      list: "/alicuotas",      create: "/alicuotas/nueva" },
              { name: "calendarios",    list: "/calendarios",    create: "/calendarios/nuevo" },
              { name: "feriados",       list: "/feriados",       create: "/feriados/nuevo" },
              { name: "usuarios",       list: "/usuarios",       create: "/usuarios/nuevo",       edit: "/usuarios/:id/editar" },
              { name: "solicitudes",    list: "/solicitudes",    show: "/solicitudes/:id" },
              { name: "facturas",       list: "/facturas",       create: "/facturas/nueva",       show: "/facturas/:id" },
              { name: "compras",        list: "/compras",        create: "/compras/nueva" },
              { name: "declaraciones",  list: "/declaraciones",  show: "/declaraciones/:id" },
              { name: "puntos-venta",   list: "/puntos-venta",   create: "/puntos-venta/nuevo" },
              { name: "mis-boletas",    list: "/mis-boletas",    show: "/mis-boletas/:id" },
              { name: "alertas",        list: "/fiscalizacion/alertas" },
              { name: "ordenes",        list: "/fiscalizacion/ordenes", show: "/fiscalizacion/ordenes/:id" },
              { name: "reportes-recaudacion", list: "/reportes/recaudacion" },
              { name: "reportes-morosidad",   list: "/reportes/morosidad" },
              { name: "auditoria",      list: "/auditoria" },
            ]}
            options={{
              syncWithLocation: false,
              warnWhenUnsavedChanges: true,
              disableTelemetry: true,
            }}
          >
            <Routes>
              <Route path="/login" element={<Login />} />
              <Route path="/solicitud-inscripcion" element={<SolicitudInscripcionPublica />} />
              <Route path="/solicitud-inscripcion/consultar" element={<ConsultaSolicitudPublica />} />
              <Route path="/verificar-factura/:cuf" element={<VerificarFacturaPublica />} />

              <Route
                element={
                  <Authenticated key="app" fallback={<Navigate to="/login" replace />}>
                    <AppLayout />
                  </Authenticated>
                }
              >
                <Route index element={<Dashboard />} />

                <Route path="/contribuyentes">
                  <Route
                    index
                    element={<RoleRoute allow={[...ADMIN_FISCAL]}><ContribuyentesList /></RoleRoute>}
                  />
                  <Route
                    path="nuevo"
                    element={<RoleRoute allow={[...SOLO_ADMIN]}><ContribuyenteCreate /></RoleRoute>}
                  />
                  <Route
                    path=":id"
                    element={<RoleRoute allow={[...TODOS_AUTH]}><ContribuyenteShow /></RoleRoute>}
                  />
                  <Route
                    path=":id/editar"
                    element={<RoleRoute allow={[...SOLO_ADMIN]}><ContribuyenteEdit /></RoleRoute>}
                  />
                </Route>

                <Route path="/impuestos">
                  <Route
                    index
                    element={<RoleRoute allow={[...ADMIN_FISCAL]}><ImpuestosList /></RoleRoute>}
                  />
                  <Route
                    path="nuevo"
                    element={<RoleRoute allow={[...SOLO_ADMIN]}><ImpuestoCreate /></RoleRoute>}
                  />
                  <Route
                    path=":id/editar"
                    element={<RoleRoute allow={[...SOLO_ADMIN]}><ImpuestoEdit /></RoleRoute>}
                  />
                </Route>

                <Route path="/alicuotas">
                  <Route
                    index
                    element={<RoleRoute allow={[...ADMIN_FISCAL]}><AlicuotasList /></RoleRoute>}
                  />
                  <Route
                    path="nueva"
                    element={<RoleRoute allow={[...SOLO_ADMIN]}><AlicuotaCreate /></RoleRoute>}
                  />
                </Route>

                <Route path="/obligaciones">
                  <Route
                    index
                    element={<RoleRoute allow={[...TODOS_AUTH]}><ObligacionesLanding /></RoleRoute>}
                  />
                  <Route
                    path="nueva"
                    element={<RoleRoute allow={[...SOLO_ADMIN]}><ObligacionCreate /></RoleRoute>}
                  />
                  <Route
                    path=":id"
                    element={<RoleRoute allow={[...TODOS_AUTH]}><ObligacionShow /></RoleRoute>}
                  />
                </Route>

                <Route path="/usuarios">
                  <Route
                    index
                    element={<RoleRoute allow={[...SOLO_ADMIN]}><UsuariosList /></RoleRoute>}
                  />
                  <Route
                    path="nuevo"
                    element={<RoleRoute allow={[...SOLO_ADMIN]}><UsuarioCreate /></RoleRoute>}
                  />
                  <Route
                    path=":id/editar"
                    element={<RoleRoute allow={[...SOLO_ADMIN]}><UsuarioEdit /></RoleRoute>}
                  />
                </Route>

                <Route path="/calendarios">
                  <Route
                    index
                    element={<RoleRoute allow={[...ADMIN_FISCAL]}><CalendariosList /></RoleRoute>}
                  />
                  <Route
                    path="nuevo"
                    element={<RoleRoute allow={[...SOLO_ADMIN]}><CalendarioCreate /></RoleRoute>}
                  />
                </Route>

                <Route path="/feriados">
                  <Route
                    index
                    element={<RoleRoute allow={[...ADMIN_FISCAL]}><FeriadosList /></RoleRoute>}
                  />
                  <Route
                    path="nuevo"
                    element={<RoleRoute allow={[...SOLO_ADMIN]}><FeriadoCreate /></RoleRoute>}
                  />
                </Route>

                <Route path="/solicitudes">
                  <Route
                    index
                    element={<RoleRoute allow={[...SOLO_ADMIN]}><SolicitudList /></RoleRoute>}
                  />
                  <Route
                    path=":id"
                    element={<RoleRoute allow={[...SOLO_ADMIN]}><SolicitudShow /></RoleRoute>}
                  />
                </Route>

                <Route
                  path="/mis-obligaciones"
                  element={<RoleRoute allow={[...SOLO_CONTRIB]}><MisObligaciones /></RoleRoute>}
                />

                <Route path="/puntos-venta">
                  <Route
                    index
                    element={<RoleRoute allow={[...CONTRIB_ADMIN]}><PuntoVentaList /></RoleRoute>}
                  />
                  <Route
                    path="nuevo"
                    element={<RoleRoute allow={[...CONTRIB_ADMIN]}><PuntoVentaCreate /></RoleRoute>}
                  />
                </Route>

                <Route path="/facturas">
                  <Route
                    index
                    element={<RoleRoute allow={[...CONTRIB_ADMIN]}><FacturaList /></RoleRoute>}
                  />
                  <Route
                    path="nueva"
                    element={<RoleRoute allow={[...CONTRIB_ADMIN]}><FacturaCreate /></RoleRoute>}
                  />
                  <Route
                    path=":id"
                    element={<RoleRoute allow={[...CONTRIB_ADMIN]}><FacturaShow /></RoleRoute>}
                  />
                </Route>

                <Route path="/compras">
                  <Route
                    index
                    element={<RoleRoute allow={[...CONTRIB_ADMIN]}><CompraList /></RoleRoute>}
                  />
                  <Route
                    path="nueva"
                    element={<RoleRoute allow={[...CONTRIB_ADMIN]}><CompraCreate /></RoleRoute>}
                  />
                </Route>

                <Route path="/declaraciones">
                  <Route
                    index
                    element={<RoleRoute allow={[...CONTRIB_ADMIN]}><DeclaracionList /></RoleRoute>}
                  />
                  <Route
                    path=":id"
                    element={<RoleRoute allow={[...CONTRIB_ADMIN]}><DeclaracionShow /></RoleRoute>}
                  />
                  <Route
                    path="iva/nueva"
                    element={<RoleRoute allow={[...CONTRIB_ADMIN]}><DeclaracionIvaCreate /></RoleRoute>}
                  />
                  <Route
                    path="it/nueva"
                    element={<RoleRoute allow={[...CONTRIB_ADMIN]}><DeclaracionItCreate /></RoleRoute>}
                  />
                  <Route
                    path="iue/nueva"
                    element={<RoleRoute allow={[...CONTRIB_ADMIN]}><DeclaracionIueCreate /></RoleRoute>}
                  />
                </Route>

                <Route path="/mis-boletas">
                  <Route
                    index
                    element={<RoleRoute allow={[...SOLO_CONTRIB]}><BoletaList /></RoleRoute>}
                  />
                  <Route
                    path=":id"
                    element={<RoleRoute allow={[...SOLO_CONTRIB]}><BoletaShow /></RoleRoute>}
                  />
                </Route>

                <Route path="/fiscalizacion">
                  <Route
                    path="alertas"
                    element={<RoleRoute allow={[...ADMIN_FISCAL]}><AlertaList /></RoleRoute>}
                  />
                  <Route
                    path="ordenes"
                    element={<RoleRoute allow={[...ADMIN_FISCAL]}><OrdenList /></RoleRoute>}
                  />
                  <Route
                    path="ordenes/:id"
                    element={<RoleRoute allow={[...ADMIN_FISCAL]}><OrdenShow /></RoleRoute>}
                  />
                </Route>

                <Route path="/reportes">
                  <Route
                    path="recaudacion"
                    element={<RoleRoute allow={[...SOLO_ADMIN]}><ReporteRecaudacion /></RoleRoute>}
                  />
                  <Route
                    path="morosidad"
                    element={<RoleRoute allow={[...SOLO_ADMIN]}><ReporteMorosidad /></RoleRoute>}
                  />
                </Route>

                <Route
                  path="/auditoria"
                  element={<RoleRoute allow={[...SOLO_ADMIN]}><AuditoriaList /></RoleRoute>}
                />

                <Route path="/forbidden" element={<Forbidden />} />
                <Route path="*" element={<NotFound />} />
              </Route>

              <Route
                element={
                  <Authenticated key="redirect" fallback={<Outlet />}>
                    <NavigateToResource resource="dashboard" />
                  </Authenticated>
                }
              >
                <Route path="*" element={<Navigate to="/login" replace />} />
              </Route>
            </Routes>
          </Refine>
        </BrowserRouter>
      </AntdApp>
    </ConfigProvider>
  );
}
