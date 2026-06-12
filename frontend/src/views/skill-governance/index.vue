<template>
  <div class="skill-governance-page art-full-height">
    <SkillGovernanceMetricsPanel
      :metrics="governanceMetrics"
      :loading="metricsLoading"
      :days="metricsDays"
      @update:days="handleMetricsDaysChange"
      @refresh="loadGovernanceMetrics"
    />

    <SkillInvocationSearch v-model="searchForm" @search="handleSearch" @reset="handleReset" />

    <ElCard class="art-table-card" shadow="never">
      <ArtTableHeader v-model:columns="columnChecks" :loading="loading" @refresh="refreshGovernance">
        <template #left>
          <div class="flex gap-2">
            <ElButton @click="policyDrawerVisible = true" v-ripple>策略管理</ElButton>
            <ElButton @click="credentialDrawerVisible = true" v-ripple>凭据引用</ElButton>
          </div>
        </template>
      </ArtTableHeader>

      <ArtTable
        :loading="loading"
        :data="data"
        :columns="columns"
        :pagination="pagination"
        @pagination:size-change="handleSizeChange"
        @pagination:current-change="handleCurrentChange"
      />

      <SkillPolicyDialog
        v-model:visible="policyDialogVisible"
        :skill-code="currentSkillCode"
        @success="handlePolicySaved"
      />

      <SkillPolicyDrawer
        ref="policyDrawerRef"
        v-model:visible="policyDrawerVisible"
        @edit="openPolicyDialog"
        @updated="refreshGovernance"
      />
      <SkillInvocationDetailDialog v-model:visible="detailDialogVisible" :detail="currentLog" />
      <SkillCredentialDrawer v-model:visible="credentialDrawerVisible" />
    </ElCard>
  </div>
</template>

<script setup lang="ts">
  import { h, onMounted, ref } from 'vue'
  import { ElMessage, ElTag } from 'element-plus'
  import ArtButtonTable from '@/components/core/forms/art-button-table/index.vue'
  import { useTable } from '@/hooks/core/useTable'
  import {
    fetchGetSkillGovernanceMetrics,
    fetchGetSkillInvocationLogDetail,
    fetchGetSkillInvocationLogs
  } from '@/api/skill-governance'
  import type {
    SkillGovernanceMetrics,
    SkillInvocationLogItem,
    SkillInvocationLogSearchParams,
    SkillInvocationStatus
  } from '@/api/model/skillGovernanceModel'
  import SkillCredentialDrawer from './components/SkillCredentialDrawer.vue'
  import SkillGovernanceMetricsPanel from './components/SkillGovernanceMetricsPanel.vue'
  import SkillPolicyDialog from './components/SkillPolicyDialog.vue'
  import SkillPolicyDrawer from './components/SkillPolicyDrawer.vue'
  import SkillInvocationDetailDialog from './components/SkillInvocationDetailDialog.vue'
  import SkillInvocationSearch from './modules/skill-invocation-search.vue'

  defineOptions({ name: 'SkillGovernance' })

  const searchForm = ref<SkillInvocationLogSearchParams>({
    current: 1,
    size: 20
  })
  const policyDialogVisible = ref(false)
  const detailDialogVisible = ref(false)
  const currentSkillCode = ref('')
  const currentLog = ref<SkillInvocationLogItem | null>(null)
  const metricsDays = ref(7)
  const metricsLoading = ref(false)
  const governanceMetrics = ref<SkillGovernanceMetrics | null>(null)
  const credentialDrawerVisible = ref(false)
  const policyDrawerVisible = ref(false)
  const policyDrawerRef = ref<{ loadPolicies: () => Promise<void> }>()

  const STATUS_CONFIG: Record<SkillInvocationStatus, { text: string; type: 'success' | 'danger' }> = {
    SUCCESS: { text: '成功', type: 'success' },
    FAILED: { text: '失败', type: 'danger' }
  }

  const renderStatus = (status: SkillInvocationStatus) => {
    const config = STATUS_CONFIG[status]
    return h(ElTag, { type: config.type }, () => config.text)
  }

  const {
    columns,
    columnChecks,
    data,
    loading,
    pagination,
    getData,
    searchParams,
    resetSearchParams,
    handleSizeChange,
    handleCurrentChange,
    refreshData
  } = useTable({
    core: {
      apiFn: fetchGetSkillInvocationLogs,
      apiParams: searchForm.value,
      excludeParams: ['daterange'],
      columnsFactory: () => [
        { type: 'index', width: 60, label: '序号' },
        { prop: 'skillCode', label: 'Skill 编码', minWidth: 160 },
        { prop: 'protocol', label: '协议', width: 100 },
        {
          prop: 'status',
          label: '状态',
          width: 100,
          formatter: (row: SkillInvocationLogItem) => renderStatus(row.status)
        },
        { prop: 'callerId', label: '调用方', minWidth: 140 },
        { prop: 'requestId', label: '请求 ID', minWidth: 180, showOverflowTooltip: true },
        { prop: 'durationMs', label: '耗时(ms)', width: 110 },
        { prop: 'errorMessage', label: '错误信息', minWidth: 220, showOverflowTooltip: true },
        { prop: 'createTime', label: '调用时间', width: 180 },
        {
          prop: 'operation',
          label: '操作',
          width: 120,
          fixed: 'right',
          formatter: (row: SkillInvocationLogItem) =>
            h('div', [
              h(ArtButtonTable, { type: 'view', onClick: () => openDetail(row) }),
              h(ArtButtonTable, {
                type: 'edit',
                icon: 'ri:shield-check-line',
                onClick: () => openPolicyDialog(row.skillCode)
              })
            ])
        }
      ]
    }
  })

  const handleSearch = (params: SkillInvocationLogSearchParams) => {
    const { daterange, ...filtersParams } = params
    const [startTime, endTime] = Array.isArray(daterange) ? daterange : [undefined, undefined]
    Object.assign(searchParams, { ...filtersParams, startTime, endTime, current: 1 })
    getData()
  }

  const handleReset = () => {
    Object.assign(searchForm.value, {
      current: 1,
      size: 20,
      keyword: undefined,
      skillCode: undefined,
      protocol: undefined,
      callerId: undefined,
      requestId: undefined,
      status: undefined,
      startTime: undefined,
      endTime: undefined,
      daterange: undefined
    })
    resetSearchParams()
    getData()
  }

  const loadGovernanceMetrics = async () => {
    metricsLoading.value = true
    try {
      governanceMetrics.value = await fetchGetSkillGovernanceMetrics({ days: metricsDays.value })
    } catch {
      ElMessage.error('获取治理指标失败')
    } finally {
      metricsLoading.value = false
    }
  }

  const handleMetricsDaysChange = (days: number) => {
    metricsDays.value = days
    loadGovernanceMetrics()
  }

  const refreshGovernance = () => {
    refreshData()
    loadGovernanceMetrics()
  }

  const openPolicyDialog = (skillCode = '') => {
    currentSkillCode.value = skillCode
    policyDialogVisible.value = true
  }

  const handlePolicySaved = () => {
    refreshGovernance()
    policyDrawerRef.value?.loadPolicies()
  }

  const openDetail = async (row: SkillInvocationLogItem) => {
    try {
      currentLog.value = await fetchGetSkillInvocationLogDetail(row.id)
      detailDialogVisible.value = true
    } catch {
      ElMessage.error('获取调用详情失败')
    }
  }

  onMounted(() => {
    loadGovernanceMetrics()
  })
</script>
