import { Button, Card, Col, DatePicker, Form, Input, Row, Select, Space, message } from "antd";
import { useNavigate } from "react-router-dom";
import { useState } from "react";
import { PageHeader } from "../../components/PageHeader";
import { api } from "../../providers/dataProvider";
import { extractErrorMessage } from "../../providers/httpClient";
import type { AmbitoFeriado, CrearFeriadoRequest } from "../../types/api";
import { Dayjs } from "dayjs";

interface FormValues {
  fecha: Dayjs;
  descripcion: string;
  ambito: AmbitoFeriado;
}

export function FeriadoCreate() {
  const navigate = useNavigate();
  const [form] = Form.useForm<FormValues>();
  const [saving, setSaving] = useState(false);
  const [messageApi, contextHolder] = message.useMessage();

  const onFinish = async (values: FormValues) => {
    setSaving(true);
    try {
      const payload: CrearFeriadoRequest = {
        fecha: values.fecha.format("YYYY-MM-DD"),
        descripcion: values.descripcion,
        ambito: values.ambito,
      };
      await api.post("/feriados", payload);
      messageApi.success("Feriado registrado");
      navigate("/feriados");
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
        title="Registrar feriado"
        breadcrumbs={[{ label: "Feriados", path: "/feriados" }, { label: "Nuevo" }]}
      />
      <div className="tributario-page-content">
        <Card>
          <Form form={form} layout="vertical" onFinish={onFinish} initialValues={{ ambito: "NACIONAL" }}>
            <Row gutter={16}>
              <Col xs={24} md={12}>
                <Form.Item label="Fecha" name="fecha" rules={[{ required: true }]}>
                  <DatePicker style={{ width: "100%" }} format="DD/MM/YYYY" />
                </Form.Item>
              </Col>
              <Col xs={24} md={12}>
                <Form.Item label="Ambito" name="ambito" rules={[{ required: true }]}>
                  <Select
                    options={[
                      { label: "Nacional", value: "NACIONAL" },
                      { label: "Departamental", value: "DEPARTAMENTAL" },
                    ]}
                  />
                </Form.Item>
              </Col>
              <Col xs={24}>
                <Form.Item label="Descripcion" name="descripcion" rules={[{ required: true }]}>
                  <Input placeholder="Ej: Ano Nuevo Aymara" maxLength={150} />
                </Form.Item>
              </Col>
            </Row>
            <Space>
              <Button type="primary" htmlType="submit" loading={saving}>
                Registrar feriado
              </Button>
              <Button onClick={() => navigate("/feriados")}>Cancelar</Button>
            </Space>
          </Form>
        </Card>
      </div>
    </>
  );
}
