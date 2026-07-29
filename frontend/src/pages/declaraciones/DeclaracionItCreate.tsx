import {
  Alert,
  Button,
  Card,
  Col,
  Divider,
  Empty,
  Form,
  InputNumber,
  Row,
  Skeleton,
  Space,
  Steps,
  Tag,
  Typography,
  message,
} from "antd";
import { CalculatorOutlined, SendOutlined } from "@ant-design/icons";
import { useEffect, useState } from "react";
import { useNavigate, useSearchParams } from "react-router-dom";
import { PageHeader } from "../../components/PageHeader";
import { api } from "../../providers/dataProvider";
import { extractErrorMessage } from "../../providers/httpClient";
import { COLORS } from "../../theme";
import type { DeclaracionResponse } from "../../types/api";

const { Title, Text } = Typography;

function bs(v: number | null | undefined) {
  if (v === null || v === undefined) return "—";
  return `Bs ${Number(v).toLocaleString("es-BO", { minimumFractionDigits: 2 })}`;
}

export function DeclaracionItCreate() {
  const navigate = useNavigate();
  const [sp] = useSearchParams();
  const periodoObligacionId = sp.get("periodoObligacionId");
  const [step, setStep] = useState(0);
  const [declaracion, setDeclaracion] = useState<DeclaracionResponse | null>(null);
  const [iueCompensable, setIueCompensable] = useState<number>(0);
  const [cargando, setCargando] = useState(false);
  const [messageApi, contextHolder] = message.useMessage();

  useEffect(() => {
    if (!periodoObligacionId) return;
    abrir();
  }, [periodoObligacionId]);

  const abrir = async () => {
    setCargando(true);
    try {
      const { data } = await api.post<DeclaracionResponse>("/declaraciones/it/abrir", {
        periodoObligacionId: Number(periodoObligacionId),
        iueCompensable: 0,
      });
      setDeclaracion(data);
      setStep(1);
    } catch (err) {
      messageApi.error(extractErrorMessage(err, "No se pudo abrir la declaración IT"));
    } finally {
      setCargando(false);
    }
  };

  const calcular = async () => {
    if (!declaracion) return;
    setCargando(true);
    try {
      const { data } = await api.post<DeclaracionResponse>(
        `/declaraciones/it/${declaracion.id}/calcular`,
        { iueCompensable }
      );
      setDeclaracion(data);
      messageApi.success("Cálculo realizado");
    } catch (err) {
      messageApi.error(extractErrorMessage(err, "No se pudo calcular"));
    } finally {
      setCargando(false);
    }
  };

  const presentar = async () => {
    if (!declaracion) return;
    setCargando(true);
    try {
      const { data } = await api.post<DeclaracionResponse>(
        `/declaraciones/it/${declaracion.id}/presentar`
      );
      messageApi.success(`Declaración presentada. N° orden ${data.numeroOrden}`);
      navigate(`/declaraciones/${data.id}`);
    } catch (err) {
      messageApi.error(extractErrorMessage(err, "No se pudo presentar la declaración"));
      setCargando(false);
    }
  };

  if (!periodoObligacionId) {
    return (
      <>
        <PageHeader title="Nueva declaración IT" />
        <div className="tributario-page-content">
          <Empty description="Debe iniciar desde 'Mis obligaciones' para elegir un periodo" />
        </div>
      </>
    );
  }

  return (
    <>
      {contextHolder}
      <PageHeader
        eyebrow="Formulario F-400"
        title="Declaración IT mensual"
        subtitle={
          declaracion
            ? `Periodo ${String(declaracion.numeroPeriodo).padStart(2, "0")}/${declaracion.anio}`
            : "Preparando el periodo..."
        }
        breadcrumbs={[{ label: "Mis obligaciones", path: "/mis-obligaciones" }, { label: "Declarar IT" }]}
      />
      <div className="tributario-page-content">
        <Steps
          current={step}
          size="small"
          style={{ marginBottom: 24 }}
          items={[{ title: "Abrir periodo" }, { title: "Calcular" }, { title: "Presentar" }]}
        />

        {cargando && !declaracion ? (
          <Card>
            <Skeleton active />
          </Card>
        ) : declaracion ? (
          <Row gutter={16}>
            <Col xs={24} lg={16}>
              <Card
                title="Cálculo del IT"
                extra={
                  step === 1 && (
                    <Space>
                      <Button icon={<CalculatorOutlined />} onClick={calcular} loading={cargando}>
                        Calcular
                      </Button>
                      <Button
                        type="primary"
                        icon={<SendOutlined />}
                        onClick={presentar}
                        loading={cargando}
                        disabled={declaracion.impuestoDeterminado === null}
                      >
                        Presentar
                      </Button>
                    </Space>
                  )
                }
              >
                <Alert
                  type="info"
                  showIcon
                  style={{ marginBottom: 20 }}
                  message="El IT es el 3% de los ingresos brutos del periodo. Puede compensarse con el IUE pagado en la gestión anterior."
                />
                <Form layout="vertical">
                  <Row gutter={16}>
                    <Col span={12}>
                      <Form.Item label="IUE compensable disponible (Bs)">
                        <InputNumber
                          style={{ width: "100%" }}
                          min={0}
                          step={0.01}
                          value={iueCompensable}
                          onChange={(v) => setIueCompensable(v ?? 0)}
                        />
                      </Form.Item>
                    </Col>
                    <Col span={12}>
                      <Form.Item label="Base imponible (ventas del periodo)">
                        <InputNumber
                          style={{ width: "100%" }}
                          value={declaracion.baseImponible ?? 0}
                          disabled
                        />
                      </Form.Item>
                    </Col>
                  </Row>
                </Form>

                {declaracion.impuestoDeterminado !== null && (
                  <>
                    <Divider>Resultado</Divider>
                    <Row gutter={[16, 16]}>
                      <Col span={12}>
                        <BloqueMonto etiqueta="Base imponible" valor={declaracion.baseImponible} />
                      </Col>
                      <Col span={12}>
                        <BloqueMonto
                          etiqueta="IUE compensable aplicado"
                          valor={declaracion.iueCompensable}
                        />
                      </Col>
                    </Row>
                  </>
                )}
              </Card>
            </Col>

            <Col xs={24} lg={8}>
              <Card title="Impuesto determinado" style={{ background: COLORS.mint, borderRadius: 18 }}>
                <Title level={2} style={{ margin: 0, color: COLORS.ink }}>
                  {bs(declaracion.impuestoDeterminado)}
                </Title>
                <Text style={{ color: COLORS.textSecondary }}>
                  {declaracion.impuestoDeterminado === null
                    ? "Aún no calculado"
                    : declaracion.impuestoDeterminado === 0
                      ? "Sin IT a pagar en este periodo"
                      : "Este monto se generará como boleta"}
                </Text>
                <Divider />
                <Space direction="vertical" size={4}>
                  <Tag color="magenta">{declaracion.impuestoCodigo}</Tag>
                  <Text>Formulario {declaracion.formulario}</Text>
                  <Text style={{ color: COLORS.textSecondary, fontSize: 12 }}>
                    Alícuota {declaracion.alicuotaAplicada !== null ? `${(declaracion.alicuotaAplicada * 100).toFixed(2)}%` : "—"}
                  </Text>
                </Space>
              </Card>
            </Col>
          </Row>
        ) : null}
      </div>
    </>
  );
}

function BloqueMonto({ etiqueta, valor }: { etiqueta: string; valor: number | null }) {
  return (
    <div
      style={{
        padding: "14px 16px",
        borderRadius: 14,
        background: COLORS.paperDeep,
        border: `1px solid ${COLORS.line}`,
      }}
    >
      <div
        style={{
          fontSize: 11,
          fontWeight: 700,
          letterSpacing: "0.1em",
          textTransform: "uppercase",
          color: COLORS.textSecondary,
        }}
      >
        {etiqueta}
      </div>
      <div style={{ fontSize: 20, fontWeight: 600, color: COLORS.ink }}>{bs(valor)}</div>
    </div>
  );
}
