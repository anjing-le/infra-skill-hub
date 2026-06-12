import request from '@/utils/http'
import type {
  SaveSkillGovernancePolicyParams,
  SkillCredentialSummary,
  SkillGovernanceMetrics,
  SkillGovernancePolicyApplyDefaultParams,
  SkillGovernancePolicyBatchUpdateParams,
  SkillGovernancePolicy,
  SkillGovernancePolicyTemplate,
  SkillInvocationLogItem,
  SkillInvocationLogList,
  SkillInvocationLogSearchParams
} from './model/skillGovernanceModel'

export function fetchGetSkillGovernancePolicyTemplate() {
  return request.get<SkillGovernancePolicyTemplate>({
    url: '/api/skill-governance/policies/default-template'
  })
}

export function fetchGetSkillGovernancePolicies() {
  return request.get<SkillGovernancePolicy[]>({
    url: '/api/skill-governance/policies'
  })
}

export function fetchGetSkillGovernancePolicy(skillCode: string) {
  return request.get<SkillGovernancePolicy>({
    url: `/api/skill-governance/policies/${skillCode}`
  })
}

export function fetchSaveSkillGovernancePolicy(
  skillCode: string,
  data: SaveSkillGovernancePolicyParams
) {
  return request.put<SkillGovernancePolicy>({
    url: `/api/skill-governance/policies/${skillCode}`,
    data
  })
}

export function fetchBatchUpdateSkillGovernancePolicies(
  data: SkillGovernancePolicyBatchUpdateParams
) {
  return request.put<SkillGovernancePolicy[]>({
    url: '/api/skill-governance/policies/batch/enabled',
    data
  })
}

export function fetchApplyDefaultSkillGovernancePolicies(
  data: SkillGovernancePolicyApplyDefaultParams
) {
  return request.put<SkillGovernancePolicy[]>({
    url: '/api/skill-governance/policies/batch/default-template',
    data
  })
}

export function fetchGetSkillCredentials() {
  return request.get<SkillCredentialSummary[]>({
    url: '/api/skill-governance/credentials'
  })
}

export function fetchGetSkillGovernanceMetrics(params?: { days?: number }) {
  return request.get<SkillGovernanceMetrics>({
    url: '/api/skill-governance/metrics',
    params
  })
}

export function fetchGetSkillInvocationLogs(params: SkillInvocationLogSearchParams) {
  return request.get<SkillInvocationLogList>({
    url: '/api/skill-governance/invocations',
    params
  })
}

export function fetchGetSkillInvocationLogDetail(id: number) {
  return request.get<SkillInvocationLogItem>({
    url: `/api/skill-governance/invocations/${id}`
  })
}
