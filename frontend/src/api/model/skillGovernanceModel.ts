import type { CommonSearchParams, PaginatedResponse } from '@/types/common/response'
import type { SkillProtocol } from './skillRegistryModel'

export type SkillInvocationStatus = 'SUCCESS' | 'FAILED'

export interface SkillGovernancePolicy {
  id?: number
  skillCode: string
  skillName?: string
  protocol?: SkillProtocol
  skillStatus?: string
  configured?: boolean
  enabled: boolean
  allowedCallerIds?: string
  dailyQuota?: number
  failureThreshold?: number
  circuitOpenMinutes?: number
  circuitOpenedUntil?: string
  createTime?: string
  updateTime?: string
}

export interface SaveSkillGovernancePolicyParams {
  enabled?: boolean
  allowedCallerIds?: string
  dailyQuota?: number
  failureThreshold?: number
  circuitOpenMinutes?: number
}

export interface SkillGovernancePolicyBatchUpdateParams {
  skillCodes: string[]
  enabled: boolean
}

export interface SkillGovernancePolicyTemplate {
  enabled: boolean
  allowedCallerIds?: string
  dailyQuota?: number
  failureThreshold?: number
  circuitOpenMinutes?: number
}

export interface SkillGovernancePolicyApplyDefaultParams {
  skillCodes: string[]
  overwrite?: boolean
}

export interface SkillCredentialSummary {
  credentialRef: string
  enabled: boolean
  description?: string
  hasAuthorization: boolean
  headerNames: string[]
}

export interface SkillInvocationLogItem {
  id: number
  skillId?: number
  skillCode: string
  protocol: SkillProtocol
  callerId?: string
  requestId?: string
  inputPayload?: string
  metadata?: string
  outputPayload?: string
  status: SkillInvocationStatus
  errorMessage?: string
  durationMs?: number
  createTime?: string
}

export type SkillInvocationLogList = PaginatedResponse<SkillInvocationLogItem>

export interface SkillGovernanceMetricProtocolStat {
  protocol: SkillProtocol
  totalCalls: number
  successCalls: number
  failedCalls: number
  successRate: number
  averageDurationMs: number
}

export interface SkillGovernanceMetricSkillStat {
  skillCode: string
  totalCalls: number
  successCalls: number
  failedCalls: number
  successRate: number
  averageDurationMs: number
  lastInvokedAt?: string
}

export interface SkillGovernanceMetricFailureItem {
  id: number
  skillCode: string
  protocol: SkillProtocol
  callerId?: string
  requestId?: string
  errorMessage?: string
  createTime?: string
}

export interface SkillGovernanceMetrics {
  days: number
  startTime?: string
  endTime?: string
  totalCalls: number
  todayCalls: number
  successCalls: number
  failedCalls: number
  uniqueSkills: number
  uniqueCallers: number
  successRate: number
  averageDurationMs: number
  lastInvokedAt?: string
  protocolStats: SkillGovernanceMetricProtocolStat[]
  topSkills: SkillGovernanceMetricSkillStat[]
  recentFailures: SkillGovernanceMetricFailureItem[]
}

export type SkillInvocationLogSearchParams = CommonSearchParams & {
  keyword?: string
  skillCode?: string
  protocol?: SkillProtocol
  callerId?: string
  requestId?: string
  status?: SkillInvocationStatus
  startTime?: string
  endTime?: string
  daterange?: string[]
}
