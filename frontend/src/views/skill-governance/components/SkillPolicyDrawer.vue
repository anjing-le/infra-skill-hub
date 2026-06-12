<template>
  <ElDrawer v-model="visible" title="策略管理" size="960px" @open="loadPolicies">
    <div class="policy-toolbar">
      <div class="policy-toolbar__actions">
        <ElButton :icon="CircleCheck" :disabled="!selectedPolicies.length" @click="batchUpdateEnabled(true)">
          批量启用
        </ElButton>
        <ElButton :icon="CircleClose" :disabled="!selectedPolicies.length" @click="batchUpdateEnabled(false)">
          批量停用
        </ElButton>
        <ElButton :icon="Refresh" :disabled="!selectedPolicies.length" @click="applyDefaultTemplate">
          应用默认模板
        </ElButton>
      </div>
      <div class="policy-toolbar__meta">
        <span class="template-summary">{{ templateSummary }}</span>
        <ElButton :icon="Refresh" :loading="loading" @click="loadPolicies">刷新</ElButton>
      </div>
    </div>

    <ElTable
      v-loading="loading"
      :data="policies"
      border
      row-key="skillCode"
      @selection-change="handleSelectionChange"
    >
      <ElTableColumn type="selection" width="48" />
      <ElTableColumn prop="skillCode" label="Skill 编码" min-width="160" show-overflow-tooltip />
      <ElTableColumn prop="skillName" label="Skill 名称" min-width="160" show-overflow-tooltip />
      <ElTableColumn prop="protocol" label="协议" width="96" />
      <ElTableColumn label="Skill 状态" width="110">
        <template #default="{ row }">
          <ElTag :type="skillStatusType(row.skillStatus)">
            {{ skillStatusText(row.skillStatus) }}
          </ElTag>
        </template>
      </ElTableColumn>
      <ElTableColumn label="策略状态" width="110">
        <template #default="{ row }">
          <ElTag :type="row.enabled ? 'success' : 'danger'">
            {{ row.enabled ? '启用' : '停用' }}
          </ElTag>
        </template>
      </ElTableColumn>
      <ElTableColumn label="配置来源" width="110">
        <template #default="{ row }">
          <ElTag :type="row.configured ? 'primary' : 'info'">
            {{ row.configured ? '已配置' : '默认' }}
          </ElTag>
        </template>
      </ElTableColumn>
      <ElTableColumn prop="allowedCallerIds" label="调用方白名单" min-width="220" show-overflow-tooltip>
        <template #default="{ row }">
          {{ row.allowedCallerIds || '-' }}
        </template>
      </ElTableColumn>
      <ElTableColumn prop="dailyQuota" label="每日配额" width="110">
        <template #default="{ row }">
          {{ row.dailyQuota || '-' }}
        </template>
      </ElTableColumn>
      <ElTableColumn prop="failureThreshold" label="失败阈值" width="110">
        <template #default="{ row }">
          {{ row.failureThreshold || '-' }}
        </template>
      </ElTableColumn>
      <ElTableColumn label="操作" width="96" fixed="right">
        <template #default="{ row }">
          <ElButton :icon="Edit" text type="primary" @click="emit('edit', row.skillCode)">
            编辑
          </ElButton>
        </template>
      </ElTableColumn>
    </ElTable>
  </ElDrawer>
</template>

<script setup lang="ts">
  import { computed, ref } from 'vue'
  import { ElMessage, ElMessageBox } from 'element-plus'
  import { CircleCheck, CircleClose, Edit, Refresh } from '@element-plus/icons-vue'
  import {
    fetchApplyDefaultSkillGovernancePolicies,
    fetchBatchUpdateSkillGovernancePolicies,
    fetchGetSkillGovernancePolicies,
    fetchGetSkillGovernancePolicyTemplate
  } from '@/api/skill-governance'
  import type {
    SkillGovernancePolicy,
    SkillGovernancePolicyTemplate
  } from '@/api/model/skillGovernanceModel'

  const visible = defineModel<boolean>('visible', { default: false })
  const emit = defineEmits<{
    edit: [skillCode: string]
    updated: []
  }>()

  const loading = ref(false)
  const policies = ref<SkillGovernancePolicy[]>([])
  const selectedPolicies = ref<SkillGovernancePolicy[]>([])
  const defaultTemplate = ref<SkillGovernancePolicyTemplate | null>(null)

  const SKILL_STATUS_CONFIG: Record<string, { text: string; type: 'success' | 'info' | 'warning' }> = {
    DRAFT: { text: '草稿', type: 'info' },
    PUBLISHED: { text: '已发布', type: 'success' },
    DISABLED: { text: '已停用', type: 'warning' }
  }

  const loadPolicies = async () => {
    loading.value = true
    try {
      const [policyList, template] = await Promise.all([
        fetchGetSkillGovernancePolicies(),
        fetchGetSkillGovernancePolicyTemplate()
      ])
      policies.value = policyList
      defaultTemplate.value = template
      selectedPolicies.value = []
    } catch {
      ElMessage.error('获取治理策略失败')
    } finally {
      loading.value = false
    }
  }

  const templateSummary = computed(() => {
    if (!defaultTemplate.value) return '默认模板未加载'
    const template = defaultTemplate.value
    return [
      template.enabled ? '默认启用' : '默认停用',
      `配额 ${template.dailyQuota || '-'}`,
      `失败阈值 ${template.failureThreshold || '-'}`,
      `熔断 ${template.circuitOpenMinutes || '-'} 分钟`
    ].join(' / ')
  })

  const batchUpdateEnabled = async (enabled: boolean) => {
    if (!selectedPolicies.value.length) {
      ElMessage.warning('请先选择 Skill')
      return
    }

    loading.value = true
    try {
      await fetchBatchUpdateSkillGovernancePolicies({
        skillCodes: selectedPolicies.value.map((policy) => policy.skillCode),
        enabled
      })
      ElMessage.success(enabled ? '批量启用成功' : '批量停用成功')
      await loadPolicies()
      emit('updated')
    } finally {
      loading.value = false
    }
  }

  const applyDefaultTemplate = async () => {
    if (!selectedPolicies.value.length) {
      ElMessage.warning('请先选择 Skill')
      return
    }

    try {
      await ElMessageBox.confirm('默认模板会覆盖已配置策略的启停、白名单、配额和熔断参数。', '应用默认模板', {
        type: 'warning'
      })
    } catch {
      return
    }

    loading.value = true
    try {
      await fetchApplyDefaultSkillGovernancePolicies({
        skillCodes: selectedPolicies.value.map((policy) => policy.skillCode),
        overwrite: true
      })
      ElMessage.success('默认模板应用成功')
      await loadPolicies()
      emit('updated')
    } finally {
      loading.value = false
    }
  }

  const handleSelectionChange = (rows: SkillGovernancePolicy[]) => {
    selectedPolicies.value = rows
  }

  const skillStatusText = (status?: string) => {
    return status ? SKILL_STATUS_CONFIG[status]?.text || status : '-'
  }

  const skillStatusType = (status?: string) => {
    return status ? SKILL_STATUS_CONFIG[status]?.type || 'info' : 'info'
  }

  defineExpose({ loadPolicies })
</script>

<style scoped lang="scss">
  .policy-toolbar {
    display: flex;
    align-items: center;
    justify-content: space-between;
    gap: 12px;
    margin-bottom: 12px;
  }

  .policy-toolbar__actions {
    display: flex;
    flex-wrap: wrap;
    gap: 8px;
  }

  .policy-toolbar__meta {
    display: flex;
    min-width: 0;
    align-items: center;
    gap: 10px;
  }

  .template-summary {
    max-width: 360px;
    overflow: hidden;
    color: var(--el-text-color-secondary);
    font-size: 13px;
    text-overflow: ellipsis;
    white-space: nowrap;
  }

  @media (max-width: 640px) {
    .policy-toolbar {
      align-items: stretch;
      flex-direction: column;
    }

    .policy-toolbar__meta {
      align-items: stretch;
      flex-direction: column;
    }

    .template-summary {
      max-width: 100%;
      white-space: normal;
    }
  }
</style>
