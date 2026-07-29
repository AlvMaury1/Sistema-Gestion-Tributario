import { Button, Card, Empty, Input, Select, Space, Table, Tag } from "antd";
import { EyeOutlined, SearchOutlined } from "@ant-design/icons";
import { useEffect, useState } from "react";
import { useNavigate } from "react-router-dom";
import dayjs from "dayjs";
import { PageHeader } from "../../components/PageHeader";
import { api } from "../../providers/dataProvider";
import type { EstadoSolicitud, PageResponse, SolicitudSummary } from "../../types/api";

const estadoColor: Record<EstadoSolicitud, string> = {
  PENDIENTE: "gold",
  OBSERVADA: "orange",
  APROBADA: "green",
  RECHAZADA: "red",
};

export function SolicitudList() {
  const navigate = useNavigate();
  const [filtros, setFiltros] = useState<{ estado?: EstadoSolicitud; nit?: string }>({});
  const [pagination, setPagination] = useState({ page: 0, size: 10 });
  const [data, setData] = useState<PageResponse<SolicitudSummary> | null>(null);
  const [loading, setLoading] = useState(false);

  const cargar = async () => {
    setLoading(true);
    try {
      const params: Record<string, any> = {
        page: pagination.page,
        size: pagination.size,
        sort: "fechaEnvio,desc",
      };
      if (filtros.estado) params.estado = filtros.estado;
      if (filtros.nit) params.nit = filtros.nit;
      const { data } = await api.get<PageResponse<SolicitudSummary>>("/solicitudes", { params });
      setData(data);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    cargar();
  }, [pagination.page, pagination.size]);

  return (
    <>
      <PageHeader
        eyebrow="Bandeja"
        title="Solicitudes de inscripción"
        subtitle="Revisión y aprobación de nuevos contribuyentes"
      />
      <div className="tributario-page-content">
        <Card style={{ marginBottom: 16 }}>
          <Space wrap size={12}>
            <Input
              placeholder="Buscar por NIT"
              prefix={<SearchOutlined />}
              style={{ width: 200 }}
              allowClear
              value={filtros.nit}
              onChange={(e) => setFiltros({ ...filtros, nit: e.target.value })}
              onPressEnter={cargar}
            />
            <Select
              placeholder="Estado"
              style={{ width: 200 }}
              allowClear
              options={[
                { label: "Pendiente", value: "PENDIENTE" },
                { label: "Observada", value: "OBSERVADA" },
                { label: "Aprobada", value: "APROBADA" },
                { label: "Rechazada", value: "RECHAZADA" },
              ]}
              value={filtros.estado}
              onChange={(v) => setFiltros({ ...filtros, estado: v })}
            />
            <Button type="primary" ghost onClick={cargar}>
              Aplicar filtros
            </Button>
            <Button
              onClick={() => {
                setFiltros({});
                setPagination({ page: 0, size: 10 });
              }}
            >
              Limpiar
            </Button>
          </Space>
        </Card>

        <Card>
          <Table<SolicitudSummary>
            rowKey="id"
            loading={loading}
            dataSource={data?.contenido ?? []}
            locale={{
              emptyText: (
                <Empty image={Empty.PRESENTED_IMAGE_SIMPLE} description="No hay solicitudes que mostrar" />
              ),
            }}
            pagination={{
              current: pagination.page + 1,
              pageSize: pagination.size,
              total: data?.totalElementos ?? 0,
              showSizeChanger: true,
              showTotal: (total) => `${total} solicitudes en total`,
              onChange: (p, s) => setPagination({ page: p - 1, size: s }),
            }}
            columns={[
              {
                title: "N° trámite",
                dataIndex: "numeroTramite",
                width: 170,
                render: (v: string) => <strong>{v}</strong>,
              },
              {
                title: "NIT asignado",
                dataIndex: "nitSolicitado",
                width: 140,
                render: (v: string | null) => v ?? <span style={{ color: "#999" }}>—</span>,
              },
              { title: "Denominación", dataIndex: "denominacion" },
              {
                title: "Documento",
                width: 160,
                render: (_, row) =>
                  row.tipoDocumento && row.numeroDocumento ? (
                    <span>
                      <Tag>{row.tipoDocumento}</Tag>
                      {row.numeroDocumento}
                    </span>
                  ) : (
                    <span style={{ color: "#999" }}>—</span>
                  ),
              },
              {
                title: "Régimen",
                dataIndex: "regimenCodigo",
                width: 150,
                render: (v: string | null) => (v ? <Tag>{v}</Tag> : <span style={{ color: "#999" }}>—</span>),
              },
              {
                title: "Estado",
                dataIndex: "estado",
                width: 130,
                render: (v: EstadoSolicitud) => <Tag color={estadoColor[v]}>{v}</Tag>,
              },
              {
                title: "Fecha envío",
                dataIndex: "fechaEnvio",
                width: 160,
                render: (v: string) => dayjs(v).format("DD/MM/YYYY HH:mm"),
              },
              {
                title: "Acciones",
                width: 100,
                render: (_, row) => (
                  <Button
                    type="link"
                    icon={<EyeOutlined />}
                    onClick={() => navigate(`/solicitudes/${row.id}`)}
                  >
                    Ver
                  </Button>
                ),
              },
            ]}
          />
        </Card>
      </div>
    </>
  );
}
