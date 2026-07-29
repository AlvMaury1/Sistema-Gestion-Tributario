import { Button, Card, Space, Table, Tag, message } from "antd";
import { PlusOutlined, EditOutlined } from "@ant-design/icons";
import { useNavigate } from "react-router-dom";
import { useEffect, useState } from "react";
import { PageHeader } from "../../components/PageHeader";
import { api } from "../../providers/dataProvider";
import { extractErrorMessage } from "../../providers/httpClient";
import type { Impuesto } from "../../types/api";

export function ImpuestosList() {
  const navigate = useNavigate();
  const [data, setData] = useState<Impuesto[]>([]);
  const [loading, setLoading] = useState(false);
  const [messageApi, contextHolder] = message.useMessage();

  const cargar = async () => {
    setLoading(true);
    try {
      const { data } = await api.get<Impuesto[]>("/impuestos");
      setData(data);
    } catch (err) {
      messageApi.error(extractErrorMessage(err));
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    cargar();
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, []);

  return (
    <>
      {contextHolder}
      <PageHeader
        title="Impuestos"
        subtitle="Parametrizacion normativa · IVA, IT, IUE y otros"
        extra={
          <Button type="primary" icon={<PlusOutlined />} onClick={() => navigate("/impuestos/nuevo")}>
            Nuevo impuesto
          </Button>
        }
      />
      <div className="tributario-page-content">
        <Card>
          <Table<Impuesto>
            rowKey="id"
            loading={loading}
            dataSource={data}
            pagination={false}
            columns={[
              { title: "Codigo", dataIndex: "codigo", width: 100, render: (v) => <Tag color="blue">{v}</Tag> },
              { title: "Nombre", dataIndex: "nombre" },
              { title: "Formulario", dataIndex: "formulario", width: 120 },
              { title: "Periodicidad", dataIndex: "periodicidad", width: 130 },
              {
                title: "Estado",
                dataIndex: "activo",
                width: 100,
                render: (v: boolean) => (
                  <Tag color={v ? "green" : "default"}>{v ? "Activo" : "Inactivo"}</Tag>
                ),
              },
              {
                title: "Acciones",
                width: 120,
                render: (_, row) => (
                  <Space>
                    <Button
                      type="link"
                      size="small"
                      icon={<EditOutlined />}
                      onClick={() => navigate(`/impuestos/${row.id}/editar`)}
                    >
                      Editar
                    </Button>
                  </Space>
                ),
              },
            ]}
          />
        </Card>
      </div>
    </>
  );
}
