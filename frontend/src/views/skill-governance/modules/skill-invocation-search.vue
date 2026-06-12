<template>
  <ArtSearchBar
    ref="searchBarRef"
    v-model="formData"
    :items="formItems"
    @reset="handleReset"
    @search="handleSearch"
  />
</template>

<script setup lang="ts">
  import { computed, ref } from 'vue'
  import type { SkillInvocationLogSearchParams } from '@/api/model/skillGovernanceModel'

  interface Props {
    modelValue: SkillInvocationLogSearchParams
  }

  interface Emits {
    (e: 'update:modelValue', value: SkillInvocationLogSearchParams): void
    (e: 'search', params: SkillInvocationLogSearchParams): void
    (e: 'reset'): void
  }

  const props = defineProps<Props>()
  const emit = defineEmits<Emits>()

  const searchBarRef = ref()
  const formData = computed({
    get: () => props.modelValue,
    set: (value) => emit('update:modelValue', value)
  })

  const formItems = computed(() => [
    {
      label: '关键词',
      key: 'keyword',
      type: 'input',
      props: {
        placeholder: '编码 / 调用方 / 请求ID / 错误',
        clearable: true
      }
    },
    {
      label: 'Skill 编码',
      key: 'skillCode',
      type: 'input',
      props: {
        placeholder: '请输入 Skill 编码',
        clearable: true
      }
    },
    {
      label: '协议',
      key: 'protocol',
      type: 'select',
      props: {
        placeholder: '请选择协议',
        clearable: true,
        options: [
          { label: 'HTTP', value: 'HTTP' },
          { label: 'MCP', value: 'MCP' },
          { label: '内部服务', value: 'INTERNAL' }
        ]
      }
    },
    {
      label: '状态',
      key: 'status',
      type: 'select',
      props: {
        placeholder: '请选择状态',
        clearable: true,
        options: [
          { label: '成功', value: 'SUCCESS' },
          { label: '失败', value: 'FAILED' }
        ]
      }
    },
    {
      label: '调用方',
      key: 'callerId',
      type: 'input',
      props: {
        placeholder: '请输入调用方',
        clearable: true
      }
    },
    {
      label: '请求 ID',
      key: 'requestId',
      type: 'input',
      props: {
        placeholder: '请输入请求 ID',
        clearable: true
      }
    },
    {
      label: '调用时间',
      key: 'daterange',
      type: 'datetimerange',
      props: {
        style: { width: '100%' },
        type: 'datetimerange',
        rangeSeparator: '至',
        startPlaceholder: '开始时间',
        endPlaceholder: '结束时间',
        valueFormat: 'YYYY-MM-DDTHH:mm:ss',
        clearable: true
      }
    }
  ])

  const handleSearch = async () => {
    await searchBarRef.value?.validate?.()
    emit('search', formData.value)
  }

  const handleReset = () => {
    emit('reset')
  }
</script>
