import { Button, Card, Empty, Select, Space, Table, Tag, message } from "antd";
import {
  CheckCircleOutlined,
  EyeOutlined,
  FileSearchOutlined,
  StopOutlined,
  ThunderboltOutlined,
} from "@ant-design/icons";
import { useEffect, useState } from "react";
import dayjs from "dayjs";
import { PageHeader } from "../../components/PageHeader";
import { api } from "../../providers/dataProvider";
import { extractErrorMessage } from "../../providers/httpClient";
import type {
  AlertaResponse,
  EstadoAlerta,
  PageResponse,
  ReglaInconsistencia,
  SeveridadAlerta,
} from "../../types/api";
import { AlertaDescartarModal } from "./AlertaDescartarModal";
import { AlertaEnRevisionModal } from "./AlertaEnRevisionModal";
import { OrdenEmitirModal } from "./OrdenEmitirModal";
import { useIdentity } from "../../hooks/useIdentity";

const severidadColor: Record<SeveridadAlerta, string> = {
  ALTA: "red",
  MEDIA: "orange",
  BAJA: "blue",
};

const estadoColor: Record<EstadoAlerta, string> = {
  ABIERTA: "gold",
  EN_REVISION: "blue",
  DESCARTADA: "default",
  CONVERTIDA: "green",
};

const reglaLabel: Record<ReglaInconsistencia, string> = {
  OMISO_DECLARACION: "Omiso de declaración",
  DEBITO_INCONSISTENTE: "Débito inconsistente",
  CREDITO_SIN_RESPALDO: "Crédito sin respaldo",
  CEROS_CONSECUTIVOS: "Ceros consecutivos",
};

const bs = (v: number | null) =>
  v === null || v === undefined
    ? "—"
    : new Intl.NumberFormat("es-BO", { style: "currency", currency: "BOB" }).format(Number(v));

export function AlertaList() {
  const { esAdmin } = useIdentity();
  const [filtros, setFiltros] = useState<{
    regla?: ReglaInconsistencia;
    severidad?: SeveridadAlerta;
    estado?: EstadoAlerta;
  }>({});
  const [pagination, setPagination] = useState({ page: 0, size: 10 });
  const [data, setData] = useState<PageResponse<AlertaResponse> | null>(null);
  const [loading, setLoading] = useState(false);
  const [detectando, setDetectando] = useState(false);
  const [descartarOpen, setDescartarOpen] = useState(false);
  const [revisionOpen, setRevisionOpen] = useState(false);
  const [ordenOpen, setOrdenOpen] = useState(false);
  const [alertaSel, setAlertaSel] = useState<AlertaResponse | null>(null);
  const [messageApi, contextHolder] = message.useMessage();

  const cargar = async () => {
    setLoading(true);
    try {
      const params: Record<string, any> = {
        page: pagination.page,
        size: pagination.size,
        sort: "fechaDeteccion,desc",
      };
      if (filtros.regla) params.regla = filtros.regla;
      if (filtros.severidad) params.severidad = filtros.severidad;
      if (filtros.estado) params.estado = filtros.estado;
      const { data } = await api.get<PageResponse<AlertaResponse>>("/fiscalizacion/alertas", { params });
      setData(data);
    } catch (err) {
      messageApi.error(extractErrorMessage(err, "No se pudieron cargar las alertas"));
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    cargar();
  }, [pagination.page, pagination.size, filtros.regla, filtros.severidad, filtros.estado]);

  const detectar = async () => {
    setDetectando(true);
    try {
      const { data } = await api.post("/fiscalizacion/alertas/detectar");
      messageApi.success(
        `Motor ejecutado · ${data.alertasCreadas} nuevas · ${data.alertasExistentes} existentes`
      );
      cargar();
    } catch (err) {
      messageApi.error(extractErrorMessage(err, "El motor no pudo ejecutarse"));
    } finally {
      setDetectando(false);
    }
  };

  return (
    <>
      {contextHolder}
      <PageHeader
        eyebrow="Fiscalización"
        title="Alertas de inconsistencias"
        subtitle="Motor de reglas sobre declaraciones y ventas del periodo."
        extra={
          esAdmin && (
            <Button
              type="primary"
              icon={<ThunderboltOutlined />}
              loading={detectando}
              onClick={detectar}
            >
              Ejecutar detección
            </Button>
          )
        }
      />
      <div className="tributario-page-content">
        <Card style={{ marginBottom: 16 }}>
          <Space wrap size={12}>
            <Select
              placeholder="Regla"
              style={{ width: 220 }}
              allowClear
              value={filtros.regla}
              onChange={(v) => setFiltros({ ...filtros, regla: v })}
              options={(Object.keys(reglaLabel) as ReglaInconsistencia[]).map((k) => ({
                value: k,
                label: reglaLabel[k],
              }))}
            />
            <Select
              placeholder="Severidad"
              style={{ width: 160 }}
              allowClear
              value={filtros.severidad}
              onChange={(v) => setFiltros({ ...filtros, severidad: v })}
              options={[
                { value: "ALTA", label: "Alta" },
                { value: "MEDIA", label: "Media" },
                { value: "BAJA", label: "Baja" },
              ]}
            />
            <Select
              placeholder="Estado"
              style={{ width: 180 }}
              allowClear
              value={filtros.estado}
              onChange={(v) => setFiltros({ ...filtros, estado: v })}
              options={[
                { value: "ABIERTA", label: "Abierta" },
                { value: "EN_REVISION", label: "En revisión" },
                { value: "DESCARTADA", label: "Descartada" },
                { value: "CONVERTIDA", label: "Convertida" },
              ]}
            />
            <Button onClick={() => setFiltros({})}>Limpiar</Button>
          </Space>
        </Card>

        <Card>
          <Table<AlertaResponse>
            rowKey="id"
            loading={loading}
            dataSource={data?.contenido ?? []}
            locale={{ emptyText: <Empty description="Sin alertas registradas" /> }}
            pagination={{
              current: pagination.page + 1,
              pageSize: pagination.size,
              total: data?.totalElementos ?? 0,
              showSizeChanger: true,
              showTotal: (t) => `${t} alertas`,
              onChange: (p, s) => setPagination({ page: p - 1, size: s }),
            }}
            columns={[
              {
                title: "Contribuyente",
                width: 220,
                render: (_, r) => (
                  <div>
                    <div style={{ fontWeight: 600 }}>{r.contribuyenteDenominacion}</div>
                    <div style={{ fontSize: 12, color: "#687774" }}>NIT {r.contribuyenteNit}</div>
                  </div>
                ),
              },
              {
                title: "Impuesto · periodo",
                width: 160,
                render: (_, r) =>
                  r.impuestoCodigo
                    ? `${r.impuestoCodigo} · ${String(r.numeroPeriodo ?? 0).padStart(2, "0")}/${r.anio}`
                    : "—",
              },
              {
                title: "Regla",
                width: 200,
                render: (_, r) => reglaLabel[r.regla],
              },
              {
                title: "Severidad",
                dataIndex: "severidad",
                width: 110,
                render: (v: SeveridadAlerta) => <Tag color={severidadColor[v]}>{v}</Tag>,
              },
              {
                title: "Diferencia",
                dataIndex: "diferencia",
                width: 140,
                align: "right",
                render: (v: number | null) => bs(v),
              },
              {
                title: "Detalle",
                dataIndex: "detalle",
                ellipsis: true,
                render: (v: string | null) => v ?? "—",
              },
              {
                title: "Estado",
                dataIndex: "estado",
                width: 130,
                render: (v: EstadoAlerta) => <Tag color={estadoColor[v]}>{v}</Tag>,
              },
              {
                title: "Detección",
                dataIndex: "fechaDeteccion",
                width: 150,
                render: (v: string) => dayjs(v).format("DD/MM/YYYY HH:mm"),
              },
              {
                title: "Acciones",
                width: 260,
                render: (_, row) => {
                  const activa = row.estado === "ABIERTA" || row.estado === "EN_REVISION";
                  return (
                    <Space size={4}>
                      {activa && (
                        <>
                          <Button
                            size="small"
                            icon={<EyeOutlined />}
                            onClick={() => {
                              setAlertaSel(row);
                              setRevisionOpen(true);
                            }}
                          >
                            Revisar
                          </Button>
                          <Button
                            size="small"
                            danger
                            icon={<StopOutlined />}
                            onClick={() => {
                              setAlertaSel(row);
                              setDescartarOpen(true);
                            }}
                          >
                            Descartar
                          </Button>
                          {esAdmin && (
                            <Button
                              type="primary"
                              size="small"
                              icon={<FileSearchOutlined />}
                              onClick={() => {
                                setAlertaSel(row);
                                setOrdenOpen(true);
                              }}
                            >
                              OV
                            </Button>
                          )}
                        </>
                      )}
                      {!activa && (
                        <Tag icon={<CheckCircleOutlined />} color="default">
                          Cerrada
                        </Tag>
                      )}
                    </Space>
                  );
                },
              },
            ]}
          />
        </Card>
      </div>

      <AlertaDescartarModal
        open={descartarOpen}
        alertaId={alertaSel?.id ?? null}
        onClose={() => setDescartarOpen(false)}
        onDone={() => {
          setDescartarOpen(false);
          setAlertaSel(null);
          cargar();
        }}
      />
      <AlertaEnRevisionModal
        open={revisionOpen}
        alertaId={alertaSel?.id ?? null}
        onClose={() => setRevisionOpen(false)}
        onDone={() => {
          setRevisionOpen(false);
          setAlertaSel(null);
          cargar();
        }}
      />
      <OrdenEmitirModal
        open={ordenOpen}
        alerta={alertaSel}
        onClose={() => setOrdenOpen(false)}
        onDone={() => {
          setOrdenOpen(false);
          setAlertaSel(null);
          cargar();
        }}
      />
    </>
  );
}
