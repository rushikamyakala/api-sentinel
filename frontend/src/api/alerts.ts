import { client } from './client'
import type { ApiResult, Alert, Page } from '../types'
export const alertsApi = {
  getAll: (page = 0, size = 20) => client.get<ApiResult<Page<Alert>>>(`/alerts?page=${page}&size=${size}`),
  acknowledge: (id: number) => client.patch<ApiResult<Alert>>(`/alerts/${id}/acknowledge`),
  resolve: (id: number) => client.patch<ApiResult<Alert>>(`/alerts/${id}/resolve`),
}
