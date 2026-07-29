import axios, { AxiosError } from "axios";

export const TOKEN_KEY = "tributario.token";
export const USER_KEY = "tributario.user";

export const API_BASE_URL = "/api";

export const httpClient = axios.create({
  baseURL: API_BASE_URL,
  headers: {
    "Content-Type": "application/json",
  },
});

export const publicHttpClient = axios.create({
  baseURL: API_BASE_URL,
  headers: {
    "Content-Type": "application/json",
  },
});

httpClient.interceptors.request.use((config) => {
  const token = localStorage.getItem(TOKEN_KEY);
  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
});

httpClient.interceptors.response.use(
  (response) => response,
  (error: AxiosError<any>) => {
    if (error.response?.status === 401) {
      localStorage.removeItem(TOKEN_KEY);
      localStorage.removeItem(USER_KEY);
    }
    return Promise.reject(error);
  }
);

/**
 * Extrae el mensaje mas util del ProblemDetail devuelto por el backend.
 */
export function extractErrorMessage(error: any, fallback = "Ocurrio un error inesperado"): string {
  const data = error?.response?.data;
  if (!data) return error?.message ?? fallback;
  if (typeof data === "string") return data;
  if (data.detail) return data.detail;
  if (data.title) return data.title;
  if (data.message) return data.message;
  return fallback;
}
