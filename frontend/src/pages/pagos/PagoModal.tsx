import { Alert, Descriptions, Form, InputNumber, Modal, Select, Input, message } from "antd";
import { useEffect, useState } from "react";
import { api } from "../../providers/dataProvider";
import { extractErrorMessage } from "../../providers/httpClient";
import type { MetodoPago, BoletaResponse } from "../../types/api";

interface Props {
  open: boolean;
  boleta: BoletaResponse | null;
  onClose: () => void;
  onDone: () => void;
}

interface FormValues {
  metodoPago: MetodoPago;
  referencia?: string;
  importe: number;
}

export function PagoModal({ open, boleta, onClose, onDone }: Props) {
  const [form] = Form.useForm<FormValues>();
  const [saving, setSaving] = useState(false);
  const [messageApi, contextHolder] = message.useMessage();

  useEffect(() => {
    if (open && boleta) {
      form.setFieldsValue({
        metodoPago: "QR_SIMULADO",
        referencia: undefined,
        importe: Number(boleta.importeTotal),
      });
    }
  }, [open, boleta]);

  const submit = async () => {
    if (!boleta) return;
    try {
      const values = await form.validateFields();
      setSaving(true);
      await api.post(`/pagos/boletas/${boleta.id}`, {
        metodoPago: values.metodoPago,
        referencia: values.referencia,
      });
      messageApi.success("Pago registrado correctamente");
      form.resetFields();
      onDone();
    } catch (err: any) {
      if (err?.errorFields) return;
      messageApi.error(extractErrorMessage(err, "No se pudo procesar el pago"));
    } finally {
      setSaving(false);
    }
  };

  return (
    <>
      {contextHolder}
      <Modal
        open={open}
        title="Pagar boleta"
        onCancel={onClose}
        onOk={submit}
        confirmLoading={saving}
        okText="Confirmar pago"
      >
        {boleta && (
          <>
            <Alert
              type="info"
              showIcon
              style={{ marginBottom: 16 }}
              message={`Boleta ${boleta.numeroBoleta}`}
              description={`Vencimiento ${new Intl.DateTimeFormat("es-BO").format(new Date(boleta.fechaVencimiento))}`}
            />
            <Descriptions size="small" column={1} bordered style={{ marginBottom: 16 }}>
              <Descriptions.Item label="Principal">
                Bs {Number(boleta.importePrincipal).toLocaleString("es-BO", { minimumFractionDigits: 2 })}
              </Descriptions.Item>
              <Descriptions.Item label="Intereses">
                Bs {Number(boleta.importeIntereses).toLocaleString("es-BO", { minimumFractionDigits: 2 })}
              </Descriptions.Item>
              <Descriptions.Item label="Multas">
                Bs {Number(boleta.importeMultas).toLocaleString("es-BO", { minimumFractionDigits: 2 })}
              </Descriptions.Item>
              <Descriptions.Item label="Total a pagar">
                <strong>
                  Bs {Number(boleta.importeTotal).toLocaleString("es-BO", { minimumFractionDigits: 2 })}
                </strong>
              </Descriptions.Item>
            </Descriptions>
            <Form form={form} layout="vertical">
              <Form.Item
                label="Método de pago"
                name="metodoPago"
                rules={[{ required: true, message: "Seleccione un método" }]}
              >
                <Select
                  options={[
                    { label: "QR simulado", value: "QR_SIMULADO" },
                    { label: "Transferencia bancaria", value: "TRANSFERENCIA" },
                    { label: "Efectivo en ventanilla", value: "EFECTIVO" },
                  ]}
                />
              </Form.Item>
              <Form.Item label="Referencia (opcional)" name="referencia" rules={[{ max: 80 }]}>
                <Input placeholder="N° de comprobante o transacción" maxLength={80} />
              </Form.Item>
              <Form.Item
                label="Importe (Bs)"
                name="importe"
                rules={[{ required: true, message: "Ingrese el importe" }]}
              >
                <InputNumber
                  style={{ width: "100%" }}
                  min={0}
                  step={0.01}
                  precision={2}
                  disabled
                />
              </Form.Item>
            </Form>
          </>
        )}
      </Modal>
    </>
  );
}
