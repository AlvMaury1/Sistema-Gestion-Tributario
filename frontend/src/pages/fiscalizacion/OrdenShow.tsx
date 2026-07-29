import {
  Alert,
  Button,
  Card,
  Col,
  Descriptions,
  Form,
  Input,
  Radio,
  Row,
  Skeleton,
  Space,
  Table,
  Tag,
  Typography,
  message,
} from "antd";
import { CheckOutlined, PlusOutlined } from "@ant-design/icons";
import { useEffect, useState } from "react";
import { useNavigate, useParams } from "react-router-dom";
import dayjs from "dayjs";
import { PageHeader } from "../../components/PageHeader";
import { api } from "../../providers/dataProvider";
import { extractErrorMessage } from "../../providers/httpClient";
import { COLORS } from "../../theme";
import { useIdentity } from "../../hooks/useIdentity";
import type {
  EstadoOrdenVerificacion,
  HallazgoResponse,
  OrdenCierreRequest,
  OrdenResponse,
  TipoHallazgo,
} from "../../types/api";
import { HallazgoModal } from "./HallazgoModal";

const { Title, Text } = Typography;

const estadoColor: Record<EstadoOrdenVerificacion, string> = {
  EMITIDA: "blue",
  EN_REVISION: "gold",
  CERRADA_CONFORME: "green",
  CERRADA_CON_DEUDA: "red",
};

const tipoHallazgoLabel: Record<TipoHallazgo, string> = {
  FACTURA_NO_DECLARADA: "Factura no declarada",
  CREDITO_NO_RESPALDADO: "Crédito no respaldado",
  MONTO_INCONSISTENTE: "Monto inconsistente",
  OTRO: "Otro",
};

const bs = (v: number | null | undefined) =>
  v === null || v === undefined
    ? "—"
    : new Intl.NumberFormat("es-BO", { style: "currency", currency: "BOB" }).format(Number(v));

export function OrdenShow() {
  const { id } = useParams<{ id: string }>();
  const navigate = useNavigate();
  const { identity, esFiscalizador } = useIdentity();
  const [orden, setOrden] = useState<OrdenResponse | null>(null);
  const [loading, setLoading] = useState(true);
  const [hallazgoOpen, setHallazgoOpen] = useState(false);
  const [cierreForm] = Form.useForm<OrdenCierreRequest>();
  const [cerrando, setCerrando] = useState(false);
  const [messageApi, contextHolder] = message.useMessage();

  const cargar = async () => {
    setLoading(true);
    try {
      const { data } = await api.get<OrdenResponse>(`/fiscalizacion/ordenes/${id}`);
      setOrden(data);
    } catch (err) {
      messageApi.error(extractErrorMessage(err, "No se pudo cargar la orden"));
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    cargar();
  }, [id]);

  const cerrar = async () => {
    if (!orden) return;
    try {
      const values = await cierreForm.validateFields();
      setCerrando(true);
      await api.post(`/fiscalizacion/ordenes/${orden.id}/cerrar`, values);
      messageApi.success("Orden cerrada correctamente");
      cierreForm.resetFields();
      cargar();
    } catch (err: any) {
      if (err?.errorFields) return;
      messageApi.error(extractErrorMessage(err, "No se pudo cerrar la orden"));
    } finally {
      setCerrando(false);
    }
  };

  if (loading || !orden) {
    return (
      <>
        <PageHeader
          title="Orden de verificación"
          breadcrumbs={[{ label: "Órdenes", path: "/fiscalizacion/ordenes" }]}
        />
        <div className="tributario-page-content">
          <Card>
            <Skeleton active paragraph={{ rows: 8 }} />
          </Card>
        </div>
      </>
    );
  }

  const activa = orden.estado === "EMITIDA" || orden.estado === "EN_REVISION";
  const asignada = esFiscalizador && identity?.id === orden.fiscalizadorId;
  const puedeAccionar = activa && asignada;

  return (
    <>
      {contextHolder}
      <PageHeader
        eyebrow={`Orden ${orden.numero}`}
        title={orden.contribuyenteDenominacion}
        subtitle={`Alcance ${orden.alcanceImpuestoCodigo} · ${orden.alcanceAnio} · P${orden.alcancePeriodoDesde} a P${orden.alcancePeriodoHasta}`}
        breadcrumbs={[
          { label: "Órdenes", path: "/fiscalizacion/ordenes" },
          { label: orden.numero },
        ]}
        extra={
          <Tag color={estadoColor[orden.estado]} style={{ fontSize: 14, padding: "6px 14px" }}>
            {orden.estado}
          </Tag>
        }
      />
      <div className="tributario-page-content">
        {orden.estado === "CERRADA_CON_DEUDA" && (
          <Alert
            type="warning"
            showIcon
            style={{ marginBottom: 16 }}
            message="Cerrada con deuda determinada"
            description={`Se determinó una deuda por ${bs(
              orden.montoDeterminado
            )}. Se generó una boleta de fiscalización asociada.`}
            action={
              <Button size="small" onClick={() => navigate("/mis-boletas")}>
                Ver boletas
              </Button>
            }
          />
        )}

        <Row gutter={16}>
          <Col xs={24} lg={16}>
            <Card title="Datos generales" style={{ marginBottom: 16 }}>
              <Descriptions column={2} bordered size="small">
                <Descriptions.Item label="Contribuyente">
                  {orden.contribuyenteDenominacion}
                </Descriptions.Item>
                <Descriptions.Item label="NIT">{orden.contribuyenteNit}</Descriptions.Item>
                <Descriptions.Item label="Fiscalizador">
                  @{orden.fiscalizadorUsername}
                </Descriptions.Item>
                <Descriptions.Item label="Impuesto alcance">
                  {orden.alcanceImpuestoCodigo}
                </Descriptions.Item>
                <Descriptions.Item label="Gestión">{orden.alcanceAnio}</Descriptions.Item>
                <Descriptions.Item label="Periodos">
                  P{orden.alcancePeriodoDesde} a P{orden.alcancePeriodoHasta}
                </Descriptions.Item>
                <Descriptions.Item label="Emisión">
                  {dayjs(orden.fechaEmision).format("DD/MM/YYYY HH:mm")}
                </Descriptions.Item>
                <Descriptions.Item label="Cierre">
                  {orden.fechaCierre ? dayjs(orden.fechaCierre).format("DD/MM/YYYY HH:mm") : "—"}
                </Descriptions.Item>
                {orden.alertaOrigenId && (
                  <Descriptions.Item label="Alerta origen" span={2}>
                    #{orden.alertaOrigenId}
                  </Descriptions.Item>
                )}
                {orden.conclusion && (
                  <Descriptions.Item label="Conclusión" span={2}>
                    {orden.conclusion}
                  </Descriptions.Item>
                )}
              </Descriptions>
            </Card>

            <Card
              title="Hallazgos"
              extra={
                puedeAccionar && (
                  <Button
                    type="primary"
                    icon={<PlusOutlined />}
                    onClick={() => setHallazgoOpen(true)}
                  >
                    Registrar hallazgo
                  </Button>
                )
              }
            >
              <Table<HallazgoResponse>
                rowKey="id"
                dataSource={orden.hallazgos}
                pagination={false}
                locale={{ emptyText: "Sin hallazgos registrados" }}
                columns={[
                  {
                    title: "Tipo",
                    dataIndex: "tipoHallazgo",
                    width: 180,
                    render: (v: TipoHallazgo) => tipoHallazgoLabel[v],
                  },
                  { title: "Descripción", dataIndex: "descripcion" },
                  {
                    title: "Monto sugerido",
                    dataIndex: "montoSugerido",
                    width: 150,
                    align: "right",
                    render: (v: number) => <strong>{bs(v)}</strong>,
                  },
                  {
                    title: "Ref.",
                    width: 130,
                    render: (_, r) => (
                      <span style={{ fontSize: 12 }}>
                        {r.referenciaDeclaracionId && `Dec #${r.referenciaDeclaracionId}`}
                        {r.referenciaFacturaId && ` Fac #${r.referenciaFacturaId}`}
                        {!r.referenciaDeclaracionId && !r.referenciaFacturaId && "—"}
                      </span>
                    ),
                  },
                ]}
              />
            </Card>
          </Col>

          <Col xs={24} lg={8}>
            <Card
              title="Resumen"
              style={{ background: COLORS.mint, borderRadius: 18, marginBottom: 16 }}
            >
              <Space direction="vertical" size={12} style={{ width: "100%" }}>
                <div>
                  <Text style={{ color: COLORS.textSecondary, fontSize: 12, textTransform: "uppercase" }}>
                    Deuda determinada
                  </Text>
                  <Title level={2} style={{ margin: "4px 0 0", color: COLORS.ink }}>
                    {bs(orden.montoDeterminado)}
                  </Title>
                </div>
                <div>
                  <Text style={{ color: COLORS.textSecondary, fontSize: 12, textTransform: "uppercase" }}>
                    Hallazgos totales
                  </Text>
                  <Title level={4} style={{ margin: "4px 0 0", color: COLORS.forest }}>
                    {orden.hallazgos.length}
                  </Title>
                </div>
              </Space>
            </Card>

            {puedeAccionar && (
              <Card title="Cerrar orden">
                <Form form={cierreForm} layout="vertical" initialValues={{ conforme: false }}>
                  <Form.Item
                    label="Resultado"
                    name="conforme"
                    rules={[{ required: true, message: "Seleccione un resultado" }]}
                  >
                    <Radio.Group>
                      <Radio value={true}>Conforme</Radio>
                      <Radio value={false}>Con deuda</Radio>
                    </Radio.Group>
                  </Form.Item>
                  <Form.Item
                    label="Conclusión"
                    name="conclusion"
                    rules={[{ required: true, message: "Ingrese la conclusión" }, { max: 2000 }]}
                  >
                    <Input.TextArea rows={5} maxLength={2000} showCount />
                  </Form.Item>
                  <Button
                    type="primary"
                    icon={<CheckOutlined />}
                    block
                    loading={cerrando}
                    onClick={cerrar}
                  >
                    Concluir orden
                  </Button>
                </Form>
              </Card>
            )}
          </Col>
        </Row>
      </div>

      <HallazgoModal
        open={hallazgoOpen}
        ordenId={orden.id}
        onClose={() => setHallazgoOpen(false)}
        onDone={() => {
          setHallazgoOpen(false);
          cargar();
        }}
      />
    </>
  );
}
