import { Button, Card, Col, Form, Input, Row, Space, Switch, Skeleton, message } from "antd";
import { useNavigate, useParams } from "react-router-dom";
import { useEffect, useState } from "react";
import { PageHeader } from "../../components/PageHeader";
import { api } from "../../providers/dataProvider";
import { extractErrorMessage } from "../../providers/httpClient";
import type { ActualizarImpuestoRequest, Impuesto } from "../../types/api";

export function ImpuestoEdit() {
  const { id } = useParams<{ id: string }>();
  const navigate = useNavigate();
  const [form] = Form.useForm<ActualizarImpuestoRequest>();
  const [loading, setLoading] = useState(true);
  const [saving, setSaving] = useState(false);
  const [messageApi, contextHolder] = message.useMessage();

  useEffect(() => {
    (async () => {
      try {
        const { data } = await api.get<Impuesto>(`/impuestos/${id}`);
        form.setFieldsValue({
          nombre: data.nombre,
          formulario: data.formulario,
          activo: data.activo,
        });
      } finally {
        setLoading(false);
      }
    })();
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [id]);

  const onFinish = async (values: ActualizarImpuestoRequest) => {
    setSaving(true);
    try {
      await api.put(`/impuestos/${id}`, values);
      messageApi.success("Impuesto actualizado");
      navigate("/impuestos");
    } catch (err) {
      messageApi.error(extractErrorMessage(err));
    } finally {
      setSaving(false);
    }
  };

  return (
    <>
      {contextHolder}
      <PageHeader title="Editar impuesto" breadcrumbs={[{ label: "Impuestos", path: "/impuestos" }, { label: id ?? "" }]} />
      <div className="tributario-page-content">
        <Card>
          {loading ? (
            <Skeleton active />
          ) : (
            <Form form={form} layout="vertical" onFinish={onFinish}>
              <Row gutter={16}>
                <Col xs={24} md={16}>
                  <Form.Item label="Nombre" name="nombre" rules={[{ required: true }]}>
                    <Input maxLength={100} />
                  </Form.Item>
                </Col>
                <Col xs={24} md={8}>
                  <Form.Item label="Formulario" name="formulario" rules={[{ required: true }]}>
                    <Input maxLength={20} />
                  </Form.Item>
                </Col>
                <Col xs={24}>
                  <Form.Item label="Activo" name="activo" valuePropName="checked">
                    <Switch />
                  </Form.Item>
                </Col>
              </Row>
              <Space>
                <Button type="primary" htmlType="submit" loading={saving}>
                  Guardar cambios
                </Button>
                <Button onClick={() => navigate("/impuestos")}>Cancelar</Button>
              </Space>
            </Form>
          )}
        </Card>
      </div>
    </>
  );
}
