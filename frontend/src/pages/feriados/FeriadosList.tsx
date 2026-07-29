import { Button, Card, DatePicker, Popconfirm, Space, Table, Tag, message } from "antd";
import { DeleteOutlined, PlusOutlined } from "@ant-design/icons";
import { useEffect, useState } from "react";
import { useNavigate } from "react-router-dom";
import { PageHeader } from "../../components/PageHeader";
import { api } from "../../providers/dataProvider";
import { extractErrorMessage } from "../../providers/httpClient";
import type { Feriado } from "../../types/api";
import dayjs, { Dayjs } from "dayjs";

const { RangePicker } = DatePicker;

export function FeriadosList() {
  const navigate = useNavigate();
  const [data, setData] = useState<Feriado[]>([]);
  const [rango, setRango] = useState<[Dayjs, Dayjs]>([
    dayjs().startOf("year"),
    dayjs().endOf("year"),
  ]);
  const [loading, setLoading] = useState(false);
  const [messageApi, contextHolder] = message.useMessage();

  const cargar = async () => {
    setLoading(true);
    try {
      const { data } = await api.get<Feriado[]>("/feriados", {
        params: {
          desde: rango[0].format("YYYY-MM-DD"),
          hasta: rango[1].format("YYYY-MM-DD"),
        },
      });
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
  }, [rango]);

  const eliminar = async (id: number) => {
    try {
      await api.delete(`/feriados/${id}`);
      messageApi.success("Feriado eliminado");
      cargar();
    } catch (err) {
      messageApi.error(extractErrorMessage(err));
    }
  };

  return (
    <>
      {contextHolder}
      <PageHeader
        title="Feriados"
        subtitle="Feriados que corren la fecha de vencimiento al siguiente dia habil"
        extra={
          <Button type="primary" icon={<PlusOutlined />} onClick={() => navigate("/feriados/nuevo")}>
            Registrar feriado
          </Button>
        }
      />
      <div className="tributario-page-content">
        <Card style={{ marginBottom: 16 }}>
          <Space>
            <span>Rango:</span>
            <RangePicker
              value={rango}
              onChange={(v) => v && v[0] && v[1] && setRango([v[0], v[1]])}
              format="DD/MM/YYYY"
              allowClear={false}
            />
          </Space>
        </Card>
        <Card>
          <Table<Feriado>
            rowKey="id"
            loading={loading}
            dataSource={data}
            pagination={false}
            columns={[
              {
                title: "Fecha",
                dataIndex: "fecha",
                width: 140,
                render: (v: string) => dayjs(v).format("DD/MM/YYYY (dddd)"),
              },
              { title: "Descripcion", dataIndex: "descripcion" },
              {
                title: "Ambito",
                dataIndex: "ambito",
                width: 140,
                render: (v: string) => <Tag>{v}</Tag>,
              },
              {
                title: "",
                width: 100,
                render: (_, row) => (
                  <Popconfirm
                    title="Eliminar feriado?"
                    onConfirm={() => eliminar(row.id)}
                    okText="Eliminar"
                    okButtonProps={{ danger: true }}
                    cancelText="Cancelar"
                  >
                    <Button type="link" danger size="small" icon={<DeleteOutlined />}>
                      Eliminar
                    </Button>
                  </Popconfirm>
                ),
              },
            ]}
          />
        </Card>
      </div>
    </>
  );
}
