import { Form, Input, Modal, message } from "antd";
import { useState } from "react";
import { api } from "../../providers/dataProvider";
import { extractErrorMessage } from "../../providers/httpClient";

interface Props {
  open: boolean;
  alertaId: number | null;
  onClose: () => void;
  onDone: () => void;
}

export function AlertaDescartarModal({ open, alertaId, onClose, onDone }: Props) {
  const [form] = Form.useForm<{ motivo: string }>();
  const [saving, setSaving] = useState(false);
  const [messageApi, contextHolder] = message.useMessage();

  const submit = async () => {
    if (!alertaId) return;
    try {
      const values = await form.validateFields();
      setSaving(true);
      await api.post(`/fiscalizacion/alertas/${alertaId}/descartar`, {
        notas: values.motivo,
      });
      messageApi.success("Alerta descartada");
      form.resetFields();
      onDone();
    } catch (err: any) {
      if (err?.errorFields) return;
      messageApi.error(extractErrorMessage(err, "No se pudo descartar la alerta"));
    } finally {
      setSaving(false);
    }
  };

  return (
    <>
      {contextHolder}
      <Modal
        open={open}
        title="Descartar alerta"
        onCancel={onClose}
        onOk={submit}
        confirmLoading={saving}
        okText="Descartar"
        okButtonProps={{ danger: true }}
      >
        <Form form={form} layout="vertical">
          <Form.Item
            label="Motivo del descarte"
            name="motivo"
            rules={[{ required: true, message: "Ingrese el motivo" }, { max: 2000 }]}
          >
            <Input.TextArea rows={4} maxLength={2000} showCount />
          </Form.Item>
        </Form>
      </Modal>
    </>
  );
}
