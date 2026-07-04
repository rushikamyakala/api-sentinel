import { client } from './client'
import type { ApiResult, ResponseHistory, Page } from '../types'
export const historyApi = {
  getByApiId: (apiId: number, page = 0, size = 50) =>
    client.get<ApiResult<Page<ResponseHistory>>>(`/history/apis/${apiId}?page=${page}&size=${size}`)
}
