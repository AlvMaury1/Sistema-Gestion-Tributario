import { Button, Card, Input, Select, Space, Table, Tag, Empty } from "antd";
import { PlusOutlined, SearchOutlined, EyeOutlined, EditOutlined } from "@ant-design/icons";
import { useNavigate } from "react-router-dom";
import { useEffect, useState } from "react";
import { PageHeader } from "../../components/PageHeader";
import { api } from "../../providers/dataProvider";
import { useCategorias, useRegimenes } from "../../hooks/useCatalogos";
import type {
  ContribuyenteResumen,
  EstadoContribuyente,
  PageResponse,
} from "../../types/api";

export function ContribuyentesList() {
  const navigate = useNavigate();
  const { data: regimenesData } = useRegimenes();
  const { data: categoriasData } = useCategorias();

  const [filtros, setFiltros] = useState({
    nit: "",
    denominacion: "",
    regimenId: undefined as number | undefined,
    categoriaId: undefined as number | undefined,
    estado: undefined as EstadoContribuyente | undefined,
  });
  const [pagination, setPagination] = useState({ page: 0, size: 10 });
  const [data, setData] = useState<PageResponse<ContribuyenteResumen> | null>(null);
  const [loading, setLoading] = useState(false);

  const cargar = async () => {
    setLoading(true);
    try {
      const params: Record<string, any> = {
        page: pagination.page,
        size: pagination.size,
        sort: "id,desc",
      };
      Object.entries(filtros).forEach(([k, v]) => {
        if (v !== undefined && v !== "" && v !== null) params[k] = v;
      });
      const { data } = await api.get<PageResponse<ContribuyenteResumen>>("/contribuyentes", {
        params,
      });
      setData(data);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    cargar();
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [pagination.page, pagination.size]);

  return (
    <>
      <PageHeader
        title="Contribuyentes"
        subtitle="Padron tributario · registro y consulta"
        extra={
          <Button
            type="primary"
            icon={<PlusOutlined />}
            onClick={() => navigate("/contribuyentes/nuevo")}
          >
            Registrar contribuyente
          </Button>
        }
      />

      <div className="tributario-page-content">
        <Card style={{ marginBottom: 16 }}>
          <Space wrap size={12}>
            <Input
              placeholder="Buscar por NIT"
              prefix={<SearchOutlined />}
              style={{ width: 180 }}
              allowClear
              value={filtros.nit}
              onChange={(e) => setFiltros({ ...filtros, nit: e.target.value })}
            />
            <Input
              placeholder="Denominacion"
              prefix={<SearchOutlined />}
              style={{ width: 240 }}
              allowClear
              value={filtros.denominacion}
              onChange={(e) => setFiltros({ ...filtros, denominacion: e.target.value })}
            />
            <Select
              placeholder="Regimen"
              style={{ width: 180 }}
              allowClear
              options={regimenesData?.data.map((r) => ({ label: r.nombre, value: r.id }))}
              value={filtros.regimenId}
              onChange={(v) => setFiltros({ ...filtros, regimenId: v })}
            />
            <Select
              placeholder="Categoria"
              style={{ width: 160 }}
              allowClear
              options={categoriasData?.data.map((c) => ({ label: c.nombre, value: c.id }))}
              value={filtros.categoriaId}
              onChange={(v) => setFiltros({ ...filtros, categoriaId: v })}
            />
            <Select
              placeholder="Estado"
              style={{ width: 140 }}
              allowClear
              options={[
                { label: "Activo", value: "ACTIVO" },
                { label: "Inactivo", value: "INACTIVO" },
              ]}
              value={filtros.estado}
              onChange={(v) => setFiltros({ ...filtros, estado: v })}
            />
            <Button type="primary" ghost onClick={cargar}>
              Aplicar filtros
            </Button>
            <Button
              onClick={() => {
                setFiltros({
                  nit: "",
                  denominacion: "",
                  regimenId: undefined,
                  categoriaId: undefined,
                  estado: undefined,
                });
                setPagination({ page: 0, size: 10 });
              }}
            >
              Limpiar
            </Button>
          </Space>
        </Card>

        <Card>
          <Table<ContribuyenteResumen>
            rowKey="id"
            loading={loading}
            dataSource={data?.contenido ?? []}
            locale={{
              emptyText: (
                <Empty
                  image={Empty.PRESENTED_IMAGE_SIMPLE}
                  description="No hay contribuyentes que coincidan con los filtros"
                />
              ),
            }}
            pagination={{
              current: pagination.page + 1,
              pageSize: pagination.size,
              total: data?.totalElementos ?? 0,
              showSizeChanger: true,
              showTotal: (total) => `${total} contribuyentes en total`,
              onChange: (p, s) => setPagination({ page: p - 1, size: s }),
            }}
            columns={[
              { title: "NIT", dataIndex: "nit", width: 140, sorter: false },
              { title: "Denominacion", dataIndex: "denominacion" },
              {
                title: "Regimen",
                dataIndex: "regimenCodigo",
                width: 120,
                render: (v: string) => <Tag>{v}</Tag>,
              },
              {
                title: "Categoria",
                dataIndex: "categoriaCodigo",
                width: 120,
                render: (v: string) => <Tag>{v}</Tag>,
              },
              {
                title: "Estado",
                dataIndex: "estado",
                width: 120,
                render: (v: EstadoContribuyente) => (
                  <Tag color={v === "ACTIVO" ? "green" : "red"}>{v}</Tag>
                ),
              },
              {
                title: "Acciones",
                width: 160,
                render: (_, row) => (
                  <Space size={4}>
                    <Button
                      type="link"
                      size="small"
                      icon={<EyeOutlined />}
                      onClick={() => navigate(`/contribuyentes/${row.id}`)}
                    >
                      Ver
                    </Button>
                    <Button
                      type="link"
                      size="small"
                      icon={<EditOutlined />}
                      onClick={() => navigate(`/contribuyentes/${row.id}/editar`)}
                    >
                      Editar
                    </Button>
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
