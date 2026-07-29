import { useCustom } from "@refinedev/core";
import type { CatalogoItem, Rol } from "../types/api";

export function useRegimenes() {
  return useCustom<CatalogoItem[]>({ url: "/catalogos/regimenes", method: "get" });
}

export function useCategorias() {
  return useCustom<CatalogoItem[]>({ url: "/catalogos/categorias", method: "get" });
}

export function useTiposContribuyente() {
  return useCustom<CatalogoItem[]>({ url: "/catalogos/tipos-contribuyente", method: "get" });
}

export function useActividadesEconomicas() {
  return useCustom<CatalogoItem[]>({ url: "/catalogos/actividades-economicas", method: "get" });
}

export function useRoles() {
  // No hay endpoint /roles todavia. Como workaround: rol se elige por codigo conocido.
  // Sprint 2 puede exponer /api/roles. Aqui devolvemos los 3 codigos base.
  return {
    data: {
      data: [
        { id: 1, codigo: "ADMINISTRADOR", descripcion: "Administrador tributario" },
        { id: 2, codigo: "CONTRIBUYENTE", descripcion: "Contribuyente registrado" },
        { id: 3, codigo: "FISCALIZADOR", descripcion: "Fiscalizador / Auditor" },
      ] as Rol[],
    },
    isLoading: false,
  };
}
