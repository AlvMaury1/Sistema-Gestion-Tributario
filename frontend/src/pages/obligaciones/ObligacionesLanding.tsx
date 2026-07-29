import { Button, Card, Empty, Select, Space, Table, Tag, message } from "antd";
import { PlusOutlined, EyeOutlined } from "@ant-design/icons";
import { useEffect, useState } from "react";
import { useNavigate } from "react-router-dom";
import { PageHeader } from "../../components/PageHeader";
import { api } from "../../providers/dataProvider";
import { extractErrorMessage } from "../../providers/httpClient";
import type { ContribuyenteResumen, Obligacion, PageResponse } from "../../types/api";
import dayjs from "dayjs";
import { useSearchParams } from "react-router-dom";
import { useIdentity } from "../../hooks/useIdentity";

export function ObligacionesLanding() {
  const navigate = useNavigate();
  const { esAdmin, esContribuyente, contribuyenteId: propioContribuyenteId } = useIdentity();
  const [searchParams] = useSearchParams();
  const contribuyenteIdParam = searchParams.get("contribuyenteId");
  const [contribuyenteId, setContribuyenteId] = useState<number | undefined>(
    esContribuyente && propioContribuyenteId ? propioContribuyenteId :
    contribuyenteIdParam ? Number(contribuyenteIdParam) : undefined
  );
  const [contribuyentes, setContribuyentes] = useState<ContribuyenteResumen[]>([]);
  const [obligaciones, setObligaciones] = useState<Obligacion[]>([]);
  const [loading, setLoading] = useState(false);
  const [messageApi, contextHolder] = message.useMessage();

  const buscar = async (texto: string) => {
    if (!texto || texto.length < 2) return;
    const { data } = await api.get<PageResponse<ContribuyenteResumen>>("/contribuyentes", {
      params: { denominacion: texto, size: 10, page: 0 },
    });
    setContribuyentes(data.contenido);
  };

  useEffect(() => {
    if (!contribuyenteId) return;
    (async () => {
      setLoading(true);
      try {
        const { data } = await api.get<Obligacion[]>("/obligaciones", {
          params: { contribuyenteId },
        });
        setObligaciones(data);
      } catch (err) {
        messageApi.error(extractErrorMessage(err));
      } finally {
        setLoading(false);
      }
    })();
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [contribuyenteId]);

  return (
    <>
      {contextHolder}
      <PageHeader
        title={esContribuyente ? "Mis obligaciones" : "Obligaciones tributarias"}
        subtitle={esContribuyente ? "Consulta de sus obligaciones vigentes y sus periodos" : "Consultar y asignar obligaciones por contribuyente"}
        extra={
          esAdmin && (
            <Button type="primary" icon={<PlusOutlined />} onClick={() => navigate("/obligaciones/nueva")}>
              Asignar obligacion
            </Button>
          )
        }
      />
      <div className="tributario-page-content">
        {!esContribuyente && (
          <Card style={{ marginBottom: 16 }}>
            <Space>
              <span>Contribuyente:</span>
              <Select
                showSearch
                filterOption={false}
                style={{ width: 400 }}
                placeholder="Buscar por denominacion (min. 2 caracteres)"
                value={contribuyenteId}
                onSearch={buscar}
                onChange={setContribuyenteId}
                options={contribuyentes.map((c) => ({
                  label: `${c.nit} — ${c.denominacion}`,
                  value: c.id,
                }))}
                notFoundContent="Escriba al menos 2 caracteres"
              />
            </Space>
          </Card>
        )}

        <Card>
          {!contribuyenteId ? (
            <Empty description={esContribuyente ? "Su cuenta no esta vinculada a un contribuyente" : "Seleccione un contribuyente para ver sus obligaciones"} />
          ) : (
            <Table<Obligacion>
              rowKey="id"
              loading={loading}
              dataSource={obligaciones}
              pagination={false}
              locale={{ emptyText: "Este contribuyente aun no tiene obligaciones asignadas" }}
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
                  title: "Estado",
                  dataIndex: "vigente",
                  width: 100,
                  render: (v: boolean) => (v ? <Tag color="green">VIGENTE</Tag> : <Tag color="red">CESADA</Tag>),
                },
                {
                  title: "",
                  width: 130,
                  render: (_, row) => (
                    <Button
                      type="link"
                      size="small"
                      icon={<EyeOutlined />}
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
      </div>
    </>
  );
}
