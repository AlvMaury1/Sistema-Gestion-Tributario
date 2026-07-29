import { Alert, Button, Card, Col, DatePicker, Form, InputNumber, Row, Select, Space, message } from "antd";
import { useNavigate } from "react-router-dom";
import { useEffect, useState } from "react";
import { PageHeader } from "../../components/PageHeader";
import { api } from "../../providers/dataProvider";
import { extractErrorMessage } from "../../providers/httpClient";
import type { CrearAlicuotaRequest, Impuesto } from "../../types/api";
import { Dayjs } from "dayjs";

interface FormValues {
  impuestoId: number;
  porcentaje: number;
  fechaInicio: Dayjs;
  fechaFin?: Dayjs;
}

export function AlicuotaCreate() {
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
      const payload: CrearAlicuotaRequest = {
        impuestoId: values.impuestoId,
        porcentaje: values.porcentaje,
        fechaInicio: values.fechaInicio.format("YYYY-MM-DD"),
        fechaFin: values.fechaFin?.format("YYYY-MM-DD"),
      };
      await api.post("/alicuotas", payload);
      messageApi.success("Alicuota registrada");
      navigate("/alicuotas");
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
        title="Nueva alicuota"
        breadcrumbs={[{ label: "Alicuotas", path: "/alicuotas" }, { label: "Nueva" }]}
      />
      <div className="tributario-page-content">
        <Card>
          <Alert
            type="info"
            showIcon
            message="La vigencia de la nueva alicuota no puede solaparse con otra alicuota del mismo impuesto"
            style={{ marginBottom: 16 }}
          />
          <Form form={form} layout="vertical" onFinish={onFinish}>
            <Row gutter={16}>
              <Col xs={24} md={12}>
                <Form.Item label="Impuesto" name="impuestoId" rules={[{ required: true }]}>
                  <Select
                    options={impuestos.map((i) => ({ label: `${i.codigo} — ${i.nombre}`, value: i.id }))}
                    placeholder="Seleccionar impuesto"
                  />
                </Form.Item>
              </Col>
              <Col xs={24} md={12}>
                <Form.Item
                  label="Porcentaje (%)"
                  name="porcentaje"
                  rules={[
                    { required: true, message: "El porcentaje es obligatorio" },
                    { type: "number", min: 0, max: 100, message: "Debe estar entre 0 y 100" },
                  ]}
                >
                  <InputNumber
                    min={0}
                    max={100}
                    step={0.01}
                    style={{ width: "100%" }}
                    placeholder="13.00"
                  />
                </Form.Item>
              </Col>
              <Col xs={24} md={12}>
                <Form.Item
                  label="Vigencia desde"
                  name="fechaInicio"
                  rules={[{ required: true, message: "La fecha inicio es obligatoria" }]}
                >
                  <DatePicker style={{ width: "100%" }} format="DD/MM/YYYY" />
                </Form.Item>
              </Col>
              <Col xs={24} md={12}>
                <Form.Item
                  label="Vigencia hasta (opcional)"
                  name="fechaFin"
                  help="Vacio = vigencia indefinida"
                >
                  <DatePicker style={{ width: "100%" }} format="DD/MM/YYYY" />
                </Form.Item>
              </Col>
            </Row>
            <Space>
              <Button type="primary" htmlType="submit" loading={saving}>
                Registrar alicuota
              </Button>
              <Button onClick={() => navigate("/alicuotas")}>Cancelar</Button>
            </Space>
          </Form>
        </Card>
      </div>
    </>
  );
}
