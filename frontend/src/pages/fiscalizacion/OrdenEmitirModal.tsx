import { Form, InputNumber, Modal, Select, message } from "antd";
import { useEffect, useState } from "react";
import { useCustom } from "@refinedev/core";
import { api } from "../../providers/dataProvider";
import { extractErrorMessage } from "../../providers/httpClient";
import type {
  AlertaResponse,
  ContribuyenteResumen,
  Impuesto,
  PageResponse,
  Usuario,
} from "../../types/api";

interface Props {
  open: boolean;
  onClose: () => void;
  onDone: () => void;
  alerta?: AlertaResponse | null;
}

interface FormValues {
  contribuyenteId: number;
  fiscalizadorId: number;
  alcanceImpuestoId: number;
  alcanceAnio: number;
  alcancePeriodoDesde: number;
  alcancePeriodoHasta: number;
  alertaOrigenId?: number;
}

export function OrdenEmitirModal({ open, onClose, onDone, alerta }: Props) {
  const [form] = Form.useForm<FormValues>();
  const [saving, setSaving] = useState(false);
  const [fiscalizadores, setFiscalizadores] = useState<Usuario[]>([]);
  const [contribuyentes, setContribuyentes] = useState<ContribuyenteResumen[]>([]);
  const [messageApi, contextHolder] = message.useMessage();

  const { data: impuestosData } = useCustom<Impuesto[]>({ url: "/impuestos", method: "get" });
  const impuestos = impuestosData?.data ?? [];

  useEffect(() => {
    if (!open) return;
    (async () => {
      try {
        const [uRes, cRes] = await Promise.all([
          api.get<PageResponse<Usuario>>("/usuarios", { params: { page: 0, size: 100 } }),
          api.get<PageResponse<ContribuyenteResumen>>("/contribuyentes", {
            params: { page: 0, size: 200 },
          }),
        ]);
        setFiscalizadores(uRes.data.contenido.filter((u) => u.rolCodigo === "FISCALIZADOR" && u.activo));
        setContribuyentes(cRes.data.contenido);
      } catch (err) {
        messageApi.error(extractErrorMessage(err, "No se pudieron cargar los catálogos"));
      }
    })();

    if (alerta) {
      form.setFieldsValue({
        contribuyenteId: alerta.contribuyenteId,
        alcanceImpuestoId: alerta.impuestoId ?? undefined,
        alcanceAnio: alerta.anio ?? new Date().getFullYear(),
        alcancePeriodoDesde: alerta.numeroPeriodo ?? 1,
        alcancePeriodoHasta: alerta.numeroPeriodo ?? 1,
        alertaOrigenId: alerta.id,
      } as any);
    } else {
      form.resetFields();
      form.setFieldsValue({
        alcanceAnio: new Date().getFullYear(),
        alcancePeriodoDesde: 1,
        alcancePeriodoHasta: 12,
      } as any);
    }
  }, [open, alerta]);

  const submit = async () => {
    try {
      const values = await form.validateFields();
      setSaving(true);
      await api.post("/fiscalizacion/ordenes", values);
      messageApi.success("Orden de verificación emitida");
      form.resetFields();
      onDone();
    } catch (err: any) {
      if (err?.errorFields) return;
      messageApi.error(extractErrorMessage(err, "No se pudo emitir la orden"));
    } finally {
      setSaving(false);
    }
  };

  return (
    <>
      {contextHolder}
      <Modal
        open={open}
        title="Emitir orden de verificación"
        onCancel={onClose}
        onOk={submit}
        confirmLoading={saving}
        okText="Emitir orden"
        width={640}
      >
        <Form form={form} layout="vertical">
          <Form.Item
            label="Contribuyente"
            name="contribuyenteId"
            rules={[{ required: true, message: "Seleccione un contribuyente" }]}
          >
            <Select
              showSearch
              placeholder="Buscar por NIT o denominación"
              optionFilterProp="label"
              options={contribuyentes.map((c) => ({
                value: c.id,
                label: `${c.nit} · ${c.denominacion}`,
              }))}
            />
          </Form.Item>
          <Form.Item
            label="Fiscalizador asignado"
            name="fiscalizadorId"
            rules={[{ required: true, message: "Seleccione un fiscalizador" }]}
          >
            <Select
              showSearch
              placeholder="Fiscalizador"
              optionFilterProp="label"
              options={fiscalizadores.map((u) => ({
                value: u.id,
                label: `${u.username}${u.nombreCompleto ? " · " + u.nombreCompleto : ""}`,
              }))}
            />
          </Form.Item>
          <Form.Item
            label="Impuesto (alcance)"
            name="alcanceImpuestoId"
            rules={[{ required: true, message: "Seleccione un impuesto" }]}
          >
            <Select
              placeholder="Impuesto"
              options={impuestos.map((i) => ({ value: i.id, label: `${i.codigo} · ${i.nombre}` }))}
            />
          </Form.Item>
          <Form.Item
            label="Gestión (año)"
            name="alcanceAnio"
            rules={[{ required: true, message: "Ingrese el año" }]}
          >
            <InputNumber min={2000} max={2100} style={{ width: "100%" }} />
          </Form.Item>
          <Form.Item
            label="Periodo desde"
            name="alcancePeriodoDesde"
            rules={[{ required: true, message: "Periodo inicial" }]}
          >
            <InputNumber min={1} max={12} style={{ width: "100%" }} />
          </Form.Item>
          <Form.Item
            label="Periodo hasta"
            name="alcancePeriodoHasta"
            rules={[{ required: true, message: "Periodo final" }]}
          >
            <InputNumber min={1} max={12} style={{ width: "100%" }} />
          </Form.Item>
          <Form.Item name="alertaOrigenId" hidden>
            <InputNumber />
          </Form.Item>
        </Form>
      </Modal>
    </>
  );
}
