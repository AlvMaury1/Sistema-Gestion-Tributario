import { Card, Col, Row, Space, Typography, Button, List, Tag, Skeleton, Empty, Alert } from "antd";
import {
  IdcardOutlined,
  BankOutlined,
  FileProtectOutlined,
  CalendarOutlined,
  ArrowRightOutlined,
  UserOutlined,
} from "@ant-design/icons";
import { useNavigate } from "react-router-dom";
import { useCustom } from "@refinedev/core";
import type { PageResponse, ContribuyenteResumen, Impuesto, Obligacion } from "../types/api";
import { PageHeader } from "../components/PageHeader";
import { COLORS } from "../theme";
import { useIdentity } from "../hooks/useIdentity";
import { useEffect, useState } from "react";
import { api } from "../providers/dataProvider";
import dayjs from "dayjs";
import { FiscalizadorDashboard } from "./fiscalizacion/FiscalizadorDashboard";

const { Text, Title } = Typography;

export function Dashboard() {
  const { esContribuyente, esFiscalizador } = useIdentity();
  if (esContribuyente) return <DashboardContribuyente />;
  if (esFiscalizador) return <FiscalizadorDashboard />;
  return <DashboardAdmin />;
}

function DashboardAdmin() {
  const navigate = useNavigate();

  const { data: contribuyentesData, isLoading: loadingContrib } = useCustom<PageResponse<ContribuyenteResumen>>({
    url: "/contribuyentes",
    method: "get",
    config: { query: { page: 0, size: 5, sort: "id,desc" } },
  });

  const { data: impuestosData, isLoading: loadingImp } = useCustom<Impuesto[]>({
    url: "/impuestos",
    method: "get",
  });

  const contribuyentes = contribuyentesData?.data;
  const impuestos = impuestosData?.data ?? [];

  const totalContribuyentes = contribuyentes?.totalElementos ?? 0;
  const activos = contribuyentes?.contenido.filter((c) => c.estado === "ACTIVO").length ?? 0;

  return (
    <>
      <PageHeader title="Panel principal" subtitle="Resumen operativo del sistema tributario" />
      <div className="tributario-page-content">
        <Row gutter={[16, 16]}>
          <Col xs={24} sm={12} lg={6}>
            <KpiCard
              icon={<IdcardOutlined />}
              iconBg="#DBEAFE"
              iconColor={COLORS.action}
              titulo="Contribuyentes"
              valor={totalContribuyentes}
              nota={`${activos} activos en la pagina`}
              loading={loadingContrib}
              onClick={() => navigate("/contribuyentes")}
            />
          </Col>
          <Col xs={24} sm={12} lg={6}>
            <KpiCard
              icon={<BankOutlined />}
              iconBg="#DCFCE7"
              iconColor={COLORS.success}
              titulo="Impuestos configurados"
              valor={impuestos.length}
              nota="IVA, IT, IUE por defecto"
              loading={loadingImp}
              onClick={() => navigate("/impuestos")}
            />
          </Col>
          <Col xs={24} sm={12} lg={6}>
            <KpiCard
              icon={<FileProtectOutlined />}
              iconBg="#FEF3C7"
              iconColor={COLORS.warning}
              titulo="Obligaciones vigentes"
              valor="—"
              nota="Consultar por contribuyente"
              loading={false}
              onClick={() => navigate("/obligaciones")}
            />
          </Col>
          <Col xs={24} sm={12} lg={6}>
            <KpiCard
              icon={<CalendarOutlined />}
              iconBg="#E0F2FE"
              iconColor={COLORS.info}
              titulo="Feriados registrados"
              valor="—"
              nota="Del ano en curso"
              loading={false}
              onClick={() => navigate("/feriados")}
            />
          </Col>
        </Row>

        <Row gutter={[16, 16]} style={{ marginTop: 16 }}>
          <Col xs={24} lg={16}>
            <Card
              title="Ultimos contribuyentes registrados"
              extra={
                <Button
                  type="link"
                  onClick={() => navigate("/contribuyentes")}
                  icon={<ArrowRightOutlined />}
                  iconPosition="end"
                >
                  Ver todos
                </Button>
              }
            >
              {loadingContrib ? (
                <Skeleton active paragraph={{ rows: 4 }} />
              ) : (
                <List
                  dataSource={contribuyentes?.contenido ?? []}
                  locale={{ emptyText: "Aun no hay contribuyentes registrados" }}
                  renderItem={(item) => (
                    <List.Item
                      style={{ cursor: "pointer" }}
                      onClick={() => navigate(`/contribuyentes/${item.id}`)}
                    >
                      <List.Item.Meta
                        title={
                          <Space>
                            <Text strong>{item.denominacion}</Text>
                            <Tag color={item.estado === "ACTIVO" ? "green" : "red"}>
                              {item.estado}
                            </Tag>
                          </Space>
                        }
                        description={
                          <Space split="·" size={12}>
                            <span>NIT {item.nit}</span>
                            <span>Regimen {item.regimenCodigo}</span>
                            <span>Categoria {item.categoriaCodigo}</span>
                          </Space>
                        }
                      />
                    </List.Item>
                  )}
                />
              )}
            </Card>
          </Col>
          <Col xs={24} lg={8}>
            <Card title="Accesos rapidos">
              <Space direction="vertical" style={{ width: "100%" }} size={8}>
                <QuickAction label="Registrar contribuyente" onClick={() => navigate("/contribuyentes/nuevo")} />
                <QuickAction label="Asignar obligacion" onClick={() => navigate("/obligaciones/nueva")} />
                <QuickAction label="Crear impuesto" onClick={() => navigate("/impuestos/nuevo")} />
                <QuickAction label="Nueva alicuota" onClick={() => navigate("/alicuotas/nueva")} />
                <QuickAction label="Cargar calendario" onClick={() => navigate("/calendarios/nuevo")} />
              </Space>
            </Card>
          </Col>
        </Row>
      </div>
    </>
  );
}

function DashboardContribuyente() {
  const navigate = useNavigate();
  const { identity, contribuyenteId } = useIdentity();
  const [obligaciones, setObligaciones] = useState<Obligacion[]>([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    if (!contribuyenteId) {
      setLoading(false);
      return;
    }
    (async () => {
      try {
        const { data } = await api.get<Obligacion[]>("/obligaciones", { params: { contribuyenteId } });
        setObligaciones(data);
      } finally {
        setLoading(false);
      }
    })();
  }, [contribuyenteId]);

  return (
    <>
      <PageHeader
        title={`Bienvenido, ${identity?.name ?? ""}`}
        subtitle="Resumen de su situacion tributaria"
      />
      <div className="tributario-page-content">
        {!contribuyenteId && (
          <Alert
            type="warning"
            showIcon
            message="Su cuenta no esta asociada a un contribuyente"
            description="Contacte al administrador para vincular su usuario con un contribuyente del padron."
            style={{ marginBottom: 16 }}
          />
        )}

        {contribuyenteId && (
          <>
            <Row gutter={[16, 16]}>
              <Col xs={24} sm={12} lg={8}>
                <KpiCard
                  icon={<UserOutlined />}
                  iconBg="#DBEAFE"
                  iconColor={COLORS.action}
                  titulo="Mi ficha"
                  valor="Consultar"
                  nota="Datos del padron"
                  loading={false}
                  onClick={() => navigate(`/contribuyentes/${contribuyenteId}`)}
                />
              </Col>
              <Col xs={24} sm={12} lg={8}>
                <KpiCard
                  icon={<FileProtectOutlined />}
                  iconBg="#FEF3C7"
                  iconColor={COLORS.warning}
                  titulo="Obligaciones vigentes"
                  valor={obligaciones.filter((o) => o.vigente).length}
                  nota={`${obligaciones.length} en total`}
                  loading={loading}
                  onClick={() => navigate(`/obligaciones?contribuyenteId=${contribuyenteId}`)}
                />
              </Col>
            </Row>

            <Row gutter={[16, 16]} style={{ marginTop: 16 }}>
              <Col xs={24}>
                <Card title="Mis obligaciones tributarias">
                  {loading ? (
                    <Skeleton active />
                  ) : obligaciones.length === 0 ? (
                    <Empty description="No tiene obligaciones asignadas" />
                  ) : (
                    <List
                      dataSource={obligaciones}
                      renderItem={(o) => (
                        <List.Item
                          style={{ cursor: "pointer" }}
                          onClick={() => navigate(`/obligaciones/${o.id}`)}
                          actions={[<ArrowRightOutlined key="go" />]}
                        >
                          <List.Item.Meta
                            title={
                              <Space>
                                <Tag color="blue">{o.impuestoCodigo}</Tag>
                                <Text strong>{o.impuestoNombre}</Text>
                                <Tag color={o.vigente ? "green" : "default"}>
                                  {o.vigente ? "VIGENTE" : "CESADA"}
                                </Tag>
                              </Space>
                            }
                            description={
                              <Space split="·" size={12}>
                                <span>Periodicidad: {o.periodicidad}</span>
                                <span>Desde {dayjs(o.fechaInicio).format("DD/MM/YYYY")}</span>
                                {o.fechaFin && <span>hasta {dayjs(o.fechaFin).format("DD/MM/YYYY")}</span>}
                              </Space>
                            }
                          />
                        </List.Item>
                      )}
                    />
                  )}
                </Card>
              </Col>
            </Row>
          </>
        )}
      </div>
    </>
  );
}

interface KpiCardProps {
  icon: React.ReactNode;
  iconBg: string;
  iconColor: string;
  titulo: string;
  valor: number | string;
  nota: string;
  loading: boolean;
  onClick: () => void;
}

function KpiCard({ icon, iconBg, iconColor, titulo, valor, nota, loading, onClick }: KpiCardProps) {
  return (
    <Card hoverable onClick={onClick} styles={{ body: { padding: 20 } }}>
      <Space align="start" size={16}>
        <div
          style={{
            width: 48,
            height: 48,
            borderRadius: 10,
            background: iconBg,
            color: iconColor,
            display: "flex",
            alignItems: "center",
            justifyContent: "center",
            fontSize: 20,
          }}
        >
          {icon}
        </div>
        <div>
          <Text style={{ color: COLORS.textSecondary, fontSize: 13 }}>{titulo}</Text>
          {loading ? (
            <Skeleton.Input active size="small" style={{ width: 80 }} />
          ) : (
            <Title level={3} style={{ margin: "4px 0 0 0", fontSize: 24, fontWeight: 600 }}>
              {valor}
            </Title>
          )}
          <Text style={{ color: COLORS.textSecondary, fontSize: 12 }}>{nota}</Text>
        </div>
      </Space>
    </Card>
  );
}

function QuickAction({ label, onClick }: { label: string; onClick: () => void }) {
  return (
    <Button
      block
      onClick={onClick}
      style={{
        textAlign: "left",
        height: 44,
        borderColor: COLORS.border,
        fontWeight: 500,
      }}
      icon={<ArrowRightOutlined style={{ float: "right", marginTop: 4 }} />}
    >
      {label}
    </Button>
  );
}
