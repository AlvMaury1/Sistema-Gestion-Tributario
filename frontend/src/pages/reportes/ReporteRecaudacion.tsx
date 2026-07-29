import { Button, Card, Col, Empty, InputNumber, Row, Select, Space, Table, Tag, message } from "antd";
import { DownloadOutlined, LineChartOutlined, RiseOutlined, StarOutlined, WarningOutlined } from "@ant-design/icons";
import { useEffect, useMemo, useState } from "react";
import { useCustom } from "@refinedev/core";
import { useNavigate } from "react-router-dom";
import { PageHeader } from "../../components/PageHeader";
import { MetricCard } from "../../components/MetricCard";
import { api } from "../../providers/dataProvider";
import { extractErrorMessage, httpClient } from "../../providers/httpClient";
import { COLORS } from "../../theme";
import type { Impuesto, RecaudacionFilaResponse } from "../../types/api";

const bs = (v: number | null | undefined) =>
  v === null || v === undefined
    ? "—"
    : new Intl.NumberFormat("es-BO", { style: "currency", currency: "BOB" }).format(Number(v));

export function ReporteRecaudacion() {
  const navigate = useNavigate();
  const now = new Date();
  const [filtros, setFiltros] = useState({
    fromYear: now.getFullYear(),
    fromPeriod: 1,
    toYear: now.getFullYear(),
    toPeriod: now.getMonth() + 1,
    taxCode: undefined as string | undefined,
  });
  const [data, setData] = useState<RecaudacionFilaResponse[]>([]);
  const [loading, setLoading] = useState(false);
  const [messageApi, contextHolder] = message.useMessage();

  const { data: impuestosData } = useCustom<Impuesto[]>({ url: "/impuestos", method: "get" });
  const impuestos = impuestosData?.data ?? [];

  const cargar = async () => {
    setLoading(true);
    try {
      const { data } = await api.get<RecaudacionFilaResponse[]>("/reportes/recaudacion", {
        params: filtros,
      });
      setData(data);
    } catch (err) {
      messageApi.error(extractErrorMessage(err, "No se pudo generar el reporte"));
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    cargar();
  }, []);

  const descargar = async () => {
    try {
      const res = await httpClient.get("/reportes/recaudacion/export", {
        params: filtros,
        responseType: "blob",
      });
      const url = URL.createObjectURL(res.data);
      const link = document.createElement("a");
      link.href = url;
      link.download = "recaudacion.pdf";
      link.click();
      URL.revokeObjectURL(url);
    } catch (err) {
      messageApi.error(extractErrorMessage(err, "No se pudo descargar el PDF"));
    }
  };

  const totales = useMemo(() => {
    const total = data.reduce((acc, r) => acc + Number(r.recaudado), 0);
    const anterior = data.reduce((acc, r) => acc + Number(r.periodoAnterior ?? 0), 0);
    const variacion = anterior === 0 ? null : ((total - anterior) / anterior) * 100;

    const porImpuesto = new Map<string, number>();
    data.forEach((r) => {
      porImpuesto.set(r.impuestoCodigo, (porImpuesto.get(r.impuestoCodigo) ?? 0) + Number(r.recaudado));
    });
    let mejorImpuesto = "—";
    let maxImpuesto = 0;
    porImpuesto.forEach((v, k) => {
      if (v > maxImpuesto) {
        maxImpuesto = v;
        mejorImpuesto = k;
      }
    });

    const porPeriodo = new Map<string, number>();
    data.forEach((r) => {
      const key = `${String(r.numeroPeriodo).padStart(2, "0")}/${r.anio}`;
      porPeriodo.set(key, (porPeriodo.get(key) ?? 0) + Number(r.recaudado));
    });
    let mejorPeriodo = "—";
    let maxPeriodo = 0;
    porPeriodo.forEach((v, k) => {
      if (v > maxPeriodo) {
        maxPeriodo = v;
        mejorPeriodo = k;
      }
    });

    return { total, variacion, mejorImpuesto, mejorPeriodo, porPeriodo };
  }, [data]);

  const barrasData = Array.from(totales.porPeriodo.entries()).sort();
  const maxBarra = Math.max(...barrasData.map(([, v]) => v), 1);

  return (
    <>
      {contextHolder}
      <PageHeader
        eyebrow="Reportes"
        title="Recaudación tributaria"
        subtitle="Consolidado de pagos aplicados por gestión y periodo."
        extra={
          <Space>
            <Button icon={<WarningOutlined />} onClick={() => navigate("/reportes/morosidad")}>
              Ver morosidad
            </Button>
            <Button type="primary" icon={<DownloadOutlined />} onClick={descargar}>
              Descargar PDF
            </Button>
          </Space>
        }
      />
      <div className="tributario-page-content">
        <Card style={{ marginBottom: 16 }}>
          <Space wrap size={12}>
            <InputNumber
              placeholder="Año desde"
              min={2000}
              max={2100}
              value={filtros.fromYear}
              onChange={(v) => setFiltros({ ...filtros, fromYear: v ?? filtros.fromYear })}
            />
            <InputNumber
              placeholder="Periodo desde"
              min={1}
              max={12}
              value={filtros.fromPeriod}
              onChange={(v) => setFiltros({ ...filtros, fromPeriod: v ?? filtros.fromPeriod })}
            />
            <InputNumber
              placeholder="Año hasta"
              min={2000}
              max={2100}
              value={filtros.toYear}
              onChange={(v) => setFiltros({ ...filtros, toYear: v ?? filtros.toYear })}
            />
            <InputNumber
              placeholder="Periodo hasta"
              min={1}
              max={12}
              value={filtros.toPeriod}
              onChange={(v) => setFiltros({ ...filtros, toPeriod: v ?? filtros.toPeriod })}
            />
            <Select
              placeholder="Impuesto (todos)"
              style={{ width: 200 }}
              allowClear
              value={filtros.taxCode}
              onChange={(v) => setFiltros({ ...filtros, taxCode: v })}
              options={impuestos.map((i) => ({ value: i.codigo, label: i.codigo }))}
            />
            <Button type="primary" onClick={cargar} loading={loading}>
              Generar
            </Button>
          </Space>
        </Card>

        <Row gutter={[16, 16]} style={{ marginBottom: 16 }}>
          <Col xs={24} sm={12} lg={6}>
            <MetricCard
              tone="forest"
              icon={<LineChartOutlined />}
              eyebrow="Total"
              title="Recaudado"
              value={bs(totales.total)}
            />
          </Col>
          <Col xs={24} sm={12} lg={6}>
            <MetricCard
              tone={totales.variacion !== null && totales.variacion >= 0 ? "forest" : "clay"}
              icon={<RiseOutlined />}
              eyebrow="Variación"
              title="Vs. periodo anterior"
              value={totales.variacion === null ? "—" : `${totales.variacion.toFixed(1)}%`}
            />
          </Col>
          <Col xs={24} sm={12} lg={6}>
            <MetricCard
              tone="amber"
              icon={<StarOutlined />}
              eyebrow="Impuesto líder"
              title="Mejor impuesto"
              value={totales.mejorImpuesto}
            />
          </Col>
          <Col xs={24} sm={12} lg={6}>
            <MetricCard
              tone="ink"
              icon={<StarOutlined />}
              eyebrow="Periodo líder"
              title="Mejor periodo"
              value={totales.mejorPeriodo}
            />
          </Col>
        </Row>

        <Row gutter={16}>
          <Col xs={24} lg={10}>
            <Card title="Distribución por periodo" style={{ marginBottom: 16 }}>
              {barrasData.length === 0 ? (
                <Empty description="Sin datos" />
              ) : (
                <div style={{ display: "grid", gap: 10 }}>
                  {barrasData.map(([label, v]) => (
                    <div key={label} style={{ display: "grid", gap: 4 }}>
                      <div
                        style={{
                          display: "flex",
                          justifyContent: "space-between",
                          fontSize: 12,
                          color: COLORS.textSecondary,
                        }}
                      >
                        <span>{label}</span>
                        <strong style={{ color: COLORS.ink }}>{bs(v)}</strong>
                      </div>
                      <div
                        style={{
                          height: 10,
                          background: COLORS.paperDeep,
                          borderRadius: 999,
                          overflow: "hidden",
                        }}
                      >
                        <div
                          style={{
                            height: "100%",
                            width: `${(v / maxBarra) * 100}%`,
                            background: COLORS.forest,
                            borderRadius: 999,
                          }}
                        />
                      </div>
                    </div>
                  ))}
                </div>
              )}
            </Card>
          </Col>

          <Col xs={24} lg={14}>
            <Card title="Detalle por periodo e impuesto">
              <Table<RecaudacionFilaResponse>
                rowKey={(r) => `${r.anio}-${r.numeroPeriodo}-${r.impuestoCodigo}`}
                dataSource={data}
                loading={loading}
                locale={{ emptyText: <Empty description="Sin registros para los filtros aplicados" /> }}
                pagination={{ pageSize: 12 }}
                columns={[
                  {
                    title: "Periodo",
                    width: 110,
                    render: (_, r) => `${String(r.numeroPeriodo).padStart(2, "0")}/${r.anio}`,
                  },
                  {
                    title: "Impuesto",
                    dataIndex: "impuestoCodigo",
                    width: 100,
                    render: (v: string) => <Tag color="blue">{v}</Tag>,
                  },
                  {
                    title: "Recaudado",
                    dataIndex: "recaudado",
                    align: "right",
                    render: (v: number) => <strong>{bs(v)}</strong>,
                  },
                  {
                    title: "Periodo anterior",
                    dataIndex: "periodoAnterior",
                    align: "right",
                    render: (v: number | null) => bs(v),
                  },
                  {
                    title: "Δ %",
                    dataIndex: "variacionPorcentual",
                    width: 100,
                    align: "right",
                    render: (v: number | null) =>
                      v === null ? (
                        "—"
                      ) : (
                        <Tag color={v >= 0 ? "green" : "red"}>{v.toFixed(1)}%</Tag>
                      ),
                  },
                ]}
              />
            </Card>
          </Col>
        </Row>
      </div>
    </>
  );
}
