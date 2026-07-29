import { Alert, Button, Card, Descriptions, Divider, Input, Space, Tag, Typography, message } from "antd";
import { SearchOutlined } from "@ant-design/icons";
import { useState } from "react";
import dayjs from "dayjs";
import { PublicShell } from "../../components/PublicShell";
import { publicHttpClient, extractErrorMessage } from "../../providers/httpClient";
import { COLORS } from "../../theme";
import type { EstadoSolicitud, SolicitudResponse } from "../../types/api";

const { Title, Paragraph } = Typography;

const estadoColor: Record<EstadoSolicitud, string> = {
  PENDIENTE: "gold",
  OBSERVADA: "orange",
  APROBADA: "green",
  RECHAZADA: "red",
};

const estadoTexto: Record<EstadoSolicitud, string> = {
  PENDIENTE: "En cola de revisión",
  OBSERVADA: "Requiere ajustes",
  APROBADA: "Aprobada",
  RECHAZADA: "Rechazada",
};

export function ConsultaSolicitudPublica() {
  const [numero, setNumero] = useState("");
  const [buscando, setBuscando] = useState(false);
  const [solicitud, setSolicitud] = useState<SolicitudResponse | null>(null);
  const [messageApi, contextHolder] = message.useMessage();

  const consultar = async () => {
    if (!numero.trim()) {
      messageApi.warning("Ingrese el número de trámite");
      return;
    }
    setBuscando(true);
    try {
      const { data } = await publicHttpClient.get<SolicitudResponse>(
        `/public/solicitudes/${numero.trim()}`
      );
      setSolicitud(data);
    } catch (err) {
      setSolicitud(null);
      messageApi.error(extractErrorMessage(err, "No se encontró el trámite indicado"));
    } finally {
      setBuscando(false);
    }
  };

  return (
    <PublicShell eyebrow="Consulta de trámite" narrow>
      {contextHolder}
      <Card style={{ borderRadius: 22 }}>
        <p className="eyebrow">Estado de solicitud</p>
        <Title level={2} className="display-title" style={{ margin: "4px 0 6px" }}>
          Consultar mi trámite
        </Title>
        <Paragraph style={{ color: COLORS.textSecondary }}>
          Ingrese el número de trámite que le fue entregado al enviar la solicitud
          (formato SOL-AAAA-NNNNNN).
        </Paragraph>

        <Space.Compact style={{ width: "100%", marginTop: 12 }}>
          <Input
            placeholder="SOL-2026-000123"
            value={numero}
            onChange={(e) => setNumero(e.target.value.toUpperCase())}
            onPressEnter={consultar}
            size="large"
            prefix={<SearchOutlined />}
          />
          <Button type="primary" size="large" onClick={consultar} loading={buscando}>
            Consultar
          </Button>
        </Space.Compact>

        {solicitud && (
          <>
            <Divider />
            <div style={{ display: "flex", justifyContent: "space-between", alignItems: "center" }}>
              <div>
                <p className="eyebrow">Trámite</p>
                <Title level={3} style={{ margin: "2px 0" }}>
                  {solicitud.numeroTramite}
                </Title>
              </div>
              <Tag color={estadoColor[solicitud.estado]} style={{ fontSize: 14, padding: "6px 14px" }}>
                {estadoTexto[solicitud.estado]}
              </Tag>
            </div>

            {solicitud.estado === "OBSERVADA" && solicitud.observaciones && (
              <Alert
                type="warning"
                showIcon
                style={{ marginTop: 16 }}
                message="Observaciones del administrador"
                description={solicitud.observaciones}
              />
            )}
            {solicitud.estado === "RECHAZADA" && solicitud.observaciones && (
              <Alert
                type="error"
                showIcon
                style={{ marginTop: 16 }}
                message="Motivo del rechazo"
                description={solicitud.observaciones}
              />
            )}
            {solicitud.estado === "APROBADA" && (
              <Alert
                type="success"
                showIcon
                style={{ marginTop: 16 }}
                message="Solicitud aprobada"
                description="El administrador tributario le entregará sus credenciales de acceso al portal."
              />
            )}

            <Descriptions column={2} bordered size="small" style={{ marginTop: 20 }}>
              <Descriptions.Item label="NIT asignado">
                {solicitud.nitSolicitado ?? "Pendiente de asignación"}
              </Descriptions.Item>
              <Descriptions.Item label="Denominación">{solicitud.denominacion}</Descriptions.Item>
              <Descriptions.Item label="Régimen">
                {solicitud.regimenNombre ?? "Se asignará al aprobar"}
              </Descriptions.Item>
              <Descriptions.Item label="Categoría">
                {solicitud.categoriaNombre ?? "Se asignará al aprobar"}
              </Descriptions.Item>
              <Descriptions.Item label="Fecha de envío">
                {dayjs(solicitud.fechaEnvio).format("DD/MM/YYYY HH:mm")}
              </Descriptions.Item>
              <Descriptions.Item label="Última actualización">
                {solicitud.fechaResolucion
                  ? dayjs(solicitud.fechaResolucion).format("DD/MM/YYYY HH:mm")
                  : "En espera"}
              </Descriptions.Item>
            </Descriptions>
          </>
        )}
      </Card>
    </PublicShell>
  );
}
