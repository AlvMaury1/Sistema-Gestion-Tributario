import {
  Alert,
  Button,
  Card,
  Col,
  Descriptions,
  Divider,
  Form,
  Input,
  Modal,
  Row,
  Skeleton,
  Space,
  Table,
  Tag,
  Typography,
  message,
} from "antd";
import { PrinterOutlined, StopOutlined } from "@ant-design/icons";
import { useEffect, useState } from "react";
import { useNavigate, useParams } from "react-router-dom";
import dayjs from "dayjs";
import { PageHeader } from "../../components/PageHeader";
import { api } from "../../providers/dataProvider";
import { extractErrorMessage, httpClient } from "../../providers/httpClient";
import { COLORS } from "../../theme";
import type { AnularFacturaRequest, FacturaResponse } from "../../types/api";

const { Title, Text } = Typography;

export function FacturaShow() {
  const { id } = useParams<{ id: string }>();
  const navigate = useNavigate();
  const [factura, setFactura] = useState<FacturaResponse | null>(null);
  const [qrUrl, setQrUrl] = useState<string | null>(null);
  const [loading, setLoading] = useState(true);
  const [modalAnular, setModalAnular] = useState(false);
  const [messageApi, contextHolder] = message.useMessage();

  const cargar = async () => {
    setLoading(true);
    try {
      const { data } = await api.get<FacturaResponse>(`/facturas/${id}`);
      setFactura(data);
      const qr = await httpClient.get(`/facturas/${id}/qr.png`, { responseType: "blob" });
      setQrUrl(URL.createObjectURL(qr.data));
    } catch (err) {
      messageApi.error(extractErrorMessage(err, "No se pudo cargar la factura"));
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    cargar();
    return () => {
      if (qrUrl) URL.revokeObjectURL(qrUrl);
    };
  }, [id]);

  if (loading || !factura) {
    return (
      <>
        <PageHeader title="Factura" breadcrumbs={[{ label: "Facturas", path: "/facturas" }]} />
        <div className="tributario-page-content">
          <Card>
            <Skeleton active paragraph={{ rows: 8 }} />
          </Card>
        </div>
      </>
    );
  }

  const vigente = factura.estado === "VIGENTE";

  return (
    <>
      {contextHolder}
      <PageHeader
        eyebrow={`Factura #${factura.numero}`}
        title={factura.receptorRazonSocial}
        subtitle={`Emitida el ${dayjs(factura.fechaEmision).format("DD/MM/YYYY HH:mm")}`}
        breadcrumbs={[{ label: "Facturas", path: "/facturas" }, { label: `#${factura.numero}` }]}
        extra={
          <Space>
            <Button icon={<PrinterOutlined />} onClick={() => window.print()}>
              Imprimir
            </Button>
            {vigente && (
              <Button icon={<StopOutlined />} danger onClick={() => setModalAnular(true)}>
                Anular
              </Button>
            )}
          </Space>
        }
      />
      <div className="tributario-page-content">
        {!vigente && (
          <Alert
            type="error"
            showIcon
            style={{ marginBottom: 16 }}
            message={`Factura anulada el ${dayjs(factura.fechaAnulacion).format("DD/MM/YYYY HH:mm")}`}
            description={factura.motivoAnulacion}
          />
        )}

        <Card style={{ borderRadius: 22 }}>
          <Row gutter={24}>
            <Col xs={24} md={16}>
              <div
                style={{
                  padding: "12px 20px",
                  borderRadius: 14,
                  background: COLORS.mint,
                  marginBottom: 20,
                  display: "flex",
                  justifyContent: "space-between",
                  alignItems: "center",
                }}
              >
                <div>
                  <p className="eyebrow">Emisor</p>
                  <Title level={4} style={{ margin: "2px 0" }}>
                    {factura.contribuyenteRazonSocial}
                  </Title>
                  <Text style={{ color: COLORS.textSecondary }}>NIT {factura.contribuyenteNit}</Text>
                </div>
                <Tag color={vigente ? "green" : "red"} style={{ fontSize: 13, padding: "4px 12px" }}>
                  {factura.estado}
                </Tag>
              </div>

              <Descriptions column={2} bordered size="small" style={{ marginBottom: 16 }}>
                <Descriptions.Item label="N° factura">#{factura.numero}</Descriptions.Item>
                <Descriptions.Item label="Punto de venta">
                  {String(factura.puntoVentaNumero).padStart(3, "0")}
                </Descriptions.Item>
                <Descriptions.Item label="Tipo">{factura.tipo}</Descriptions.Item>
                <Descriptions.Item label="Moneda">{factura.moneda}</Descriptions.Item>
                <Descriptions.Item label="Periodo">
                  {String(factura.periodoMes).padStart(2, "0")}/{factura.periodoAnio}
                </Descriptions.Item>
                <Descriptions.Item label="Fecha emisión">
                  {dayjs(factura.fechaEmision).format("DD/MM/YYYY HH:mm")}
                </Descriptions.Item>
              </Descriptions>

              <p className="eyebrow">Receptor</p>
              <Descriptions column={2} bordered size="small" style={{ marginBottom: 16 }}>
                <Descriptions.Item label="NIT / Doc">{factura.receptorNit}</Descriptions.Item>
                <Descriptions.Item label="Razón social">{factura.receptorRazonSocial}</Descriptions.Item>
                {factura.receptorDocumento && (
                  <Descriptions.Item label="Documento" span={2}>
                    {factura.receptorDocumento}
                  </Descriptions.Item>
                )}
              </Descriptions>

              <p className="eyebrow">Detalle</p>
              <Table
                rowKey="id"
                dataSource={factura.detalles}
                pagination={false}
                size="small"
                style={{ marginBottom: 16 }}
                columns={[
                  { title: "#", dataIndex: "numeroLinea", width: 50 },
                  { title: "Descripción", dataIndex: "descripcion" },
                  { title: "Unidad", dataIndex: "unidadMedida", width: 90 },
                  {
                    title: "Cantidad",
                    dataIndex: "cantidad",
                    width: 100,
                    align: "right",
                    render: (v: number) => v.toLocaleString("es-BO"),
                  },
                  {
                    title: "P. unit",
                    dataIndex: "precioUnitario",
                    width: 110,
                    align: "right",
                    render: (v: number) => v.toLocaleString("es-BO", { minimumFractionDigits: 2 }),
                  },
                  {
                    title: "Subtotal",
                    dataIndex: "subtotal",
                    width: 120,
                    align: "right",
                    render: (v: number) => (
                      <strong>{v.toLocaleString("es-BO", { minimumFractionDigits: 2 })}</strong>
                    ),
                  },
                  {
                    title: "",
                    width: 90,
                    render: (_, row) => row.exento && <Tag>Exento</Tag>,
                  },
                ]}
              />

              <Divider />
              <Row justify="end">
                <Col xs={24} md={12}>
                  <FilaTotal etiqueta="Subtotal" valor={factura.subtotal} />
                  <FilaTotal etiqueta="Descuento" valor={-factura.descuento} muted />
                  <FilaTotal etiqueta="Base IVA" valor={factura.importeBaseIva} />
                  <FilaTotal etiqueta="IVA 13%" valor={factura.importeIva} muted />
                  <FilaTotal etiqueta="Exento" valor={factura.importeExento} muted />
                  <Divider style={{ margin: "10px 0" }} />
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
                      Bs {factura.total.toLocaleString("es-BO", { minimumFractionDigits: 2 })}
                    </Title>
                  </div>
                </Col>
              </Row>
            </Col>

            <Col xs={24} md={8}>
              <Card
                type="inner"
                title="Verificación"
                style={{ background: COLORS.paperDeep, borderRadius: 16 }}
              >
                {qrUrl ? (
                  <img
                    src={qrUrl}
                    alt="QR de verificación"
                    style={{ width: "100%", borderRadius: 12, background: COLORS.white, padding: 8 }}
                  />
                ) : (
                  <Skeleton.Image active style={{ width: "100%", height: 220 }} />
                )}
                <Divider style={{ margin: "14px 0" }} />
                <p className="eyebrow">CUF</p>
                <Text
                  code
                  copyable
                  style={{ fontSize: 11, wordBreak: "break-all", display: "block", marginBottom: 12 }}
                >
                  {factura.cuf}
                </Text>
                <Button
                  block
                  onClick={() => navigate(`/verificar-factura/${factura.cuf}`)}
                >
                  Verificar públicamente
                </Button>
              </Card>
            </Col>
          </Row>
        </Card>
      </div>

      <AnularModal
        open={modalAnular}
        onClose={() => setModalAnular(false)}
        facturaId={factura.id}
        onDone={() => {
          setModalAnular(false);
          cargar();
        }}
      />
    </>
  );
}

function FilaTotal({ etiqueta, valor, muted }: { etiqueta: string; valor: number; muted?: boolean }) {
  return (
    <div
      style={{
        display: "flex",
        justifyContent: "space-between",
        padding: "5px 0",
        color: muted ? COLORS.textSecondary : COLORS.text,
      }}
    >
      <span>{etiqueta}</span>
      <span>Bs {valor.toLocaleString("es-BO", { minimumFractionDigits: 2 })}</span>
    </div>
  );
}

interface AnularProps {
  open: boolean;
  onClose: () => void;
  onDone: () => void;
  facturaId: number;
}

function AnularModal({ open, onClose, onDone, facturaId }: AnularProps) {
  const [form] = Form.useForm<AnularFacturaRequest>();
  const [saving, setSaving] = useState(false);
  const [messageApi, contextHolder] = message.useMessage();

  const submit = async () => {
    try {
      const values = await form.validateFields();
      setSaving(true);
      await api.post(`/facturas/${facturaId}/anular`, values);
      messageApi.success("Factura anulada");
      form.resetFields();
      onDone();
    } catch (err: any) {
      if (err?.errorFields) return;
      messageApi.error(extractErrorMessage(err, "No se pudo anular la factura"));
    } finally {
      setSaving(false);
    }
  };

  return (
    <>
      {contextHolder}
      <Modal
        open={open}
        title="Anular factura"
        onCancel={onClose}
        onOk={submit}
        confirmLoading={saving}
        okText="Anular"
        okButtonProps={{ danger: true }}
      >
        <Alert
          type="warning"
          showIcon
          style={{ marginBottom: 16 }}
          message="La anulación es irreversible. La factura no se computará en las declaraciones."
        />
        <Form form={form} layout="vertical">
          <Form.Item
            label="Motivo de la anulación"
            name="motivo"
            rules={[{ required: true, message: "Ingrese el motivo" }, { max: 250 }]}
          >
            <Input.TextArea rows={4} maxLength={250} showCount />
          </Form.Item>
        </Form>
      </Modal>
    </>
  );
}
