import { client } from './client'
import type { ApiResult, Api, Page } from '../types'

export interface CreateApiPayload {
  name: string; url: string; method: string; timeoutMs: number
  checkIntervalMs: number; expectedStatusCode: number; description?: string
  authType?: string; authValue?: string; headers?: Record<string,string>
  requestBody?: string; environmentId?: number; tagIds?: number[]
}
export const apisApi = {
  getAll: (
  page = 0,
  size = 20,
  name = '',
  status = '',
  method = ''
) =>
  client.get<ApiResult<Page<Api>>>(
    `/apis?page=${page}&size=${size}&name=${name}&status=${status}&method=${method}`
  ),
  getById: (id: number) => client.get<ApiResult<Api>>(`/apis/${id}`),
  create: (payload: CreateApiPayload) => client.post<ApiResult<Api>>('/apis', payload),
  update: (id: number, payload: CreateApiPayload) => client.put<ApiResult<Api>>(`/apis/${id}`, payload),
  delete: (id: number) => client.delete<ApiResult<void>>(`/apis/${id}`),
  pause: (id: number) => client.patch<ApiResult<Api>>(`/apis/${id}/pause`),
  resume: (id: number) => client.patch<ApiResult<Api>>(`/apis/${id}/resume`),
}
