import {
  Alert,
  Button,
  Card,
  Col,
  Divider,
  Empty,
  Row,
  Skeleton,
  Space,
  Steps,
  Table,
  Tag,
  Typography,
  message,
} from "antd";
import { CalculatorOutlined, CheckOutlined, SendOutlined } from "@ant-design/icons";
import { useEffect, useState } from "react";
import { useNavigate, useSearchParams } from "react-router-dom";
import dayjs from "dayjs";
import { PageHeader } from "../../components/PageHeader";
import { api } from "../../providers/dataProvider";
import { extractErrorMessage } from "../../providers/httpClient";
import { COLORS } from "../../theme";
import type { CompraFacturaResponse, DeclaracionResponse, PageResponse } from "../../types/api";

const { Title, Text } = Typography;

function bs(v: number | null | undefined) {
  if (v === null || v === undefined) return "—";
  return `Bs ${Number(v).toLocaleString("es-BO", { minimumFractionDigits: 2 })}`;
}

export function DeclaracionIvaCreate() {
  const navigate = useNavigate();
  const [sp] = useSearchParams();
  const periodoObligacionId = sp.get("periodoObligacionId");
  const [step, setStep] = useState(0);
  const [declaracion, setDeclaracion] = useState<DeclaracionResponse | null>(null);
  const [compras, setCompras] = useState<CompraFacturaResponse[]>([]);
  const [seleccionadas, setSeleccionadas] = useState<number[]>([]);
  const [cargando, setCargando] = useState(false);
  const [messageApi, contextHolder] = message.useMessage();

  useEffect(() => {
    if (!periodoObligacionId) return;
    abrirDeclaracion();
  }, [periodoObligacionId]);

  const abrirDeclaracion = async () => {
    setCargando(true);
    try {
      const { data } = await api.post<DeclaracionResponse>("/declaraciones/iva/abrir", {
        periodoObligacionId: Number(periodoObligacionId),
      });
      setDeclaracion(data);
      const compraResp = await api.get<PageResponse<CompraFacturaResponse>>("/compras", {
        params: { anio: data.anio, mes: data.numeroPeriodo, size: 100, sort: "fechaEmision,desc" },
      });
      setCompras(compraResp.data.contenido);
      setSeleccionadas(data.facturasCompra);
      setStep(1);
    } catch (err) {
      messageApi.error(extractErrorMessage(err, "No se pudo abrir la declaración"));
    } finally {
      setCargando(false);
    }
  };

  const guardarCompras = async () => {
    if (!declaracion) return;
    setCargando(true);
    try {
      const { data } = await api.put<DeclaracionResponse>(
        `/declaraciones/iva/${declaracion.id}/compras`,
        { compraFacturaIds: seleccionadas }
      );
      setDeclaracion(data);
      messageApi.success("Compras registradas en la declaración");
      setStep(2);
    } catch (err) {
      messageApi.error(extractErrorMessage(err, "No se pudieron guardar las compras"));
    } finally {
      setCargando(false);
    }
  };

  const calcular = async () => {
    if (!declaracion) return;
    setCargando(true);
    try {
      const { data } = await api.post<DeclaracionResponse>(
        `/declaraciones/iva/${declaracion.id}/calcular`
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
        `/declaraciones/iva/${declaracion.id}/presentar`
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
        <PageHeader title="Nueva declaración IVA" />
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
        eyebrow="Formulario F-200"
        title="Declaración IVA mensual"
        subtitle={
          declaracion
            ? `Periodo ${String(declaracion.numeroPeriodo).padStart(2, "0")}/${declaracion.anio}`
            : "Preparando el periodo..."
        }
        breadcrumbs={[
          { label: "Mis obligaciones", path: "/mis-obligaciones" },
          { label: "Declarar IVA" },
        ]}
      />
      <div className="tributario-page-content">
        <Steps
          current={step}
          size="small"
          style={{ marginBottom: 24 }}
          items={[
            { title: "Abrir periodo" },
            { title: "Compras del periodo" },
            { title: "Calcular impuesto" },
            { title: "Presentar" },
          ]}
        />

        {cargando && !declaracion ? (
          <Card>
            <Skeleton active />
          </Card>
        ) : declaracion ? (
          <Row gutter={16}>
            <Col xs={24} lg={16}>
              {step === 1 && (
                <Card
                  title="Compras del periodo"
                  extra={
                    <Button
                      type="primary"
                      loading={cargando}
                      onClick={guardarCompras}
                      icon={<CheckOutlined />}
                    >
                      Confirmar y continuar
                    </Button>
                  }
                >
                  <Alert
                    type="info"
                    showIcon
                    style={{ marginBottom: 16 }}
                    message="Seleccione las compras que respaldarán el crédito fiscal. Solo se contabilizan las facturas registradas en el mismo periodo."
                  />
                  <Table<CompraFacturaResponse>
                    rowKey="id"
                    dataSource={compras}
                    size="small"
                    pagination={false}
                    rowSelection={{
                      selectedRowKeys: seleccionadas,
                      onChange: (keys) => setSeleccionadas(keys as number[]),
                    }}
                    locale={{
                      emptyText: (
                        <Empty
                          image={Empty.PRESENTED_IMAGE_SIMPLE}
                          description="No hay compras registradas para este periodo. Puede continuar sin crédito fiscal."
                        />
                      ),
                    }}
                    columns={[
                      {
                        title: "Fecha",
                        dataIndex: "fechaEmision",
                        width: 110,
                        render: (v: string) => dayjs(v).format("DD/MM/YYYY"),
                      },
                      { title: "N°", dataIndex: "numeroFactura", width: 100 },
                      { title: "Emisor", dataIndex: "emisorRazonSocial" },
                      {
                        title: "Total",
                        dataIndex: "importeTotal",
                        width: 120,
                        align: "right",
                        render: (v: number) => bs(v),
                      },
                      {
                        title: "Crédito IVA",
                        dataIndex: "importeIva",
                        width: 130,
                        align: "right",
                        render: (v: number) => <strong>{bs(v)}</strong>,
                      },
                    ]}
                  />
                </Card>
              )}

              {step >= 2 && (
                <Card
                  title="Cálculo del impuesto"
                  extra={
                    step === 2 && (
                      <Space>
                        <Button icon={<CalculatorOutlined />} onClick={calcular} loading={cargando}>
                          Recalcular
                        </Button>
                        <Button
                          type="primary"
                          icon={<SendOutlined />}
                          onClick={presentar}
                          loading={cargando}
                          disabled={declaracion.impuestoDeterminado === null}
                        >
                          Presentar declaración
                        </Button>
                      </Space>
                    )
                  }
                >
                  {declaracion.impuestoDeterminado === null ? (
                    <div style={{ textAlign: "center", padding: 24 }}>
                      <Text style={{ color: COLORS.textSecondary }}>
                        Presione "Recalcular" para obtener el débito, crédito e impuesto determinado.
                      </Text>
                      <div style={{ marginTop: 12 }}>
                        <Button
                          type="primary"
                          icon={<CalculatorOutlined />}
                          onClick={calcular}
                          loading={cargando}
                        >
                          Calcular ahora
                        </Button>
                      </div>
                    </div>
                  ) : (
                    <Row gutter={[16, 16]}>
                      <Col span={12}>
                        <BloqueMonto etiqueta="Ventas gravadas" valor={declaracion.totalVentasGravadas} />
                      </Col>
                      <Col span={12}>
                        <BloqueMonto etiqueta="Compras gravadas" valor={declaracion.totalComprasGravadas} />
                      </Col>
                      <Col span={12}>
                        <BloqueMonto etiqueta="Débito fiscal (13%)" valor={declaracion.debitoFiscal} />
                      </Col>
                      <Col span={12}>
                        <BloqueMonto
                          etiqueta="Crédito fiscal (13%)"
                          valor={declaracion.creditoFiscal}
                          tono="forest"
                        />
                      </Col>
                      <Col span={12}>
                        <BloqueMonto
                          etiqueta="Saldo a favor anterior"
                          valor={declaracion.saldoAFavorAnterior}
                          tono="ink"
                        />
                      </Col>
                      <Col span={12}>
                        <BloqueMonto
                          etiqueta="Saldo a favor del periodo"
                          valor={declaracion.saldoAFavorPeriodo}
                          tono="forest"
                        />
                      </Col>
                    </Row>
                  )}
                </Card>
              )}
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
                      ? "Sin impuesto a pagar en este periodo"
                      : "Este monto se generará como boleta de pago"}
                </Text>
                <Divider />
                <Space direction="vertical" size={4}>
                  <Tag color="blue">{declaracion.impuestoCodigo}</Tag>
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

function BloqueMonto({
  etiqueta,
  valor,
  tono = "ink",
}: {
  etiqueta: string;
  valor: number | null;
  tono?: "ink" | "forest";
}) {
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
      <div style={{ fontSize: 20, fontWeight: 600, color: tono === "forest" ? COLORS.forest : COLORS.ink }}>
        {bs(valor)}
      </div>
    </div>
  );
}
