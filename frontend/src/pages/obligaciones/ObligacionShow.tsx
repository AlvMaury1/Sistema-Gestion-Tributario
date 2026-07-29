import {
  Button,
  Card,
  Col,
  DatePicker,
  Descriptions,
  Form,
  Modal,
  Row,
  Skeleton,
  Space,
  Table,
  Tag,
  message,
} from "antd";
import { StopOutlined } from "@ant-design/icons";
import { useEffect, useState } from "react";
import { useNavigate, useParams } from "react-router-dom";
import { PageHeader } from "../../components/PageHeader";
import { api } from "../../providers/dataProvider";
import { extractErrorMessage } from "../../providers/httpClient";
import type { CesarObligacionRequest, EstadoPeriodo, Obligacion, PeriodoObligacion } from "../../types/api";
import dayjs, { Dayjs } from "dayjs";
import { useIdentity } from "../../hooks/useIdentity";

const ESTADO_COLOR: Record<EstadoPeriodo, string> = {
  PENDIENTE: "gold",
  DECLARADO: "blue",
  OMISO: "red",
  PAGADO: "green",
};

export function ObligacionShow() {
  const { id } = useParams<{ id: string }>();
  const navigate = useNavigate();
  const { esAdmin } = useIdentity();
  const [obligacion, setObligacion] = useState<Obligacion | null>(null);
  const [periodos, setPeriodos] = useState<PeriodoObligacion[]>([]);
  const [loading, setLoading] = useState(true);
  const [modalCesar, setModalCesar] = useState(false);
  const [messageApi, contextHolder] = message.useMessage();

  const cargar = async () => {
    setLoading(true);
    try {
      // No hay /obligaciones/{id} directo, uso listar del contribuyente. Simplificamos:
      const { data: periodos } = await api.get<PeriodoObligacion[]>(`/obligaciones/${id}/periodos`);
      setPeriodos(periodos);
      if (periodos.length > 0) {
        const { data: obligaciones } = await api.get<Obligacion[]>("/obligaciones", {
          params: { contribuyenteId: undefined },
        }).catch(() => ({ data: [] as Obligacion[] }));
        // No hay endpoint para una sola obligacion. Fallback: buscamos por el primer periodo.
        setObligacion(obligaciones.find((o) => o.id === Number(id)) ?? null);
      }
    } catch (err) {
      messageApi.error(extractErrorMessage(err));
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    cargar();
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [id]);

  return (
    <>
      {contextHolder}
      <PageHeader
        title="Detalle de obligacion"
        subtitle={obligacion ? `${obligacion.impuestoCodigo} — ${obligacion.impuestoNombre}` : ""}
        breadcrumbs={[{ label: "Obligaciones", path: "/obligaciones" }, { label: id ?? "" }]}
        extra={
          esAdmin && obligacion?.vigente && (
            <Button danger icon={<StopOutlined />} onClick={() => setModalCesar(true)}>
              Cesar obligacion
            </Button>
          )
        }
      />
      <div className="tributario-page-content">
        {loading ? (
          <Card><Skeleton active /></Card>
        ) : (
          <>
            {obligacion && (
              <Card title="Datos de la obligacion" style={{ marginBottom: 16 }}>
                <Descriptions column={{ xs: 1, md: 2 }}>
                  <Descriptions.Item label="Impuesto">
                    <Tag color="blue">{obligacion.impuestoCodigo}</Tag> {obligacion.impuestoNombre}
                  </Descriptions.Item>
                  <Descriptions.Item label="Periodicidad">{obligacion.periodicidad}</Descriptions.Item>
                  <Descriptions.Item label="Fecha inicio">
                    {dayjs(obligacion.fechaInicio).format("DD/MM/YYYY")}
                  </Descriptions.Item>
                  <Descriptions.Item label="Fecha fin">
                    {obligacion.fechaFin ? dayjs(obligacion.fechaFin).format("DD/MM/YYYY") : "vigente"}
                  </Descriptions.Item>
                  <Descriptions.Item label="Estado">
                    <Tag color={obligacion.vigente ? "green" : "red"}>
                      {obligacion.vigente ? "VIGENTE" : "CESADA"}
                    </Tag>
                  </Descriptions.Item>
                </Descriptions>
              </Card>
            )}

            <Card title={`Periodos exigibles (${periodos.length})`}>
              <Table<PeriodoObligacion>
                rowKey="id"
                dataSource={periodos}
                pagination={{ pageSize: 12 }}
                columns={[
                  { title: "Ano", dataIndex: "anio", width: 90 },
                  { title: "Periodo", dataIndex: "numeroPeriodo", width: 90 },
                  {
                    title: "Vencimiento",
                    dataIndex: "fechaVencimiento",
                    width: 160,
                    render: (v: string) => dayjs(v).format("DD/MM/YYYY"),
                  },
                  {
                    title: "Estado",
                    dataIndex: "estado",
                    render: (v: EstadoPeriodo) => <Tag color={ESTADO_COLOR[v]}>{v}</Tag>,
                  },
                ]}
              />
            </Card>
          </>
        )}
      </div>

      <CesarObligacionModal
        open={modalCesar}
        onClose={() => setModalCesar(false)}
        obligacionId={Number(id)}
        onOk={() => {
          setModalCesar(false);
          navigate("/contribuyentes");
        }}
      />
    </>
  );
}

function CesarObligacionModal({
  open,
  onClose,
  onOk,
  obligacionId,
}: {
  open: boolean;
  onClose: () => void;
  onOk: () => void;
  obligacionId: number;
}) {
  const [form] = Form.useForm<{ fechaFin: Dayjs }>();
  const [saving, setSaving] = useState(false);
  const [messageApi, contextHolder] = message.useMessage();

  const submit = async () => {
    try {
      const values = await form.validateFields();
      setSaving(true);
      const payload: CesarObligacionRequest = { fechaFin: values.fechaFin.format("YYYY-MM-DD") };
      await api.delete(`/obligaciones/${obligacionId}`, { data: payload });
      messageApi.success("Obligacion cesada");
      form.resetFields();
      onOk();
    } catch (err: any) {
      if (err?.errorFields) return;
      messageApi.error(extractErrorMessage(err));
    } finally {
      setSaving(false);
    }
  };

  return (
    <>
      {contextHolder}
      <Modal
        title="Cesar obligacion tributaria"
        open={open}
        onCancel={onClose}
        onOk={submit}
        confirmLoading={saving}
        okText="Cesar obligacion"
        okButtonProps={{ danger: true }}
        cancelText="Cancelar"
      >
        <p style={{ marginTop: 0 }}>
          Los periodos anteriores se mantienen exigibles. No se generaran periodos posteriores a la fecha de cese.
        </p>
        <Form form={form} layout="vertical" initialValues={{ fechaFin: dayjs() }}>
          <Form.Item label="Fecha fin" name="fechaFin" rules={[{ required: true }]}>
            <DatePicker style={{ width: "100%" }} format="DD/MM/YYYY" />
          </Form.Item>
        </Form>
      </Modal>
    </>
  );
}
