import { Button, Card, Col, Form, Input, Row, Select, Space, Skeleton, message } from "antd";
import { useNavigate, useParams } from "react-router-dom";
import { useEffect, useState } from "react";
import { PageHeader } from "../../components/PageHeader";
import { api } from "../../providers/dataProvider";
import { extractErrorMessage } from "../../providers/httpClient";
import { useActividadesEconomicas } from "../../hooks/useCatalogos";
import type { ActualizarContribuyenteRequest, Contribuyente } from "../../types/api";

export function ContribuyenteEdit() {
  const { id } = useParams<{ id: string }>();
  const navigate = useNavigate();
  const [form] = Form.useForm<ActualizarContribuyenteRequest>();
  const [loading, setLoading] = useState(true);
  const [saving, setSaving] = useState(false);
  const [messageApi, contextHolder] = message.useMessage();
  const { data: actividades } = useActividadesEconomicas();

  useEffect(() => {
    (async () => {
      try {
        const { data } = await api.get<Contribuyente>(`/contribuyentes/${id}`);
        form.setFieldsValue({
          domicilioFiscal: data.domicilioFiscal,
          actividadEconomicaId: data.actividadEconomicaId,
          email: data.email ?? undefined,
          telefono: data.telefono ?? undefined,
        });
      } finally {
        setLoading(false);
      }
    })();
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [id]);

  const onFinish = async (values: ActualizarContribuyenteRequest) => {
    setSaving(true);
    try {
      await api.put(`/contribuyentes/${id}`, values);
      messageApi.success("Datos actualizados");
      navigate(`/contribuyentes/${id}`);
    } catch (err) {
      messageApi.error(extractErrorMessage(err, "No se pudieron actualizar los datos"));
    } finally {
      setSaving(false);
    }
  };

  return (
    <>
      {contextHolder}
      <PageHeader
        title="Editar contribuyente"
        breadcrumbs={[
          { label: "Contribuyentes", path: "/contribuyentes" },
          { label: id ?? "" },
        ]}
      />
      <div className="tributario-page-content">
        <Card>
          {loading ? (
            <Skeleton active />
          ) : (
            <Form form={form} layout="vertical" onFinish={onFinish}>
              <Row gutter={16}>
                <Col xs={24}>
                  <Form.Item
                    label="Domicilio fiscal"
                    name="domicilioFiscal"
                    rules={[{ required: true, message: "El domicilio es obligatorio" }]}
                  >
                    <Input maxLength={250} />
                  </Form.Item>
                </Col>
                <Col xs={24} md={12}>
                  <Form.Item
                    label="Actividad economica"
                    name="actividadEconomicaId"
                    rules={[{ required: true }]}
                  >
                    <Select
                      options={actividades?.data.map((a) => ({ label: a.nombre, value: a.id }))}
                    />
                  </Form.Item>
                </Col>
                <Col xs={24} md={12}>
                  <Form.Item
                    label="Email"
                    name="email"
                    rules={[{ type: "email", message: "Email invalido" }]}
                  >
                    <Input maxLength={150} />
                  </Form.Item>
                </Col>
                <Col xs={24} md={12}>
                  <Form.Item label="Telefono" name="telefono">
                    <Input maxLength={30} />
                  </Form.Item>
                </Col>
              </Row>

              <Space>
                <Button type="primary" htmlType="submit" loading={saving}>
                  Guardar cambios
                </Button>
                <Button onClick={() => navigate(`/contribuyentes/${id}`)}>Cancelar</Button>
              </Space>
            </Form>
          )}
        </Card>
      </div>
    </>
  );
}
