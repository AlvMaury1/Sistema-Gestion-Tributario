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

export function AlertaEnRevisionModal({ open, alertaId, onClose, onDone }: Props) {
  const [form] = Form.useForm<{ notas: string }>();
  const [saving, setSaving] = useState(false);
  const [messageApi, contextHolder] = message.useMessage();

  const submit = async () => {
    if (!alertaId) return;
    try {
      const values = await form.validateFields();
      setSaving(true);
      await api.post(`/fiscalizacion/alertas/${alertaId}/en-revision`, {
        notas: values.notas,
      });
      messageApi.success("Alerta marcada en revisión");
      form.resetFields();
      onDone();
    } catch (err: any) {
      if (err?.errorFields) return;
      messageApi.error(extractErrorMessage(err, "No se pudo actualizar la alerta"));
    } finally {
      setSaving(false);
    }
  };

  return (
    <>
      {contextHolder}
      <Modal
        open={open}
        title="Marcar alerta en revisión"
        onCancel={onClose}
        onOk={submit}
        confirmLoading={saving}
        okText="Marcar en revisión"
      >
        <Form form={form} layout="vertical">
          <Form.Item
            label="Notas del analista"
            name="notas"
            rules={[{ required: true, message: "Ingrese notas de seguimiento" }, { max: 2000 }]}
          >
            <Input.TextArea rows={4} maxLength={2000} showCount />
          </Form.Item>
        </Form>
      </Modal>
    </>
  );
}
