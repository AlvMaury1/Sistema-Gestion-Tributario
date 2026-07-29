import { Button, Card, Col, Form, Input, Row, Select, Space, message } from "antd";
import { useNavigate } from "react-router-dom";
import { useState } from "react";
import { PageHeader } from "../../components/PageHeader";
import { api } from "../../providers/dataProvider";
import { extractErrorMessage } from "../../providers/httpClient";
import type { CrearImpuestoRequest } from "../../types/api";

export function ImpuestoCreate() {
  const navigate = useNavigate();
  const [form] = Form.useForm<CrearImpuestoRequest>();
  const [saving, setSaving] = useState(false);
  const [messageApi, contextHolder] = message.useMessage();

  const onFinish = async (values: CrearImpuestoRequest) => {
    setSaving(true);
    try {
      await api.post("/impuestos", values);
      messageApi.success("Impuesto creado");
      navigate("/impuestos");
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
        title="Nuevo impuesto"
        breadcrumbs={[{ label: "Impuestos", path: "/impuestos" }, { label: "Nuevo" }]}
      />
      <div className="tributario-page-content">
        <Card>
          <Form form={form} layout="vertical" onFinish={onFinish}>
            <Row gutter={16}>
              <Col xs={24} md={8}>
                <Form.Item
                  label="Codigo"
                  name="codigo"
                  rules={[{ required: true, message: "El codigo es obligatorio" }]}
                >
                  <Input placeholder="IVA" maxLength={20} />
                </Form.Item>
              </Col>
              <Col xs={24} md={8}>
                <Form.Item
                  label="Formulario"
                  name="formulario"
                  rules={[{ required: true, message: "El formulario es obligatorio" }]}
                >
                  <Input placeholder="F-200" maxLength={20} />
                </Form.Item>
              </Col>
              <Col xs={24} md={8}>
                <Form.Item
                  label="Periodicidad"
                  name="periodicidad"
                  rules={[{ required: true }]}
                >
                  <Select
                    options={[
                      { label: "Mensual", value: "MENSUAL" },
                      { label: "Anual", value: "ANUAL" },
                    ]}
                  />
                </Form.Item>
              </Col>
              <Col xs={24}>
                <Form.Item
                  label="Nombre"
                  name="nombre"
                  rules={[{ required: true, message: "El nombre es obligatorio" }]}
                >
                  <Input placeholder="Impuesto al Valor Agregado" maxLength={100} />
                </Form.Item>
              </Col>
            </Row>
            <Space>
              <Button type="primary" htmlType="submit" loading={saving}>
                Crear impuesto
              </Button>
              <Button onClick={() => navigate("/impuestos")}>Cancelar</Button>
            </Space>
          </Form>
        </Card>
      </div>
    </>
  );
}
