import { Alert, Button, Card, Col, DatePicker, Form, InputNumber, Row, Select, Space, message } from "antd";
import { useEffect, useState } from "react";
import { useNavigate } from "react-router-dom";
import { PageHeader } from "../../components/PageHeader";
import { api } from "../../providers/dataProvider";
import { extractErrorMessage } from "../../providers/httpClient";
import type { CalendarioVencimientoRequest, Impuesto } from "../../types/api";
import { Dayjs } from "dayjs";

interface FormValues {
  impuestoId: number;
  anio: number;
  numeroPeriodo: number;
  digitoNit: number;
  fechaVencimiento: Dayjs;
}

export function CalendarioCreate() {
  const navigate = useNavigate();
  const [form] = Form.useForm<FormValues>();
  const [impuestos, setImpuestos] = useState<Impuesto[]>([]);
  const [saving, setSaving] = useState(false);
  const [messageApi, contextHolder] = message.useMessage();

  useEffect(() => {
    (async () => {
      const { data } = await api.get<Impuesto[]>("/impuestos");
      setImpuestos(data);
    })();
  }, []);

  const onFinish = async (values: FormValues) => {
    setSaving(true);
    try {
      const payload: CalendarioVencimientoRequest = {
        impuestoId: values.impuestoId,
        anio: values.anio,
        numeroPeriodo: values.numeroPeriodo,
        digitoNit: values.digitoNit,
        fechaVencimiento: values.fechaVencimiento.format("YYYY-MM-DD"),
      };
      await api.post("/calendarios", payload);
      messageApi.success("Calendario cargado");
      navigate("/calendarios");
    } catch (err) {
      messageApi.error(extractErrorMessage(err));
    } finally {
      setSaving(false);
    }
  };

  return (
    <>
      {contextHolder}
      <PageHeader
        title="Cargar calendario"
        breadcrumbs={[{ label: "Calendarios", path: "/calendarios" }, { label: "Nuevo" }]}
      />
      <div className="tributario-page-content">
        <Card>
          <Alert
            type="info"
            showIcon
            message="Cargue una entrada por combinacion de impuesto + ano + periodo + digito NIT (0-9)."
            style={{ marginBottom: 16 }}
          />
          <Form form={form} layout="vertical" onFinish={onFinish}>
            <Row gutter={16}>
              <Col xs={24} md={12}>
                <Form.Item label="Impuesto" name="impuestoId" rules={[{ required: true }]}>
                  <Select
                    options={impuestos.map((i) => ({
                      label: `${i.codigo} — ${i.nombre}`,
                      value: i.id,
                    }))}
                  />
                </Form.Item>
              </Col>
              <Col xs={12} md={4}>
                <Form.Item label="Ano" name="anio" rules={[{ required: true, type: "number", min: 2000, max: 2100 }]}>
                  <InputNumber style={{ width: "100%" }} min={2000} max={2100} />
                </Form.Item>
              </Col>
              <Col xs={12} md={4}>
                <Form.Item
                  label="Periodo"
                  name="numeroPeriodo"
                  rules={[{ required: true, type: "number", min: 1, max: 12 }]}
                >
                  <InputNumber style={{ width: "100%" }} min={1} max={12} />
                </Form.Item>
              </Col>
              <Col xs={12} md={4}>
                <Form.Item
                  label="Digito NIT"
                  name="digitoNit"
                  rules={[{ required: true, type: "number", min: 0, max: 9 }]}
                >
                  <InputNumber style={{ width: "100%" }} min={0} max={9} />
                </Form.Item>
              </Col>
              <Col xs={24} md={12}>
                <Form.Item
                  label="Fecha de vencimiento base"
                  name="fechaVencimiento"
                  rules={[{ required: true }]}
                >
                  <DatePicker style={{ width: "100%" }} format="DD/MM/YYYY" />
                </Form.Item>
              </Col>
            </Row>
            <Space>
              <Button type="primary" htmlType="submit" loading={saving}>
                Cargar entrada
              </Button>
              <Button onClick={() => navigate("/calendarios")}>Cancelar</Button>
            </Space>
          </Form>
        </Card>
      </div>
    </>
  );
}
