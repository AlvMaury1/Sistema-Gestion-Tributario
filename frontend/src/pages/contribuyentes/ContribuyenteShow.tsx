import {
  Alert,
  Button,
  Card,
  Col,
  DatePicker,
  Descriptions,
  Empty,
  Form,
  Modal,
  Row,
  Select,
  Space,
  Skeleton,
  Table,
  Tag,
  Typography,
  message,
} from "antd";
import { EditOutlined, RollbackOutlined, StopOutlined, SwapOutlined, PlusOutlined } from "@ant-design/icons";
import { useNavigate, useParams } from "react-router-dom";
import { useEffect, useState } from "react";
import { PageHeader } from "../../components/PageHeader";
import { api } from "../../providers/dataProvider";
import { extractErrorMessage } from "../../providers/httpClient";
import { useCategorias, useRegimenes } from "../../hooks/useCatalogos";
import type { CambiarEstadoRequest, CambiarRegimenRequest, Contribuyente } from "../../types/api";
import dayjs, { Dayjs } from "dayjs";
import { COLORS } from "../../theme";
import { useIdentity } from "../../hooks/useIdentity";

const { Text } = Typography;

export function ContribuyenteShow() {
  const { id } = useParams<{ id: string }>();
  const navigate = useNavigate();
  const { esAdmin } = useIdentity();
  const [contribuyente, setContribuyente] = useState<Contribuyente | null>(null);
  const [loading, setLoading] = useState(true);
  const [modalRegimen, setModalRegimen] = useState(false);
  const [modalEstado, setModalEstado] = useState(false);
  const [messageApi, contextHolder] = message.useMessage();

  const cargar = async () => {
    setLoading(true);
    try {
      const { data } = await api.get<Contribuyente>(`/contribuyentes/${id}`);
      setContribuyente(data);
    } catch (err) {
      messageApi.error(extractErrorMessage(err, "No se pudo cargar el contribuyente"));
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    cargar();
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [id]);

  if (loading || !contribuyente) {
    return (
      <>
        <PageHeader title="Contribuyente" breadcrumbs={[{ label: "Contribuyentes", path: "/contribuyentes" }]} />
        <div className="tributario-page-content">
          <Card>
            <Skeleton active paragraph={{ rows: 6 }} />
          </Card>
        </div>
      </>
    );
  }

  const activo = contribuyente.estado === "ACTIVO";

  return (
    <>
      {contextHolder}
      <PageHeader
        title={contribuyente.denominacion}
        subtitle={`NIT ${contribuyente.nit} · ${contribuyente.tipoContribuyenteNombre}`}
        breadcrumbs={[
          { label: "Contribuyentes", path: "/contribuyentes" },
          { label: contribuyente.nit },
        ]}
        extra={
          esAdmin && (
            <Space>
              <Button
                icon={<SwapOutlined />}
                onClick={() => setModalRegimen(true)}
                disabled={!activo}
              >
                Cambiar regimen
              </Button>
              {activo ? (
                <Button icon={<StopOutlined />} danger onClick={() => setModalEstado(true)}>
                  Dar de baja
                </Button>
              ) : (
                <Button icon={<RollbackOutlined />} type="primary" onClick={() => setModalEstado(true)}>
                  Reactivar
                </Button>
              )}
              <Button
                type="primary"
                icon={<EditOutlined />}
                onClick={() => navigate(`/contribuyentes/${id}/editar`)}
                disabled={!activo}
              >
                Editar datos
              </Button>
            </Space>
          )
        }
      />

      <div className="tributario-page-content">
        {!activo && (
          <Alert
            type="warning"
            showIcon
            message="Contribuyente inactivo"
            description={`De baja desde ${dayjs(contribuyente.fechaEfectoEstado).format("DD/MM/YYYY")}. No puede emitir facturas ni generar nuevos periodos exigibles.`}
            style={{ marginBottom: 16 }}
          />
        )}

        <Row gutter={16}>
          <Col xs={24} lg={16}>
            <Card title="Informacion general" style={{ marginBottom: 16 }}>
              <Descriptions column={{ xs: 1, md: 2 }} colon>
                <Descriptions.Item label="NIT">{contribuyente.nit}</Descriptions.Item>
                <Descriptions.Item label="Tipo">
                  {contribuyente.tipoContribuyenteNombre}
                </Descriptions.Item>
                <Descriptions.Item label="Denominacion" span={2}>
                  <Text strong>{contribuyente.denominacion}</Text>
                </Descriptions.Item>
                {contribuyente.razonSocial && (
                  <Descriptions.Item label="Razon social" span={2}>
                    {contribuyente.razonSocial}
                  </Descriptions.Item>
                )}
                {contribuyente.nombres && (
                  <>
                    <Descriptions.Item label="Nombres">{contribuyente.nombres}</Descriptions.Item>
                    <Descriptions.Item label="Apellidos">
                      {[contribuyente.apellidoPaterno, contribuyente.apellidoMaterno]
                        .filter(Boolean)
                        .join(" ")}
                    </Descriptions.Item>
                  </>
                )}
                <Descriptions.Item label="Domicilio fiscal" span={2}>
                  {contribuyente.domicilioFiscal}
                </Descriptions.Item>
                <Descriptions.Item label="Actividad economica" span={2}>
                  {contribuyente.actividadEconomicaDescripcion}
                </Descriptions.Item>
                <Descriptions.Item label="Email">
                  {contribuyente.email ?? "—"}
                </Descriptions.Item>
                <Descriptions.Item label="Telefono">
                  {contribuyente.telefono ?? "—"}
                </Descriptions.Item>
                <Descriptions.Item label="Inicio de actividades">
                  {dayjs(contribuyente.fechaInicioActividades).format("DD/MM/YYYY")}
                </Descriptions.Item>
                <Descriptions.Item label="Fecha efecto estado">
                  {dayjs(contribuyente.fechaEfectoEstado).format("DD/MM/YYYY")}
                </Descriptions.Item>
              </Descriptions>
            </Card>

            <Card
              title="Obligaciones vigentes"
              extra={
                esAdmin && activo && (
                  <Button
                    type="primary"
                    icon={<PlusOutlined />}
                    onClick={() => navigate(`/obligaciones/nueva?contribuyenteId=${contribuyente.id}`)}
                  >
                    Asignar obligacion
                  </Button>
                )
              }
            >
              {contribuyente.obligacionesVigentes.length === 0 ? (
                <Empty description="Este contribuyente aun no tiene obligaciones asignadas" />
              ) : (
                <Table
                  rowKey="id"
                  pagination={false}
                  dataSource={contribuyente.obligacionesVigentes}
                  columns={[
                    { title: "Impuesto", dataIndex: "impuestoCodigo", width: 100, render: (v) => <Tag color="blue">{v}</Tag> },
                    { title: "Nombre", dataIndex: "impuestoNombre" },
                    { title: "Periodicidad", dataIndex: "periodicidad", width: 120 },
                    {
                      title: "Vigencia",
                      width: 220,
                      render: (_, row) =>
                        `${dayjs(row.fechaInicio).format("DD/MM/YYYY")} — ${row.fechaFin ? dayjs(row.fechaFin).format("DD/MM/YYYY") : "actual"}`,
                    },
                    {
                      title: "Proximo vencimiento",
                      dataIndex: "proximoVencimiento",
                      width: 180,
                      render: (v: string | null) =>
                        v ? <Tag color="orange">{dayjs(v).format("DD/MM/YYYY")}</Tag> : "—",
                    },
                    {
                      title: "",
                      width: 100,
                      render: (_, row) => (
                        <Button
                          type="link"
                          size="small"
                          onClick={() => navigate(`/obligaciones/${row.id}`)}
                        >
                          Ver periodos
                        </Button>
                      ),
                    },
                  ]}
                />
              )}
            </Card>
          </Col>

          <Col xs={24} lg={8}>
            <Card title="Estado y clasificacion" style={{ marginBottom: 16 }}>
              <Space direction="vertical" size={16} style={{ width: "100%" }}>
                <SidebarField
                  label="Estado"
                  value={
                    <Tag color={activo ? "green" : "red"} style={{ fontSize: 13, padding: "4px 12px" }}>
                      {contribuyente.estado}
                    </Tag>
                  }
                />
                <SidebarField
                  label="Regimen tributario"
                  value={
                    <div>
                      <Tag color="blue">{contribuyente.regimenCodigo}</Tag>
                      <div style={{ marginTop: 4, color: COLORS.textSecondary, fontSize: 13 }}>
                        {contribuyente.regimenNombre}
                      </div>
                    </div>
                  }
                />
                <SidebarField
                  label="Categoria"
                  value={
                    <div>
                      <Tag>{contribuyente.categoriaCodigo}</Tag>
                      <div style={{ marginTop: 4, color: COLORS.textSecondary, fontSize: 13 }}>
                        {contribuyente.categoriaNombre}
                      </div>
                    </div>
                  }
                />
              </Space>
            </Card>
          </Col>
        </Row>
      </div>

      <CambiarRegimenModal
        open={modalRegimen}
        onClose={() => setModalRegimen(false)}
        contribuyente={contribuyente}
        onOk={cargar}
      />
      <CambiarEstadoModal
        open={modalEstado}
        onClose={() => setModalEstado(false)}
        contribuyente={contribuyente}
        onOk={cargar}
      />
    </>
  );
}

function SidebarField({ label, value }: { label: string; value: React.ReactNode }) {
  return (
    <div>
      <div style={{ color: COLORS.textSecondary, fontSize: 12, marginBottom: 6, textTransform: "uppercase", letterSpacing: 0.4 }}>
        {label}
      </div>
      {value}
    </div>
  );
}

interface ModalProps {
  open: boolean;
  onClose: () => void;
  onOk: () => void;
  contribuyente: Contribuyente;
}

function CambiarRegimenModal({ open, onClose, onOk, contribuyente }: ModalProps) {
  const [form] = Form.useForm<{ regimenId: number; categoriaId?: number; fechaEfecto: Dayjs }>();
  const { data: regimenes } = useRegimenes();
  const { data: categorias } = useCategorias();
  const [saving, setSaving] = useState(false);
  const [messageApi, contextHolder] = message.useMessage();

  const submit = async () => {
    try {
      const values = await form.validateFields();
      setSaving(true);
      const payload: CambiarRegimenRequest = {
        regimenId: values.regimenId,
        categoriaId: values.categoriaId,
        fechaEfecto: values.fechaEfecto.format("YYYY-MM-DD"),
      };
      await api.patch(`/contribuyentes/${contribuyente.id}/regimen`, payload);
      messageApi.success("Regimen actualizado");
      form.resetFields();
      onClose();
      onOk();
    } catch (err: any) {
      if (err?.errorFields) return;
      messageApi.error(extractErrorMessage(err, "No se pudo cambiar el regimen"));
    } finally {
      setSaving(false);
    }
  };

  return (
    <>
      {contextHolder}
      <Modal
        title="Cambiar regimen tributario"
        open={open}
        onCancel={onClose}
        onOk={submit}
        confirmLoading={saving}
        okText="Aplicar cambio"
        cancelText="Cancelar"
      >
        <Alert
          type="info"
          showIcon
          message="Un regimen especial (RTS/STI/RAU) no admite obligaciones de IVA/IT/IUE"
          style={{ marginBottom: 16 }}
        />
        <Form
          form={form}
          layout="vertical"
          initialValues={{
            regimenId: contribuyente.regimenId,
            categoriaId: contribuyente.categoriaId,
            fechaEfecto: dayjs(),
          }}
        >
          <Form.Item label="Nuevo regimen" name="regimenId" rules={[{ required: true }]}>
            <Select options={regimenes?.data.map((r) => ({ label: r.nombre, value: r.id }))} />
          </Form.Item>
          <Form.Item label="Categoria" name="categoriaId">
            <Select
              allowClear
              options={categorias?.data.map((c) => ({ label: c.nombre, value: c.id }))}
            />
          </Form.Item>
          <Form.Item label="Fecha de efecto" name="fechaEfecto" rules={[{ required: true }]}>
            <DatePicker format="DD/MM/YYYY" style={{ width: "100%" }} />
          </Form.Item>
        </Form>
      </Modal>
    </>
  );
}

function CambiarEstadoModal({ open, onClose, onOk, contribuyente }: ModalProps) {
  const [form] = Form.useForm<{ fechaEfecto: Dayjs }>();
  const [saving, setSaving] = useState(false);
  const [messageApi, contextHolder] = message.useMessage();
  const nuevoEstado = contribuyente.estado === "ACTIVO" ? "INACTIVO" : "ACTIVO";

  const submit = async () => {
    try {
      const values = await form.validateFields();
      setSaving(true);
      const payload: CambiarEstadoRequest = {
        estado: nuevoEstado,
        fechaEfecto: values.fechaEfecto.format("YYYY-MM-DD"),
      };
      await api.patch(`/contribuyentes/${contribuyente.id}/estado`, payload);
      messageApi.success(nuevoEstado === "ACTIVO" ? "Contribuyente reactivado" : "Contribuyente dado de baja");
      form.resetFields();
      onClose();
      onOk();
    } catch (err: any) {
      if (err?.errorFields) return;
      messageApi.error(extractErrorMessage(err, "No se pudo cambiar el estado"));
    } finally {
      setSaving(false);
    }
  };

  return (
    <>
      {contextHolder}
      <Modal
        title={nuevoEstado === "ACTIVO" ? "Reactivar contribuyente" : "Dar de baja contribuyente"}
        open={open}
        onCancel={onClose}
        onOk={submit}
        confirmLoading={saving}
        okText={nuevoEstado === "ACTIVO" ? "Reactivar" : "Dar de baja"}
        okButtonProps={{ danger: nuevoEstado === "INACTIVO" }}
        cancelText="Cancelar"
      >
        {nuevoEstado === "INACTIVO" && (
          <Alert
            type="warning"
            showIcon
            message="Al dar de baja, el contribuyente no podra emitir facturas ni generar nuevos periodos exigibles. Sus declaraciones y deudas anteriores se conservan."
            style={{ marginBottom: 16 }}
          />
        )}
        <Form form={form} layout="vertical" initialValues={{ fechaEfecto: dayjs() }}>
          <Form.Item label="Fecha de efecto" name="fechaEfecto" rules={[{ required: true }]}>
            <DatePicker format="DD/MM/YYYY" style={{ width: "100%" }} />
          </Form.Item>
        </Form>
      </Modal>
    </>
  );
}
