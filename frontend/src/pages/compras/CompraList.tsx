import { Button, Card, Empty, InputNumber, Select, Space, Table, Tag, message } from "antd";
import { PlusOutlined } from "@ant-design/icons";
import { useEffect, useState } from "react";
import { useNavigate } from "react-router-dom";
import dayjs from "dayjs";
import { PageHeader } from "../../components/PageHeader";
import { api } from "../../providers/dataProvider";
import { extractErrorMessage } from "../../providers/httpClient";
import type { CompraFacturaResponse, EstadoCompraFactura, PageResponse } from "../../types/api";

const estadoColor: Record<EstadoCompraFactura, string> = {
  REGISTRADA: "blue",
  DECLARADA: "green",
  OBSERVADA: "orange",
};

export function CompraList() {
  const navigate = useNavigate();
  const [filtros, setFiltros] = useState<{ anio?: number; mes?: number }>({});
  const [pagination, setPagination] = useState({ page: 0, size: 10 });
  const [data, setData] = useState<PageResponse<CompraFacturaResponse> | null>(null);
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
      const { data } = await api.get<PageResponse<CompraFacturaResponse>>("/compras", { params });
      setData(data);
    } catch (err) {
      messageApi.error(extractErrorMessage(err, "No se pudieron cargar las compras"));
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
        title="Libro de compras"
        subtitle="Registre las facturas recibidas para computarlas como crédito fiscal IVA"
        extra={
          <Button type="primary" icon={<PlusOutlined />} onClick={() => navigate("/compras/nueva")}>
            Registrar compra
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
              options={Array.from({ length: 12 }, (_, i) => ({
                label: dayjs().month(i).format("MMMM"),
                value: i + 1,
              }))}
            />
            <Button type="primary" ghost onClick={cargar}>
              Aplicar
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
          <Table<CompraFacturaResponse>
            rowKey="id"
            loading={loading}
            dataSource={data?.contenido ?? []}
            locale={{
              emptyText: (
                <Empty
                  image={Empty.PRESENTED_IMAGE_SIMPLE}
                  description="Aún no ha registrado compras"
                />
              ),
            }}
            pagination={{
              current: pagination.page + 1,
              pageSize: pagination.size,
              total: data?.totalElementos ?? 0,
              showSizeChanger: true,
              showTotal: (total) => `${total} compras en total`,
              onChange: (p, s) => setPagination({ page: p - 1, size: s }),
            }}
            columns={[
              {
                title: "Fecha",
                dataIndex: "fechaEmision",
                width: 120,
                render: (v: string) => dayjs(v).format("DD/MM/YYYY"),
              },
              {
                title: "N° factura",
                dataIndex: "numeroFactura",
                width: 120,
                render: (v: number) => <strong>#{v}</strong>,
              },
              { title: "NIT emisor", dataIndex: "emisorNit", width: 130 },
              { title: "Emisor", dataIndex: "emisorRazonSocial" },
              {
                title: "Base IVA",
                dataIndex: "importeBaseIva",
                width: 130,
                align: "right",
                render: (v: number) => v.toLocaleString("es-BO", { minimumFractionDigits: 2 }),
              },
              {
                title: "IVA (crédito)",
                dataIndex: "importeIva",
                width: 130,
                align: "right",
                render: (v: number) => (
                  <strong>{v.toLocaleString("es-BO", { minimumFractionDigits: 2 })}</strong>
                ),
              },
              {
                title: "Total",
                dataIndex: "importeTotal",
                width: 130,
                align: "right",
                render: (v: number) => v.toLocaleString("es-BO", { minimumFractionDigits: 2 }),
              },
              {
                title: "Estado",
                dataIndex: "estado",
                width: 130,
                render: (v: EstadoCompraFactura) => <Tag color={estadoColor[v]}>{v}</Tag>,
              },
            ]}
          />
        </Card>
      </div>
    </>
  );
}
