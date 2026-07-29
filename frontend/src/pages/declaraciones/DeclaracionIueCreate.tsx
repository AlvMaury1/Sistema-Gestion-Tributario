import {
  Alert,
  Button,
  Card,
  Col,
  Divider,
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
import { useState } from "react";
import { useNavigate } from "react-router-dom";
import { PageHeader } from "../../components/PageHeader";
import { api } from "../../providers/dataProvider";
import { extractErrorMessage } from "../../providers/httpClient";
import { COLORS } from "../../theme";
import type { CalcularIueRequest, DeclaracionResponse } from "../../types/api";

const { Title, Text } = Typography;

function bs(v: number | null | undefined) {
  if (v === null || v === undefined) return "—";
  return `Bs ${Number(v).toLocaleString("es-BO", { minimumFractionDigits: 2 })}`;
}

export function DeclaracionIueCreate() {
  const navigate = useNavigate();
  const [step, setStep] = useState(0);
  const [declaracion, setDeclaracion] = useState<DeclaracionResponse | null>(null);
  const [cargando, setCargando] = useState(false);
  const [form] = Form.useForm<CalcularIueRequest & { anioCierre: number }>();
  const [messageApi, contextHolder] = message.useMessage();

  const abrir = async () => {
    try {
      const values = await form.validateFields(["anioCierre"]);
      setCargando(true);
      const { data } = await api.post<DeclaracionResponse>("/declaraciones/iue/abrir", {
        anioCierre: values.anioCierre,
      });
      setDeclaracion(data);
      setStep(1);
    } catch (err: any) {
      if (err?.errorFields) return;
      messageApi.error(extractErrorMessage(err, "No se pudo abrir la declaración IUE"));
    } finally {
      setCargando(false);
    }
  };

  const calcular = async () => {
    if (!declaracion) return;
    try {
      const values = await form.validateFields([
        "ingresosBrutos",
        "costosGastosDeducibles",
        "ajustesGastosNoDeducibles",
        "ajustesIngresosNoGravados",
        "perdidasCompensables",
      ]);
      setCargando(true);
      const payload: CalcularIueRequest = {
        ingresosBrutos: values.ingresosBrutos,
        costosGastosDeducibles: values.costosGastosDeducibles,
        ajustesGastosNoDeducibles: values.ajustesGastosNoDeducibles ?? 0,
        ajustesIngresosNoGravados: values.ajustesIngresosNoGravados ?? 0,
        perdidasCompensables: values.perdidasCompensables ?? 0,
      };
      const { data } = await api.post<DeclaracionResponse>(
        `/declaraciones/iue/${declaracion.id}/calcular`,
        payload
      );
      setDeclaracion(data);
      messageApi.success("Cálculo realizado");
    } catch (err: any) {
      if (err?.errorFields) return;
      messageApi.error(extractErrorMessage(err, "No se pudo calcular el IUE"));
    } finally {
      setCargando(false);
    }
  };

  const presentar = async () => {
    if (!declaracion) return;
    setCargando(true);
    try {
      const { data } = await api.post<DeclaracionResponse>(
        `/declaraciones/iue/${declaracion.id}/presentar`
      );
      messageApi.success(`Declaración IUE presentada. N° orden ${data.numeroOrden}`);
      navigate(`/declaraciones/${data.id}`);
    } catch (err) {
      messageApi.error(extractErrorMessage(err, "No se pudo presentar la declaración"));
      setCargando(false);
    }
  };

  return (
    <>
      {contextHolder}
      <PageHeader
        eyebrow="Formulario F-500"
        title="Declaración IUE anual"
        subtitle={
          declaracion
            ? `Gestión ${declaracion.anio}`
            : "Complete los datos financieros de la gestión"
        }
        breadcrumbs={[{ label: "Mis obligaciones", path: "/mis-obligaciones" }, { label: "Declarar IUE" }]}
      />
      <div className="tributario-page-content">
        <Steps
          current={step}
          size="small"
          style={{ marginBottom: 24 }}
          items={[{ title: "Gestión" }, { title: "Estados financieros" }, { title: "Presentar" }]}
        />

        <Form
          form={form}
          layout="vertical"
          initialValues={{
            anioCierre: new Date().getFullYear() - 1,
            ingresosBrutos: 0,
            costosGastosDeducibles: 0,
            ajustesGastosNoDeducibles: 0,
            ajustesIngresosNoGravados: 0,
            perdidasCompensables: 0,
          }}
        >
          <Row gutter={16}>
            <Col xs={24} lg={16}>
              {step === 0 && (
                <Card title="Elija la gestión a declarar">
                  <Form.Item
                    label="Año de cierre"
                    name="anioCierre"
                    rules={[{ required: true, type: "number", min: 2000 }]}
                  >
                    <InputNumber min={2000} max={2100} style={{ width: 220 }} />
                  </Form.Item>
                  <Button type="primary" onClick={abrir} loading={cargando}>
                    Abrir declaración
                  </Button>
                </Card>
              )}

              {step >= 1 && declaracion && (
                <Card
                  title="Estados financieros de la gestión"
                  extra={
                    <Space>
                      <Button
                        icon={<CalculatorOutlined />}
                        onClick={calcular}
                        loading={cargando}
                      >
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
                  }
                >
                  <Alert
                    type="info"
                    showIcon
                    style={{ marginBottom: 20 }}
                    message="Ingrese los datos según sus estados financieros auditados. El IUE se calcula como el 25% de la utilidad neta imponible."
                  />
                  <Row gutter={16}>
                    <Col span={12}>
                      <Form.Item
                        label="Ingresos brutos (Bs)"
                        name="ingresosBrutos"
                        rules={[{ required: true, type: "number", min: 0 }]}
                      >
                        <InputNumber style={{ width: "100%" }} min={0} step={0.01} />
                      </Form.Item>
                    </Col>
                    <Col span={12}>
                      <Form.Item
                        label="Costos y gastos deducibles (Bs)"
                        name="costosGastosDeducibles"
                        rules={[{ required: true, type: "number", min: 0 }]}
                      >
                        <InputNumber style={{ width: "100%" }} min={0} step={0.01} />
                      </Form.Item>
                    </Col>
                    <Col span={12}>
                      <Form.Item
                        label="Ajustes: gastos no deducibles"
                        name="ajustesGastosNoDeducibles"
                      >
                        <InputNumber style={{ width: "100%" }} min={0} step={0.01} />
                      </Form.Item>
                    </Col>
                    <Col span={12}>
                      <Form.Item
                        label="Ajustes: ingresos no gravados"
                        name="ajustesIngresosNoGravados"
                      >
                        <InputNumber style={{ width: "100%" }} min={0} step={0.01} />
                      </Form.Item>
                    </Col>
                    <Col span={12}>
                      <Form.Item label="Pérdidas compensables previas" name="perdidasCompensables">
                        <InputNumber style={{ width: "100%" }} min={0} step={0.01} />
                      </Form.Item>
                    </Col>
                  </Row>

                  {declaracion.impuestoDeterminado !== null && (
                    <>
                      <Divider>Resultado del cálculo</Divider>
                      <Row gutter={[16, 16]}>
                        <Col span={12}>
                          <BloqueMonto etiqueta="Utilidad contable" valor={declaracion.utilidadContable} />
                        </Col>
                        <Col span={12}>
                          <BloqueMonto
                            etiqueta="Utilidad neta imponible"
                            valor={declaracion.utilidadNetaImponible}
                          />
                        </Col>
                        <Col span={12}>
                          <BloqueMonto etiqueta="Base imponible" valor={declaracion.baseImponible} />
                        </Col>
                        <Col span={12}>
                          <BloqueMonto
                            etiqueta="Alícuota"
                            valor={
                              declaracion.alicuotaAplicada !== null
                                ? declaracion.alicuotaAplicada * 100
                                : null
                            }
                          />
                        </Col>
                      </Row>
                    </>
                  )}
                </Card>
              )}
            </Col>

            <Col xs={24} lg={8}>
              <Card title="Impuesto determinado" style={{ background: COLORS.mint, borderRadius: 18 }}>
                <Title level={2} style={{ margin: 0, color: COLORS.ink }}>
                  {bs(declaracion?.impuestoDeterminado)}
                </Title>
                <Text style={{ color: COLORS.textSecondary }}>
                  {!declaracion
                    ? "Aún no se abrió la declaración"
                    : declaracion.impuestoDeterminado === null
                      ? "Calcule para ver el resultado"
                      : declaracion.impuestoDeterminado === 0
                        ? "Sin IUE a pagar en esta gestión"
                        : "Este monto se generará como boleta"}
                </Text>
                {declaracion && (
                  <>
                    <Divider />
                    <Space direction="vertical" size={4}>
                      <Tag color="purple">{declaracion.impuestoCodigo}</Tag>
                      <Text>Formulario {declaracion.formulario}</Text>
                      <Text style={{ color: COLORS.textSecondary, fontSize: 12 }}>
                        Alícuota{" "}
                        {declaracion.alicuotaAplicada !== null
                          ? `${(declaracion.alicuotaAplicada * 100).toFixed(2)}%`
                          : "—"}
                      </Text>
                    </Space>
                  </>
                )}
              </Card>
            </Col>
          </Row>
        </Form>

        {cargando && !declaracion && step > 0 && (
          <Card style={{ marginTop: 16 }}>
            <Skeleton active />
          </Card>
        )}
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
