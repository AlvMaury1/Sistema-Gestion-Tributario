import type { AuthResponse } from "./types";

export const API_URL =
  (typeof process !== "undefined"
    ? process.env.NEXT_PUBLIC_API_URL?.replace(/\/$/, "")
    : undefined) ?? "http://localhost:8080";

export class ApiRequestError extends Error {
  status: number;
  code?: string;
  fields?: Record<string, string>;

  constructor(
    message: string,
    status: number,
    code?: string,
    fields?: Record<string, string>,
  ) {
    super(message);
    this.name = "ApiRequestError";
    this.status = status;
    this.code = code;
    this.fields = fields;
  }
}

async function parseError(response: Response) {
  try {
    return (await response.json()) as {
      message?: string;
      code?: string;
      errors?: Record<string, string>;
    };
  } catch {
    return {};
  }
}

export async function apiRequest<T>(
  path: string,
  options: RequestInit = {},
  token?: string | null,
): Promise<T> {
  const headers = new Headers(options.headers);
  headers.set("Accept", "application/json");
  if (options.body && !headers.has("Content-Type")) {
    headers.set("Content-Type", "application/json; charset=utf-8");
  }
  if (token) {
    headers.set("Authorization", `Bearer ${token}`);
  }

  let response: Response;
  try {
    response = await fetch(`${API_URL}${path}`, {
      ...options,
      headers,
    });
  } catch {
    throw new ApiRequestError(
      "No pudimos conectar con el servidor tributario. Verifica que el backend esté iniciado.",
      0,
      "SIN_CONEXION",
    );
  }

  if (!response.ok) {
    const error = await parseError(response);
    throw new ApiRequestError(
      error.message ?? "La operación no pudo completarse.",
      response.status,
      error.code,
      error.errors,
    );
  }

  if (response.status === 204) {
    return undefined as T;
  }
  return (await response.json()) as T;
}

export async function login(
  username: string,
  password: string,
): Promise<AuthResponse> {
  return apiRequest<AuthResponse>("/api/auth/login", {
    method: "POST",
    body: JSON.stringify({ username, password }),
  });
}

export async function downloadFile(
  path: string,
  filename: string,
  token: string,
) {
  const response = await fetch(`${API_URL}${path}`, {
    headers: { Authorization: `Bearer ${token}` },
  });
  if (!response.ok) {
    const error = await parseError(response);
    throw new ApiRequestError(
      error.message ?? "No se pudo descargar el archivo.",
      response.status,
      error.code,
      error.errors,
    );
  }
  const blob = await response.blob();
  const url = URL.createObjectURL(blob);
  const anchor = document.createElement("a");
  anchor.href = url;
  anchor.download = filename;
  document.body.appendChild(anchor);
  anchor.click();
  anchor.remove();
  URL.revokeObjectURL(url);
}
