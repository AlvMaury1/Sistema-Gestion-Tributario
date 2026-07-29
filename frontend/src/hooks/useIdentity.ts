import { useGetIdentity } from "@refinedev/core";

export interface Identity {
  id: number;
  name: string;
  username: string;
  email: string | null;
  rol: string;
  contribuyenteId: number | null;
}

export const ROLES = {
  ADMINISTRADOR: "ADMINISTRADOR",
  FISCALIZADOR: "FISCALIZADOR",
  CONTRIBUYENTE: "CONTRIBUYENTE",
} as const;

export type RolCodigo = keyof typeof ROLES;

export function useIdentity() {
  const { data, isLoading } = useGetIdentity<Identity>();
  return {
    identity: data,
    isLoading,
    rol: data?.rol as RolCodigo | undefined,
    esAdmin: data?.rol === ROLES.ADMINISTRADOR,
    esFiscalizador: data?.rol === ROLES.FISCALIZADOR,
    esContribuyente: data?.rol === ROLES.CONTRIBUYENTE,
    contribuyenteId: data?.contribuyenteId ?? null,
  };
}
