import { Card, Col, DatePicker, Empty, Input, Row, Select, Space, Table, Tag, message } from "antd";
import { AuditOutlined, ClockCircleOutlined, HistoryOutlined } from "@ant-design/icons";
import { useEffect, useMemo, useState } from "react";
import dayjs, { Dayjs } from "dayjs";
import { PageHeader } from "../../components/PageHeader";
import { MetricCard } from "../../components/MetricCard";
import { api } from "../../providers/dataProvider";
import { extractErrorMessage } from "../../providers/httpClient";
import { COLORS } from "../../theme";
import type { AccionAuditoria, AuditoriaResponse, PageResponse } from "../../types/api";

const accionColor: Record<AccionAuditoria, string> = {
  CREAR: "green",
  ACTUALIZAR: "blue",
  ELIMINAR: "red",
  LOGIN: "cyan",
  LOGOUT: "default",
  CAMBIO_ESTADO: "gold",
};

export function AuditoriaList() {
  const [filtros, setFiltros] = useState<{
    username?: string;
    entidad?: string;
    accion?: AccionAuditoria;
    desde?: Dayjs;
    hasta?: Dayjs;
  }>({});
  const [pagination, setPagination] = useState({ page: 0, size: 15 });
  const [data, setData] = useState<PageResponse<AuditoriaResponse> | null>(null);
  const [loading, setLoading] = useState(false);
  const [ultimasHoras, setUltimasHoras] = useState({ dia: 0, semana: 0 });
  const [messageApi, contextHolder] = message.useMessage();

  const cargar = async () => {
    setLoading(true);
    try {
      const params: Record<string, any> = {
        page: pagination.page,
        size: pagination.size,
        sort: "fecha,desc",
      };
      if (filtros.username) params.username = filtros.username;
      if (filtros.entidad) params.entidad = filtros.entidad;
      if (filtros.accion) params.accion = filtros.accion;
      if (filtros.desde) params.desde = filtros.desde.toISOString();
      if (filtros.hasta) params.hasta = filtros.hasta.toISOString();
      const { data } = await api.get<PageResponse<AuditoriaResponse>>("/audit-log", { params });
      setData(data);
    } catch (err) {
      messageApi.error(extractErrorMessage(err, "No se pudo cargar la bitácora"));
    } finally {
      setLoading(false);
    }
  };

  const cargarMetricas = async () => {
    try {
      const [dRes, sRes] = await Promise.all([
        api.get<PageResponse<AuditoriaResponse>>("/audit-log", {
          params: { page: 0, size: 1, desde: dayjs().subtract(24, "hour").toISOString() },
        }),
        api.get<PageResponse<AuditoriaResponse>>("/audit-log", {
          params: { page: 0, size: 1, desde: dayjs().subtract(7, "day").toISOString() },
        }),
      ]);
      setUltimasHoras({ dia: dRes.data.totalElementos, semana: sRes.data.totalElementos });
    } catch {
      /* silencioso */
    }
  };

  useEffect(() => {
    cargar();
  }, [pagination.page, pagination.size, filtros.accion, filtros.desde, filtros.hasta]);

  useEffect(() => {
    cargarMetricas();
  }, []);

  const acciones = useMemo(
    () =>
      (Object.keys(accionColor) as AccionAuditoria[]).map((k) => ({ value: k, label: k })),
    []
  );

  return (
    <>
      {contextHolder}
      <PageHeader
        eyebrow="Seguridad"
        title="Bitácora de auditoría"
        subtitle="Historial inmutable de accesos y cambios sobre entidades sensibles."
      />
      <div className="tributario-page-content">
        <Row gutter={[16, 16]} style={{ marginBottom: 16 }}>
          <Col xs={24} sm={12} lg={8}>
            <MetricCard
              tone="forest"
              icon={<ClockCircleOutlined />}
              eyebrow="Actividad"
              title="Últimas 24 h"
              value={ultimasHoras.dia}
              hint="Eventos registrados"
            />
          </Col>
          <Col xs={24} sm={12} lg={8}>
            <MetricCard
              tone="amber"
              icon={<HistoryOutlined />}
              eyebrow="Semana"
              title="Últimos 7 días"
              value={ultimasHoras.semana}
              hint="Eventos registrados"
            />
          </Col>
          <Col xs={24} sm={12} lg={8}>
            <MetricCard
              tone="ink"
              icon={<AuditOutlined />}
              eyebrow="Total"
              title="Bitácora completa"
              value={data?.totalElementos ?? 0}
              hint="Todos los eventos"
            />
          </Col>
        </Row>

        <Card style={{ marginBottom: 16 }}>
          <Space wrap size={12}>
            <Input
              placeholder="Usuario"
              style={{ width: 160 }}
              allowClear
              value={filtros.username}
              onChange={(e) => setFiltros({ ...filtros, username: e.target.value || undefined })}
              onPressEnter={cargar}
            />
            <Input
              placeholder="Entidad (ej. Contribuyente)"
              style={{ width: 220 }}
              allowClear
              value={filtros.entidad}
              onChange={(e) => setFiltros({ ...filtros, entidad: e.target.value || undefined })}
              onPressEnter={cargar}
            />
            <Select
              placeholder="Acción"
              style={{ width: 160 }}
              allowClear
              value={filtros.accion}
              onChange={(v) => setFiltros({ ...filtros, accion: v })}
              options={acciones}
            />
            <DatePicker
              placeholder="Desde"
              showTime
              value={filtros.desde}
              onChange={(v) => setFiltros({ ...filtros, desde: v ?? undefined })}
            />
            <DatePicker
              placeholder="Hasta"
              showTime
              value={filtros.hasta}
              onChange={(v) => setFiltros({ ...filtros, hasta: v ?? undefined })}
            />
            <a onClick={cargar} style={{ color: COLORS.forest, fontWeight: 600 }}>
              Aplicar filtros
            </a>
          </Space>
        </Card>

        <Card>
          <Table<AuditoriaResponse>
            rowKey="id"
            loading={loading}
            dataSource={data?.contenido ?? []}
            locale={{ emptyText: <Empty description="Sin eventos registrados" /> }}
            pagination={{
              current: pagination.page + 1,
              pageSize: pagination.size,
              total: data?.totalElementos ?? 0,
              showSizeChanger: true,
              showTotal: (t) => `${t} eventos`,
              onChange: (p, s) => setPagination({ page: p - 1, size: s }),
            }}
            expandable={{
              rowExpandable: (r) => !!(r.valoresPrevios || r.valoresNuevos),
              expandedRowRender: (r) => (
                <Row gutter={16}>
                  <Col span={12}>
                    <p className="eyebrow">Valores previos</p>
                    <pre
                      style={{
                        margin: 0,
                        padding: 12,
                        background: COLORS.paperDeep,
                        borderRadius: 8,
                        fontSize: 11,
                        maxHeight: 260,
                        overflow: "auto",
                      }}
                    >
                      {r.valoresPrevios ?? "—"}
                    </pre>
                  </Col>
                  <Col span={12}>
                    <p className="eyebrow">Valores nuevos</p>
                    <pre
                      style={{
                        margin: 0,
                        padding: 12,
                        background: COLORS.mint,
                        borderRadius: 8,
                        fontSize: 11,
                        maxHeight: 260,
                        overflow: "auto",
                      }}
                    >
                      {r.valoresNuevos ?? "—"}
                    </pre>
                  </Col>
                </Row>
              ),
            }}
            columns={[
              {
                title: "Fecha",
                dataIndex: "fecha",
                width: 160,
                render: (v: string) => dayjs(v).format("DD/MM/YYYY HH:mm:ss"),
              },
              {
                title: "Usuario",
                dataIndex: "username",
                width: 160,
                render: (v: string | null) => (v ? `@${v}` : "sistema"),
              },
              {
                title: "Acción",
                dataIndex: "accion",
                width: 140,
                render: (v: AccionAuditoria) => <Tag color={accionColor[v]}>{v}</Tag>,
              },
              {
                title: "Entidad",
                width: 200,
                render: (_, r) => (
                  <span>
                    <strong>{r.entidad}</strong>
                    {r.entidadId && (
                      <span style={{ color: COLORS.textSecondary, marginLeft: 6 }}>
                        #{r.entidadId}
                      </span>
                    )}
                  </span>
                ),
              },
              {
                title: "IP",
                dataIndex: "ipOrigen",
                width: 140,
                render: (v: string | null) => v ?? "—",
              },
            ]}
          />
        </Card>
      </div>
    </>
  );
}
