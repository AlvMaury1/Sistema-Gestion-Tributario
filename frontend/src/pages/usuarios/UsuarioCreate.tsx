import { Alert, Button, Card, Col, Form, Input, Row, Select, Space, message } from "antd";
import { useNavigate } from "react-router-dom";
import { useState } from "react";
import { PageHeader } from "../../components/PageHeader";
import { api } from "../../providers/dataProvider";
import { extractErrorMessage } from "../../providers/httpClient";
import { useRoles } from "../../hooks/useCatalogos";
import type {
  ContribuyenteResumen,
  CrearUsuarioRequest,
  PageResponse,
  Rol,
} from "../../types/api";

const ROL_CONTRIBUYENTE = "CONTRIBUYENTE";

export function UsuarioCreate() {
  const navigate = useNavigate();
  const [form] = Form.useForm<CrearUsuarioRequest>();
  const [saving, setSaving] = useState(false);
  const [messageApi, contextHolder] = message.useMessage();
  const { data: roles } = useRoles();

  const [contribuyentes, setContribuyentes] = useState<ContribuyenteResumen[]>([]);
  const [buscando, setBuscando] = useState(false);

  const rolId = Form.useWatch("rolId", form);
  const rolSeleccionado: Rol | undefined = roles.data.find((r) => r.id === rolId);
  const esContribuyente = rolSeleccionado?.codigo === ROL_CONTRIBUYENTE;

  const buscarContribuyentesSinUsuario = async (texto: string) => {
    setBuscando(true);
    try {
      const { data } = await api.get<PageResponse<ContribuyenteResumen>>("/contribuyentes", {
        params: {
          denominacion: texto || undefined,
          sinUsuario: true,
          size: 15,
          page: 0,
          sort: "denominacion,asc",
        },
      });
      setContribuyentes(data.contenido);
    } finally {
      setBuscando(false);
    }
  };

  const onFinish = async (values: CrearUsuarioRequest) => {
    setSaving(true);
    try {
      const payload: CrearUsuarioRequest = {
        ...values,
        contribuyenteId: esContribuyente ? values.contribuyenteId : undefined,
      };
      await api.post("/usuarios", payload);
      messageApi.success("Usuario creado correctamente");
      navigate("/usuarios");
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
        title="Crear usuario"
        breadcrumbs={[{ label: "Usuarios", path: "/usuarios" }, { label: "Nuevo" }]}
      />
      <div className="tributario-page-content">
        <Card>
          <Form form={form} layout="vertical" onFinish={onFinish}>
            <Row gutter={16}>
              <Col xs={24} md={12}>
                <Form.Item
                  label="Usuario"
                  name="username"
                  rules={[
                    { required: true, message: "El usuario es obligatorio" },
                    { min: 3, max: 60 },
                  ]}
                >
                  <Input placeholder="jperez" />
                </Form.Item>
              </Col>
              <Col xs={24} md={12}>
                <Form.Item
                  label="Contrasena"
                  name="password"
                  rules={[
                    { required: true, message: "La contrasena es obligatoria" },
                    { min: 8, message: "Minimo 8 caracteres" },
                  ]}
                >
                  <Input.Password placeholder="********" />
                </Form.Item>
              </Col>
              <Col xs={24} md={12}>
                <Form.Item
                  label="Nombre completo"
                  name="nombreCompleto"
                  rules={[{ required: true, message: "Ingrese el nombre" }]}
                >
                  <Input placeholder="Juan Perez" />
                </Form.Item>
              </Col>
              <Col xs={24} md={12}>
                <Form.Item
                  label="Email"
                  name="email"
                  rules={[{ type: "email", message: "Email invalido" }]}
                >
                  <Input placeholder="jperez@tributario.local" />
                </Form.Item>
              </Col>
              <Col xs={24} md={12}>
                <Form.Item label="Rol" name="rolId" rules={[{ required: true }]}>
                  <Select
                    options={roles.data.map((r) => ({ label: r.descripcion, value: r.id }))}
                    placeholder="Seleccionar rol"
                    onChange={() => {
                      form.setFieldValue("contribuyenteId", undefined);
                      setContribuyentes([]);
                    }}
                  />
                </Form.Item>
              </Col>

              {esContribuyente && (
                <Col xs={24} md={12}>
                  <Form.Item
                    label="Contribuyente asociado"
                    name="contribuyenteId"
                    rules={[
                      {
                        required: true,
                        message: "Un usuario con rol CONTRIBUYENTE debe estar asociado a un contribuyente",
                      },
                    ]}
                  >
                    <Select
                      showSearch
                      filterOption={false}
                      placeholder="Buscar por denominacion (min. 2 caracteres)"
                      onSearch={(v) => {
                        if (v.length >= 2) buscarContribuyentesSinUsuario(v);
                      }}
                      onFocus={() => {
                        if (contribuyentes.length === 0) buscarContribuyentesSinUsuario("");
                      }}
                      loading={buscando}
                      options={contribuyentes.map((c) => ({
                        label: `${c.nit} — ${c.denominacion} (${c.regimenCodigo})`,
                        value: c.id,
                      }))}
                      notFoundContent={
                        buscando
                          ? "Buscando..."
                          : "No hay contribuyentes sin usuario que coincidan"
                      }
                    />
                  </Form.Item>
                </Col>
              )}
            </Row>

            {esContribuyente && (
              <Alert
                type="info"
                showIcon
                message="Solo se listan contribuyentes que aun no tienen un usuario asociado. Si el contribuyente aun no existe en el padron, registrelo primero desde Contribuyentes."
                style={{ marginBottom: 16 }}
              />
            )}

            <Space>
              <Button type="primary" htmlType="submit" loading={saving}>
                Crear usuario
              </Button>
              <Button onClick={() => navigate("/usuarios")}>Cancelar</Button>
            </Space>
          </Form>
        </Card>
      </div>
    </>
  );
}
