import { Button, Card, Col, DatePicker, Empty, Row, Select, Space, Table, Tag, message } from "antd";
import { DownloadOutlined, LineChartOutlined, UserOutlined, WalletOutlined, WarningOutlined } from "@ant-design/icons";
import { useEffect, useMemo, useState } from "react";
import { useCustom } from "@refinedev/core";
import { useNavigate } from "react-router-dom";
import dayjs, { Dayjs } from "dayjs";
import { PageHeader } from "../../components/PageHeader";
import { MetricCard } from "../../components/MetricCard";
import { api } from "../../providers/dataProvider";
import { extractErrorMessage, httpClient } from "../../providers/httpClient";
import type { CatalogoItem, Impuesto, MorosidadFilaResponse } from "../../types/api";

const bs = (v: number | null | undefined) =>
  v === null || v === undefined
    ? "—"
    : new Intl.NumberFormat("es-BO", { style: "currency", currency: "BOB" }).format(Number(v));

export function ReporteMorosidad() {
  const navigate = useNavigate();
  const [fecha, setFecha] = useState<Dayjs>(dayjs());
  const [taxCode, setTaxCode] = useState<string | undefined>();
  const [categoria, setCategoria] = useState<string | undefined>();
  const [data, setData] = useState<MorosidadFilaResponse[]>([]);
  const [loading, setLoading] = useState(false);
  const [messageApi, contextHolder] = message.useMessage();

  const { data: impuestosData } = useCustom<Impuesto[]>({ url: "/impuestos", method: "get" });
  const { data: categoriasData } = useCustom<CatalogoItem[]>({
    url: "/catalogos/categorias",
    method: "get",
  });
  const impuestos = impuestosData?.data ?? [];
  const categorias = categoriasData?.data ?? [];

  const params = () => {
    const p: Record<string, any> = { calculationDate: fecha.format("YYYY-MM-DD") };
    if (taxCode) p.taxCode = taxCode;
    if (categoria) p.categoria = categoria;
    return p;
  };

  const cargar = async () => {
    setLoading(true);
    try {
      const { data } = await api.get<MorosidadFilaResponse[]>("/reportes/morosidad", { params: params() });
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
      const res = await httpClient.get("/reportes/morosidad/export", {
        params: params(),
        responseType: "blob",
      });
      const url = URL.createObjectURL(res.data);
      const link = document.createElement("a");
      link.href = url;
      link.download = "morosidad.xlsx";
      link.click();
      URL.revokeObjectURL(url);
    } catch (err) {
      messageApi.error(extractErrorMessage(err, "No se pudo descargar el Excel"));
    }
  };

  const totales = useMemo(() => {
    const deuda = data.reduce((acc, r) => acc + Number(r.totalActualizado), 0);
    const contribuyentes = new Set(data.map((r) => r.contribuyenteId)).size;
    const porContribuyente = new Map<number, { nombre: string; deuda: number }>();
    data.forEach((r) => {
      const prev = porContribuyente.get(r.contribuyenteId);
      porContribuyente.set(r.contribuyenteId, {
        nombre: r.contribuyenteDenominacion,
        deuda: (prev?.deuda ?? 0) + Number(r.totalActualizado),
      });
    });
    let mayor = { nombre: "—", deuda: 0 };
    porContribuyente.forEach((v) => {
      if (v.deuda > mayor.deuda) mayor = v;
    });
    return { deuda, contribuyentes, mayor };
  }, [data]);

  return (
    <>
      {contextHolder}
      <PageHeader
        eyebrow="Reportes"
        title="Morosidad tributaria"
        subtitle="Boletas pendientes con deuda actualizada por UFV, intereses y multa."
        extra={
          <Space>
            <Button icon={<LineChartOutlined />} onClick={() => navigate("/reportes/recaudacion")}>
              Ver recaudación
            </Button>
            <Button type="primary" icon={<DownloadOutlined />} onClick={descargar}>
              Descargar Excel
            </Button>
          </Space>
        }
      />
      <div className="tributario-page-content">
        <Card style={{ marginBottom: 16 }}>
          <Space wrap size={12}>
            <DatePicker
              value={fecha}
              onChange={(v) => v && setFecha(v)}
              format="DD/MM/YYYY"
              allowClear={false}
            />
            <Select
              placeholder="Impuesto (todos)"
              style={{ width: 200 }}
              allowClear
              value={taxCode}
              onChange={setTaxCode}
              options={impuestos.map((i) => ({ value: i.codigo, label: i.codigo }))}
            />
            <Select
              placeholder="Categoría (todas)"
              style={{ width: 220 }}
              allowClear
              value={categoria}
              onChange={setCategoria}
              options={categorias.map((c) => ({ value: c.codigo, label: c.nombre }))}
            />
            <Button type="primary" onClick={cargar} loading={loading}>
              Generar
            </Button>
          </Space>
        </Card>

        <Row gutter={[16, 16]} style={{ marginBottom: 16 }}>
          <Col xs={24} sm={12} lg={8}>
            <MetricCard
              tone="clay"
              icon={<WalletOutlined />}
              eyebrow="Deuda"
              title="Total actualizado"
              value={bs(totales.deuda)}
              hint={`Al ${fecha.format("DD/MM/YYYY")}`}
            />
          </Col>
          <Col xs={24} sm={12} lg={8}>
            <MetricCard
              tone="amber"
              icon={<UserOutlined />}
              eyebrow="Contribuyentes"
              title="Con mora"
              value={totales.contribuyentes}
              hint="Diferentes NIT"
            />
          </Col>
          <Col xs={24} sm={12} lg={8}>
            <MetricCard
              tone="ink"
              icon={<WarningOutlined />}
              eyebrow="Mayor"
              title={totales.mayor.nombre}
              value={bs(totales.mayor.deuda)}
            />
          </Col>
        </Row>

        <Card>
          <Table<MorosidadFilaResponse>
            rowKey="boletaId"
            dataSource={data}
            loading={loading}
            locale={{ emptyText: <Empty description="No hay boletas en mora para los filtros" /> }}
            pagination={{ pageSize: 15, showSizeChanger: true }}
            columns={[
              { title: "N° boleta", dataIndex: "numeroBoleta", width: 140 },
              {
                title: "Contribuyente",
                render: (_, r) => (
                  <div>
                    <div style={{ fontWeight: 600 }}>{r.contribuyenteDenominacion}</div>
                    <div style={{ fontSize: 12, color: "#687774" }}>NIT {r.contribuyenteNit}</div>
                  </div>
                ),
              },
              {
                title: "Impuesto",
                dataIndex: "impuestoCodigo",
                width: 110,
                render: (v: string) => <Tag color="blue">{v}</Tag>,
              },
              {
                title: "Periodo",
                width: 110,
                render: (_, r) => `${String(r.numeroPeriodo).padStart(2, "0")}/${r.anio}`,
              },
              {
                title: "Vencimiento",
                dataIndex: "fechaVencimiento",
                width: 130,
                render: (v: string) => dayjs(v).format("DD/MM/YYYY"),
              },
              {
                title: "Días mora",
                dataIndex: "diasMora",
                width: 100,
                align: "right",
                render: (v: number) => <Tag color="red">{v}</Tag>,
              },
              {
                title: "Total actualizado",
                dataIndex: "totalActualizado",
                width: 160,
                align: "right",
                render: (v: number) => <strong>{bs(v)}</strong>,
              },
            ]}
          />
        </Card>
      </div>
    </>
  );
}
