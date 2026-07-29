import { Button, Card, Popconfirm, Space, Table, Tag, message } from "antd";
import { PlusOutlined, EditOutlined, PoweroffOutlined, PlayCircleOutlined } from "@ant-design/icons";
import { useNavigate } from "react-router-dom";
import { useEffect, useState } from "react";
import { PageHeader } from "../../components/PageHeader";
import { api } from "../../providers/dataProvider";
import { extractErrorMessage } from "../../providers/httpClient";
import type { PageResponse, Usuario } from "../../types/api";
import dayjs from "dayjs";

export function UsuariosList() {
  const navigate = useNavigate();
  const [data, setData] = useState<PageResponse<Usuario> | null>(null);
  const [pagination, setPagination] = useState({ page: 0, size: 10 });
  const [loading, setLoading] = useState(false);
  const [messageApi, contextHolder] = message.useMessage();

  const cargar = async () => {
    setLoading(true);
    try {
      const { data } = await api.get<PageResponse<Usuario>>("/usuarios", {
        params: { page: pagination.page, size: pagination.size, sort: "id,desc" },
      });
      setData(data);
    } catch (err) {
      messageApi.error(extractErrorMessage(err));
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    cargar();
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [pagination]);

  return (
    <>
      {contextHolder}
      <PageHeader
        title="Usuarios"
        subtitle="Gestion de accesos internos y roles"
        extra={
          <Button type="primary" icon={<PlusOutlined />} onClick={() => navigate("/usuarios/nuevo")}>
            Crear usuario
          </Button>
        }
      />
      <div className="tributario-page-content">
        <Card>
          <Table<Usuario>
            rowKey="id"
            loading={loading}
            dataSource={data?.contenido ?? []}
            pagination={{
              current: pagination.page + 1,
              pageSize: pagination.size,
              total: data?.totalElementos ?? 0,
              onChange: (p, s) => setPagination({ page: p - 1, size: s }),
            }}
            columns={[
              { title: "Usuario", dataIndex: "username", width: 160 },
              { title: "Nombre", dataIndex: "nombreCompleto", render: (v) => v ?? "—" },
              { title: "Email", dataIndex: "email", render: (v) => v ?? "—" },
              { title: "Rol", dataIndex: "rolCodigo", width: 160, render: (v) => <Tag color="blue">{v}</Tag> },
              {
                title: "Estado",
                dataIndex: "activo",
                width: 100,
                render: (v: boolean) => (
                  <Tag color={v ? "green" : "red"}>{v ? "Activo" : "Inactivo"}</Tag>
                ),
              },
              {
                title: "Ultima sesion",
                dataIndex: "ultimaSesion",
                width: 160,
                render: (v: string | null) => (v ? dayjs(v).format("DD/MM/YYYY HH:mm") : "—"),
              },
              {
                title: "",
                width: 220,
                render: (_, row) => (
                  <Space>
                    <Button
                      type="link"
                      size="small"
                      icon={<EditOutlined />}
                      onClick={() => navigate(`/usuarios/${row.id}/editar`)}
                    >
                      Editar
                    </Button>
                    <Popconfirm
                      title={row.activo ? "Desactivar usuario" : "Activar usuario"}
                      description={
                        row.activo
                          ? "El usuario no podrá iniciar sesión hasta ser reactivado."
                          : "El usuario podrá iniciar sesión nuevamente."
                      }
                      okText="Sí, continuar"
                      cancelText="Cancelar"
                      onConfirm={async () => {
                        try {
                          await api.patch(`/usuarios/${row.id}/estado`, { active: !row.activo });
                          messageApi.success(
                            row.activo ? "Usuario desactivado" : "Usuario activado"
                          );
                          cargar();
                        } catch (err) {
                          messageApi.error(extractErrorMessage(err));
                        }
                      }}
                    >
                      <Button
                        type="link"
                        size="small"
                        danger={row.activo}
                        icon={row.activo ? <PoweroffOutlined /> : <PlayCircleOutlined />}
                      >
                        {row.activo ? "Desactivar" : "Activar"}
                      </Button>
                    </Popconfirm>
                  </Space>
                ),
              },
            ]}
          />
        </Card>
      </div>
    </>
  );
}
