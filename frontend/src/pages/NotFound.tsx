import { Button, Result } from "antd";
import { useNavigate } from "react-router-dom";

export function NotFound() {
  const navigate = useNavigate();
  return (
    <Result
      status="404"
      title="404"
      subTitle="La pagina solicitada no existe"
      extra={
        <Button type="primary" onClick={() => navigate("/")}>
          Volver al panel principal
        </Button>
      }
      style={{ paddingTop: 96 }}
    />
  );
}
