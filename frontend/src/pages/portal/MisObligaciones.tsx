import { Alert, Button, Card, Col, Empty, Row, Skeleton, Space, Tag, Typography, message } from "antd";
import {
  ArrowRightOutlined,
  CheckCircleOutlined,
  ClockCircleOutlined,
  ExclamationCircleOutlined,
  FileTextOutlined,
} from "@ant-design/icons";
import { useEffect, useState } from "react";
import { useNavigate } from "react-router-dom";
import dayjs from "dayjs";
import { PageHeader } from "../../components/PageHeader";
import { MetricCard } from "../../components/MetricCard";
import { api } from "../../providers/dataProvider";
import { extractErrorMessage } from "../../providers/httpClient";
import { COLORS } from "../../theme";
import type { MisPeriodoItem, MisPeriodosResponse, TipoDeclaracion } from "../../types/api";

const { Text, Title } = Typography;

function rutaDeclaracion(codigo: string): { path: string; tipo: TipoDeclaracion } | null {
  switch (codigo) {
    case "IVA":
      return { path: "/declaraciones/iva/nueva", tipo: "IVA_MENSUAL" };
    case "IT":
      return { path: "/declaraciones/it/nueva", tipo: "IT_MENSUAL" };
    case "IUE":
      return { path: "/declaraciones/iue/nueva", tipo: "IUE_ANUAL" };
    default:
      return null;
  }
}

export function MisObligaciones() {
  const navigate = useNavigate();
  const [data, setData] = useState<MisPeriodosResponse | null>(null);
  const [loading, setLoading] = useState(true);
  const [messageApi, contextHolder] = message.useMessage();

  const cargar = async () => {
    setLoading(true);
    try {
      const { data } = await api.get<MisPeriodosResponse>("/mis-periodos");
      setData(data);
    } catch (err) {
      messageApi.error(extractErrorMessage(err, "No se pudieron cargar sus periodos"));
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    cargar();
  }, []);

  return (
    <>
      {contextHolder}
      <PageHeader
        eyebrow="Portal del contribuyente"
        title="Mis obligaciones tributarias"
        subtitle="Consulte, declare y mantenga al día cada uno de sus periodos exigibles."
      />
      <div className="tributario-page-content">
        {loading ? (
          <Skeleton active paragraph={{ rows: 6 }} />
        ) : !data ? (
          <Empty description="Sin datos disponibles" />
        ) : (
          <>
            <Row gutter={[16, 16]} style={{ marginBottom: 24 }}>
              <Col xs={24} md={8}>
                <MetricCard
                  tone="clay"
                  icon={<ExclamationCircleOutlined />}
                  eyebrow="Requieren atención"
                  title="Vencidas"
                  value={data.vencidas.length}
                  hint="Periodos con plazo excedido"
                />
              </Col>
              <Col xs={24} md={8}>
                <MetricCard
                  tone="amber"
                  icon={<ClockCircleOutlined />}
                  eyebrow="Por vencer"
                  title="Próximas"
                  value={data.proximas.length}
                  hint="Vencen en los próximos días"
                />
              </Col>
              <Col xs={24} md={8}>
                <MetricCard
                  tone="forest"
                  icon={<CheckCircleOutlined />}
                  eyebrow="En regla"
                  title="Al día"
                  value={data.alDia.length}
                  hint="Ya declaradas o dentro de plazo"
                />
              </Col>
            </Row>

            {data.vencidas.length > 0 && (
              <Alert
                type="error"
                showIcon
                style={{ marginBottom: 20 }}
                message="Tiene periodos vencidos. Al declararlos podrían generarse recargos por mora."
              />
            )}

            <SeccionPeriodos
              titulo="Vencidas"
              tone="clay"
              periodos={data.vencidas}
              vacio="No tiene periodos vencidos."
              onDeclarar={(p) => {
                const r = rutaDeclaracion(p.impuestoCodigo);
                if (!r) {
                  messageApi.warning(`Aún no hay flujo de declaración para ${p.impuestoCodigo}`);
                  return;
                }
                navigate(`${r.path}?periodoObligacionId=${p.periodoObligacionId}`);
              }}
            />

            <SeccionPeriodos
              titulo="Próximas a vencer"
              tone="amber"
              periodos={data.proximas}
              vacio="Sin periodos por vencer en el corto plazo."
              onDeclarar={(p) => {
                const r = rutaDeclaracion(p.impuestoCodigo);
                if (!r) {
                  messageApi.warning(`Aún no hay flujo de declaración para ${p.impuestoCodigo}`);
                  return;
                }
                navigate(`${r.path}?periodoObligacionId=${p.periodoObligacionId}`);
              }}
            />

            <SeccionPeriodos
              titulo="Al día"
              tone="forest"
              periodos={data.alDia}
              vacio="Aún no hay periodos completados."
              hideCta
            />
          </>
        )}
      </div>
    </>
  );
}

interface SeccionProps {
  titulo: string;
  tone: "clay" | "amber" | "forest";
  periodos: MisPeriodoItem[];
  vacio: string;
  hideCta?: boolean;
  onDeclarar?: (p: MisPeriodoItem) => void;
}

function SeccionPeriodos({ titulo, tone, periodos, vacio, hideCta, onDeclarar }: SeccionProps) {
  const dot = { clay: COLORS.clay, amber: COLORS.amber, forest: COLORS.forest }[tone];
  return (
    <div style={{ marginBottom: 26 }}>
      <Space align="center" style={{ marginBottom: 14 }}>
        <span
          style={{
            display: "inline-block",
            width: 10,
            height: 10,
            borderRadius: 999,
            background: dot,
          }}
        />
        <Title level={4} style={{ margin: 0, color: COLORS.ink }}>
          {titulo}
        </Title>
        <Text style={{ color: COLORS.textSecondary }}>· {periodos.length} periodos</Text>
      </Space>
      {periodos.length === 0 ? (
        <Card style={{ borderStyle: "dashed" }}>
          <Empty description={vacio} image={Empty.PRESENTED_IMAGE_SIMPLE} />
        </Card>
      ) : (
        <Row gutter={[16, 16]}>
          {periodos.map((p) => (
            <Col xs={24} md={12} lg={8} key={p.periodoObligacionId}>
              <Card style={{ borderRadius: 16 }} styles={{ body: { padding: 20 } }}>
                <Space align="start" style={{ width: "100%", justifyContent: "space-between" }}>
                  <div style={{ flex: 1 }}>
                    <Space size={8} style={{ marginBottom: 4 }}>
                      <Tag color="blue">{p.impuestoCodigo}</Tag>
                      <Tag>{p.formulario}</Tag>
                    </Space>
                    <div style={{ fontSize: 15, fontWeight: 600, color: COLORS.ink }}>
                      {p.impuestoNombre}
                    </div>
                    <div style={{ color: COLORS.textSecondary, fontSize: 13, marginTop: 4 }}>
                      Periodo {String(p.numeroPeriodo).padStart(2, "0")}/{p.anio}
                    </div>
                  </div>
                  <div
                    style={{
                      width: 44,
                      height: 44,
                      borderRadius: 12,
                      background: COLORS.mint,
                      color: COLORS.forest,
                      display: "grid",
                      placeItems: "center",
                      flex: "0 0 auto",
                    }}
                  >
                    <FileTextOutlined />
                  </div>
                </Space>
                <div style={{ marginTop: 14, display: "flex", justifyContent: "space-between", alignItems: "baseline" }}>
                  <div>
                    <div style={{ fontSize: 11, color: COLORS.textSecondary, textTransform: "uppercase", letterSpacing: 0.5 }}>
                      Vence
                    </div>
                    <div style={{ fontWeight: 600 }}>
                      {dayjs(p.fechaVencimiento).format("DD/MM/YYYY")}
                    </div>
                  </div>
                  <Tag
                    color={p.diasParaVencer < 0 ? "red" : p.diasParaVencer <= 7 ? "orange" : "green"}
                  >
                    {p.diasParaVencer < 0
                      ? `${Math.abs(p.diasParaVencer)} días atrasado`
                      : p.diasParaVencer === 0
                        ? "Vence hoy"
                        : `${p.diasParaVencer} días restantes`}
                  </Tag>
                </div>
                {!hideCta && (
                  <Button
                    type="primary"
                    block
                    style={{ marginTop: 16 }}
                    icon={<ArrowRightOutlined />}
                    iconPosition="end"
                    onClick={() => onDeclarar?.(p)}
                  >
                    Declarar {p.impuestoCodigo}
                  </Button>
                )}
              </Card>
            </Col>
          ))}
        </Row>
      )}
    </div>
  );
}
