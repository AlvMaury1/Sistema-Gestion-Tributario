import { Card, Col, Descriptions, Row, Skeleton, Space, Tag, Typography, message } from "antd";
import { useEffect, useState } from "react";
import { useParams } from "react-router-dom";
import dayjs from "dayjs";
import { PageHeader } from "../../components/PageHeader";
import { api } from "../../providers/dataProvider";
import { extractErrorMessage } from "../../providers/httpClient";
import { COLORS } from "../../theme";
import type { DeclaracionResponse, EstadoDeclaracion, TipoDeclaracion } from "../../types/api";

const { Title, Text } = Typography;

const estadoColor: Record<EstadoDeclaracion, string> = {
  BORRADOR: "gold",
  PRESENTADA: "green",
  RECTIFICADA: "blue",
  ANULADA: "red",
};

const tipoLabel: Record<TipoDeclaracion, string> = {
  IVA_MENSUAL: "Impuesto al Valor Agregado",
  IT_MENSUAL: "Impuesto a las Transacciones",
  IUE_ANUAL: "Impuesto sobre Utilidades",
};

function bs(v: number | null | undefined) {
  if (v === null || v === undefined) return "—";
  return `Bs ${Number(v).toLocaleString("es-BO", { minimumFractionDigits: 2 })}`;
}

export function DeclaracionShow() {
  const { id } = useParams<{ id: string }>();
  const [d, setD] = useState<DeclaracionResponse | null>(null);
  const [loading, setLoading] = useState(true);
  const [messageApi, contextHolder] = message.useMessage();

  useEffect(() => {
    (async () => {
      try {
        const { data } = await api.get<DeclaracionResponse>(`/declaraciones/${id}`);
        setD(data);
      } catch (err) {
        messageApi.error(extractErrorMessage(err, "No se pudo cargar la declaración"));
      } finally {
        setLoading(false);
      }
    })();
  }, [id]);

  if (loading || !d) {
    return (
      <>
        <PageHeader title="Declaración" breadcrumbs={[{ label: "Declaraciones", path: "/declaraciones" }]} />
        <div className="tributario-page-content">
          <Card>
            <Skeleton active paragraph={{ rows: 8 }} />
          </Card>
        </div>
      </>
    );
  }

  return (
    <>
      {contextHolder}
      <PageHeader
        eyebrow={`Formulario ${d.formulario}`}
        title={tipoLabel[d.tipo]}
        subtitle={
          d.tipo === "IUE_ANUAL"
            ? `Gestión ${d.anio}`
            : `Periodo ${String(d.numeroPeriodo).padStart(2, "0")}/${d.anio}`
        }
        breadcrumbs={[
          { label: "Declaraciones", path: "/declaraciones" },
          { label: d.numeroOrden ?? "Borrador" },
        ]}
        extra={
          <Tag color={estadoColor[d.estado]} style={{ fontSize: 14, padding: "6px 14px" }}>
            {d.estado}
          </Tag>
        }
      />
      <div className="tributario-page-content">
        <Row gutter={16}>
          <Col xs={24} lg={16}>
            <Card title="Encabezado del formulario" style={{ marginBottom: 16 }}>
              <Descriptions column={2} bordered size="small">
                <Descriptions.Item label="N° orden">{d.numeroOrden ?? "—"}</Descriptions.Item>
                <Descriptions.Item label="NIT">{d.contribuyenteNit}</Descriptions.Item>
                <Descriptions.Item label="Impuesto">{d.impuestoCodigo}</Descriptions.Item>
                <Descriptions.Item label="Formulario">{d.formulario}</Descriptions.Item>
                <Descriptions.Item label="Presentado">
                  {d.fechaPresentacion ? dayjs(d.fechaPresentacion).format("DD/MM/YYYY HH:mm") : "—"}
                </Descriptions.Item>
                <Descriptions.Item label="Alícuota aplicada">
                  {d.alicuotaAplicada !== null ? `${(d.alicuotaAplicada * 100).toFixed(2)}%` : "—"}
                </Descriptions.Item>
              </Descriptions>
            </Card>

            {d.tipo === "IVA_MENSUAL" && (
              <Card title="Cálculo del IVA">
                <Descriptions column={2} bordered size="small">
                  <Descriptions.Item label="Total ventas gravadas">
                    {bs(d.totalVentasGravadas)}
                  </Descriptions.Item>
                  <Descriptions.Item label="Total ventas exentas">
                    {bs(d.totalVentasExentas)}
                  </Descriptions.Item>
                  <Descriptions.Item label="Compras gravadas">
                    {bs(d.totalComprasGravadas)}
                  </Descriptions.Item>
                  <Descriptions.Item label="Saldo a favor anterior">
                    {bs(d.saldoAFavorAnterior)}
                  </Descriptions.Item>
                  <Descriptions.Item label="Débito fiscal">{bs(d.debitoFiscal)}</Descriptions.Item>
                  <Descriptions.Item label="Crédito fiscal">{bs(d.creditoFiscal)}</Descriptions.Item>
                </Descriptions>
              </Card>
            )}

            {d.tipo === "IT_MENSUAL" && (
              <Card title="Cálculo del IT">
                <Descriptions column={2} bordered size="small">
                  <Descriptions.Item label="Base imponible" span={2}>
                    {bs(d.baseImponible)}
                  </Descriptions.Item>
                  <Descriptions.Item label="IUE compensable">
                    {bs(d.iueCompensable)}
                  </Descriptions.Item>
                </Descriptions>
              </Card>
            )}

            {d.tipo === "IUE_ANUAL" && (
              <Card title="Cálculo del IUE">
                <Descriptions column={2} bordered size="small">
                  <Descriptions.Item label="Ingresos brutos">{bs(d.ingresosBrutos)}</Descriptions.Item>
                  <Descriptions.Item label="Costos y gastos deducibles">
                    {bs(d.costosGastosDeducibles)}
                  </Descriptions.Item>
                  <Descriptions.Item label="Utilidad contable">
                    {bs(d.utilidadContable)}
                  </Descriptions.Item>
                  <Descriptions.Item label="Ajustes gastos no deducibles">
                    {bs(d.ajustesGastosNoDeducibles)}
                  </Descriptions.Item>
                  <Descriptions.Item label="Ajustes ingresos no gravados">
                    {bs(d.ajustesIngresosNoGravados)}
                  </Descriptions.Item>
                  <Descriptions.Item label="Utilidad neta imponible">
                    {bs(d.utilidadNetaImponible)}
                  </Descriptions.Item>
                  <Descriptions.Item label="Pérdidas compensables">
                    {bs(d.perdidasCompensables)}
                  </Descriptions.Item>
                  <Descriptions.Item label="Base imponible">{bs(d.baseImponible)}</Descriptions.Item>
                </Descriptions>
              </Card>
            )}
          </Col>

          <Col xs={24} lg={8}>
            <Card title="Resultado" style={{ background: COLORS.mint, borderRadius: 18 }}>
              <Space direction="vertical" size={12} style={{ width: "100%" }}>
                <div>
                  <Text style={{ color: COLORS.textSecondary, fontSize: 12, textTransform: "uppercase", letterSpacing: 0.4 }}>
                    Impuesto determinado
                  </Text>
                  <Title level={2} style={{ margin: "4px 0 0", color: COLORS.ink }}>
                    {bs(d.impuestoDeterminado)}
                  </Title>
                </div>
                {d.saldoAFavorPeriodo !== null && d.saldoAFavorPeriodo > 0 && (
                  <div>
                    <Text style={{ color: COLORS.textSecondary, fontSize: 12, textTransform: "uppercase", letterSpacing: 0.4 }}>
                      Saldo a favor del periodo
                    </Text>
                    <Title level={4} style={{ margin: "4px 0 0", color: COLORS.forest }}>
                      {bs(d.saldoAFavorPeriodo)}
                    </Title>
                  </div>
                )}
              </Space>
            </Card>
          </Col>
        </Row>
      </div>
    </>
  );
}
