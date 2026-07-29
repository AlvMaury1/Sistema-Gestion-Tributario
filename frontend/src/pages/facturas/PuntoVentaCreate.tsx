import { Button, Card, Form, Input, InputNumber, Space, message } from "antd";
import { useNavigate } from "react-router-dom";
import { useState } from "react";
import { PageHeader } from "../../components/PageHeader";
import { api } from "../../providers/dataProvider";
import { extractErrorMessage } from "../../providers/httpClient";
import { useIdentity } from "../../hooks/useIdentity";
import type { CrearPuntoVentaRequest } from "../../types/api";

export function PuntoVentaCreate() {
  const navigate = useNavigate();
  const { contribuyenteId } = useIdentity();
  const [form] = Form.useForm<CrearPuntoVentaRequest>();
  const [saving, setSaving] = useState(false);
  const [messageApi, contextHolder] = message.useMessage();

  const submit = async () => {
    if (!contribuyenteId) {
      messageApi.error("Su usuario no está asociado a un contribuyente");
      return;
    }
    try {
      const values = await form.validateFields();
      setSaving(true);
      await api.post(`/contribuyentes/${contribuyenteId}/puntos-venta`, values);
      messageApi.success("Punto de venta creado");
      navigate("/puntos-venta");
    } catch (err: any) {
      if (err?.errorFields) return;
      messageApi.error(extractErrorMessage(err, "No se pudo crear el punto de venta"));
    } finally {
      setSaving(false);
    }
  };

  return (
    <>
      {contextHolder}
      <PageHeader
        eyebrow="Facturación"
        title="Nuevo punto de venta"
        breadcrumbs={[{ label: "Puntos de venta", path: "/puntos-venta" }, { label: "Nuevo" }]}
      />
      <div className="tributario-page-content">
        <Card style={{ maxWidth: 640 }}>
          <Form form={form} layout="vertical" requiredMark="optional">
            <Form.Item
              label="Número"
              name="numero"
              rules={[{ required: true, message: "Ingrese el número" }]}
            >
              <InputNumber min={0} max={999} style={{ width: "100%" }} />
            </Form.Item>
            <Form.Item
              label="Nombre"
              name="nombre"
              rules={[{ required: true, max: 100 }]}
            >
              <Input placeholder="Ej. Sucursal Central" />
            </Form.Item>
            <Form.Item
              label="Dirección"
              name="direccion"
              rules={[{ required: true, max: 250 }]}
            >
              <Input.TextArea rows={3} />
            </Form.Item>
            <Space>
              <Button onClick={() => navigate("/puntos-venta")}>Cancelar</Button>
              <Button type="primary" onClick={submit} loading={saving}>
                Guardar punto de venta
              </Button>
            </Space>
          </Form>
        </Card>
      </div>
    </>
  );
}
