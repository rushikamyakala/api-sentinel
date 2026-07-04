import { client } from './client'
import type { ApiResult, Dashboard } from '../types'
export const dashboardApi = { get: () => client.get<ApiResult<Dashboard>>('/dashboard') }
