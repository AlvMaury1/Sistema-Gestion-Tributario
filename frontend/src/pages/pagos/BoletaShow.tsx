import {
  Alert,
  Button,
  Card,
  Col,
  Descriptions,
  Divider,
  Row,
  Skeleton,
  Space,
  Tag,
  Typography,
  message,
} from "antd";
import { DollarOutlined, PrinterOutlined } from "@ant-design/icons";
import { useEffect, useState } from "react";
import { useParams } from "react-router-dom";
import dayjs from "dayjs";
import { PageHeader } from "../../components/PageHeader";
import { api } from "../../providers/dataProvider";
import { extractErrorMessage } from "../../providers/httpClient";
import { COLORS } from "../../theme";
import type { BoletaResponse, EstadoBoleta } from "../../types/api";
import { PagoModal } from "./PagoModal";

const { Title, Text } = Typography;

const estadoColor: Record<EstadoBoleta, string> = {
  PENDIENTE: "gold",
  VENCIDA: "red",
  PAGADA: "green",
  ANULADA: "default",
};

const bs = (v: number | null | undefined) =>
  v === null || v === undefined
    ? "—"
    : new Intl.NumberFormat("es-BO", { style: "currency", currency: "BOB" }).format(Number(v));

function QrTile({ data }: { data: string }) {
  const src = `https://api.qrserver.com/v1/create-qr-code/?size=220x220&margin=4&data=${encodeURIComponent(data)}`;
  return (
    <div
      style={{
        display: "grid",
        placeItems: "center",
        padding: 14,
        borderRadius: 16,
        background: COLORS.white,
        border: `1px solid ${COLORS.line}`,
      }}
    >
      <img src={src} alt="QR de la boleta" style={{ width: 220, height: 220 }} />
    </div>
  );
}

export function BoletaShow() {
  const { id } = useParams<{ id: string }>();
  const [b, setB] = useState<BoletaResponse | null>(null);
  const [loading, setLoading] = useState(true);
  const [modalOpen, setModalOpen] = useState(false);
  const [messageApi, contextHolder] = message.useMessage();

  const cargar = async () => {
    setLoading(true);
    try {
      const { data } = await api.get<BoletaResponse>(`/boletas/${id}`);
      setB(data);
    } catch (err) {
      messageApi.error(extractErrorMessage(err, "No se pudo cargar la boleta"));
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    cargar();
  }, [id]);

  if (loading || !b) {
    return (
      <>
        <PageHeader title="Boleta" breadcrumbs={[{ label: "Mis boletas", path: "/mis-boletas" }]} />
        <div className="tributario-page-content">
          <Card>
            <Skeleton active paragraph={{ rows: 8 }} />
          </Card>
        </div>
      </>
    );
  }

  const pagable = b.estado === "PENDIENTE" || b.estado === "VENCIDA";
  const tasaInteres = 4.8;

  return (
    <>
      {contextHolder}
      <PageHeader
        eyebrow={`Boleta ${b.numeroBoleta}`}
        title={`${b.impuestoCodigo} · Periodo ${String(b.numeroPeriodo).padStart(2, "0")}/${b.anio}`}
        subtitle={`Emitida el ${dayjs(b.fechaGeneracion).format("DD/MM/YYYY HH:mm")}`}
        breadcrumbs={[
          { label: "Mis boletas", path: "/mis-boletas" },
          { label: b.numeroBoleta },
        ]}
        extra={
          <Space>
            <Button icon={<PrinterOutlined />} onClick={() => window.print()}>
              Imprimir
            </Button>
            {pagable && (
              <Button type="primary" icon={<DollarOutlined />} onClick={() => setModalOpen(true)}>
                Pagar ahora
              </Button>
            )}
            <Tag color={estadoColor[b.estado]} style={{ fontSize: 14, padding: "6px 14px" }}>
              {b.estado}
            </Tag>
          </Space>
        }
      />
      <div className="tributario-page-content">
        {b.estado === "VENCIDA" && (
          <Alert
            type="error"
            showIcon
            style={{ marginBottom: 16 }}
            message={`Boleta vencida hace ${b.diasMora} días`}
            description="Incluye actualización por UFV, intereses y multa por omisión de pago (Art. 165 CTB, 60%)."
          />
        )}

        <Card style={{ borderRadius: 22 }}>
          <Row gutter={24}>
            <Col xs={24} md={16}>
              <div
                style={{
                  padding: "14px 20px",
                  borderRadius: 14,
                  background: COLORS.mint,
                  marginBottom: 20,
                  display: "flex",
                  justifyContent: "space-between",
                  alignItems: "center",
                }}
              >
                <div>
                  <p className="eyebrow">SGTREF · Boleta oficial</p>
                  <Title level={4} style={{ margin: "2px 0" }}>
                    {b.contribuyenteDenominacion}
                  </Title>
                  <Text style={{ color: COLORS.textSecondary }}>NIT {b.contribuyenteNit}</Text>
                </div>
                <div style={{ textAlign: "right" }}>
                  <p className="eyebrow">N° boleta</p>
                  <Title level={3} style={{ margin: "2px 0", color: COLORS.ink }}>
                    {b.numeroBoleta}
                  </Title>
                </div>
              </div>

              <Descriptions column={2} bordered size="small" style={{ marginBottom: 16 }}>
                <Descriptions.Item label="Impuesto">{b.impuestoCodigo}</Descriptions.Item>
                <Descriptions.Item label="Tipo boleta">{b.tipoBoleta}</Descriptions.Item>
                <Descriptions.Item label="Periodo">
                  {String(b.numeroPeriodo).padStart(2, "0")}/{b.anio}
                </Descriptions.Item>
                <Descriptions.Item label="Vencimiento">
                  {dayjs(b.fechaVencimiento).format("DD/MM/YYYY")}
                </Descriptions.Item>
                <Descriptions.Item label="Días de mora">{b.diasMora}</Descriptions.Item>
                <Descriptions.Item label="UFV al vencimiento">
                  {b.ufvVencimiento ? Number(b.ufvVencimiento).toFixed(5) : "—"}
                </Descriptions.Item>
              </Descriptions>

              <p className="eyebrow">Desglose de la deuda</p>
              <div
                style={{
                  padding: 20,
                  borderRadius: 14,
                  background: COLORS.paperDeep,
                  marginBottom: 16,
                }}
              >
                <FilaTotal label="Principal actualizado (UFV)" valor={b.importePrincipal} />
                <FilaTotal
                  label={`Intereses (${b.diasMora} días · tasa ${tasaInteres}% anual)`}
                  valor={b.importeIntereses}
                  muted
                />
                <FilaTotal label="Multa por omisión (Art. 165 CTB · 60%)" valor={b.importeMultas} muted />
                <Divider style={{ margin: "12px 0" }} />
                <div
                  style={{
                    display: "flex",
                    justifyContent: "space-between",
                    alignItems: "baseline",
                  }}
                >
                  <Title level={4} style={{ margin: 0 }}>
                    Total a pagar
                  </Title>
                  <Title level={2} style={{ margin: 0, color: COLORS.forest }}>
                    {bs(b.importeTotal)}
                  </Title>
                </div>
              </div>

              {b.declaracionId && (
                <Alert
                  type="info"
                  showIcon
                  message={`Origen: declaración N° ${b.declaracionId}`}
                  style={{ marginTop: 12 }}
                />
              )}
            </Col>

            <Col xs={24} md={8}>
              <Card
                type="inner"
                title="Código de verificación"
                style={{ background: COLORS.paperDeep, borderRadius: 16 }}
              >
                <QrTile data={b.qrData} />
                <Divider style={{ margin: "14px 0" }} />
                <p className="eyebrow">Datos QR</p>
                <Text
                  code
                  copyable
                  style={{ fontSize: 11, wordBreak: "break-all", display: "block" }}
                >
                  {b.qrData}
                </Text>
              </Card>
            </Col>
          </Row>
        </Card>
      </div>

      <PagoModal
        open={modalOpen}
        boleta={b}
        onClose={() => setModalOpen(false)}
        onDone={() => {
          setModalOpen(false);
          cargar();
        }}
      />
    </>
  );
}

function FilaTotal({ label, valor, muted }: { label: string; valor: number; muted?: boolean }) {
  return (
    <div
      style={{
        display: "flex",
        justifyContent: "space-between",
        padding: "6px 0",
        color: muted ? COLORS.textSecondary : COLORS.text,
      }}
    >
      <span>{label}</span>
      <span>
        <strong>{bs(valor)}</strong>
      </span>
    </div>
  );
}
