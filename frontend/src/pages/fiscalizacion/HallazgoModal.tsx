import { Form, Input, InputNumber, Modal, Select, message } from "antd";
import { useState } from "react";
import { api } from "../../providers/dataProvider";
import { extractErrorMessage } from "../../providers/httpClient";
import type { HallazgoRequest, TipoHallazgo } from "../../types/api";

interface Props {
  open: boolean;
  ordenId: number;
  onClose: () => void;
  onDone: () => void;
}

const tipoOptions: { value: TipoHallazgo; label: string }[] = [
  { value: "FACTURA_NO_DECLARADA", label: "Factura no declarada" },
  { value: "CREDITO_NO_RESPALDADO", label: "Crédito no respaldado" },
  { value: "MONTO_INCONSISTENTE", label: "Monto inconsistente" },
  { value: "OTRO", label: "Otro" },
];

export function HallazgoModal({ open, ordenId, onClose, onDone }: Props) {
  const [form] = Form.useForm<HallazgoRequest>();
  const [saving, setSaving] = useState(false);
  const [messageApi, contextHolder] = message.useMessage();

  const submit = async () => {
    try {
      const values = await form.validateFields();
      setSaving(true);
      await api.post(`/fiscalizacion/ordenes/${ordenId}/hallazgos`, values);
      messageApi.success("Hallazgo registrado");
      form.resetFields();
      onDone();
    } catch (err: any) {
      if (err?.errorFields) return;
      messageApi.error(extractErrorMessage(err, "No se pudo registrar el hallazgo"));
    } finally {
      setSaving(false);
    }
  };

  return (
    <>
      {contextHolder}
      <Modal
        open={open}
        title="Registrar hallazgo"
        onCancel={onClose}
        onOk={submit}
        confirmLoading={saving}
        okText="Registrar"
        width={600}
      >
        <Form form={form} layout="vertical" initialValues={{ montoSugerido: 0 }}>
          <Form.Item
            label="Tipo de hallazgo"
            name="tipoHallazgo"
            rules={[{ required: true, message: "Seleccione el tipo" }]}
          >
            <Select options={tipoOptions} />
          </Form.Item>
          <Form.Item
            label="Descripción"
            name="descripcion"
            rules={[{ required: true, message: "Ingrese la descripción" }, { max: 2000 }]}
          >
            <Input.TextArea rows={4} maxLength={2000} showCount />
          </Form.Item>
          <Form.Item
            label="Monto sugerido (Bs)"
            name="montoSugerido"
            rules={[{ required: true, message: "Ingrese el monto" }]}
          >
            <InputNumber
              style={{ width: "100%" }}
              min={0}
              step={0.01}
              precision={2}
            />
          </Form.Item>
          <Form.Item label="Referencia declaración (ID)" name="referenciaDeclaracionId">
            <InputNumber style={{ width: "100%" }} min={1} />
          </Form.Item>
          <Form.Item label="Referencia factura (ID)" name="referenciaFacturaId">
            <InputNumber style={{ width: "100%" }} min={1} />
          </Form.Item>
        </Form>
      </Modal>
    </>
  );
}
