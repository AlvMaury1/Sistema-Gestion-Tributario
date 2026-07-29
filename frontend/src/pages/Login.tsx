import { Alert, Button, Checkbox, Form, Input } from "antd";
import {
  BankOutlined,
  FileTextOutlined,
  LockOutlined,
  SafetyCertificateOutlined,
  UserOutlined,
} from "@ant-design/icons";
import { useLogin } from "@refinedev/core";
import { useState } from "react";
import { Link } from "react-router-dom";

interface LoginForm {
  username: string;
  password: string;
  recordarme: boolean;
}

export function Login() {
  const { mutate: login, isLoading } = useLogin<LoginForm>();
  const [errorMsg, setErrorMsg] = useState<string | null>(null);

  const onFinish = (values: LoginForm) => {
    setErrorMsg(null);
    login(values, {
      onError: (err) => setErrorMsg(err.message ?? "No fue posible iniciar sesión"),
    });
  };

  return (
    <main className="login-shell">
      <section className="login-story">
        <div style={{ display: "flex", alignItems: "center", gap: 14, color: "#FFFFFF" }}>
          <span className="brand-mark">
            <BankOutlined />
          </span>
          <span style={{ display: "grid", gap: 2 }}>
            <strong style={{ fontSize: 18, letterSpacing: "0.16em", lineHeight: 1 }}>SGTREF</strong>
            <small style={{ color: "rgba(255,255,255,0.6)", fontSize: 11 }}>
              Gestión tributaria de Bolivia
            </small>
          </span>
        </div>

        <div>
          <p className="eyebrow eyebrow--light">Una sola trazabilidad</p>
          <h1>
            Tributar con
            <br />
            <em>claridad.</em>
          </h1>
          <p className="login-story__lead">
            Registra, declara, paga y verifica cada obligación desde un expediente
            tributario conectado de principio a fin.
          </p>
          <div className="login-proof">
            <div>
              <FileTextOutlined style={{ fontSize: 22, color: "#E4A84D" }} />
              <span>
                <strong>IVA · IT · IUE</strong>
                Declaraciones y pagos
              </span>
            </div>
            <div>
              <SafetyCertificateOutlined style={{ fontSize: 22, color: "#E4A84D" }} />
              <span>
                <strong>Bitácora inmutable</strong>
                Cada movimiento respaldado
              </span>
            </div>
          </div>
        </div>

        <div className="login-story__footer">
          <span className="live-dot" />
          Servicios tributarios disponibles
          <span>·</span>
          Gestión 2026
        </div>
      </section>

      <section className="login-access">
        <div className="login-access__inner">
          <div className="login-heading" style={{ marginBottom: 28 }}>
            <p className="eyebrow">Acceso seguro</p>
            <h2>Bienvenido de vuelta</h2>
            <p>Ingresa con el usuario asignado a tu perfil.</p>
          </div>

          {errorMsg && (
            <Alert
              type="error"
              showIcon
              message={errorMsg}
              style={{ marginBottom: 18 }}
              closable
              onClose={() => setErrorMsg(null)}
            />
          )}

          <Form
            layout="vertical"
            onFinish={onFinish}
            initialValues={{ recordarme: false }}
            requiredMark={false}
          >
            <Form.Item
              label="Usuario"
              name="username"
              rules={[{ required: true, message: "Ingrese su usuario" }]}
            >
              <Input
                prefix={<UserOutlined style={{ color: "#687774" }} />}
                placeholder="Tu usuario"
                size="large"
                autoComplete="username"
              />
            </Form.Item>

            <Form.Item
              label="Contraseña"
              name="password"
              rules={[{ required: true, message: "Ingrese su contraseña" }]}
            >
              <Input.Password
                prefix={<LockOutlined style={{ color: "#687774" }} />}
                placeholder="Tu contraseña"
                size="large"
                autoComplete="current-password"
              />
            </Form.Item>

            <Form.Item name="recordarme" valuePropName="checked" style={{ marginBottom: 22 }}>
              <Checkbox>Recordarme en este equipo</Checkbox>
            </Form.Item>

            <Button
              type="primary"
              htmlType="submit"
              block
              size="large"
              loading={isLoading}
              style={{ height: 46, fontWeight: 500 }}
            >
              Ingresar al sistema
            </Button>
          </Form>

          <div className="login-legal" style={{ textAlign: "left" }}>
            <div style={{ marginBottom: 6, fontWeight: 600, color: "#12312F" }}>
              Cuentas de prueba:
            </div>
            <div style={{ display: "grid", gap: 3, fontSize: 12 }}>
              <span>
                <strong style={{ color: "#12312F" }}>admin</strong> / Admin123!
              </span>
              <span>
                <strong style={{ color: "#12312F" }}>fiscalizador</strong> / Fiscal123!
              </span>
              <span>
                <strong style={{ color: "#12312F" }}>servicios.andinos</strong> / Contribuyente123!
              </span>
            </div>
          </div>

          <div style={{ marginTop: 20, textAlign: "center", fontSize: 13, color: "#687774" }}>
            ¿No está inscrito?{" "}
            <Link to="/solicitud-inscripcion" style={{ color: "#36766E", fontWeight: 600 }}>
              Solicite su inscripción al padrón
            </Link>
            <div style={{ marginTop: 6 }}>
              <Link to="/solicitud-inscripcion/consultar" style={{ color: "#687774" }}>
                Consultar estado de un trámite
              </Link>
            </div>
          </div>
        </div>
      </section>
    </main>
  );
}
