import { Alert, Button, Card, Empty, Skeleton, Space, Table, Tag, message } from "antd";
import { PlusOutlined, ShopOutlined } from "@ant-design/icons";
import { useEffect, useState } from "react";
import { useNavigate } from "react-router-dom";
import { PageHeader } from "../../components/PageHeader";
import { api } from "../../providers/dataProvider";
import { extractErrorMessage } from "../../providers/httpClient";
import { useIdentity } from "../../hooks/useIdentity";
import type { PuntoVenta } from "../../types/api";

export function PuntoVentaList() {
  const navigate = useNavigate();
  const { contribuyenteId } = useIdentity();
  const [puntos, setPuntos] = useState<PuntoVenta[]>([]);
  const [loading, setLoading] = useState(true);
  const [messageApi, contextHolder] = message.useMessage();

  const cargar = async () => {
    if (!contribuyenteId) {
      setLoading(false);
      return;
    }
    setLoading(true);
    try {
      const { data } = await api.get<PuntoVenta[]>(
        `/contribuyentes/${contribuyenteId}/puntos-venta`
      );
      setPuntos(data);
    } catch (err) {
      messageApi.error(extractErrorMessage(err, "No se pudieron cargar los puntos de venta"));
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    cargar();
  }, [contribuyenteId]);

  return (
    <>
      {contextHolder}
      <PageHeader
        eyebrow="Facturación"
        title="Puntos de venta"
        subtitle="Sucursales autorizadas para emitir facturas"
        extra={
          <Button
            type="primary"
            icon={<PlusOutlined />}
            onClick={() => navigate("/puntos-venta/nuevo")}
          >
            Nuevo punto de venta
          </Button>
        }
      />
      <div className="tributario-page-content">
        {!contribuyenteId && (
          <Alert
            type="warning"
            showIcon
            message="Su usuario no está asociado a un contribuyente"
          />
        )}
        <Card>
          {loading ? (
            <Skeleton active />
          ) : (
            <Table<PuntoVenta>
              rowKey="id"
              dataSource={puntos}
              pagination={false}
              locale={{
                emptyText: (
                  <Empty
                    image={Empty.PRESENTED_IMAGE_SIMPLE}
                    description="Aún no ha registrado puntos de venta"
                  >
                    <Button type="primary" onClick={() => navigate("/puntos-venta/nuevo")}>
                      Crear el primero
                    </Button>
                  </Empty>
                ),
              }}
              columns={[
                {
                  title: "N°",
                  dataIndex: "numero",
                  width: 80,
                  render: (v) => <Tag color="blue">{String(v).padStart(3, "0")}</Tag>,
                },
                {
                  title: "Nombre",
                  dataIndex: "nombre",
                  render: (v) => (
                    <Space>
                      <ShopOutlined />
                      <strong>{v}</strong>
                    </Space>
                  ),
                },
                { title: "Dirección", dataIndex: "direccion" },
              ]}
            />
          )}
        </Card>
      </div>
    </>
  );
}
