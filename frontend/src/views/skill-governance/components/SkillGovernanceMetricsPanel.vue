<template>
  <section v-loading="loading" class="governance-metrics-panel">
    <div class="metrics-header">
      <div>
        <h2>治理指标</h2>
        <p>{{ windowText }}</p>
      </div>
      <div class="metrics-actions">
        <ElRadioGroup :model-value="days" size="small" @update:model-value="handleDaysChange">
          <ElRadioButton v-for="option in dayOptions" :key="option" :label="option">
            {{ option }}天
          </ElRadioButton>
        </ElRadioGroup>
        <ElTooltip content="刷新指标" placement="top">
          <ElButton circle :loading="loading" @click="emit('refresh')">
            <ArtSvgIcon icon="ri:refresh-line" />
          </ElButton>
        </ElTooltip>
      </div>
    </div>

    <div class="metric-grid">
      <div v-for="card in metricCards" :key="card.label" class="metric-card" :class="card.tone">
        <div class="metric-icon">
          <ArtSvgIcon :icon="card.icon" />
        </div>
        <div>
          <p>{{ card.label }}</p>
          <strong>{{ card.value }}</strong>
        </div>
      </div>
    </div>

    <div class="metric-detail-grid">
      <div class="metric-panel">
        <div class="panel-title">协议分布</div>
        <div v-if="protocolStats.length" class="protocol-list">
          <div v-for="stat in protocolStats" :key="stat.protocol" class="protocol-item">
            <div class="protocol-row">
              <span>{{ protocolName(stat.protocol) }}</span>
              <strong>{{ formatNumber(stat.totalCalls) }}</strong>
            </div>
            <div class="protocol-track">
              <span class="protocol-bar" :style="{ width: protocolWidth(stat.totalCalls) }" />
            </div>
            <div class="protocol-meta">
              <span>成功 {{ formatRate(stat.successRate) }}</span>
              <span>均耗 {{ formatDuration(stat.averageDurationMs) }}</span>
            </div>
          </div>
        </div>
        <div v-else class="empty-state">暂无数据</div>
      </div>

      <div class="metric-panel">
        <div class="panel-title">高频 Skill</div>
        <div v-if="topSkills.length" class="skill-list">
          <div v-for="skill in topSkills" :key="skill.skillCode" class="skill-item">
            <div>
              <strong>{{ skill.skillCode }}</strong>
              <span>{{ formatRate(skill.successRate) }} 成功</span>
            </div>
            <em>{{ formatNumber(skill.totalCalls) }}</em>
          </div>
        </div>
        <div v-else class="empty-state">暂无数据</div>
      </div>

      <div class="metric-panel">
        <div class="panel-title">最近失败</div>
        <div v-if="recentFailures.length" class="failure-list">
          <div v-for="failure in recentFailures" :key="failure.id" class="failure-item">
            <div class="failure-row">
              <strong>{{ failure.skillCode }}</strong>
              <ElTag size="small" type="danger">{{ protocolName(failure.protocol) }}</ElTag>
            </div>
            <p>{{ failure.errorMessage || '-' }}</p>
            <span>{{ failure.createTime || '-' }}</span>
          </div>
        </div>
        <div v-else class="empty-state">暂无失败</div>
      </div>
    </div>
  </section>
</template>

<script setup lang="ts">
  import { computed } from 'vue'
  import type {
    SkillGovernanceMetricFailureItem,
    SkillGovernanceMetricProtocolStat,
    SkillGovernanceMetricSkillStat,
    SkillGovernanceMetrics
  } from '@/api/model/skillGovernanceModel'
  import type { SkillProtocol } from '@/api/model/skillRegistryModel'

  interface Props {
    metrics: SkillGovernanceMetrics | null
    loading: boolean
    days: number
  }

  interface Emits {
    (e: 'update:days', value: number): void
    (e: 'refresh'): void
  }

  const props = defineProps<Props>()
  const emit = defineEmits<Emits>()

  const dayOptions = [7, 30, 90]

  const protocolStats = computed<SkillGovernanceMetricProtocolStat[]>(
    () => props.metrics?.protocolStats || []
  )
  const topSkills = computed<SkillGovernanceMetricSkillStat[]>(() => props.metrics?.topSkills || [])
  const recentFailures = computed<SkillGovernanceMetricFailureItem[]>(
    () => props.metrics?.recentFailures || []
  )
  const maxProtocolCalls = computed(() =>
    Math.max(...protocolStats.value.map((stat) => stat.totalCalls), 0)
  )
  const windowText = computed(() => {
    if (!props.metrics?.startTime || !props.metrics?.endTime) {
      return `最近 ${props.days} 天`
    }
    return `${props.metrics.startTime} 至 ${props.metrics.endTime}`
  })

  const metricCards = computed(() => [
    {
      label: '周期调用',
      value: formatNumber(props.metrics?.totalCalls),
      icon: 'ri:pulse-line',
      tone: 'tone-blue'
    },
    {
      label: '今日调用',
      value: formatNumber(props.metrics?.todayCalls),
      icon: 'ri:calendar-check-line',
      tone: 'tone-green'
    },
    {
      label: '成功率',
      value: formatRate(props.metrics?.successRate),
      icon: 'ri:shield-check-line',
      tone: 'tone-teal'
    },
    {
      label: '失败数',
      value: formatNumber(props.metrics?.failedCalls),
      icon: 'ri:error-warning-line',
      tone: 'tone-red'
    },
    {
      label: '平均耗时',
      value: formatDuration(props.metrics?.averageDurationMs),
      icon: 'ri:timer-flash-line',
      tone: 'tone-orange'
    },
    {
      label: '覆盖 Skill',
      value: formatNumber(props.metrics?.uniqueSkills),
      icon: 'ri:apps-2-line',
      tone: 'tone-violet'
    }
  ])

  const handleDaysChange = (value: string | number | boolean | undefined) => {
    if (value === undefined) {
      return
    }
    const nextDays = Number(value)
    if (Number.isFinite(nextDays)) {
      emit('update:days', nextDays)
    }
  }

  const formatNumber = (value?: number) => Number(value || 0).toLocaleString()

  const formatRate = (value?: number) => `${Number(value || 0).toFixed(2)}%`

  const formatDuration = (value?: number) => `${Number(value || 0).toFixed(2)} ms`

  const protocolName = (protocol: SkillProtocol) => {
    const names: Record<SkillProtocol, string> = {
      HTTP: 'HTTP',
      MCP: 'MCP',
      INTERNAL: '内部服务'
    }
    return names[protocol] || protocol
  }

  const protocolWidth = (totalCalls: number) => {
    if (!maxProtocolCalls.value || !totalCalls) {
      return '0%'
    }
    return `${Math.max((totalCalls / maxProtocolCalls.value) * 100, 4)}%`
  }
</script>

<style scoped lang="scss">
  .governance-metrics-panel {
    margin-bottom: 16px;
    padding: 18px;
    background: var(--default-box-color);
    border: 1px solid var(--art-card-border);
    border-radius: 8px;
  }

  .metrics-header {
    display: flex;
    gap: 16px;
    align-items: center;
    justify-content: space-between;
    margin-bottom: 16px;

    h2 {
      margin: 0;
      font-size: 18px;
      font-weight: 600;
      line-height: 1.35;
      color: var(--art-gray-900);
    }

    p {
      margin: 4px 0 0;
      font-size: 13px;
      line-height: 1.5;
      color: var(--art-gray-600);
    }
  }

  .metrics-actions {
    display: flex;
    flex-wrap: wrap;
    gap: 8px;
    align-items: center;
    justify-content: flex-end;
  }

  .metric-grid {
    display: grid;
    grid-template-columns: repeat(auto-fit, minmax(168px, 1fr));
    gap: 12px;
    margin-bottom: 12px;
  }

  .metric-card {
    display: grid;
    grid-template-columns: 40px minmax(0, 1fr);
    gap: 12px;
    min-height: 92px;
    padding: 16px;
    background: var(--default-box-color);
    border: 1px solid var(--art-card-border);
    border-radius: 8px;

    p {
      margin: 0 0 6px;
      font-size: 13px;
      line-height: 1.4;
      color: var(--art-gray-600);
    }

    strong {
      display: block;
      overflow: hidden;
      font-size: 23px;
      font-weight: 700;
      line-height: 1.2;
      color: var(--art-gray-900);
      text-overflow: ellipsis;
      white-space: nowrap;
    }
  }

  .metric-icon {
    display: inline-flex;
    align-items: center;
    justify-content: center;
    width: 40px;
    height: 40px;
    font-size: 21px;
    border-radius: 8px;
  }

  .tone-blue .metric-icon {
    color: #2563eb;
    background: #eff6ff;
  }

  .tone-green .metric-icon {
    color: #16a34a;
    background: #f0fdf4;
  }

  .tone-teal .metric-icon {
    color: #0f766e;
    background: #f0fdfa;
  }

  .tone-red .metric-icon {
    color: #dc2626;
    background: #fef2f2;
  }

  .tone-orange .metric-icon {
    color: #d97706;
    background: #fffbeb;
  }

  .tone-violet .metric-icon {
    color: #7c3aed;
    background: #f5f3ff;
  }

  .metric-detail-grid {
    display: grid;
    grid-template-columns: minmax(240px, 1.2fr) minmax(240px, 1fr) minmax(260px, 1fr);
    gap: 12px;
  }

  .metric-panel {
    min-height: 210px;
    padding: 14px;
    background: var(--default-box-color);
    border: 1px solid var(--art-card-border);
    border-radius: 8px;
  }

  .panel-title {
    margin-bottom: 12px;
    font-size: 14px;
    font-weight: 600;
    color: var(--art-gray-900);
  }

  .protocol-list,
  .skill-list,
  .failure-list {
    display: grid;
    gap: 12px;
  }

  .protocol-row,
  .protocol-meta,
  .skill-item,
  .failure-row {
    display: flex;
    gap: 8px;
    align-items: center;
    justify-content: space-between;
  }

  .protocol-row span,
  .skill-item strong,
  .failure-row strong {
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
  }

  .protocol-track {
    height: 8px;
    overflow: hidden;
    background: var(--art-gray-200);
    border-radius: 999px;
  }

  .protocol-bar {
    display: block;
    height: 100%;
    background: #2563eb;
    border-radius: 999px;
  }

  .protocol-meta {
    font-size: 12px;
    line-height: 1.4;
    color: var(--art-gray-500);
  }

  .skill-item {
    min-height: 42px;

    div {
      display: grid;
      min-width: 0;
      gap: 3px;
    }

    span {
      font-size: 12px;
      color: var(--art-gray-500);
    }

    em {
      flex: none;
      min-width: 36px;
      font-style: normal;
      font-weight: 700;
      text-align: right;
      color: var(--art-gray-900);
    }
  }

  .failure-item {
    display: grid;
    gap: 5px;
    min-height: 58px;

    p {
      display: -webkit-box;
      margin: 0;
      overflow: hidden;
      font-size: 13px;
      line-height: 1.45;
      color: var(--art-gray-700);
      text-overflow: ellipsis;
      -webkit-box-orient: vertical;
      -webkit-line-clamp: 2;
    }

    span {
      font-size: 12px;
      color: var(--art-gray-500);
    }
  }

  .empty-state {
    display: flex;
    align-items: center;
    justify-content: center;
    min-height: 150px;
    font-size: 13px;
    color: var(--art-gray-500);
  }

  @media (max-width: 1180px) {
    .metric-detail-grid {
      grid-template-columns: 1fr;
    }
  }

  @media (max-width: 768px) {
    .governance-metrics-panel {
      padding: 14px;
    }

    .metrics-header {
      align-items: flex-start;
      flex-direction: column;
    }

    .metrics-actions {
      justify-content: flex-start;
      width: 100%;
    }

    .metric-grid {
      grid-template-columns: 1fr;
    }
  }
</style>
