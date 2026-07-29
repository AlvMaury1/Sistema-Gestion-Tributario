import { Button, Result } from "antd";
import { useNavigate } from "react-router-dom";

export function Forbidden() {
  const navigate = useNavigate();
  return (
    <Result
      status="403"
      title="403"
      subTitle="No tienes permisos para acceder a esta seccion"
      extra={
        <Button type="primary" onClick={() => navigate("/")}>
          Volver al panel principal
        </Button>
      }
      style={{ paddingTop: 96 }}
    />
  );
}
