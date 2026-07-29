import {
  Alert,
  Button,
  Card,
  Col,
  DatePicker,
  Descriptions,
  Divider,
  Form,
  Input,
  message,
  Row,
  Select,
  Space,
  Steps,
  Typography,
} from "antd";
import { ArrowLeftOutlined, ArrowRightOutlined, CheckOutlined, CopyOutlined, SendOutlined } from "@ant-design/icons";
import { useState } from "react";
import { useNavigate } from "react-router-dom";
import dayjs, { Dayjs } from "dayjs";
import { PublicShell } from "../../components/PublicShell";
import { publicHttpClient } from "../../providers/httpClient";
import { extractErrorMessage } from "../../providers/httpClient";
import { COLORS } from "../../theme";
import type {
  SolicitudCreateRequest,
  SolicitudResponse,
  TipoDocumento,
  TipoPersona,
} from "../../types/api";

const { Title, Paragraph, Text } = Typography;

interface FormState {
  tipoPersona?: TipoPersona;
  tipoDocumento?: TipoDocumento;
  numeroDocumento?: string;
  complementoCi?: string;
  razonSocial?: string;
  nombres?: string;
  apellidoPaterno?: string;
  apellidoMaterno?: string;
  email?: string;
  telefono?: string;
  domicilioFiscal?: string;
  fechaInicioActividades?: Dayjs;
}

const tipoPersonaOptions: { label: string; value: TipoPersona }[] = [
  { label: "Persona natural", value: "NATURAL" },
  { label: "Persona jurídica", value: "JURIDICA" },
  { label: "Empresa unipersonal", value: "EMPRESA_UNIPERSONAL" },
];

const tipoDocumentoOptions: { label: string; value: TipoDocumento }[] = [
  { label: "Cédula de identidad (CI)", value: "CI" },
  { label: "CI extranjero", value: "CI_EXTRANJERO" },
  { label: "Pasaporte", value: "PASAPORTE" },
];

export function SolicitudInscripcionPublica() {
  const navigate = useNavigate();
  const [step, setStep] = useState(0);
  const [state, setState] = useState<FormState>({ tipoDocumento: "CI" });
  const [enviando, setEnviando] = useState(false);
  const [respuesta, setRespuesta] = useState<SolicitudResponse | null>(null);
  const [messageApi, contextHolder] = message.useMessage();

  const merge = (patch: Partial<FormState>) => setState((prev) => ({ ...prev, ...patch }));

  const puedeAvanzar = (): boolean => {
    if (step === 0) {
      if (!state.tipoPersona || !state.email) return false;
      if (!state.tipoDocumento || !state.numeroDocumento?.trim()) return false;
      if (state.tipoPersona === "NATURAL") {
        return !!(state.nombres && state.apellidoPaterno);
      }
      return !!state.razonSocial;
    }
    if (step === 1) {
      return !!(state.domicilioFiscal && state.fechaInicioActividades);
    }
    return true;
  };

  const enviar = async () => {
    if (!puedeAvanzar()) return;
    setEnviando(true);
    try {
      const payload: SolicitudCreateRequest = {
        tipoPersona: state.tipoPersona!,
        tipoDocumento: state.tipoDocumento!,
        numeroDocumento: state.numeroDocumento!.trim(),
        complementoCi: state.tipoDocumento === "CI" && state.complementoCi?.trim()
          ? state.complementoCi.trim().toUpperCase()
          : undefined,
        razonSocial: state.razonSocial,
        nombres: state.nombres,
        apellidoPaterno: state.apellidoPaterno,
        apellidoMaterno: state.apellidoMaterno,
        domicilioFiscal: state.domicilioFiscal!,
        email: state.email!,
        telefono: state.telefono,
        fechaInicioActividades: state.fechaInicioActividades!.format("YYYY-MM-DD"),
      };
      const { data } = await publicHttpClient.post<SolicitudResponse>("/public/solicitudes", payload);
      setRespuesta(data);
      messageApi.success("Solicitud enviada correctamente");
    } catch (err) {
      messageApi.error(extractErrorMessage(err, "No se pudo enviar la solicitud"));
    } finally {
      setEnviando(false);
    }
  };

  const copiar = (texto: string) => {
    navigator.clipboard.writeText(texto);
    messageApi.success("Copiado al portapapeles");
  };

  if (respuesta) {
    return (
      <PublicShell eyebrow="Solicitud enviada">
        {contextHolder}
        <Card style={{ borderRadius: 22, textAlign: "center", padding: "20px 12px" }}>
          <div
            style={{
              width: 76,
              height: 76,
              borderRadius: 24,
              background: COLORS.forestSoft,
              color: COLORS.forest,
              display: "grid",
              placeItems: "center",
              fontSize: 34,
              margin: "0 auto 20px",
            }}
          >
            <CheckOutlined />
          </div>
          <p className="eyebrow">Trámite generado</p>
          <Title level={2} className="display-title" style={{ margin: "6px 0 12px" }}>
            Su solicitud fue recibida
          </Title>
          <Paragraph style={{ color: COLORS.textSecondary, maxWidth: 480, margin: "0 auto 24px" }}>
            El administrador tributario revisará sus datos y le asignará el NIT y el régimen que
            corresponda. Podrá consultar el estado con el número{" "}
            <Text strong>{respuesta.numeroTramite}</Text>.
          </Paragraph>

          <div
            style={{
              display: "inline-flex",
              alignItems: "center",
              gap: 12,
              padding: "16px 22px",
              background: COLORS.paperDeep,
              borderRadius: 14,
              marginBottom: 24,
            }}
          >
            <Text style={{ fontSize: 22, fontWeight: 700, letterSpacing: "0.08em", color: COLORS.ink }}>
              {respuesta.numeroTramite}
            </Text>
            <Button icon={<CopyOutlined />} onClick={() => copiar(respuesta.numeroTramite)}>
              Copiar
            </Button>
          </div>

          <Space size={12}>
            <Button onClick={() => navigate("/solicitud-inscripcion/consultar")}>
              Consultar estado
            </Button>
            <Button type="primary" onClick={() => navigate("/login")}>
              Ir al portal
            </Button>
          </Space>
        </Card>
      </PublicShell>
    );
  }

  return (
    <PublicShell eyebrow="Nueva inscripción">
      {contextHolder}
      <Card style={{ borderRadius: 22 }}>
        <div style={{ marginBottom: 24 }}>
          <p className="eyebrow">Registro tributario</p>
          <Title level={2} className="display-title" style={{ margin: "4px 0 6px" }}>
            Solicitud de inscripción al padrón
          </Title>
          <Paragraph style={{ color: COLORS.textSecondary, margin: 0 }}>
            Complete los tres pasos con sus datos personales y de la empresa. El administrador
            tributario asignará el NIT, el régimen y las actividades económicas al aprobar su
            solicitud.
          </Paragraph>
        </div>

        <Steps
          current={step}
          size="small"
          style={{ marginBottom: 28 }}
          items={[
            { title: "Datos del solicitante" },
            { title: "Datos de la empresa" },
            { title: "Revisar y enviar" },
          ]}
        />

        {step === 0 && (
          <Row gutter={16}>
            <Col span={12}>
              <Form.Item label="Tipo de persona" required>
                <Select
                  placeholder="Seleccione"
                  options={tipoPersonaOptions}
                  value={state.tipoPersona}
                  onChange={(v) => merge({ tipoPersona: v })}
                />
              </Form.Item>
            </Col>
            <Col span={12}>
              <Form.Item label="Correo electrónico" required>
                <Input
                  placeholder="contacto@empresa.bo"
                  value={state.email}
                  onChange={(e) => merge({ email: e.target.value })}
                />
              </Form.Item>
            </Col>
            <Col span={8}>
              <Form.Item label="Tipo de documento" required>
                <Select
                  options={tipoDocumentoOptions}
                  value={state.tipoDocumento}
                  onChange={(v) => merge({ tipoDocumento: v, complementoCi: undefined })}
                />
              </Form.Item>
            </Col>
            <Col span={state.tipoDocumento === "CI" ? 10 : 16}>
              <Form.Item label="Número de documento" required>
                <Input
                  placeholder="Ej. 8901234"
                  value={state.numeroDocumento}
                  onChange={(e) => merge({ numeroDocumento: e.target.value.replace(/[^0-9A-Za-z]/g, "") })}
                  maxLength={20}
                />
              </Form.Item>
            </Col>
            {state.tipoDocumento === "CI" && (
              <Col span={6}>
                <Form.Item label="Complemento (opcional)">
                  <Input
                    placeholder="1K, LP, ..."
                    value={state.complementoCi}
                    onChange={(e) => merge({ complementoCi: e.target.value.toUpperCase() })}
                    maxLength={3}
                  />
                </Form.Item>
              </Col>
            )}
            {state.tipoPersona === "NATURAL" ? (
              <>
                <Col span={8}>
                  <Form.Item label="Nombres" required>
                    <Input value={state.nombres} onChange={(e) => merge({ nombres: e.target.value })} />
                  </Form.Item>
                </Col>
                <Col span={8}>
                  <Form.Item label="Apellido paterno" required>
                    <Input
                      value={state.apellidoPaterno}
                      onChange={(e) => merge({ apellidoPaterno: e.target.value })}
                    />
                  </Form.Item>
                </Col>
                <Col span={8}>
                  <Form.Item label="Apellido materno">
                    <Input
                      value={state.apellidoMaterno}
                      onChange={(e) => merge({ apellidoMaterno: e.target.value })}
                    />
                  </Form.Item>
                </Col>
              </>
            ) : (
              state.tipoPersona && (
                <Col span={24}>
                  <Form.Item label="Nombre del representante legal (opcional)">
                    <Input.Group compact>
                      <Input
                        style={{ width: "34%" }}
                        placeholder="Nombres"
                        value={state.nombres}
                        onChange={(e) => merge({ nombres: e.target.value })}
                      />
                      <Input
                        style={{ width: "33%" }}
                        placeholder="Apellido paterno"
                        value={state.apellidoPaterno}
                        onChange={(e) => merge({ apellidoPaterno: e.target.value })}
                      />
                      <Input
                        style={{ width: "33%" }}
                        placeholder="Apellido materno"
                        value={state.apellidoMaterno}
                        onChange={(e) => merge({ apellidoMaterno: e.target.value })}
                      />
                    </Input.Group>
                  </Form.Item>
                </Col>
              )
            )}
            <Col span={12}>
              <Form.Item label="Teléfono">
                <Input
                  placeholder="Ej. 71234567"
                  value={state.telefono}
                  onChange={(e) => merge({ telefono: e.target.value })}
                />
              </Form.Item>
            </Col>
          </Row>
        )}

        {step === 1 && (
          <Row gutter={16}>
            {state.tipoPersona !== "NATURAL" && (
              <Col span={24}>
                <Form.Item label="Razón social / denominación comercial" required>
                  <Input
                    placeholder="Ej. Comercial Andina S.R.L."
                    value={state.razonSocial}
                    onChange={(e) => merge({ razonSocial: e.target.value })}
                  />
                </Form.Item>
              </Col>
            )}
            <Col span={24}>
              <Form.Item label="Domicilio fiscal" required>
                <Input.TextArea
                  rows={3}
                  placeholder="Calle, número, zona, ciudad"
                  value={state.domicilioFiscal}
                  onChange={(e) => merge({ domicilioFiscal: e.target.value })}
                />
              </Form.Item>
            </Col>
            <Col span={12}>
              <Form.Item label="Fecha de inicio de actividades" required>
                <DatePicker
                  format="DD/MM/YYYY"
                  style={{ width: "100%" }}
                  disabledDate={(d) => d && d.isAfter(dayjs())}
                  value={state.fechaInicioActividades}
                  onChange={(d) => merge({ fechaInicioActividades: d ?? undefined })}
                />
              </Form.Item>
            </Col>
          </Row>
        )}

        {step === 2 && (
          <>
            <Alert
              type="info"
              showIcon
              message="Revise los datos antes de enviar. El NIT, régimen tributario, categoría y actividades económicas serán asignados por el administrador al aprobar la solicitud."
              style={{ marginBottom: 20 }}
            />
            <Descriptions column={2} bordered size="small">
              <Descriptions.Item label="Tipo de persona">{state.tipoPersona}</Descriptions.Item>
              <Descriptions.Item label="Correo">{state.email}</Descriptions.Item>
              <Descriptions.Item label="Documento" span={2}>
                {state.tipoDocumento} {state.numeroDocumento}
                {state.tipoDocumento === "CI" && state.complementoCi ? ` ${state.complementoCi}` : ""}
              </Descriptions.Item>
              {state.tipoPersona !== "NATURAL" && (
                <Descriptions.Item label="Razón social" span={2}>
                  {state.razonSocial}
                </Descriptions.Item>
              )}
              {(state.nombres || state.apellidoPaterno) && (
                <Descriptions.Item label={state.tipoPersona === "NATURAL" ? "Nombre completo" : "Representante legal"} span={2}>
                  {[state.nombres, state.apellidoPaterno, state.apellidoMaterno].filter(Boolean).join(" ")}
                </Descriptions.Item>
              )}
              <Descriptions.Item label="Teléfono">{state.telefono ?? "—"}</Descriptions.Item>
              <Descriptions.Item label="Inicio actividades">
                {state.fechaInicioActividades?.format("DD/MM/YYYY")}
              </Descriptions.Item>
              <Descriptions.Item label="Domicilio fiscal" span={2}>
                {state.domicilioFiscal}
              </Descriptions.Item>
            </Descriptions>
          </>
        )}

        <Divider />
        <div style={{ display: "flex", justifyContent: "space-between" }}>
          <Button
            icon={<ArrowLeftOutlined />}
            onClick={() => setStep(Math.max(0, step - 1))}
            disabled={step === 0}
          >
            Anterior
          </Button>
          {step < 2 ? (
            <Button
              type="primary"
              icon={<ArrowRightOutlined />}
              iconPosition="end"
              disabled={!puedeAvanzar()}
              onClick={() => setStep(step + 1)}
            >
              Siguiente
            </Button>
          ) : (
            <Button type="primary" icon={<SendOutlined />} loading={enviando} onClick={enviar}>
              Enviar solicitud
            </Button>
          )}
        </div>
      </Card>

      <div style={{ textAlign: "center", marginTop: 18 }}>
        <Text style={{ color: COLORS.textSecondary }}>
          ¿Ya envió su solicitud?{" "}
          <a onClick={() => navigate("/solicitud-inscripcion/consultar")}>Consulte el estado</a>
        </Text>
      </div>
    </PublicShell>
  );
}
