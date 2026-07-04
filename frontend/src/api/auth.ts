import { client } from './client'
import type { ApiResult, AuthResponse } from '../types'
export const authApi = {
  login: (email: string, password: string) =>
    client.post<ApiResult<AuthResponse>>('/auth/login', { email, password }),
  register: (data: { username: string; email: string; password: string; firstName?: string; lastName?: string }) =>
    client.post<ApiResult<AuthResponse>>('/auth/register', data),
  logout: (refreshToken: string) =>
    client.post('/auth/logout', null, { params: { refreshToken } }),
}
