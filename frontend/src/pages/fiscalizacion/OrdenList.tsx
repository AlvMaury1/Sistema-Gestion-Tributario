import { Button, Card, Empty, Select, Space, Table, Tag, message } from "antd";
import { EyeOutlined, PlusOutlined } from "@ant-design/icons";
import { useEffect, useState } from "react";
import { useNavigate } from "react-router-dom";
import dayjs from "dayjs";
import { PageHeader } from "../../components/PageHeader";
import { api } from "../../providers/dataProvider";
import { extractErrorMessage } from "../../providers/httpClient";
import type { EstadoOrdenVerificacion, OrdenResponse, PageResponse } from "../../types/api";
import { useIdentity } from "../../hooks/useIdentity";
import { OrdenEmitirModal } from "./OrdenEmitirModal";

const estadoColor: Record<EstadoOrdenVerificacion, string> = {
  EMITIDA: "blue",
  EN_REVISION: "gold",
  CERRADA_CONFORME: "green",
  CERRADA_CON_DEUDA: "red",
};

const bs = (v: number | null) =>
  v === null || v === undefined
    ? "—"
    : new Intl.NumberFormat("es-BO", { style: "currency", currency: "BOB" }).format(Number(v));

export function OrdenList() {
  const navigate = useNavigate();
  const { esAdmin, esFiscalizador } = useIdentity();
  const [estado, setEstado] = useState<EstadoOrdenVerificacion | undefined>();
  const [pagination, setPagination] = useState({ page: 0, size: 10 });
  const [data, setData] = useState<PageResponse<OrdenResponse> | null>(null);
  const [loading, setLoading] = useState(false);
  const [ordenOpen, setOrdenOpen] = useState(false);
  const [messageApi, contextHolder] = message.useMessage();

  const cargar = async () => {
    setLoading(true);
    try {
      const params: Record<string, any> = {
        page: pagination.page,
        size: pagination.size,
        sort: "fechaEmision,desc",
      };
      if (estado) params.estado = estado;
      const url = esFiscalizador ? "/fiscalizacion/ordenes/mis" : "/fiscalizacion/ordenes";
      const { data } = await api.get<PageResponse<OrdenResponse>>(url, { params });
      setData(data);
    } catch (err) {
      messageApi.error(extractErrorMessage(err, "No se pudieron cargar las órdenes"));
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    cargar();
  }, [pagination.page, pagination.size, estado]);

  return (
    <>
      {contextHolder}
      <PageHeader
        eyebrow="Fiscalización"
        title="Órdenes de verificación"
        subtitle={
          esFiscalizador
            ? "Órdenes asignadas a tu mesa de trabajo."
            : "Historial completo de órdenes emitidas."
        }
        extra={
          esAdmin && (
            <Button type="primary" icon={<PlusOutlined />} onClick={() => setOrdenOpen(true)}>
              Nueva orden
            </Button>
          )
        }
      />
      <div className="tributario-page-content">
        <Card style={{ marginBottom: 16 }}>
          <Space wrap size={12}>
            <Select
              placeholder="Estado"
              style={{ width: 220 }}
              allowClear
              value={estado}
              onChange={setEstado}
              options={[
                { value: "EMITIDA", label: "Emitida" },
                { value: "EN_REVISION", label: "En revisión" },
                { value: "CERRADA_CONFORME", label: "Cerrada · Conforme" },
                { value: "CERRADA_CON_DEUDA", label: "Cerrada · Con deuda" },
              ]}
            />
          </Space>
        </Card>

        <Card>
          <Table<OrdenResponse>
            rowKey="id"
            loading={loading}
            dataSource={data?.contenido ?? []}
            locale={{ emptyText: <Empty description="Sin órdenes registradas" /> }}
            pagination={{
              current: pagination.page + 1,
              pageSize: pagination.size,
              total: data?.totalElementos ?? 0,
              showSizeChanger: true,
              showTotal: (t) => `${t} órdenes`,
              onChange: (p, s) => setPagination({ page: p - 1, size: s }),
            }}
            columns={[
              {
                title: "N° OV",
                dataIndex: "numero",
                width: 160,
                render: (v: string) => <strong>{v}</strong>,
              },
              {
                title: "Contribuyente",
                width: 240,
                render: (_, r) => (
                  <div>
                    <div style={{ fontWeight: 600 }}>{r.contribuyenteDenominacion}</div>
                    <div style={{ fontSize: 12, color: "#687774" }}>NIT {r.contribuyenteNit}</div>
                  </div>
                ),
              },
              {
                title: "Alcance",
                width: 200,
                render: (_, r) => (
                  <span>
                    <Tag color="blue">{r.alcanceImpuestoCodigo}</Tag>
                    {r.alcanceAnio} · P{r.alcancePeriodoDesde}–P{r.alcancePeriodoHasta}
                  </span>
                ),
              },
              {
                title: "Fiscalizador",
                dataIndex: "fiscalizadorUsername",
                width: 160,
                render: (v: string) => `@${v}`,
              },
              {
                title: "Estado",
                dataIndex: "estado",
                width: 170,
                render: (v: EstadoOrdenVerificacion) => <Tag color={estadoColor[v]}>{v}</Tag>,
              },
              {
                title: "Emisión",
                dataIndex: "fechaEmision",
                width: 130,
                render: (v: string) => dayjs(v).format("DD/MM/YYYY"),
              },
              {
                title: "Cierre",
                dataIndex: "fechaCierre",
                width: 130,
                render: (v: string | null) => (v ? dayjs(v).format("DD/MM/YYYY") : "—"),
              },
              {
                title: "Determinado",
                dataIndex: "montoDeterminado",
                width: 150,
                align: "right",
                render: (v: number | null) => bs(v),
              },
              {
                title: "",
                width: 90,
                render: (_, row) => (
                  <Button
                    type="link"
                    icon={<EyeOutlined />}
                    onClick={() => navigate(`/fiscalizacion/ordenes/${row.id}`)}
                  >
                    Ver
                  </Button>
                ),
              },
            ]}
          />
        </Card>
      </div>

      <OrdenEmitirModal
        open={ordenOpen}
        onClose={() => setOrdenOpen(false)}
        onDone={() => {
          setOrdenOpen(false);
          cargar();
        }}
      />
    </>
  );
}
