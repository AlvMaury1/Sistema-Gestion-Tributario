import {
  Button,
  Card,
  Col,
  DatePicker,
  Form,
  Input,
  Row,
  Select,
  Space,
  message,
} from "antd";
import { useNavigate } from "react-router-dom";
import { PageHeader } from "../../components/PageHeader";
import {
  useActividadesEconomicas,
  useCategorias,
  useRegimenes,
  useTiposContribuyente,
} from "../../hooks/useCatalogos";
import { api } from "../../providers/dataProvider";
import { extractErrorMessage } from "../../providers/httpClient";
import { useState } from "react";
import dayjs, { Dayjs } from "dayjs";
import type { CrearContribuyenteRequest } from "../../types/api";

interface FormValues extends Omit<CrearContribuyenteRequest, "fechaInicioActividades"> {
  fechaInicioActividades: Dayjs;
}

export function ContribuyenteCreate() {
  const navigate = useNavigate();
  const [form] = Form.useForm<FormValues>();
  const [saving, setSaving] = useState(false);
  const [messageApi, contextHolder] = message.useMessage();

  const { data: tipos } = useTiposContribuyente();
  const { data: actividades } = useActividadesEconomicas();
  const { data: regimenes } = useRegimenes();
  const { data: categorias } = useCategorias();

  const tipoSeleccionado = Form.useWatch("tipoContribuyenteId", form);
  const tipoCodigo = tipos?.data.find((t) => t.id === tipoSeleccionado)?.codigo;
  const esJuridica = tipoCodigo === "PERSONA_JURIDICA" || tipoCodigo === "EMPRESA_UNIPERSONAL";
  const esNatural = tipoCodigo === "PERSONA_NATURAL";

  const onFinish = async (values: FormValues) => {
    setSaving(true);
    try {
      const payload: CrearContribuyenteRequest = {
        ...values,
        fechaInicioActividades: values.fechaInicioActividades.format("YYYY-MM-DD"),
      };
      const { data } = await api.post("/contribuyentes", payload);
      messageApi.success("Contribuyente registrado correctamente");
      navigate(`/contribuyentes/${data.id}`);
    } catch (err) {
      messageApi.error(extractErrorMessage(err, "No se pudo registrar el contribuyente"));
    } finally {
      setSaving(false);
    }
  };

  return (
    <>
      {contextHolder}
      <PageHeader
        title="Registrar contribuyente"
        subtitle="Alta en el padron tributario"
        breadcrumbs={[
          { label: "Contribuyentes", path: "/contribuyentes" },
          { label: "Nuevo registro" },
        ]}
      />

      <div className="tributario-page-content">
        <Form form={form} layout="vertical" onFinish={onFinish} requiredMark="optional">
          <Card title="Identificacion" style={{ marginBottom: 16 }}>
            <Row gutter={16}>
              <Col xs={24} md={8}>
                <Form.Item
                  label="NIT"
                  name="nit"
                  rules={[
                    { required: true, message: "El NIT es obligatorio" },
                    { pattern: /^[0-9]{5,15}$/, message: "El NIT debe tener entre 5 y 15 digitos" },
                  ]}
                >
                  <Input placeholder="1234567" maxLength={15} />
                </Form.Item>
              </Col>
              <Col xs={24} md={8}>
                <Form.Item
                  label="Tipo de contribuyente"
                  name="tipoContribuyenteId"
                  rules={[{ required: true, message: "Seleccione el tipo" }]}
                >
                  <Select
                    placeholder="Seleccionar tipo"
                    options={tipos?.data.map((t) => ({ label: t.nombre, value: t.id }))}
                  />
                </Form.Item>
              </Col>
              <Col xs={24} md={8}>
                <Form.Item
                  label="Fecha de inicio de actividades"
                  name="fechaInicioActividades"
                  rules={[{ required: true, message: "La fecha es obligatoria" }]}
                >
                  <DatePicker
                    style={{ width: "100%" }}
                    format="DD/MM/YYYY"
                    disabledDate={(d) => d && d.isAfter(dayjs(), "day")}
                  />
                </Form.Item>
              </Col>
            </Row>

            {esJuridica && (
              <Row gutter={16}>
                <Col xs={24}>
                  <Form.Item
                    label="Razon social"
                    name="razonSocial"
                    rules={[
                      { required: true, message: "La razon social es obligatoria para personas juridicas" },
                    ]}
                  >
                    <Input placeholder="EMPRESA S.R.L." maxLength={200} />
                  </Form.Item>
                </Col>
              </Row>
            )}

            {esNatural && (
              <Row gutter={16}>
                <Col xs={24} md={8}>
                  <Form.Item
                    label="Nombres"
                    name="nombres"
                    rules={[{ required: true, message: "Los nombres son obligatorios" }]}
                  >
                    <Input maxLength={100} />
                  </Form.Item>
                </Col>
                <Col xs={24} md={8}>
                  <Form.Item
                    label="Apellido paterno"
                    name="apellidoPaterno"
                    rules={[{ required: true, message: "El apellido paterno es obligatorio" }]}
                  >
                    <Input maxLength={100} />
                  </Form.Item>
                </Col>
                <Col xs={24} md={8}>
                  <Form.Item label="Apellido materno" name="apellidoMaterno">
                    <Input maxLength={100} />
                  </Form.Item>
                </Col>
              </Row>
            )}
          </Card>

          <Card title="Clasificacion tributaria" style={{ marginBottom: 16 }}>
            <Row gutter={16}>
              <Col xs={24} md={8}>
                <Form.Item
                  label="Regimen"
                  name="regimenId"
                  rules={[{ required: true, message: "Seleccione un regimen" }]}
                >
                  <Select
                    placeholder="Seleccionar regimen"
                    options={regimenes?.data.map((r) => ({ label: r.nombre, value: r.id }))}
                  />
                </Form.Item>
              </Col>
              <Col xs={24} md={8}>
                <Form.Item
                  label="Categoria"
                  name="categoriaId"
                  rules={[{ required: true, message: "Seleccione una categoria" }]}
                >
                  <Select
                    placeholder="PRICO / GRACO / RESTO"
                    options={categorias?.data.map((c) => ({ label: c.nombre, value: c.id }))}
                  />
                </Form.Item>
              </Col>
              <Col xs={24} md={8}>
                <Form.Item
                  label="Actividad economica"
                  name="actividadEconomicaId"
                  rules={[{ required: true, message: "Seleccione una actividad" }]}
                >
                  <Select
                    placeholder="Seleccionar actividad"
                    options={actividades?.data.map((a) => ({ label: a.nombre, value: a.id }))}
                  />
                </Form.Item>
              </Col>
            </Row>
          </Card>

          <Card title="Contacto y domicilio" style={{ marginBottom: 16 }}>
            <Row gutter={16}>
              <Col xs={24}>
                <Form.Item
                  label="Domicilio fiscal"
                  name="domicilioFiscal"
                  rules={[{ required: true, message: "El domicilio fiscal es obligatorio" }]}
                >
                  <Input placeholder="Av. 6 de Agosto #1234, La Paz" maxLength={250} />
                </Form.Item>
              </Col>
              <Col xs={24} md={12}>
                <Form.Item
                  label="Email"
                  name="email"
                  rules={[{ type: "email", message: "Email invalido" }]}
                >
                  <Input placeholder="contacto@empresa.bo" maxLength={150} />
                </Form.Item>
              </Col>
              <Col xs={24} md={12}>
                <Form.Item label="Telefono" name="telefono">
                  <Input placeholder="70123456" maxLength={30} />
                </Form.Item>
              </Col>
            </Row>
          </Card>

          <Space>
            <Button type="primary" htmlType="submit" loading={saving}>
              Registrar contribuyente
            </Button>
            <Button onClick={() => navigate("/contribuyentes")}>Cancelar</Button>
          </Space>
        </Form>
      </div>
    </>
  );
}
