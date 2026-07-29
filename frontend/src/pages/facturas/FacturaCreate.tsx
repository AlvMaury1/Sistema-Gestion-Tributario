import {
  Alert,
  Button,
  Card,
  Col,
  Divider,
  Form,
  Input,
  InputNumber,
  Row,
  Select,
  Space,
  Table,
  Typography,
  message,
} from "antd";
import { DeleteOutlined, PlusOutlined, SendOutlined } from "@ant-design/icons";
import { useEffect, useMemo, useState } from "react";
import { useNavigate } from "react-router-dom";
import { PageHeader } from "../../components/PageHeader";
import { api } from "../../providers/dataProvider";
import { extractErrorMessage } from "../../providers/httpClient";
import { useIdentity } from "../../hooks/useIdentity";
import { COLORS } from "../../theme";
import type {
  DetalleFacturaInput,
  EmitirFacturaRequest,
  FacturaResponse,
  PuntoVenta,
} from "../../types/api";

const { Title, Text } = Typography;

interface LineaEdit extends DetalleFacturaInput {
  key: string;
}

const IVA_RATE = 0.13;

function crearLinea(): LineaEdit {
  return {
    key: `${Date.now()}-${Math.random()}`,
    descripcion: "",
    cantidad: 1,
    precioUnitario: 0,
    descuento: 0,
    exento: false,
    unidadMedida: "PZA",
  };
}

export function FacturaCreate() {
  const navigate = useNavigate();
  const { contribuyenteId } = useIdentity();
  const [form] = Form.useForm<{
    puntoVentaId: number;
    receptorNit: string;
    receptorRazonSocial: string;
    receptorDocumento?: string;
  }>();
  const [puntos, setPuntos] = useState<PuntoVenta[]>([]);
  const [lineas, setLineas] = useState<LineaEdit[]>([crearLinea()]);
  const [saving, setSaving] = useState(false);
  const [messageApi, contextHolder] = message.useMessage();

  useEffect(() => {
    if (!contribuyenteId) return;
    api
      .get<PuntoVenta[]>(`/contribuyentes/${contribuyenteId}/puntos-venta`)
      .then((r) => setPuntos(r.data))
      .catch((e) => messageApi.error(extractErrorMessage(e, "No se pudieron cargar puntos de venta")));
  }, [contribuyenteId]);

  const totales = useMemo(() => {
    let subtotal = 0;
    let descuento = 0;
    let exento = 0;
    let baseIva = 0;
    for (const l of lineas) {
      const sub = (l.cantidad ?? 0) * (l.precioUnitario ?? 0);
      const desc = l.descuento ?? 0;
      subtotal += sub;
      descuento += desc;
      const importe = sub - desc;
      if (l.exento) exento += importe;
      else baseIva += importe;
    }
    const iva = baseIva * IVA_RATE;
    const total = baseIva + exento;
    return { subtotal, descuento, exento, baseIva, iva, total };
  }, [lineas]);

  const actualizarLinea = (key: string, patch: Partial<LineaEdit>) => {
    setLineas((prev) => prev.map((l) => (l.key === key ? { ...l, ...patch } : l)));
  };

  const removerLinea = (key: string) => {
    setLineas((prev) => (prev.length === 1 ? prev : prev.filter((l) => l.key !== key)));
  };

  const submit = async () => {
    try {
      const values = await form.validateFields();
      const lineasValidas = lineas.filter(
        (l) => l.descripcion.trim() && l.cantidad > 0 && l.precioUnitario >= 0
      );
      if (lineasValidas.length === 0) {
        messageApi.warning("Agregue al menos una línea válida");
        return;
      }
      const payload: EmitirFacturaRequest = {
        puntoVentaId: values.puntoVentaId,
        receptorNit: values.receptorNit,
        receptorRazonSocial: values.receptorRazonSocial,
        receptorDocumento: values.receptorDocumento,
        detalles: lineasValidas.map((l) => ({
          descripcion: l.descripcion,
          unidadMedida: l.unidadMedida,
          cantidad: l.cantidad,
          precioUnitario: l.precioUnitario,
          descuento: l.descuento,
          exento: l.exento,
        })),
      };
      setSaving(true);
      const { data } = await api.post<FacturaResponse>("/facturas", payload);
      messageApi.success(`Factura #${data.numero} emitida`);
      navigate(`/facturas/${data.id}`);
    } catch (err: any) {
      if (err?.errorFields) return;
      messageApi.error(extractErrorMessage(err, "No se pudo emitir la factura"));
    } finally {
      setSaving(false);
    }
  };

  return (
    <>
      {contextHolder}
      <PageHeader
        eyebrow="Facturación"
        title="Emitir nueva factura"
        breadcrumbs={[{ label: "Facturas", path: "/facturas" }, { label: "Nueva" }]}
      />
      <div className="tributario-page-content">
        <Row gutter={16}>
          <Col xs={24} lg={16}>
            <Card title="Datos de la factura" style={{ marginBottom: 16 }}>
              <Form form={form} layout="vertical" requiredMark="optional">
                <Row gutter={16}>
                  <Col span={12}>
                    <Form.Item
                      label="Punto de venta"
                      name="puntoVentaId"
                      rules={[{ required: true, message: "Seleccione un punto de venta" }]}
                    >
                      <Select
                        placeholder={puntos.length === 0 ? "Sin puntos de venta" : "Seleccione"}
                        options={puntos.map((p) => ({
                          label: `${String(p.numero).padStart(3, "0")} · ${p.nombre}`,
                          value: p.id,
                        }))}
                      />
                    </Form.Item>
                  </Col>
                </Row>
                <Divider style={{ margin: "8px 0 16px" }}>Receptor</Divider>
                <Row gutter={16}>
                  <Col span={8}>
                    <Form.Item
                      label="NIT / documento"
                      name="receptorNit"
                      rules={[{ required: true, max: 15 }]}
                    >
                      <Input placeholder="0" />
                    </Form.Item>
                  </Col>
                  <Col span={16}>
                    <Form.Item
                      label="Razón social"
                      name="receptorRazonSocial"
                      rules={[{ required: true, max: 200 }]}
                    >
                      <Input placeholder="Nombre o razón social del comprador" />
                    </Form.Item>
                  </Col>
                  <Col span={12}>
                    <Form.Item label="Documento adicional (CI)" name="receptorDocumento">
                      <Input maxLength={30} />
                    </Form.Item>
                  </Col>
                </Row>
              </Form>
            </Card>

            <Card
              title="Detalle"
              extra={
                <Button
                  icon={<PlusOutlined />}
                  onClick={() => setLineas((p) => [...p, crearLinea()])}
                >
                  Agregar línea
                </Button>
              }
            >
              <Table<LineaEdit>
                rowKey="key"
                dataSource={lineas}
                pagination={false}
                size="small"
                columns={[
                  {
                    title: "Descripción",
                    dataIndex: "descripcion",
                    render: (v, row) => (
                      <Input
                        value={v}
                        placeholder="Detalle del producto o servicio"
                        onChange={(e) => actualizarLinea(row.key, { descripcion: e.target.value })}
                      />
                    ),
                  },
                  {
                    title: "Unidad",
                    dataIndex: "unidadMedida",
                    width: 90,
                    render: (v, row) => (
                      <Input
                        value={v ?? ""}
                        onChange={(e) => actualizarLinea(row.key, { unidadMedida: e.target.value })}
                      />
                    ),
                  },
                  {
                    title: "Cantidad",
                    dataIndex: "cantidad",
                    width: 110,
                    render: (v, row) => (
                      <InputNumber
                        min={0}
                        value={v}
                        style={{ width: "100%" }}
                        onChange={(nv) => actualizarLinea(row.key, { cantidad: nv ?? 0 })}
                      />
                    ),
                  },
                  {
                    title: "P. unit. (Bs)",
                    dataIndex: "precioUnitario",
                    width: 130,
                    render: (v, row) => (
                      <InputNumber
                        min={0}
                        step={0.01}
                        value={v}
                        style={{ width: "100%" }}
                        onChange={(nv) => actualizarLinea(row.key, { precioUnitario: nv ?? 0 })}
                      />
                    ),
                  },
                  {
                    title: "Subtotal",
                    width: 120,
                    align: "right",
                    render: (_, row) => (
                      <Text strong>
                        {((row.cantidad ?? 0) * (row.precioUnitario ?? 0)).toLocaleString("es-BO", {
                          minimumFractionDigits: 2,
                          maximumFractionDigits: 2,
                        })}
                      </Text>
                    ),
                  },
                  {
                    title: "",
                    width: 50,
                    render: (_, row) => (
                      <Button
                        type="text"
                        danger
                        icon={<DeleteOutlined />}
                        onClick={() => removerLinea(row.key)}
                        disabled={lineas.length === 1}
                      />
                    ),
                  },
                ]}
              />
            </Card>
          </Col>

          <Col xs={24} lg={8}>
            <Card
              title="Totales"
              style={{ position: "sticky", top: 24 }}
            >
              <FilaTotal etiqueta="Subtotal" valor={totales.subtotal} />
              <FilaTotal etiqueta="Descuentos" valor={-totales.descuento} />
              <FilaTotal etiqueta="Base IVA" valor={totales.baseIva} />
              <FilaTotal etiqueta="IVA 13% (incluido)" valor={totales.iva} muted />
              <FilaTotal etiqueta="Exento" valor={totales.exento} muted />
              <Divider style={{ margin: "12px 0" }} />
              <div
                style={{
                  display: "flex",
                  justifyContent: "space-between",
                  alignItems: "baseline",
                }}
              >
                <Title level={4} style={{ margin: 0 }}>
                  Total
                </Title>
                <Title level={3} style={{ margin: 0, color: COLORS.forest }}>
                  Bs {totales.total.toLocaleString("es-BO", { minimumFractionDigits: 2 })}
                </Title>
              </div>
              <Alert
                type="info"
                showIcon
                message="El IVA se calcula como 13% incluido según Ley 843."
                style={{ marginTop: 16 }}
              />
              <Space direction="vertical" style={{ width: "100%", marginTop: 16 }} size={8}>
                <Button
                  type="primary"
                  block
                  size="large"
                  icon={<SendOutlined />}
                  onClick={submit}
                  loading={saving}
                >
                  Emitir factura
                </Button>
                <Button block onClick={() => navigate("/facturas")}>
                  Cancelar
                </Button>
              </Space>
            </Card>
          </Col>
        </Row>
      </div>
    </>
  );
}

function FilaTotal({ etiqueta, valor, muted }: { etiqueta: string; valor: number; muted?: boolean }) {
  return (
    <div
      style={{
        display: "flex",
        justifyContent: "space-between",
        padding: "6px 0",
        color: muted ? COLORS.textSecondary : COLORS.text,
        fontSize: 14,
      }}
    >
      <span>{etiqueta}</span>
      <span>Bs {valor.toLocaleString("es-BO", { minimumFractionDigits: 2 })}</span>
    </div>
  );
}
