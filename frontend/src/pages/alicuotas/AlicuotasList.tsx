import { Button, Card, Empty, Select, Space, Table, Tag, message } from "antd";
import { PlusOutlined } from "@ant-design/icons";
import { useNavigate } from "react-router-dom";
import { useEffect, useState } from "react";
import { PageHeader } from "../../components/PageHeader";
import { api } from "../../providers/dataProvider";
import { extractErrorMessage } from "../../providers/httpClient";
import type { Alicuota, Impuesto } from "../../types/api";
import dayjs from "dayjs";

export function AlicuotasList() {
  const navigate = useNavigate();
  const [impuestos, setImpuestos] = useState<Impuesto[]>([]);
  const [impuestoId, setImpuestoId] = useState<number | undefined>();
  const [data, setData] = useState<Alicuota[]>([]);
  const [loading, setLoading] = useState(false);
  const [messageApi, contextHolder] = message.useMessage();

  useEffect(() => {
    (async () => {
      const { data } = await api.get<Impuesto[]>("/impuestos");
      setImpuestos(data);
      if (data.length > 0) setImpuestoId(data[0].id);
    })();
  }, []);

  useEffect(() => {
    if (!impuestoId) return;
    (async () => {
      setLoading(true);
      try {
        const { data } = await api.get<Alicuota[]>("/alicuotas", { params: { impuestoId } });
        setData(data);
      } catch (err) {
        messageApi.error(extractErrorMessage(err));
      } finally {
        setLoading(false);
      }
    })();
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [impuestoId]);

  return (
    <>
      {contextHolder}
      <PageHeader
        title="Alicuotas"
        subtitle="Vigencias de las alicuotas por impuesto"
        extra={
          <Button type="primary" icon={<PlusOutlined />} onClick={() => navigate("/alicuotas/nueva")}>
            Nueva alicuota
          </Button>
        }
      />
      <div className="tributario-page-content">
        <Card style={{ marginBottom: 16 }}>
          <Space>
            <span>Impuesto:</span>
            <Select
              style={{ width: 280 }}
              value={impuestoId}
              onChange={setImpuestoId}
              options={impuestos.map((i) => ({
                label: `${i.codigo} — ${i.nombre}`,
                value: i.id,
              }))}
            />
          </Space>
        </Card>

        <Card>
          <Table<Alicuota>
            rowKey="id"
            loading={loading}
            dataSource={data}
            pagination={false}
            locale={{
              emptyText: <Empty description="No hay alicuotas registradas para este impuesto" />,
            }}
            columns={[
              {
                title: "Porcentaje",
                dataIndex: "porcentaje",
                width: 140,
                render: (v: number) => <Tag color="blue">{v}%</Tag>,
              },
              {
                title: "Vigencia desde",
                dataIndex: "fechaInicio",
                width: 160,
                render: (v: string) => dayjs(v).format("DD/MM/YYYY"),
              },
              {
                title: "Vigencia hasta",
                dataIndex: "fechaFin",
                width: 160,
                render: (v: string | null) => (v ? dayjs(v).format("DD/MM/YYYY") : "vigente"),
              },
              {
                title: "Estado",
                render: (_, row) => {
                  const hoy = dayjs();
                  const activa =
                    dayjs(row.fechaInicio).isBefore(hoy) &&
                    (!row.fechaFin || dayjs(row.fechaFin).isAfter(hoy));
                  return activa ? (
                    <Tag color="green">Vigente</Tag>
                  ) : (
                    <Tag color="default">Historica</Tag>
                  );
                },
              },
            ]}
          />
        </Card>
      </div>
    </>
  );
}
