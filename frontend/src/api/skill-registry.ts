import request from '@/utils/http'
import type {
  CreateSkillRegistryParams,
  SkillRegistryList,
  SkillRegistryListItem,
  SkillRegistrySearchParams,
  UpdateSkillRegistryParams
} from './model/skillRegistryModel'

/**
 * 获取 Skill 列表
 * @param params 搜索参数
 * @returns Skill 分页列表
 */
export function fetchGetSkillRegistryList(params: SkillRegistrySearchParams) {
  return request.get<SkillRegistryList>({
    url: '/api/skills',
    params
  })
}

/**
 * 获取 Skill 详情
 * @param id Skill ID
 * @returns Skill 详情
 */
export function fetchGetSkillRegistryDetail(id: number) {
  return request.get<SkillRegistryListItem>({
    url: `/api/skills/${id}`
  })
}

/**
 * 创建 Skill
 * @param data Skill 信息
 * @returns 新 Skill
 */
export function fetchCreateSkillRegistry(data: CreateSkillRegistryParams) {
  return request.post<SkillRegistryListItem>({
    url: '/api/skills',
    data
  })
}

/**
 * 更新 Skill
 * @param id Skill ID
 * @param data Skill 信息
 * @returns 更新后的 Skill
 */
export function fetchUpdateSkillRegistry(id: number, data: UpdateSkillRegistryParams) {
  return request.put<SkillRegistryListItem>({
    url: `/api/skills/${id}`,
    data
  })
}

/**
 * 删除 Skill
 * @param id Skill ID
 * @returns void
 */
export function fetchDeleteSkillRegistry(id: number) {
  return request.del<void>({
    url: `/api/skills/${id}`
  })
}
