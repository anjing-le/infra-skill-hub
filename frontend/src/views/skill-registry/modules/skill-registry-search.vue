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
  import type { SkillRegistrySearchParams } from '@/api/model/skillRegistryModel'

  interface Props {
    modelValue: SkillRegistrySearchParams
  }

  interface Emits {
    (e: 'update:modelValue', value: SkillRegistrySearchParams): void
    (e: 'search', params: SkillRegistrySearchParams): void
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
        placeholder: '名称 / 编码 / 描述',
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
          { label: '草稿', value: 'DRAFT' },
          { label: '已发布', value: 'PUBLISHED' },
          { label: '已停用', value: 'DISABLED' }
        ]
      }
    },
    {
      label: '可见范围',
      key: 'visibility',
      type: 'select',
      props: {
        placeholder: '请选择范围',
        clearable: true,
        options: [
          { label: '公开', value: 'PUBLIC' },
          { label: '私有', value: 'PRIVATE' },
          { label: '内部', value: 'INTERNAL' }
        ]
      }
    },
    {
      label: '标签',
      key: 'tag',
      type: 'input',
      props: {
        placeholder: '请输入标签',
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
