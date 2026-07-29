import type { AuthProvider } from "@refinedev/core";
import type { AuthResponse, LoginRequest, UsuarioAutenticado } from "../types/api";
import { extractErrorMessage, httpClient, TOKEN_KEY, USER_KEY } from "./httpClient";

export const authProvider: AuthProvider = {
  login: async ({ username, password }: LoginRequest) => {
    try {
      const { data } = await httpClient.post<AuthResponse>("/auth/login", { username, password });
      localStorage.setItem(TOKEN_KEY, data.token);
      localStorage.setItem(USER_KEY, JSON.stringify(data.usuario));
      return { success: true, redirectTo: "/" };
    } catch (error: any) {
      return {
        success: false,
        error: {
          name: "LoginError",
          message: extractErrorMessage(error, "Credenciales invalidas"),
        },
      };
    }
  },

  logout: async () => {
    try {
      await httpClient.post("/auth/logout");
    } catch {
      // ignora fallos del logout — el token igual se limpia local
    }
    localStorage.removeItem(TOKEN_KEY);
    localStorage.removeItem(USER_KEY);
    return { success: true, redirectTo: "/login" };
  },

  check: async () => {
    const token = localStorage.getItem(TOKEN_KEY);
    if (token) return { authenticated: true };
    return {
      authenticated: false,
      redirectTo: "/login",
      logout: true,
    };
  },

  onError: async (error) => {
    if (error?.response?.status === 401) {
      return { logout: true, redirectTo: "/login" };
    }
    return { error };
  },

  getPermissions: async () => {
    const raw = localStorage.getItem(USER_KEY);
    if (!raw) return null;
    const user = JSON.parse(raw) as UsuarioAutenticado;
    return user.rol;
  },

  getIdentity: async () => {
    const raw = localStorage.getItem(USER_KEY);
    if (!raw) return null;
    const user = JSON.parse(raw) as UsuarioAutenticado;
    return {
      id: user.id,
      name: user.nombreCompleto ?? user.username,
      username: user.username,
      email: user.email,
      rol: user.rol,
      contribuyenteId: user.contribuyenteId,
    };
  },
};
