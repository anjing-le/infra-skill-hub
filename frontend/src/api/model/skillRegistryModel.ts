import type { CommonSearchParams, PaginatedResponse } from '@/types/common/response'

/** Skill 协议 */
export type SkillProtocol = 'HTTP' | 'MCP' | 'INTERNAL'

/** Skill 状态 */
export type SkillStatus = 'DRAFT' | 'PUBLISHED' | 'DISABLED'

/** Skill 可见范围 */
export type SkillVisibility = 'PUBLIC' | 'PRIVATE' | 'INTERNAL'

/** Skill 列表响应 */
export type SkillRegistryList = PaginatedResponse<SkillRegistryListItem>

/** Skill 列表项 */
export interface SkillRegistryListItem {
  id: number
  skillName: string
  skillCode: string
  description?: string
  protocol: SkillProtocol
  endpoint: string
  version: string
  tags?: string
  status: SkillStatus
  visibility: SkillVisibility
  inputSchema?: string
  outputSchema?: string
  protocolConfig?: string
  createTime?: string
  updateTime?: string
}

/** Skill 搜索参数 */
export type SkillRegistrySearchParams = Partial<
  Pick<SkillRegistryListItem, 'protocol' | 'status' | 'visibility'> &
    CommonSearchParams & {
      keyword?: string
      tag?: string
    }
>

/** 创建 Skill 参数 */
export interface CreateSkillRegistryParams {
  skillName: string
  skillCode: string
  description?: string
  protocol: SkillProtocol
  endpoint: string
  version: string
  tags?: string
  status: SkillStatus
  visibility: SkillVisibility
  inputSchema?: string
  outputSchema?: string
  protocolConfig?: string
}

/** 更新 Skill 参数 */
export type UpdateSkillRegistryParams = CreateSkillRegistryParams
