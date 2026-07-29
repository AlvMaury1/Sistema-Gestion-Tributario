import { Button, Card, Col, Empty, List, Row, Space, Tag, message } from "antd";
import {
  AlertOutlined,
  ArrowRightOutlined,
  DollarOutlined,
  FileSearchOutlined,
  ThunderboltOutlined,
} from "@ant-design/icons";
import { useEffect, useState } from "react";
import { useNavigate } from "react-router-dom";
import dayjs from "dayjs";
import { PageHeader } from "../../components/PageHeader";
import { MetricCard } from "../../components/MetricCard";
import { api } from "../../providers/dataProvider";
import { extractErrorMessage } from "../../providers/httpClient";
import type {
  AlertaResponse,
  OrdenResponse,
  PageResponse,
  SeveridadAlerta,
} from "../../types/api";
import { useIdentity } from "../../hooks/useIdentity";

const severidadColor: Record<SeveridadAlerta, string> = {
  ALTA: "red",
  MEDIA: "orange",
  BAJA: "blue",
};

const bs = (v: number | null | undefined) =>
  v === null || v === undefined
    ? "Bs 0,00"
    : new Intl.NumberFormat("es-BO", { style: "currency", currency: "BOB" }).format(Number(v));

export function FiscalizadorDashboard() {
  const navigate = useNavigate();
  const { esAdmin, identity } = useIdentity();
  const [alertasAbiertas, setAlertasAbiertas] = useState<AlertaResponse[]>([]);
  const [ordenes, setOrdenes] = useState<OrdenResponse[]>([]);
  const [totales, setTotales] = useState({ alertas: 0, ordenesActivas: 0, hallazgos: 0, deuda: 0 });
  const [loading, setLoading] = useState(true);
  const [detectando, setDetectando] = useState(false);
  const [messageApi, contextHolder] = message.useMessage();

  const cargar = async () => {
    setLoading(true);
    try {
      const [alertasAbiertasRes, misOrdenesRes] = await Promise.all([
        api.get<PageResponse<AlertaResponse>>("/fiscalizacion/alertas", {
          params: { estado: "ABIERTA", page: 0, size: 5, sort: "diferencia,desc" },
        }),
        api.get<PageResponse<OrdenResponse>>("/fiscalizacion/ordenes/mis", {
          params: { page: 0, size: 100, sort: "fechaEmision,desc" },
        }),
      ]);
      setAlertasAbiertas(alertasAbiertasRes.data.contenido);
      const misOrdenes = misOrdenesRes.data.contenido;
      setOrdenes(misOrdenes.filter((o) => o.estado === "EMITIDA" || o.estado === "EN_REVISION"));
      const hallazgosTotal = misOrdenes.reduce((acc, o) => acc + o.hallazgos.length, 0);
      const deudaTotal = misOrdenes.reduce((acc, o) => acc + Number(o.montoDeterminado ?? 0), 0);
      setTotales({
        alertas: alertasAbiertasRes.data.totalElementos,
        ordenesActivas: misOrdenes.filter((o) => o.estado === "EMITIDA" || o.estado === "EN_REVISION").length,
        hallazgos: hallazgosTotal,
        deuda: deudaTotal,
      });
    } catch (err) {
      messageApi.error(extractErrorMessage(err, "No se pudo cargar el panel"));
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    cargar();
  }, []);

  const detectar = async () => {
    setDetectando(true);
    try {
      const { data } = await api.post("/fiscalizacion/alertas/detectar");
      messageApi.success(
        `Motor ejecutado · ${data.alertasCreadas} alertas nuevas · ${data.totalEvaluado} periodos evaluados`
      );
      cargar();
    } catch (err) {
      messageApi.error(extractErrorMessage(err, "El motor no pudo ejecutarse"));
    } finally {
      setDetectando(false);
    }
  };

  return (
    <>
      {contextHolder}
      <PageHeader
        eyebrow="Mesa de fiscalización"
        title={`Buen día, ${identity?.name ?? "fiscalizador"}`}
        subtitle="Panel operativo de alertas y órdenes de verificación."
        extra={
          esAdmin && (
            <Button
              type="primary"
              icon={<ThunderboltOutlined />}
              loading={detectando}
              onClick={detectar}
            >
              Ejecutar detección
            </Button>
          )
        }
      />
      <div className="tributario-page-content">
        <Row gutter={[16, 16]} style={{ marginBottom: 16 }}>
          <Col xs={24} sm={12} lg={6}>
            <MetricCard
              tone="amber"
              icon={<AlertOutlined />}
              eyebrow="Alertas"
              title="Abiertas"
              value={totales.alertas}
              hint="Sin revisar"
              onClick={() => navigate("/fiscalizacion/alertas")}
            />
          </Col>
          <Col xs={24} sm={12} lg={6}>
            <MetricCard
              tone="clay"
              icon={<FileSearchOutlined />}
              eyebrow="Órdenes"
              title="En curso"
              value={totales.ordenesActivas}
              hint="Emitidas o en revisión"
              onClick={() => navigate("/fiscalizacion/ordenes")}
            />
          </Col>
          <Col xs={24} sm={12} lg={6}>
            <MetricCard
              tone="forest"
              icon={<FileSearchOutlined />}
              eyebrow="Hallazgos"
              title="Totales"
              value={totales.hallazgos}
              hint="Registrados por ti"
            />
          </Col>
          <Col xs={24} sm={12} lg={6}>
            <MetricCard
              tone="ink"
              icon={<DollarOutlined />}
              eyebrow="Determinado"
              title="Deuda"
              value={bs(totales.deuda)}
              hint="Suma de OV con deuda"
            />
          </Col>
        </Row>

        <Row gutter={[16, 16]}>
          <Col xs={24} lg={12}>
            <Card
              title="Alertas prioritarias"
              extra={
                <Button
                  type="link"
                  icon={<ArrowRightOutlined />}
                  iconPosition="end"
                  onClick={() => navigate("/fiscalizacion/alertas")}
                >
                  Ver todas
                </Button>
              }
              loading={loading}
            >
              {alertasAbiertas.length === 0 ? (
                <Empty description="Sin alertas abiertas" />
              ) : (
                <List
                  dataSource={alertasAbiertas}
                  renderItem={(a) => (
                    <List.Item
                      style={{ cursor: "pointer" }}
                      onClick={() => navigate("/fiscalizacion/alertas")}
                    >
                      <List.Item.Meta
                        title={
                          <Space>
                            <strong>{a.contribuyenteDenominacion}</strong>
                            <Tag color={severidadColor[a.severidad]}>{a.severidad}</Tag>
                          </Space>
                        }
                        description={
                          <Space split="·" size={10}>
                            <span>{a.regla}</span>
                            {a.impuestoCodigo && (
                              <span>
                                {a.impuestoCodigo} · {String(a.numeroPeriodo).padStart(2, "0")}/{a.anio}
                              </span>
                            )}
                            <span>{bs(a.diferencia)}</span>
                          </Space>
                        }
                      />
                    </List.Item>
                  )}
                />
              )}
            </Card>
          </Col>

          <Col xs={24} lg={12}>
            <Card
              title="Mis órdenes en curso"
              extra={
                <Button
                  type="link"
                  icon={<ArrowRightOutlined />}
                  iconPosition="end"
                  onClick={() => navigate("/fiscalizacion/ordenes")}
                >
                  Ver todas
                </Button>
              }
              loading={loading}
            >
              {ordenes.length === 0 ? (
                <Empty description="Sin órdenes asignadas" />
              ) : (
                <List
                  dataSource={ordenes.slice(0, 5)}
                  renderItem={(o) => (
                    <List.Item
                      style={{ cursor: "pointer" }}
                      onClick={() => navigate(`/fiscalizacion/ordenes/${o.id}`)}
                    >
                      <List.Item.Meta
                        title={
                          <Space>
                            <strong>{o.numero}</strong>
                            <Tag color="blue">{o.alcanceImpuestoCodigo}</Tag>
                            <Tag color={o.estado === "EMITIDA" ? "blue" : "gold"}>{o.estado}</Tag>
                          </Space>
                        }
                        description={
                          <Space split="·" size={10}>
                            <span>{o.contribuyenteDenominacion}</span>
                            <span>{o.alcanceAnio}</span>
                            <span>Emitida {dayjs(o.fechaEmision).format("DD/MM/YYYY")}</span>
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
      </div>
    </>
  );
}
