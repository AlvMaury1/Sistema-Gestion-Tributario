import { Button, Card, Empty, InputNumber, Select, Space, Table, message } from "antd";
import { PlusOutlined } from "@ant-design/icons";
import { useEffect, useState } from "react";
import { useNavigate } from "react-router-dom";
import { PageHeader } from "../../components/PageHeader";
import { api } from "../../providers/dataProvider";
import { extractErrorMessage } from "../../providers/httpClient";
import type { CalendarioVencimiento, Impuesto } from "../../types/api";
import dayjs from "dayjs";

export function CalendariosList() {
  const navigate = useNavigate();
  const [impuestos, setImpuestos] = useState<Impuesto[]>([]);
  const [impuestoId, setImpuestoId] = useState<number | undefined>();
  const [anio, setAnio] = useState<number>(new Date().getFullYear());
  const [data, setData] = useState<CalendarioVencimiento[]>([]);
  const [loading, setLoading] = useState(false);
  const [messageApi, contextHolder] = message.useMessage();

  useEffect(() => {
    (async () => {
      const { data } = await api.get<Impuesto[]>("/impuestos");
      setImpuestos(data);
      if (data.length > 0) setImpuestoId(data[0].id);
    })();
  }, []);

  const cargar = async () => {
    if (!impuestoId) return;
    setLoading(true);
    try {
      const { data } = await api.get<CalendarioVencimiento[]>("/calendarios", {
        params: { impuestoId, anio },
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
  }, [impuestoId, anio]);

  return (
    <>
      {contextHolder}
      <PageHeader
        title="Calendario de vencimientos"
        subtitle="Fechas base por impuesto, ano, periodo y ultimo digito del NIT"
        extra={
          <Button type="primary" icon={<PlusOutlined />} onClick={() => navigate("/calendarios/nuevo")}>
            Cargar calendario
          </Button>
        }
      />
      <div className="tributario-page-content">
        <Card style={{ marginBottom: 16 }}>
          <Space>
            <span>Impuesto:</span>
            <Select
              style={{ width: 240 }}
              value={impuestoId}
              onChange={setImpuestoId}
              options={impuestos.map((i) => ({ label: `${i.codigo} — ${i.nombre}`, value: i.id }))}
            />
            <span>Ano:</span>
            <InputNumber min={2000} max={2100} value={anio} onChange={(v) => setAnio(v ?? new Date().getFullYear())} />
          </Space>
        </Card>

        <Card>
          <Table<CalendarioVencimiento>
            rowKey="id"
            loading={loading}
            dataSource={data}
            pagination={{ pageSize: 20 }}
            locale={{ emptyText: <Empty description="No hay calendario cargado para este impuesto y ano" /> }}
            columns={[
              { title: "Ano", dataIndex: "anio", width: 90 },
              { title: "Periodo", dataIndex: "numeroPeriodo", width: 100 },
              { title: "Digito NIT", dataIndex: "digitoNit", width: 110 },
              {
                title: "Fecha vencimiento",
                dataIndex: "fechaVencimiento",
                render: (v: string) => dayjs(v).format("DD/MM/YYYY"),
              },
            ]}
          />
        </Card>
      </div>
    </>
  );
}
