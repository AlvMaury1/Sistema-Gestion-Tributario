import { Button, Card, Col, Form, Input, Row, Select, Space, Switch, Skeleton, message } from "antd";
import { useEffect, useState } from "react";
import { useNavigate, useParams } from "react-router-dom";
import { PageHeader } from "../../components/PageHeader";
import { api } from "../../providers/dataProvider";
import { extractErrorMessage } from "../../providers/httpClient";
import { useRoles } from "../../hooks/useCatalogos";
import type { ActualizarUsuarioRequest, Usuario } from "../../types/api";

export function UsuarioEdit() {
  const { id } = useParams<{ id: string }>();
  const navigate = useNavigate();
  const [form] = Form.useForm<ActualizarUsuarioRequest>();
  const [loading, setLoading] = useState(true);
  const [saving, setSaving] = useState(false);
  const [messageApi, contextHolder] = message.useMessage();
  const { data: roles } = useRoles();

  useEffect(() => {
    (async () => {
      try {
        const { data } = await api.get<Usuario>(`/usuarios/${id}`);
        const rol = roles.data.find((r) => r.codigo === data.rolCodigo);
        form.setFieldsValue({
          email: data.email ?? undefined,
          nombreCompleto: data.nombreCompleto ?? undefined,
          rolId: rol?.id,
          activo: data.activo,
        });
      } finally {
        setLoading(false);
      }
    })();
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [id]);

  const onFinish = async (values: ActualizarUsuarioRequest) => {
    setSaving(true);
    try {
      await api.put(`/usuarios/${id}`, values);
      messageApi.success("Usuario actualizado");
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
        title="Editar usuario"
        breadcrumbs={[{ label: "Usuarios", path: "/usuarios" }, { label: id ?? "" }]}
      />
      <div className="tributario-page-content">
        <Card>
          {loading ? (
            <Skeleton active />
          ) : (
            <Form form={form} layout="vertical" onFinish={onFinish}>
              <Row gutter={16}>
                <Col xs={24} md={12}>
                  <Form.Item label="Nombre completo" name="nombreCompleto">
                    <Input />
                  </Form.Item>
                </Col>
                <Col xs={24} md={12}>
                  <Form.Item label="Email" name="email" rules={[{ type: "email" }]}>
                    <Input />
                  </Form.Item>
                </Col>
                <Col xs={24} md={12}>
                  <Form.Item label="Rol" name="rolId" rules={[{ required: true }]}>
                    <Select options={roles.data.map((r) => ({ label: r.descripcion, value: r.id }))} />
                  </Form.Item>
                </Col>
                <Col xs={24} md={12}>
                  <Form.Item label="Activo" name="activo" valuePropName="checked">
                    <Switch />
                  </Form.Item>
                </Col>
              </Row>
              <Space>
                <Button type="primary" htmlType="submit" loading={saving}>
                  Guardar cambios
                </Button>
                <Button onClick={() => navigate("/usuarios")}>Cancelar</Button>
              </Space>
            </Form>
          )}
        </Card>
      </div>
    </>
  );
}
