<template>
  <div class="skill-registry-page art-full-height">
    <SkillRegistrySearch v-model="searchForm" @search="handleSearch" @reset="handleReset" />

    <ElCard class="art-table-card" shadow="never">
      <ArtTableHeader v-model:columns="columnChecks" :loading="loading" @refresh="refreshData">
        <template #left>
          <ElButton @click="openDialog('add')" v-ripple>新增 Skill</ElButton>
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

      <SkillRegistryDialog
        v-model:visible="dialogVisible"
        :edit-item="currentSkill"
        @success="refreshData"
      />
    </ElCard>
  </div>
</template>

<script setup lang="ts">
  import { h, ref } from 'vue'
  import { ElMessage, ElMessageBox, ElTag } from 'element-plus'
  import ArtButtonTable from '@/components/core/forms/art-button-table/index.vue'
  import { useTable } from '@/hooks/core/useTable'
  import { fetchDeleteSkillRegistry, fetchGetSkillRegistryList } from '@/api/skill-registry'
  import type {
    SkillRegistryListItem,
    SkillRegistrySearchParams,
    SkillStatus,
    SkillVisibility
  } from '@/api/model/skillRegistryModel'
  import SkillRegistryDialog from './components/SkillRegistryDialog.vue'
  import SkillRegistrySearch from './modules/skill-registry-search.vue'

  defineOptions({ name: 'SkillRegistry' })

  const searchForm = ref<SkillRegistrySearchParams>({
    current: 1,
    size: 20
  })
  const dialogVisible = ref(false)
  const currentSkill = ref<SkillRegistryListItem | null>(null)

  const STATUS_CONFIG: Record<SkillStatus, { text: string; type: 'success' | 'info' | 'warning' }> = {
    DRAFT: { text: '草稿', type: 'info' },
    PUBLISHED: { text: '已发布', type: 'success' },
    DISABLED: { text: '已停用', type: 'warning' }
  }

  const VISIBILITY_CONFIG: Record<SkillVisibility, { text: string; type: 'primary' | 'info' | 'warning' }> = {
    PUBLIC: { text: '公开', type: 'primary' },
    PRIVATE: { text: '私有', type: 'warning' },
    INTERNAL: { text: '内部', type: 'info' }
  }

  const renderTags = (tags?: string) => {
    const tagList = (tags || '')
      .split(',')
      .map((tag) => tag.trim())
      .filter(Boolean)

    if (!tagList.length) return '-'
    return h(
      'div',
      { class: 'flex flex-wrap gap-1' },
      tagList.map((tag) => h(ElTag, { size: 'small', type: 'info' }, () => tag))
    )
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
      apiFn: fetchGetSkillRegistryList,
      apiParams: searchForm.value,
      columnsFactory: () => [
        { type: 'index', width: 60, label: '序号' },
        { prop: 'skillName', label: 'Skill 名称', minWidth: 180 },
        { prop: 'skillCode', label: '编码', minWidth: 160 },
        { prop: 'protocol', label: '协议', width: 100 },
        { prop: 'version', label: '版本', width: 100 },
        {
          prop: 'tags',
          label: '标签',
          minWidth: 180,
          formatter: (row: SkillRegistryListItem) => renderTags(row.tags)
        },
        {
          prop: 'status',
          label: '状态',
          width: 110,
          formatter: (row: SkillRegistryListItem) => {
            const config = STATUS_CONFIG[row.status]
            return h(ElTag, { type: config.type }, () => config.text)
          }
        },
        {
          prop: 'visibility',
          label: '可见范围',
          width: 110,
          formatter: (row: SkillRegistryListItem) => {
            const config = VISIBILITY_CONFIG[row.visibility]
            return h(ElTag, { type: config.type }, () => config.text)
          }
        },
        { prop: 'updateTime', label: '更新时间', width: 180 },
        {
          prop: 'operation',
          label: '操作',
          width: 120,
          fixed: 'right',
          formatter: (row: SkillRegistryListItem) =>
            h('div', [
              h(ArtButtonTable, { type: 'edit', onClick: () => openDialog('edit', row) }),
              h(ArtButtonTable, { type: 'delete', onClick: () => handleDelete(row) })
            ])
        }
      ]
    }
  })

  const handleSearch = (params: SkillRegistrySearchParams) => {
    Object.assign(searchParams, params)
    getData()
  }

  const handleReset = () => {
    Object.assign(searchForm.value, {
      current: 1,
      size: 20,
      keyword: undefined,
      protocol: undefined,
      status: undefined,
      visibility: undefined,
      tag: undefined
    })
    resetSearchParams()
    getData()
  }

  const openDialog = (type: 'add' | 'edit', row?: SkillRegistryListItem) => {
    currentSkill.value = type === 'edit' && row ? row : null
    dialogVisible.value = true
  }

  const handleDelete = async (row: SkillRegistryListItem) => {
    await ElMessageBox.confirm(`确认删除 Skill「${row.skillName}」吗？`, '提示', { type: 'warning' })
    await fetchDeleteSkillRegistry(row.id)
    ElMessage.success('删除成功')
    refreshData()
  }
</script>
