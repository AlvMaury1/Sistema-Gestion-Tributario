import { Button, Card, Col, Empty, Row, Select, Space, Table, Tag, message } from "antd";
import { DollarOutlined, EyeOutlined, WalletOutlined, ClockCircleOutlined, WarningOutlined } from "@ant-design/icons";
import { useEffect, useMemo, useState } from "react";
import { useNavigate } from "react-router-dom";
import dayjs from "dayjs";
import { PageHeader } from "../../components/PageHeader";
import { MetricCard } from "../../components/MetricCard";
import { api } from "../../providers/dataProvider";
import { extractErrorMessage } from "../../providers/httpClient";
import type {
  BoletaResponse,
  BoletaSummary,
  EstadoBoleta,
  PageResponse,
} from "../../types/api";
import { PagoModal } from "./PagoModal";

const estadoColor: Record<EstadoBoleta, string> = {
  PENDIENTE: "gold",
  VENCIDA: "red",
  PAGADA: "green",
  ANULADA: "default",
};

const bs = (v: number) =>
  new Intl.NumberFormat("es-BO", { style: "currency", currency: "BOB" }).format(Number(v));

export function BoletaList() {
  const navigate = useNavigate();
  const [filtroEstado, setFiltroEstado] = useState<EstadoBoleta | undefined>();
  const [pagination, setPagination] = useState({ page: 0, size: 10 });
  const [data, setData] = useState<PageResponse<BoletaSummary> | null>(null);
  const [loading, setLoading] = useState(false);
  const [boletaDetalle, setBoletaDetalle] = useState<BoletaResponse | null>(null);
  const [modalOpen, setModalOpen] = useState(false);
  const [messageApi, contextHolder] = message.useMessage();

  const cargar = async () => {
    setLoading(true);
    try {
      const params: Record<string, any> = {
        page: pagination.page,
        size: pagination.size,
        sort: "fechaVencimiento,asc",
      };
      if (filtroEstado) params.estado = filtroEstado;
      const { data } = await api.get<PageResponse<BoletaSummary>>("/boletas/mis", { params });
      setData(data);
    } catch (err) {
      messageApi.error(extractErrorMessage(err, "No se pudieron cargar las boletas"));
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    cargar();
  }, [pagination.page, pagination.size, filtroEstado]);

  const pendientes = useMemo(
    () => (data?.contenido ?? []).filter((b) => b.estado === "PENDIENTE" || b.estado === "VENCIDA"),
    [data]
  );
  const totalPendiente = useMemo(
    () => pendientes.reduce((acc, b) => acc + Number(b.importeTotal), 0),
    [pendientes]
  );
  const proximo = useMemo(() => {
    const con = pendientes.filter((b) => !!b.fechaVencimiento);
    if (con.length === 0) return null;
    const ord = [...con].sort(
      (a, b) => dayjs(a.fechaVencimiento).valueOf() - dayjs(b.fechaVencimiento).valueOf()
    );
    return ord[0];
  }, [pendientes]);

  const abrirModalPago = async (id: number) => {
    try {
      const { data } = await api.get<BoletaResponse>(`/boletas/${id}`);
      setBoletaDetalle(data);
      setModalOpen(true);
    } catch (err) {
      messageApi.error(extractErrorMessage(err, "No se pudo cargar el detalle de la boleta"));
    }
  };

  return (
    <>
      {contextHolder}
      <PageHeader
        eyebrow="Portal del contribuyente"
        title="Mis boletas y pagos"
        subtitle="Consulta la deuda actualizada, imprime la boleta y realiza tus pagos en línea."
      />
      <div className="tributario-page-content">
        <Row gutter={[16, 16]} style={{ marginBottom: 16 }}>
          <Col xs={24} md={8}>
            <MetricCard
              tone="clay"
              icon={<WalletOutlined />}
              eyebrow="Pendiente"
              title="Deuda total"
              value={bs(totalPendiente)}
              hint={`${pendientes.length} boletas por pagar`}
            />
          </Col>
          <Col xs={24} md={8}>
            <MetricCard
              tone="amber"
              icon={<WarningOutlined />}
              eyebrow="Vencidas"
              title="Boletas con mora"
              value={pendientes.filter((b) => b.estado === "VENCIDA").length}
              hint="Con intereses y multa"
            />
          </Col>
          <Col xs={24} md={8}>
            <MetricCard
              tone="forest"
              icon={<ClockCircleOutlined />}
              eyebrow="Próximo vencimiento"
              title={proximo ? proximo.numeroBoleta : "Sin pendientes"}
              value={
                proximo ? dayjs(proximo.fechaVencimiento).format("DD/MM/YYYY") : "—"
              }
              hint={proximo ? `${proximo.impuestoCodigo} · ${String(proximo.numeroPeriodo).padStart(2, "0")}/${proximo.anio}` : ""}
            />
          </Col>
        </Row>

        <Card style={{ marginBottom: 16 }}>
          <Space wrap size={12}>
            <Select
              placeholder="Filtrar por estado"
              style={{ width: 220 }}
              allowClear
              value={filtroEstado}
              onChange={(v) => {
                setFiltroEstado(v);
                setPagination({ ...pagination, page: 0 });
              }}
              options={[
                { label: "Pendiente", value: "PENDIENTE" },
                { label: "Vencida", value: "VENCIDA" },
                { label: "Pagada", value: "PAGADA" },
                { label: "Anulada", value: "ANULADA" },
              ]}
            />
          </Space>
        </Card>

        <Card>
          <Table<BoletaSummary>
            rowKey="id"
            loading={loading}
            dataSource={data?.contenido ?? []}
            locale={{
              emptyText: <Empty description="Aún no tiene boletas emitidas" />,
            }}
            pagination={{
              current: pagination.page + 1,
              pageSize: pagination.size,
              total: data?.totalElementos ?? 0,
              showSizeChanger: true,
              showTotal: (t) => `${t} boletas`,
              onChange: (p, s) => setPagination({ page: p - 1, size: s }),
            }}
            columns={[
              {
                title: "N° boleta",
                dataIndex: "numeroBoleta",
                width: 160,
                render: (v: string) => <strong>{v}</strong>,
              },
              {
                title: "Impuesto",
                width: 160,
                render: (_, r) => (
                  <span>
                    <Tag color="blue">{r.impuestoCodigo}</Tag>
                    {String(r.numeroPeriodo).padStart(2, "0")}/{r.anio}
                  </span>
                ),
              },
              {
                title: "Vencimiento",
                dataIndex: "fechaVencimiento",
                width: 130,
                render: (v: string) => dayjs(v).format("DD/MM/YYYY"),
              },
              {
                title: "Total",
                dataIndex: "importeTotal",
                width: 150,
                align: "right",
                render: (v: number) => <strong>{bs(v)}</strong>,
              },
              {
                title: "Estado",
                dataIndex: "estado",
                width: 120,
                render: (v: EstadoBoleta) => <Tag color={estadoColor[v]}>{v}</Tag>,
              },
              {
                title: "Acciones",
                width: 220,
                render: (_, row) => (
                  <Space>
                    <Button
                      type="link"
                      icon={<EyeOutlined />}
                      onClick={() => navigate(`/mis-boletas/${row.id}`)}
                    >
                      Ver
                    </Button>
                    {(row.estado === "PENDIENTE" || row.estado === "VENCIDA") && (
                      <Button
                        type="primary"
                        size="small"
                        icon={<DollarOutlined />}
                        onClick={() => abrirModalPago(row.id)}
                      >
                        Pagar
                      </Button>
                    )}
                  </Space>
                ),
              },
            ]}
          />
        </Card>
      </div>

      <PagoModal
        open={modalOpen}
        boleta={boletaDetalle}
        onClose={() => setModalOpen(false)}
        onDone={() => {
          setModalOpen(false);
          setBoletaDetalle(null);
          cargar();
        }}
      />
    </>
  );
}
