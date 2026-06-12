<template>
  <ElDrawer v-model="visible" title="凭据引用" size="720px" @open="loadCredentials">
    <ElTable v-loading="loading" :data="credentials" border>
      <ElTableColumn prop="credentialRef" label="credentialRef" min-width="180" />
      <ElTableColumn label="状态" width="96">
        <template #default="{ row }">
          <ElTag :type="row.enabled ? 'success' : 'info'">
            {{ row.enabled ? '启用' : '停用' }}
          </ElTag>
        </template>
      </ElTableColumn>
      <ElTableColumn label="Authorization" width="130">
        <template #default="{ row }">
          <ElTag :type="row.hasAuthorization ? 'success' : 'info'">
            {{ row.hasAuthorization ? '已配置' : '未配置' }}
          </ElTag>
        </template>
      </ElTableColumn>
      <ElTableColumn label="Headers" min-width="180">
        <template #default="{ row }">
          <div v-if="row.headerNames?.length" class="header-tags">
            <ElTag v-for="headerName in row.headerNames" :key="headerName" size="small" type="info">
              {{ headerName }}
            </ElTag>
          </div>
          <span v-else>-</span>
        </template>
      </ElTableColumn>
      <ElTableColumn prop="description" label="描述" min-width="180" show-overflow-tooltip />
    </ElTable>
  </ElDrawer>
</template>

<script setup lang="ts">
  import { ref } from 'vue'
  import { ElMessage } from 'element-plus'
  import { fetchGetSkillCredentials } from '@/api/skill-governance'
  import type { SkillCredentialSummary } from '@/api/model/skillGovernanceModel'

  const visible = defineModel<boolean>('visible', { default: false })
  const loading = ref(false)
  const credentials = ref<SkillCredentialSummary[]>([])

  const loadCredentials = async () => {
    loading.value = true
    try {
      credentials.value = await fetchGetSkillCredentials()
    } catch {
      ElMessage.error('获取凭据引用失败')
    } finally {
      loading.value = false
    }
  }
</script>

<style scoped lang="scss">
  .header-tags {
    display: flex;
    flex-wrap: wrap;
    gap: 6px;
  }
</style>
