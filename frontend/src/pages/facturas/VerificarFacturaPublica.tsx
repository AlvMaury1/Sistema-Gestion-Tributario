import { Alert, Card, Col, Descriptions, Divider, Row, Skeleton, Tag, Typography } from "antd";
import { CheckCircleOutlined, CloseCircleOutlined } from "@ant-design/icons";
import { useEffect, useState } from "react";
import { useParams } from "react-router-dom";
import dayjs from "dayjs";
import { PublicShell } from "../../components/PublicShell";
import { publicHttpClient, extractErrorMessage } from "../../providers/httpClient";
import { COLORS } from "../../theme";
import type { VerificacionFacturaPublica } from "../../types/api";

const { Title, Text } = Typography;

export function VerificarFacturaPublica() {
  const { cuf } = useParams<{ cuf: string }>();
  const [data, setData] = useState<VerificacionFacturaPublica | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    if (!cuf) return;
    (async () => {
      try {
        const { data } = await publicHttpClient.get<VerificacionFacturaPublica>(
          `/public/verificar-factura/${cuf}`
        );
        setData(data);
      } catch (err) {
        setError(extractErrorMessage(err, "No se encontró la factura con el CUF proporcionado"));
      } finally {
        setLoading(false);
      }
    })();
  }, [cuf]);

  return (
    <PublicShell eyebrow="Verificación pública">
      <Card style={{ borderRadius: 22 }}>
        {loading ? (
          <Skeleton active paragraph={{ rows: 8 }} />
        ) : error ? (
          <div style={{ textAlign: "center", padding: "24px 0" }}>
            <CloseCircleOutlined style={{ fontSize: 48, color: COLORS.red }} />
            <Title level={3} style={{ marginTop: 12 }}>
              Factura no encontrada
            </Title>
            <Text style={{ color: COLORS.textSecondary }}>{error}</Text>
          </div>
        ) : data ? (
          <>
            <Row justify="space-between" align="middle" style={{ marginBottom: 20 }}>
              <div>
                <p className="eyebrow">Factura oficial</p>
                <Title level={2} className="display-title" style={{ margin: "4px 0" }}>
                  Factura #{data.numero}
                </Title>
                <Text style={{ color: COLORS.textSecondary }}>
                  Emitida el {dayjs(data.fechaEmision).format("DD/MM/YYYY HH:mm")}
                </Text>
              </div>
              <Tag
                icon={data.estado === "VIGENTE" ? <CheckCircleOutlined /> : <CloseCircleOutlined />}
                color={data.estado === "VIGENTE" ? "green" : "red"}
                style={{ fontSize: 15, padding: "8px 16px" }}
              >
                {data.estado === "VIGENTE" ? "Factura válida" : "Factura anulada"}
              </Tag>
            </Row>

            <Divider />

            <Row gutter={16}>
              <Col xs={24} md={12}>
                <p className="eyebrow">Emisor</p>
                <div style={{ marginBottom: 16 }}>
                  <div style={{ fontSize: 16, fontWeight: 600 }}>{data.emisorRazonSocial}</div>
                  <div style={{ color: COLORS.textSecondary }}>NIT {data.emisorNit}</div>
                </div>
              </Col>
              <Col xs={24} md={12}>
                <p className="eyebrow">Receptor</p>
                <div style={{ marginBottom: 16 }}>
                  <div style={{ fontSize: 16, fontWeight: 600 }}>{data.receptorRazonSocial}</div>
                  <div style={{ color: COLORS.textSecondary }}>NIT/Doc {data.receptorNit}</div>
                </div>
              </Col>
            </Row>

            <Descriptions column={2} bordered size="small" style={{ marginTop: 8 }}>
              <Descriptions.Item label="CUF" span={2}>
                <Text code copyable style={{ wordBreak: "break-all" }}>
                  {data.cuf}
                </Text>
              </Descriptions.Item>
              <Descriptions.Item label="Subtotal">
                Bs {data.subtotal.toLocaleString("es-BO", { minimumFractionDigits: 2 })}
              </Descriptions.Item>
              <Descriptions.Item label="Base IVA">
                Bs {data.importeBaseIva.toLocaleString("es-BO", { minimumFractionDigits: 2 })}
              </Descriptions.Item>
              <Descriptions.Item label="IVA 13%">
                Bs {data.importeIva.toLocaleString("es-BO", { minimumFractionDigits: 2 })}
              </Descriptions.Item>
              <Descriptions.Item label="Moneda">{data.moneda}</Descriptions.Item>
              <Descriptions.Item label="Total" span={2}>
                <Text strong style={{ fontSize: 20, color: COLORS.forest }}>
                  Bs {data.total.toLocaleString("es-BO", { minimumFractionDigits: 2 })}
                </Text>
              </Descriptions.Item>
            </Descriptions>

            <Alert
              type="info"
              showIcon
              style={{ marginTop: 20 }}
              message="Esta factura contribuye al desarrollo del país. El uso ilícito de la misma será sancionado según Ley."
            />
          </>
        ) : null}
      </Card>
    </PublicShell>
  );
}
