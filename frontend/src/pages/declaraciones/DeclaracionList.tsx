import { Button, Card, Empty, Select, Space, Table, Tag, message } from "antd";
import { EyeOutlined } from "@ant-design/icons";
import { useEffect, useState } from "react";
import { useNavigate } from "react-router-dom";
import dayjs from "dayjs";
import { PageHeader } from "../../components/PageHeader";
import { api } from "../../providers/dataProvider";
import { extractErrorMessage } from "../../providers/httpClient";
import type {
  DeclaracionResumen,
  EstadoDeclaracion,
  PageResponse,
  TipoDeclaracion,
} from "../../types/api";

const estadoColor: Record<EstadoDeclaracion, string> = {
  BORRADOR: "gold",
  PRESENTADA: "green",
  RECTIFICADA: "blue",
  ANULADA: "red",
};

const tipoColor: Record<TipoDeclaracion, string> = {
  IVA_MENSUAL: "cyan",
  IT_MENSUAL: "magenta",
  IUE_ANUAL: "purple",
};

const tipoLabel: Record<TipoDeclaracion, string> = {
  IVA_MENSUAL: "IVA",
  IT_MENSUAL: "IT",
  IUE_ANUAL: "IUE",
};

export function DeclaracionList() {
  const navigate = useNavigate();
  const [filtroTipo, setFiltroTipo] = useState<TipoDeclaracion | undefined>();
  const [pagination, setPagination] = useState({ page: 0, size: 10 });
  const [data, setData] = useState<PageResponse<DeclaracionResumen> | null>(null);
  const [loading, setLoading] = useState(false);
  const [messageApi, contextHolder] = message.useMessage();

  const cargar = async () => {
    setLoading(true);
    try {
      const params: Record<string, any> = {
        page: pagination.page,
        size: pagination.size,
        sort: "id,desc",
      };
      if (filtroTipo) params.tipo = filtroTipo;
      const { data } = await api.get<PageResponse<DeclaracionResumen>>("/declaraciones", { params });
      setData(data);
    } catch (err) {
      messageApi.error(extractErrorMessage(err, "No se pudieron cargar las declaraciones"));
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    cargar();
  }, [pagination.page, pagination.size, filtroTipo]);

  return (
    <>
      {contextHolder}
      <PageHeader
        eyebrow="Declaraciones"
        title="Historial de declaraciones"
        subtitle="Formularios F-200 (IVA), F-400 (IT) y F-500 (IUE)"
      />
      <div className="tributario-page-content">
        <Card style={{ marginBottom: 16 }}>
          <Space wrap size={12}>
            <Select
              placeholder="Tipo de declaración"
              style={{ width: 220 }}
              allowClear
              value={filtroTipo}
              onChange={(v) => setFiltroTipo(v)}
              options={[
                { label: "IVA mensual", value: "IVA_MENSUAL" },
                { label: "IT mensual", value: "IT_MENSUAL" },
                { label: "IUE anual", value: "IUE_ANUAL" },
              ]}
            />
          </Space>
        </Card>

        <Card>
          <Table<DeclaracionResumen>
            rowKey="id"
            loading={loading}
            dataSource={data?.contenido ?? []}
            locale={{
              emptyText: (
                <Empty
                  image={Empty.PRESENTED_IMAGE_SIMPLE}
                  description="Aún no hay declaraciones registradas"
                />
              ),
            }}
            pagination={{
              current: pagination.page + 1,
              pageSize: pagination.size,
              total: data?.totalElementos ?? 0,
              showSizeChanger: true,
              showTotal: (total) => `${total} declaraciones`,
              onChange: (p, s) => setPagination({ page: p - 1, size: s }),
            }}
            columns={[
              {
                title: "N° orden",
                dataIndex: "numeroOrden",
                width: 160,
                render: (v: string | null) => (v ? <strong>{v}</strong> : <Tag>Sin presentar</Tag>),
              },
              {
                title: "Tipo",
                dataIndex: "tipo",
                width: 110,
                render: (v: TipoDeclaracion) => <Tag color={tipoColor[v]}>{tipoLabel[v]}</Tag>,
              },
              { title: "Formulario", dataIndex: "formulario", width: 110 },
              {
                title: "Periodo",
                width: 130,
                render: (_, row) =>
                  row.tipo === "IUE_ANUAL"
                    ? `Gestión ${row.anio}`
                    : `${String(row.numeroPeriodo).padStart(2, "0")}/${row.anio}`,
              },
              {
                title: "Impuesto determinado",
                dataIndex: "impuestoDeterminado",
                width: 180,
                align: "right",
                render: (v: number | null) =>
                  v === null ? "—" : (
                    <strong>
                      Bs {v.toLocaleString("es-BO", { minimumFractionDigits: 2 })}
                    </strong>
                  ),
              },
              {
                title: "Estado",
                dataIndex: "estado",
                width: 130,
                render: (v: EstadoDeclaracion) => <Tag color={estadoColor[v]}>{v}</Tag>,
              },
              {
                title: "Presentación",
                dataIndex: "fechaPresentacion",
                width: 160,
                render: (v: string | null) => (v ? dayjs(v).format("DD/MM/YYYY HH:mm") : "—"),
              },
              {
                title: "Acciones",
                width: 100,
                render: (_, row) => (
                  <Button
                    type="link"
                    icon={<EyeOutlined />}
                    onClick={() => navigate(`/declaraciones/${row.id}`)}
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
