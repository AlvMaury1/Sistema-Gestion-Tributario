import {
  Alert,
  Button,
  Card,
  Checkbox,
  Col,
  Descriptions,
  Divider,
  Form,
  Input,
  List,
  Modal,
  Row,
  Select,
  Skeleton,
  Space,
  Table,
  Tag,
  Typography,
  message,
} from "antd";
import {
  CheckOutlined,
  CopyOutlined,
  ExclamationCircleOutlined,
  StopOutlined,
  ThunderboltOutlined,
} from "@ant-design/icons";
import { useEffect, useMemo, useState } from "react";
import { useNavigate, useParams } from "react-router-dom";
import dayjs from "dayjs";
import { PageHeader } from "../../components/PageHeader";
import { api } from "../../providers/dataProvider";
import { extractErrorMessage } from "../../providers/httpClient";
import { COLORS } from "../../theme";
import type {
  AprobacionResponse,
  CatalogoItem,
  CierreGestion,
  EstadoSolicitud,
  GerenciaDistrital,
  NitSugeridoResponse,
  SolicitudActividadInput,
  SolicitudAprobacionRequest,
  SolicitudResponse,
} from "../../types/api";

const { Title, Text, Paragraph } = Typography;

const estadoColor: Record<EstadoSolicitud, string> = {
  PENDIENTE: "gold",
  OBSERVADA: "orange",
  APROBADA: "green",
  RECHAZADA: "red",
};

const gerenciasOptions: { label: string; value: GerenciaDistrital }[] = [
  { label: "La Paz", value: "LA_PAZ" },
  { label: "El Alto", value: "EL_ALTO" },
  { label: "Cochabamba", value: "COCHABAMBA" },
  { label: "Santa Cruz", value: "SANTA_CRUZ" },
  { label: "Oruro", value: "ORURO" },
  { label: "Potosí", value: "POTOSI" },
  { label: "Chuquisaca", value: "CHUQUISACA" },
  { label: "Tarija", value: "TARIJA" },
  { label: "Beni", value: "BENI" },
  { label: "Pando", value: "PANDO" },
  { label: "GRACO Nacional", value: "GRACO_NACIONAL" },
];

const cierresOptions: { label: string; value: CierreGestion }[] = [
  { label: "Marzo (industrial)", value: "MARZO" },
  { label: "Junio (agropecuario / bancario)", value: "JUNIO" },
  { label: "Septiembre (comercio / servicios)", value: "SEPTIEMBRE" },
  { label: "Diciembre (general)", value: "DICIEMBRE" },
];

export function SolicitudShow() {
  const { id } = useParams<{ id: string }>();
  const navigate = useNavigate();
  const [solicitud, setSolicitud] = useState<SolicitudResponse | null>(null);
  const [loading, setLoading] = useState(true);
  const [modalAprobar, setModalAprobar] = useState(false);
  const [modalObservar, setModalObservar] = useState(false);
  const [modalRechazar, setModalRechazar] = useState(false);
  const [modalCredenciales, setModalCredenciales] = useState<AprobacionResponse | null>(null);
  const [messageApi, contextHolder] = message.useMessage();

  const cargar = async () => {
    setLoading(true);
    try {
      const { data } = await api.get<SolicitudResponse>(`/solicitudes/${id}`);
      setSolicitud(data);
    } catch (err) {
      messageApi.error(extractErrorMessage(err, "No se pudo cargar la solicitud"));
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    cargar();
  }, [id]);

  const copiar = (texto: string, etiqueta: string) => {
    navigator.clipboard.writeText(texto);
    messageApi.success(`${etiqueta} copiado`);
  };

  if (loading || !solicitud) {
    return (
      <>
        <PageHeader title="Solicitud" breadcrumbs={[{ label: "Solicitudes", path: "/solicitudes" }]} />
        <div className="tributario-page-content">
          <Card>
            <Skeleton active paragraph={{ rows: 6 }} />
          </Card>
        </div>
      </>
    );
  }

  const puedeResolver = solicitud.estado === "PENDIENTE" || solicitud.estado === "OBSERVADA";
  const subtitulo = solicitud.nitSolicitado
    ? `NIT ${solicitud.nitSolicitado} · ${solicitud.tipoPersona}`
    : `Sin NIT asignado · ${solicitud.tipoPersona}`;

  return (
    <>
      {contextHolder}
      <PageHeader
        eyebrow={solicitud.numeroTramite}
        title={solicitud.denominacion}
        subtitle={subtitulo}
        breadcrumbs={[
          { label: "Solicitudes", path: "/solicitudes" },
          { label: solicitud.numeroTramite },
        ]}
        extra={
          puedeResolver && (
            <Space>
              <Button icon={<ExclamationCircleOutlined />} onClick={() => setModalObservar(true)}>
                Observar
              </Button>
              <Button icon={<StopOutlined />} danger onClick={() => setModalRechazar(true)}>
                Rechazar
              </Button>
              <Button type="primary" icon={<CheckOutlined />} onClick={() => setModalAprobar(true)}>
                Aprobar y asignar NIT
              </Button>
            </Space>
          )
        }
      />
      <div className="tributario-page-content">
        {solicitud.estado === "OBSERVADA" && solicitud.observaciones && (
          <Alert
            type="warning"
            showIcon
            style={{ marginBottom: 16 }}
            message="Observaciones enviadas al ciudadano"
            description={solicitud.observaciones}
          />
        )}
        {solicitud.estado === "RECHAZADA" && solicitud.observaciones && (
          <Alert
            type="error"
            showIcon
            style={{ marginBottom: 16 }}
            message="Motivo del rechazo"
            description={solicitud.observaciones}
          />
        )}
        {solicitud.estado === "APROBADA" && (
          <Alert
            type="success"
            showIcon
            style={{ marginBottom: 16 }}
            message="Solicitud aprobada"
            description={`Contribuyente #${solicitud.contribuyenteGeneradoId} · Usuario #${solicitud.usuarioGeneradoId} · NIT ${solicitud.nitSolicitado}`}
          />
        )}

        <Row gutter={16}>
          <Col xs={24} lg={16}>
            <Card title="Datos del solicitante" style={{ marginBottom: 16 }}>
              <Descriptions column={{ xs: 1, md: 2 }} colon>
                <Descriptions.Item label="Tipo persona">{solicitud.tipoPersona}</Descriptions.Item>
                <Descriptions.Item label="Denominación" span={2}>
                  <Text strong>{solicitud.denominacion}</Text>
                </Descriptions.Item>
                {solicitud.razonSocial && (
                  <Descriptions.Item label="Razón social" span={2}>
                    {solicitud.razonSocial}
                  </Descriptions.Item>
                )}
                {(solicitud.nombres || solicitud.apellidoPaterno) && (
                  <>
                    <Descriptions.Item label="Nombres">{solicitud.nombres ?? "—"}</Descriptions.Item>
                    <Descriptions.Item label="Apellidos">
                      {[solicitud.apellidoPaterno, solicitud.apellidoMaterno].filter(Boolean).join(" ") || "—"}
                    </Descriptions.Item>
                  </>
                )}
                <Descriptions.Item label="Correo">{solicitud.email}</Descriptions.Item>
                <Descriptions.Item label="Teléfono">{solicitud.telefono ?? "—"}</Descriptions.Item>
                <Descriptions.Item label="Documento" span={2}>
                  {solicitud.tipoDocumento ? (
                    <>
                      <Tag>{solicitud.tipoDocumento}</Tag>
                      <Text strong>{solicitud.numeroDocumento}</Text>
                      {solicitud.complementoCi ? <Text> {solicitud.complementoCi}</Text> : null}
                    </>
                  ) : (
                    "—"
                  )}
                </Descriptions.Item>
                <Descriptions.Item label="Domicilio fiscal" span={2}>
                  {solicitud.domicilioFiscal}
                </Descriptions.Item>
                <Descriptions.Item label="Inicio actividades">
                  {dayjs(solicitud.fechaInicioActividades).format("DD/MM/YYYY")}
                </Descriptions.Item>
              </Descriptions>
            </Card>

            {solicitud.estado === "APROBADA" ? (
              <Card title="Asignación tributaria" style={{ marginBottom: 16 }}>
                <Descriptions column={{ xs: 1, md: 2 }} colon style={{ marginBottom: 12 }}>
                  <Descriptions.Item label="NIT asignado">
                    <Text strong>{solicitud.nitSolicitado}</Text>
                  </Descriptions.Item>
                  <Descriptions.Item label="Gerencia distrital">
                    {solicitud.gerenciaDistrital ?? "—"}
                  </Descriptions.Item>
                  <Descriptions.Item label="Régimen">
                    <Tag color="blue">{solicitud.regimenCodigo}</Tag> {solicitud.regimenNombre}
                  </Descriptions.Item>
                  <Descriptions.Item label="Categoría">
                    <Tag>{solicitud.categoriaCodigo}</Tag> {solicitud.categoriaNombre}
                  </Descriptions.Item>
                  <Descriptions.Item label="Cierre gestión">{solicitud.cierreGestion ?? "—"}</Descriptions.Item>
                </Descriptions>
                <Divider style={{ margin: "12px 0" }} />
                <List
                  dataSource={solicitud.actividades}
                  renderItem={(a) => (
                    <List.Item>
                      <List.Item.Meta
                        title={
                          <Space>
                            <Tag>{a.actividadCodigo}</Tag>
                            <Text>{a.actividadDescripcion}</Text>
                            {a.esPrincipal && <Tag color="green">Principal</Tag>}
                          </Space>
                        }
                      />
                    </List.Item>
                  )}
                />
              </Card>
            ) : (
              <Card title="Asignación tributaria" style={{ marginBottom: 16 }}>
                <Alert
                  type="info"
                  showIcon
                  message="Pendiente de asignación"
                  description="El NIT, régimen, categoría, cierre de gestión, gerencia distrital y actividades económicas se asignan al aprobar la solicitud."
                />
              </Card>
            )}
          </Col>

          <Col xs={24} lg={8}>
            <Card title="Trazabilidad" style={{ marginBottom: 16 }}>
              <Space direction="vertical" size={14} style={{ width: "100%" }}>
                <div>
                  <div style={{ color: COLORS.textSecondary, fontSize: 12, textTransform: "uppercase", letterSpacing: 0.4 }}>
                    Estado
                  </div>
                  <Tag color={estadoColor[solicitud.estado]} style={{ fontSize: 13, padding: "4px 12px", marginTop: 4 }}>
                    {solicitud.estado}
                  </Tag>
                </div>
                <div>
                  <div style={{ color: COLORS.textSecondary, fontSize: 12, textTransform: "uppercase", letterSpacing: 0.4 }}>
                    Fecha envío
                  </div>
                  <div>{dayjs(solicitud.fechaEnvio).format("DD/MM/YYYY HH:mm")}</div>
                </div>
                {solicitud.fechaResolucion && (
                  <div>
                    <div style={{ color: COLORS.textSecondary, fontSize: 12, textTransform: "uppercase", letterSpacing: 0.4 }}>
                      Fecha resolución
                    </div>
                    <div>{dayjs(solicitud.fechaResolucion).format("DD/MM/YYYY HH:mm")}</div>
                    <div style={{ color: COLORS.textSecondary, fontSize: 12 }}>
                      por @{solicitud.resueltoPorUsername ?? "—"}
                    </div>
                  </div>
                )}
                {solicitud.contribuyenteGeneradoId && (
                  <Button
                    block
                    type="primary"
                    onClick={() => navigate(`/contribuyentes/${solicitud.contribuyenteGeneradoId}`)}
                  >
                    Ver contribuyente generado
                  </Button>
                )}
              </Space>
            </Card>
          </Col>
        </Row>
      </div>

      <AprobarModal
        open={modalAprobar}
        onClose={() => setModalAprobar(false)}
        onDone={(resp) => {
          setModalAprobar(false);
          setModalCredenciales(resp);
          cargar();
        }}
        solicitudId={solicitud.id}
        tipoDocumento={solicitud.tipoDocumento}
        numeroDocumento={solicitud.numeroDocumento}
      />
      <ObservarModal
        open={modalObservar}
        onClose={() => setModalObservar(false)}
        onDone={() => {
          setModalObservar(false);
          cargar();
        }}
        solicitudId={solicitud.id}
      />
      <RechazarModal
        open={modalRechazar}
        onClose={() => setModalRechazar(false)}
        onDone={() => {
          setModalRechazar(false);
          cargar();
        }}
        solicitudId={solicitud.id}
      />
      {modalCredenciales && (
        <Modal
          open
          title="Credenciales del nuevo contribuyente"
          onCancel={() => setModalCredenciales(null)}
          onOk={() => setModalCredenciales(null)}
          okText="Ya las entregué"
          cancelButtonProps={{ style: { display: "none" } }}
          width={520}
        >
          <Alert
            type="warning"
            showIcon
            message="Cópielas y entréguelas al ciudadano por canal seguro. No podrán volver a mostrarse."
            style={{ marginBottom: 16 }}
          />
          <Descriptions column={1} bordered size="small">
            <Descriptions.Item label="NIT asignado">
              <Space>
                <Text strong>{modalCredenciales.nit}</Text>
                <Button
                  size="small"
                  icon={<CopyOutlined />}
                  onClick={() => copiar(modalCredenciales.nit, "NIT")}
                />
              </Space>
            </Descriptions.Item>
            <Descriptions.Item label="Usuario">
              <Space>
                <Text strong>{modalCredenciales.username}</Text>
                <Button
                  size="small"
                  icon={<CopyOutlined />}
                  onClick={() => copiar(modalCredenciales.username, "Usuario")}
                />
              </Space>
            </Descriptions.Item>
            <Descriptions.Item label="Contraseña temporal">
              <Space>
                <Text code strong style={{ fontSize: 15 }}>
                  {modalCredenciales.passwordTemporal}
                </Text>
                <Button
                  size="small"
                  icon={<CopyOutlined />}
                  onClick={() => copiar(modalCredenciales.passwordTemporal, "Contraseña")}
                />
              </Space>
            </Descriptions.Item>
          </Descriptions>
          <Paragraph style={{ marginTop: 12, color: COLORS.textSecondary, fontSize: 13 }}>
            Se generaron {modalCredenciales.obligacionesGeneradasIds.length} obligación(es) según el
            régimen aprobado.
          </Paragraph>
        </Modal>
      )}
    </>
  );
}

interface ModalProps {
  open: boolean;
  onClose: () => void;
  solicitudId: number;
}

interface ActividadFila {
  key: number;
  id: number;
  codigo: string;
  nombre: string;
  esPrincipal: boolean;
}

function AprobarModal({
  open,
  onClose,
  onDone,
  solicitudId,
  tipoDocumento,
  numeroDocumento,
}: ModalProps & {
  onDone: (r: AprobacionResponse) => void;
  tipoDocumento: SolicitudResponse["tipoDocumento"];
  numeroDocumento: SolicitudResponse["numeroDocumento"];
}) {
  const [form] = Form.useForm<{
    nitAsignado: string;
    regimenId: number;
    categoriaId: number;
    cierreGestion: CierreGestion;
    gerenciaDistrital: GerenciaDistrital;
    usernameSugerido?: string;
    comentarioInterno?: string;
  }>();
  const [saving, setSaving] = useState(false);
  const [regimenes, setRegimenes] = useState<CatalogoItem[]>([]);
  const [categorias, setCategorias] = useState<CatalogoItem[]>([]);
  const [actividades, setActividades] = useState<CatalogoItem[]>([]);
  const [seleccionadas, setSeleccionadas] = useState<number[]>([]);
  const [principalId, setPrincipalId] = useState<number | undefined>();
  const [cargandoCatalogos, setCargandoCatalogos] = useState(false);
  const [sugerencia, setSugerencia] = useState<NitSugeridoResponse | null>(null);
  const [sugiriendo, setSugiriendo] = useState(false);
  const [messageApi, contextHolder] = message.useMessage();

  const solicitarSugerencia = async () => {
    setSugiriendo(true);
    try {
      const { data } = await api.get<NitSugeridoResponse>(`/solicitudes/${solicitudId}/nit-sugerido`);
      setSugerencia(data);
      form.setFieldsValue({ nitAsignado: data.nitSugerido });
      messageApi.success(`NIT sugerido: ${data.nitSugerido}`);
    } catch (err) {
      messageApi.error(extractErrorMessage(err, "No se pudo generar la sugerencia"));
    } finally {
      setSugiriendo(false);
    }
  };

  useEffect(() => {
    if (!open) return;
    const cargar = async () => {
      setCargandoCatalogos(true);
      try {
        const [reg, cat, act] = await Promise.all([
          api.get<CatalogoItem[]>("/catalogos/regimenes"),
          api.get<CatalogoItem[]>("/catalogos/categorias"),
          api.get<CatalogoItem[]>("/catalogos/actividades-economicas"),
        ]);
        setRegimenes(reg.data);
        setCategorias(cat.data);
        setActividades(act.data);
      } catch (err) {
        messageApi.error(extractErrorMessage(err, "No se pudieron cargar los catálogos"));
      } finally {
        setCargandoCatalogos(false);
      }
    };
    cargar();
  }, [open, messageApi]);

  const filas: ActividadFila[] = useMemo(
    () =>
      seleccionadas
        .map((id) => actividades.find((a) => a.id === id))
        .filter((a): a is CatalogoItem => Boolean(a))
        .map((a) => ({
          key: a.id,
          id: a.id,
          codigo: a.codigo,
          nombre: a.nombre,
          esPrincipal: a.id === principalId,
        })),
    [seleccionadas, principalId, actividades]
  );

  const cerrarLimpio = () => {
    form.resetFields();
    setSeleccionadas([]);
    setPrincipalId(undefined);
    setSugerencia(null);
    onClose();
  };

  const submit = async () => {
    try {
      const values = await form.validateFields();
      if (seleccionadas.length === 0) {
        messageApi.warning("Debe asignar al menos una actividad económica");
        return;
      }
      if (!principalId) {
        messageApi.warning("Debe marcar una actividad como principal");
        return;
      }
      const actividadesPayload: SolicitudActividadInput[] = seleccionadas.map((id) => ({
        actividadEconomicaId: id,
        esPrincipal: id === principalId,
      }));
      const payload: SolicitudAprobacionRequest = {
        nitAsignado: values.nitAsignado.trim(),
        regimenId: values.regimenId,
        categoriaId: values.categoriaId,
        cierreGestion: values.cierreGestion,
        gerenciaDistrital: values.gerenciaDistrital,
        actividades: actividadesPayload,
        usernameSugerido: values.usernameSugerido,
        comentarioInterno: values.comentarioInterno,
      };
      setSaving(true);
      const { data } = await api.post<AprobacionResponse>(
        `/solicitudes/${solicitudId}/aprobar`,
        payload
      );
      form.resetFields();
      setSeleccionadas([]);
      setPrincipalId(undefined);
      onDone(data);
    } catch (err: any) {
      if (err?.errorFields) return;
      messageApi.error(extractErrorMessage(err, "No se pudo aprobar la solicitud"));
    } finally {
      setSaving(false);
    }
  };

  return (
    <>
      {contextHolder}
      <Modal
        open={open}
        title="Aprobar y asignar datos tributarios"
        onCancel={cerrarLimpio}
        onOk={submit}
        confirmLoading={saving}
        okText="Aprobar y generar contribuyente"
        width={760}
      >
        <Alert
          type="info"
          showIcon
          style={{ marginBottom: 16 }}
          message="Al aprobar asignará el NIT y los datos tributarios. Se creará el contribuyente, un usuario con acceso al portal y las obligaciones del régimen. Se generará una contraseña temporal que deberá entregar al ciudadano."
        />
        <Form form={form} layout="vertical" disabled={cargandoCatalogos}>
          <Row gutter={16}>
            <Col span={12}>
              <Form.Item
                label={
                  <Space size={8}>
                    <span>NIT asignado</span>
                    <Button
                      size="small"
                      type="link"
                      icon={<ThunderboltOutlined />}
                      loading={sugiriendo}
                      disabled={!numeroDocumento}
                      onClick={solicitarSugerencia}
                    >
                      Sugerir NIT
                    </Button>
                  </Space>
                }
                name="nitAsignado"
                rules={[
                  { required: true, message: "Ingrese el NIT" },
                  { pattern: /^[0-9]{5,15}$/, message: "NIT boliviano: entre 5 y 15 dígitos" },
                ]}
                extra={
                  sugerencia
                    ? `Sugerencia basada en ${tipoDocumento ?? "documento"} ${sugerencia.numeroDocumento} + prefijo ${sugerencia.prefijoTipo}`
                    : numeroDocumento
                    ? `Puede autogenerarse desde ${tipoDocumento ?? "documento"} ${numeroDocumento}`
                    : "No hay documento registrado; ingrese el NIT manualmente"
                }
              >
                <Input placeholder="Ej. 1023456789" maxLength={15} />
              </Form.Item>
            </Col>
            <Col span={12}>
              <Form.Item label="Usuario sugerido (opcional)" name="usernameSugerido">
                <Input placeholder="Por defecto se usa el NIT" maxLength={60} />
              </Form.Item>
            </Col>
            <Col span={12}>
              <Form.Item label="Régimen tributario" name="regimenId" rules={[{ required: true }]}>
                <Select
                  placeholder="Seleccione régimen"
                  options={regimenes.map((r) => ({ label: `${r.codigo} — ${r.nombre}`, value: r.id }))}
                />
              </Form.Item>
            </Col>
            <Col span={12}>
              <Form.Item label="Categoría" name="categoriaId" rules={[{ required: true }]}>
                <Select
                  placeholder="Seleccione categoría"
                  options={categorias.map((c) => ({ label: `${c.codigo} — ${c.nombre}`, value: c.id }))}
                />
              </Form.Item>
            </Col>
            <Col span={12}>
              <Form.Item label="Cierre de gestión" name="cierreGestion" rules={[{ required: true }]}>
                <Select options={cierresOptions} placeholder="Seleccione" />
              </Form.Item>
            </Col>
            <Col span={12}>
              <Form.Item label="Gerencia distrital" name="gerenciaDistrital" rules={[{ required: true }]}>
                <Select options={gerenciasOptions} placeholder="Seleccione" />
              </Form.Item>
            </Col>
            <Col span={24}>
              <Form.Item label="Actividades económicas" required>
                <Select
                  mode="multiple"
                  placeholder="Seleccione una o más actividades"
                  optionFilterProp="label"
                  value={seleccionadas}
                  onChange={(v) => {
                    setSeleccionadas(v);
                    if (principalId && !v.includes(principalId)) {
                      setPrincipalId(v[0]);
                    } else if (!principalId && v.length > 0) {
                      setPrincipalId(v[0]);
                    }
                  }}
                  options={actividades.map((a) => ({
                    label: `${a.codigo} · ${a.nombre}`,
                    value: a.id,
                  }))}
                />
              </Form.Item>
              {filas.length > 0 && (
                <Table<ActividadFila>
                  size="small"
                  pagination={false}
                  dataSource={filas}
                  columns={[
                    { title: "Código", dataIndex: "codigo", width: 100 },
                    { title: "Actividad", dataIndex: "nombre" },
                    {
                      title: "Principal",
                      width: 100,
                      render: (_, row) => (
                        <Checkbox
                          checked={row.id === principalId}
                          onChange={() => setPrincipalId(row.id)}
                        />
                      ),
                    },
                  ]}
                />
              )}
            </Col>
            <Col span={24}>
              <Form.Item label="Comentario interno (opcional)" name="comentarioInterno">
                <Input.TextArea rows={2} maxLength={500} showCount />
              </Form.Item>
            </Col>
          </Row>
        </Form>
      </Modal>
    </>
  );
}

function ObservarModal({ open, onClose, onDone, solicitudId }: ModalProps & { onDone: () => void }) {
  const [form] = Form.useForm<{ observaciones: string }>();
  const [saving, setSaving] = useState(false);
  const [messageApi, contextHolder] = message.useMessage();

  const submit = async () => {
    try {
      const values = await form.validateFields();
      setSaving(true);
      await api.post(`/solicitudes/${solicitudId}/observar`, values);
      form.resetFields();
      messageApi.success("Observación enviada");
      onDone();
    } catch (err: any) {
      if (err?.errorFields) return;
      messageApi.error(extractErrorMessage(err, "No se pudo observar la solicitud"));
    } finally {
      setSaving(false);
    }
  };

  return (
    <>
      {contextHolder}
      <Modal
        open={open}
        title="Observar solicitud"
        onCancel={onClose}
        onOk={submit}
        confirmLoading={saving}
        okText="Enviar observación"
      >
        <Paragraph style={{ color: COLORS.textSecondary }}>
          Describa con claridad qué debe corregir el ciudadano para reenviar la solicitud.
        </Paragraph>
        <Form form={form} layout="vertical">
          <Form.Item
            label="Observaciones"
            name="observaciones"
            rules={[{ required: true, message: "Ingrese las observaciones" }, { max: 2000 }]}
          >
            <Input.TextArea rows={5} maxLength={2000} showCount />
          </Form.Item>
        </Form>
      </Modal>
    </>
  );
}

function RechazarModal({ open, onClose, onDone, solicitudId }: ModalProps & { onDone: () => void }) {
  const [form] = Form.useForm<{ motivo: string }>();
  const [saving, setSaving] = useState(false);
  const [messageApi, contextHolder] = message.useMessage();

  const submit = async () => {
    try {
      const values = await form.validateFields();
      setSaving(true);
      await api.post(`/solicitudes/${solicitudId}/rechazar`, values);
      form.resetFields();
      messageApi.success("Solicitud rechazada");
      onDone();
    } catch (err: any) {
      if (err?.errorFields) return;
      messageApi.error(extractErrorMessage(err, "No se pudo rechazar la solicitud"));
    } finally {
      setSaving(false);
    }
  };

  return (
    <>
      {contextHolder}
      <Modal
        open={open}
        title="Rechazar solicitud"
        onCancel={onClose}
        onOk={submit}
        confirmLoading={saving}
        okText="Rechazar definitivamente"
        okButtonProps={{ danger: true }}
      >
        <Alert
          type="error"
          showIcon
          style={{ marginBottom: 16 }}
          message="El rechazo es final. El ciudadano deberá presentar una nueva solicitud."
        />
        <Form form={form} layout="vertical">
          <Form.Item
            label="Motivo del rechazo"
            name="motivo"
            rules={[{ required: true, message: "Ingrese el motivo" }, { max: 2000 }]}
          >
            <Input.TextArea rows={5} maxLength={2000} showCount />
          </Form.Item>
        </Form>
      </Modal>
    </>
  );
}
