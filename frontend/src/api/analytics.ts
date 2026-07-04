import { client } from './client'
import type { ApiResult, Analytics } from '../types'
export const analyticsApi = {
  getByApiId: (apiId: number) => client.get<ApiResult<Analytics>>(`/analytics/apis/${apiId}`)
}
