<template>
  <ElDialog v-model="visible" title="调用详情" width="820px" @close="handleClose">
    <ElDescriptions v-if="detail" :column="2" border>
      <ElDescriptionsItem label="日志 ID">{{ detail.id }}</ElDescriptionsItem>
      <ElDescriptionsItem label="Skill 编码">{{ detail.skillCode }}</ElDescriptionsItem>
      <ElDescriptionsItem label="协议">{{ detail.protocol }}</ElDescriptionsItem>
      <ElDescriptionsItem label="状态">
        <ElTag :type="detail.status === 'SUCCESS' ? 'success' : 'danger'">
          {{ detail.status === 'SUCCESS' ? '成功' : '失败' }}
        </ElTag>
      </ElDescriptionsItem>
      <ElDescriptionsItem label="调用方">{{ detail.callerId || '-' }}</ElDescriptionsItem>
      <ElDescriptionsItem label="请求 ID">{{ detail.requestId || '-' }}</ElDescriptionsItem>
      <ElDescriptionsItem label="耗时">{{ detail.durationMs ?? '-' }} ms</ElDescriptionsItem>
      <ElDescriptionsItem label="调用时间">{{ detail.createTime || '-' }}</ElDescriptionsItem>
      <ElDescriptionsItem label="错误信息" :span="2">{{ detail.errorMessage || '-' }}</ElDescriptionsItem>
    </ElDescriptions>

    <ElTabs v-if="detail" class="mt-4">
      <ElTabPane label="入参">
        <ElInput :model-value="detail.inputPayload || ''" type="textarea" :rows="8" readonly />
      </ElTabPane>
      <ElTabPane label="元数据">
        <ElInput :model-value="detail.metadata || ''" type="textarea" :rows="8" readonly />
      </ElTabPane>
      <ElTabPane label="出参">
        <ElInput :model-value="detail.outputPayload || ''" type="textarea" :rows="8" readonly />
      </ElTabPane>
    </ElTabs>
  </ElDialog>
</template>

<script setup lang="ts">
  import type { SkillInvocationLogItem } from '@/api/model/skillGovernanceModel'

  interface Props {
    detail?: SkillInvocationLogItem | null
  }

  withDefaults(defineProps<Props>(), {
    detail: null
  })

  const visible = defineModel<boolean>('visible', { default: false })

  const handleClose = () => {
    visible.value = false
  }
</script>
