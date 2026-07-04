import { client } from './client'
import type { ApiResult, Notification, Page } from '../types'
export const notificationsApi = {
  getAll: (page = 0) => client.get<ApiResult<Page<Notification>>>(`/notifications?page=${page}&size=20`),
  getUnreadCount: () => client.get<ApiResult<number>>('/notifications/unread-count'),
  markAllRead: () => client.post<ApiResult<void>>('/notifications/mark-all-read')
}
