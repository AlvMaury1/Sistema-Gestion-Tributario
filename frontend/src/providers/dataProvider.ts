import type {
  BaseKey,
  CreateParams,
  CreateResponse,
  CustomParams,
  CustomResponse,
  DataProvider,
  DeleteOneResponse,
  GetListResponse,
  GetOneResponse,
  UpdateResponse,
} from "@refinedev/core";
import { httpClient, API_BASE_URL } from "./httpClient";
import type { PageResponse } from "../types/api";

/**
 * DataProvider a medida que habla con el backend Spring:
 *  - Pageable:   ?page=0&size=10&sort=campo,asc
 *  - Response:   { contenido, pagina, tamanio, totalElementos, totalPaginas, primera, ultima }
 *
 * Recursos que devuelven listas planas (no paginadas): impuestos, alicuotas, feriados,
 * catalogos, obligaciones. Para esos, no envia pageable y usa el JSON tal cual.
 */
const RESOURCES_SIN_PAGINADO = new Set<string>([
  "impuestos",
  "alicuotas",
  "feriados",
  "obligaciones",
  "catalogos/regimenes",
  "catalogos/categorias",
  "catalogos/tipos-contribuyente",
  "catalogos/actividades-economicas",
]);

function isPageResponse<T>(data: any): data is PageResponse<T> {
  return data && typeof data === "object" && Array.isArray(data.contenido);
}

export const dataProvider: DataProvider = {
  getApiUrl: () => API_BASE_URL,

  getList: async ({ resource, pagination, sorters, filters, meta }): Promise<GetListResponse<any>> => {
    const params: Record<string, any> = {};
    const paginado = !RESOURCES_SIN_PAGINADO.has(resource);

    if (paginado) {
      const page = pagination?.current ? pagination.current - 1 : 0;
      const size = pagination?.pageSize ?? 10;
      params.page = page;
      params.size = size;

      if (sorters && sorters.length > 0) {
        params.sort = sorters.map((s) => `${s.field},${s.order}`).join("&sort=");
      }
    }

    if (filters) {
      for (const filter of filters) {
        if ("field" in filter && filter.value !== undefined && filter.value !== null && filter.value !== "") {
          params[filter.field] = filter.value;
        }
      }
    }

    // Los recursos custom con query params extras vienen por meta.query
    if (meta?.query) {
      Object.assign(params, meta.query);
    }

    const { data } = await httpClient.get(`/${resource}`, { params });

    if (isPageResponse(data)) {
      return {
        data: data.contenido,
        total: data.totalElementos,
      };
    }
    if (Array.isArray(data)) {
      return { data, total: data.length };
    }
    return { data: [data], total: 1 };
  },

  getOne: async ({ resource, id }): Promise<GetOneResponse<any>> => {
    const { data } = await httpClient.get(`/${resource}/${id}`);
    return { data };
  },

  create: async ({ resource, variables, meta }: CreateParams<any>): Promise<CreateResponse<any>> => {
    const url = meta?.url ?? `/${resource}`;
    const { data } = await httpClient.post(url, variables);
    return { data };
  },

  update: async ({ resource, id, variables, meta }): Promise<UpdateResponse<any>> => {
    const method = meta?.method ?? "put";
    const url = meta?.url ?? `/${resource}/${id}`;
    const { data } = await httpClient.request({ url, method, data: variables });
    return { data };
  },

  deleteOne: async ({ resource, id, variables, meta }): Promise<DeleteOneResponse<any>> => {
    const url = meta?.url ?? `/${resource}/${id}`;
    const { data } = await httpClient.delete(url, { data: variables });
    return { data };
  },

  custom: async ({ url, method, payload, query, headers }: CustomParams): Promise<CustomResponse<any>> => {
    const response = await httpClient.request({
      url: url.startsWith("http") ? url : url,
      method,
      data: payload,
      params: query,
      headers,
    });
    return { data: response.data };
  },
};

/**
 * Helper para llamadas ad-hoc fuera del ciclo de Refine (modales, acciones).
 */
export const api = httpClient;

export function pathForResource(resource: string, id?: BaseKey): string {
  return id === undefined ? `/${resource}` : `/${resource}/${id}`;
}
