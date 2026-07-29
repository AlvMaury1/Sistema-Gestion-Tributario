import { Button, Card, Empty, InputNumber, Select, Space, Table, Tag, message } from "antd";
import { EyeOutlined, PlusOutlined } from "@ant-design/icons";
import { useEffect, useState } from "react";
import { useNavigate } from "react-router-dom";
import dayjs from "dayjs";
import { PageHeader } from "../../components/PageHeader";
import { api } from "../../providers/dataProvider";
import { extractErrorMessage } from "../../providers/httpClient";
import type { EstadoFactura, FacturaResumen, PageResponse } from "../../types/api";

export function FacturaList() {
  const navigate = useNavigate();
  const [filtros, setFiltros] = useState<{ anio?: number; mes?: number }>({});
  const [pagination, setPagination] = useState({ page: 0, size: 10 });
  const [data, setData] = useState<PageResponse<FacturaResumen> | null>(null);
  const [loading, setLoading] = useState(false);
  const [messageApi, contextHolder] = message.useMessage();

  const cargar = async () => {
    setLoading(true);
    try {
      const params: Record<string, any> = {
        page: pagination.page,
        size: pagination.size,
        sort: "fechaEmision,desc",
      };
      if (filtros.anio) params.anio = filtros.anio;
      if (filtros.mes) params.mes = filtros.mes;
      const { data } = await api.get<PageResponse<FacturaResumen>>("/facturas", { params });
      setData(data);
    } catch (err) {
      messageApi.error(extractErrorMessage(err, "No se pudieron cargar las facturas"));
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    cargar();
  }, [pagination.page, pagination.size]);

  return (
    <>
      {contextHolder}
      <PageHeader
        eyebrow="Facturación"
        title="Facturas emitidas"
        subtitle="Consulte, verifique y anule sus facturas"
        extra={
          <Button
            type="primary"
            icon={<PlusOutlined />}
            onClick={() => navigate("/facturas/nueva")}
          >
            Emitir factura
          </Button>
        }
      />
      <div className="tributario-page-content">
        <Card style={{ marginBottom: 16 }}>
          <Space wrap size={12}>
            <InputNumber
              placeholder="Año"
              style={{ width: 120 }}
              min={2000}
              max={2100}
              value={filtros.anio}
              onChange={(v) => setFiltros({ ...filtros, anio: v ?? undefined })}
            />
            <Select
              placeholder="Mes"
              style={{ width: 160 }}
              allowClear
              value={filtros.mes}
              onChange={(v) => setFiltros({ ...filtros, mes: v })}
              options={[
                { label: "Enero", value: 1 },
                { label: "Febrero", value: 2 },
                { label: "Marzo", value: 3 },
                { label: "Abril", value: 4 },
                { label: "Mayo", value: 5 },
                { label: "Junio", value: 6 },
                { label: "Julio", value: 7 },
                { label: "Agosto", value: 8 },
                { label: "Septiembre", value: 9 },
                { label: "Octubre", value: 10 },
                { label: "Noviembre", value: 11 },
                { label: "Diciembre", value: 12 },
              ]}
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
          <Table<FacturaResumen>
            rowKey="id"
            loading={loading}
            dataSource={data?.contenido ?? []}
            locale={{
              emptyText: (
                <Empty
                  image={Empty.PRESENTED_IMAGE_SIMPLE}
                  description="Aún no ha emitido facturas"
                />
              ),
            }}
            pagination={{
              current: pagination.page + 1,
              pageSize: pagination.size,
              total: data?.totalElementos ?? 0,
              showSizeChanger: true,
              showTotal: (total) => `${total} facturas en total`,
              onChange: (p, s) => setPagination({ page: p - 1, size: s }),
            }}
            columns={[
              {
                title: "N°",
                dataIndex: "numero",
                width: 100,
                render: (v: number) => <strong>#{v}</strong>,
              },
              {
                title: "Fecha",
                dataIndex: "fechaEmision",
                width: 150,
                render: (v: string) => dayjs(v).format("DD/MM/YYYY HH:mm"),
              },
              { title: "Receptor", dataIndex: "receptorRazonSocial" },
              {
                title: "NIT receptor",
                dataIndex: "receptorNit",
                width: 130,
              },
              {
                title: "Total (Bs)",
                dataIndex: "total",
                width: 140,
                align: "right",
                render: (v: number) => (
                  <strong>
                    {v.toLocaleString("es-BO", { minimumFractionDigits: 2, maximumFractionDigits: 2 })}
                  </strong>
                ),
              },
              {
                title: "Estado",
                dataIndex: "estado",
                width: 110,
                render: (v: EstadoFactura) => (
                  <Tag color={v === "VIGENTE" ? "green" : "red"}>{v}</Tag>
                ),
              },
              {
                title: "Acciones",
                width: 100,
                render: (_, row) => (
                  <Button
                    type="link"
                    icon={<EyeOutlined />}
                    onClick={() => navigate(`/facturas/${row.id}`)}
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
