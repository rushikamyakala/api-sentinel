export interface User {
  id: number
  username: string
  email: string
  firstName: string
  lastName: string
  fullName: string
  isActive: boolean
  roles: string[]
  lastLoginAt?: string
  createdAt: string
}

export interface AuthResponse {
  accessToken: string
  refreshToken: string
  tokenType: string
  expiresIn: number
  user: User
}

export interface Api {
  id: number
  name: string
  url: string
  method: string
  timeoutMs: number
  checkIntervalMs: number
  isActive: boolean
  isMonitoringPaused: boolean
  expectedStatusCode: number
  description?: string
  lastCheckedAt?: string
  lastStatus: 'HEALTHY'|'DOWN'|'DEGRADED'|'UNKNOWN'|'PAUSED'
  lastResponseTime?: number
  uptimePercentage: number
  environment?: Environment
  tags: Tag[]
  createdAt: string
  updatedAt: string
}

export interface Environment {
  id: number
  name: string
  description?: string
  color: string
}

export interface Tag {
  id: number
  name: string
  color: string
}

export interface Alert {
  id: number
  apiId: number
  apiName: string
  alertType: string
  severity: 'LOW'|'MEDIUM'|'HIGH'|'CRITICAL'
  status: 'OPEN'|'ACKNOWLEDGED'|'RESOLVED'
  title: string
  message?: string
  thresholdValue?: number
  actualValue?: number
  acknowledgedAt?: string
  resolvedAt?: string
  acknowledgedBy?: string
  createdAt: string
}

export interface Dashboard {
  totalApis: number
  healthyApis: number
  failedApis: number
  pausedApis: number
  availabilityPercentage: number
  averageResponseTime: number
  openAlerts: number
  todayFailures: number
  topSlowApis: Api[]
  topFailedApis: Api[]
  recentAlerts: Alert[]
}

export interface Analytics {
  apiId: number
  apiName: string
  dailyUptime: number
  weeklyUptime: number
  monthlyUptime: number
  avgResponseTime: number
  minResponseTime: number
  maxResponseTime: number
  availabilityPercentage: number
  errorDistribution: Record<string, number>
  totalDowntimeMinutes: number
  meanTimeBetweenFailures: number
  meanTimeToRecovery: number
  responseTimeSeries: TimePoint[]
  availabilitySeries: TimePoint[]
}

export interface TimePoint {
  timestamp: string
  value: number
}

export interface ResponseHistory {
  id: number
  apiId: number
  statusCode?: number
  responseTime?: number
  isHealthy: boolean
  errorType?: string
  errorMessage?: string
  retryCount: number
  checkedAt: string
}

export interface Notification {
  id: number
  type: string
  title: string
  message?: string
  isRead: boolean
  readAt?: string
  createdAt: string
  alertId?: number
}

export interface ApiResult<T> {
  success: boolean
  message?: string
  data: T
  errors?: Record<string, string>
}

export interface Page<T> {
  content: T[]
  totalElements: number
  totalPages: number
  size: number
  number: number
}
