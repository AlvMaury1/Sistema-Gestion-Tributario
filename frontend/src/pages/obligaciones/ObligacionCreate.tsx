import { Alert, Button, Card, Col, DatePicker, Form, Row, Select, Space, message } from "antd";
import { useEffect, useState } from "react";
import { useNavigate, useSearchParams } from "react-router-dom";
import { PageHeader } from "../../components/PageHeader";
import { api } from "../../providers/dataProvider";
import { extractErrorMessage } from "../../providers/httpClient";
import type {
  AsignarObligacionRequest,
  ContribuyenteResumen,
  Impuesto,
  PageResponse,
} from "../../types/api";
import { Dayjs } from "dayjs";
import dayjs from "dayjs";

interface FormValues {
  contribuyenteId: number;
  impuestoId: number;
  fechaInicio: Dayjs;
}

export function ObligacionCreate() {
  const navigate = useNavigate();
  const [params] = useSearchParams();
  const contribuyentePreselect = params.get("contribuyenteId");

  const [form] = Form.useForm<FormValues>();
  const [contribuyentes, setContribuyentes] = useState<ContribuyenteResumen[]>([]);
  const [impuestos, setImpuestos] = useState<Impuesto[]>([]);
  const [buscando, setBuscando] = useState(false);
  const [saving, setSaving] = useState(false);
  const [messageApi, contextHolder] = message.useMessage();

  useEffect(() => {
    (async () => {
      const { data } = await api.get<Impuesto[]>("/impuestos");
      setImpuestos(data.filter((i) => i.activo));
      if (contribuyentePreselect) {
        form.setFieldValue("contribuyenteId", Number(contribuyentePreselect));
        const { data: c } = await api.get(`/contribuyentes/${contribuyentePreselect}`);
        setContribuyentes([
          {
            id: c.id,
            nit: c.nit,
            denominacion: c.denominacion,
            regimenCodigo: c.regimenCodigo,
            categoriaCodigo: c.categoriaCodigo,
            estado: c.estado,
          },
        ]);
      }
    })();
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, []);

  const buscarContribuyentes = async (texto: string) => {
    if (!texto || texto.length < 2) return;
    setBuscando(true);
    try {
      const { data } = await api.get<PageResponse<ContribuyenteResumen>>("/contribuyentes", {
        params: { denominacion: texto, size: 10, page: 0 },
      });
      setContribuyentes(data.contenido);
    } finally {
      setBuscando(false);
    }
  };

  const onFinish = async (values: FormValues) => {
    setSaving(true);
    try {
      const payload: AsignarObligacionRequest = {
        contribuyenteId: values.contribuyenteId,
        impuestoId: values.impuestoId,
        fechaInicio: values.fechaInicio.format("YYYY-MM-DD"),
      };
      const { data } = await api.post("/obligaciones", payload);
      messageApi.success("Obligacion asignada. Se generaron los periodos exigibles.");
      navigate(`/obligaciones/${data.id}`);
    } catch (err) {
      messageApi.error(extractErrorMessage(err));
    } finally {
      setSaving(false);
    }
  };

  return (
    <>
      {contextHolder}
      <PageHeader
        title="Asignar obligacion tributaria"
        breadcrumbs={[{ label: "Obligaciones", path: "/obligaciones" }, { label: "Nueva" }]}
      />
      <div className="tributario-page-content">
        <Card>
          <Alert
            type="info"
            showIcon
            message="Al asignar la obligacion, el sistema genera automaticamente todos los periodos exigibles desde la fecha de inicio hasta el mes actual, usando el calendario del SIN y el ultimo digito del NIT."
            style={{ marginBottom: 24 }}
          />
          <Form form={form} layout="vertical" onFinish={onFinish} initialValues={{ fechaInicio: dayjs() }}>
            <Row gutter={16}>
              <Col xs={24} md={12}>
                <Form.Item label="Contribuyente" name="contribuyenteId" rules={[{ required: true }]}>
                  <Select
                    showSearch
                    filterOption={false}
                    placeholder="Buscar por denominacion"
                    onSearch={buscarContribuyentes}
                    loading={buscando}
                    options={contribuyentes.map((c) => ({
                      label: `${c.nit} — ${c.denominacion} (${c.regimenCodigo})`,
                      value: c.id,
                    }))}
                    notFoundContent={buscando ? "Buscando..." : "Escriba al menos 2 caracteres"}
                  />
                </Form.Item>
              </Col>
              <Col xs={24} md={12}>
                <Form.Item label="Impuesto" name="impuestoId" rules={[{ required: true }]}>
                  <Select
                    placeholder="Seleccionar impuesto"
                    options={impuestos.map((i) => ({
                      label: `${i.codigo} — ${i.nombre} (${i.periodicidad})`,
                      value: i.id,
                    }))}
                  />
                </Form.Item>
              </Col>
              <Col xs={24} md={12}>
                <Form.Item label="Fecha de inicio de la obligacion" name="fechaInicio" rules={[{ required: true }]}>
                  <DatePicker style={{ width: "100%" }} format="DD/MM/YYYY" />
                </Form.Item>
              </Col>
            </Row>
            <Space>
              <Button type="primary" htmlType="submit" loading={saving}>
                Asignar obligacion
              </Button>
              <Button onClick={() => navigate("/obligaciones")}>Cancelar</Button>
            </Space>
          </Form>
        </Card>
      </div>
    </>
  );
}
