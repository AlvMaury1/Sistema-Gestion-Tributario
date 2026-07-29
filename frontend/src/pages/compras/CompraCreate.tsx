import {
  Alert,
  Button,
  Card,
  Col,
  DatePicker,
  Form,
  Input,
  InputNumber,
  Row,
  Space,
  message,
} from "antd";
import { useNavigate } from "react-router-dom";
import { useState } from "react";
import dayjs, { Dayjs } from "dayjs";
import { PageHeader } from "../../components/PageHeader";
import { api } from "../../providers/dataProvider";
import { extractErrorMessage } from "../../providers/httpClient";
import type { RegistrarCompraRequest } from "../../types/api";

interface FormValues {
  emisorNit: string;
  emisorRazonSocial: string;
  numeroFactura: number;
  autorizacionExterna?: string;
  fechaEmision: Dayjs;
  importeTotal: number;
  importeExento?: number;
}

export function CompraCreate() {
  const navigate = useNavigate();
  const [form] = Form.useForm<FormValues>();
  const [saving, setSaving] = useState(false);
  const [messageApi, contextHolder] = message.useMessage();

  const submit = async () => {
    try {
      const values = await form.validateFields();
      setSaving(true);
      const payload: RegistrarCompraRequest = {
        emisorNit: values.emisorNit,
        emisorRazonSocial: values.emisorRazonSocial,
        numeroFactura: values.numeroFactura,
        autorizacionExterna: values.autorizacionExterna,
        fechaEmision: values.fechaEmision.format("YYYY-MM-DD"),
        importeTotal: values.importeTotal,
        importeExento: values.importeExento ?? 0,
      };
      await api.post("/compras", payload);
      messageApi.success("Compra registrada");
      navigate("/compras");
    } catch (err: any) {
      if (err?.errorFields) return;
      messageApi.error(extractErrorMessage(err, "No se pudo registrar la compra"));
    } finally {
      setSaving(false);
    }
  };

  return (
    <>
      {contextHolder}
      <PageHeader
        eyebrow="Facturación"
        title="Registrar compra"
        breadcrumbs={[{ label: "Compras", path: "/compras" }, { label: "Nueva" }]}
      />
      <div className="tributario-page-content">
        <Card style={{ maxWidth: 780 }}>
          <Alert
            type="info"
            showIcon
            style={{ marginBottom: 20 }}
            message="El sistema calculará automáticamente la base IVA y el crédito fiscal a partir del importe total (13% incluido)."
          />
          <Form form={form} layout="vertical" requiredMark="optional">
            <Row gutter={16}>
              <Col span={12}>
                <Form.Item
                  label="NIT emisor"
                  name="emisorNit"
                  rules={[{ required: true, max: 15 }]}
                >
                  <Input placeholder="Ej. 1023456789" />
                </Form.Item>
              </Col>
              <Col span={12}>
                <Form.Item
                  label="Razón social emisor"
                  name="emisorRazonSocial"
                  rules={[{ required: true, max: 200 }]}
                >
                  <Input placeholder="Nombre del proveedor" />
                </Form.Item>
              </Col>
              <Col span={8}>
                <Form.Item
                  label="N° factura"
                  name="numeroFactura"
                  rules={[{ required: true, type: "number", min: 1 }]}
                >
                  <InputNumber style={{ width: "100%" }} min={1} />
                </Form.Item>
              </Col>
              <Col span={8}>
                <Form.Item label="Autorización externa" name="autorizacionExterna">
                  <Input maxLength={80} />
                </Form.Item>
              </Col>
              <Col span={8}>
                <Form.Item
                  label="Fecha de emisión"
                  name="fechaEmision"
                  rules={[{ required: true }]}
                >
                  <DatePicker
                    format="DD/MM/YYYY"
                    style={{ width: "100%" }}
                    disabledDate={(d) => d && d.isAfter(dayjs())}
                  />
                </Form.Item>
              </Col>
              <Col span={12}>
                <Form.Item
                  label="Importe total (Bs)"
                  name="importeTotal"
                  rules={[{ required: true, type: "number", min: 0.01 }]}
                >
                  <InputNumber style={{ width: "100%" }} min={0} step={0.01} />
                </Form.Item>
              </Col>
              <Col span={12}>
                <Form.Item label="Importe exento (Bs)" name="importeExento">
                  <InputNumber style={{ width: "100%" }} min={0} step={0.01} placeholder="0.00" />
                </Form.Item>
              </Col>
            </Row>
            <Space>
              <Button onClick={() => navigate("/compras")}>Cancelar</Button>
              <Button type="primary" onClick={submit} loading={saving}>
                Registrar compra
              </Button>
            </Space>
          </Form>
        </Card>
      </div>
    </>
  );
}
