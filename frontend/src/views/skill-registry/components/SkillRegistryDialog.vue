<template>
  <ElDialog v-model="visible" :title="dialogTitle" width="720px" @close="handleClose">
    <ElForm ref="formRef" :model="formData" :rules="formRules" label-width="104px">
      <ElFormItem label="Skill 名称" prop="skillName">
        <ElInput v-model="formData.skillName" maxlength="80" show-word-limit placeholder="请输入 Skill 名称" />
      </ElFormItem>

      <ElFormItem label="Skill 编码" prop="skillCode">
        <ElInput v-model="formData.skillCode" maxlength="80" show-word-limit placeholder="如 text-summary" />
      </ElFormItem>

      <ElFormItem label="描述" prop="description">
        <ElInput
          v-model="formData.description"
          type="textarea"
          :rows="3"
          maxlength="500"
          show-word-limit
          placeholder="描述这个 Skill 的能力边界"
        />
      </ElFormItem>

      <div class="grid grid-cols-2 gap-x-4 max-sm:grid-cols-1">
        <ElFormItem label="协议" prop="protocol">
          <ElSelect v-model="formData.protocol" placeholder="请选择协议">
            <ElOption label="HTTP" value="HTTP" />
            <ElOption label="MCP" value="MCP" />
            <ElOption label="内部服务" value="INTERNAL" />
          </ElSelect>
        </ElFormItem>

        <ElFormItem label="版本" prop="version">
          <ElInput v-model="formData.version" maxlength="40" placeholder="如 1.0.0" />
        </ElFormItem>

        <ElFormItem label="状态" prop="status">
          <ElSelect v-model="formData.status" placeholder="请选择状态">
            <ElOption label="草稿" value="DRAFT" />
            <ElOption label="已发布" value="PUBLISHED" />
            <ElOption label="已停用" value="DISABLED" />
          </ElSelect>
        </ElFormItem>

        <ElFormItem label="可见范围" prop="visibility">
          <ElSelect v-model="formData.visibility" placeholder="请选择可见范围">
            <ElOption label="公开" value="PUBLIC" />
            <ElOption label="私有" value="PRIVATE" />
            <ElOption label="内部" value="INTERNAL" />
          </ElSelect>
        </ElFormItem>
      </div>

      <ElFormItem label="入口地址" prop="endpoint">
        <ElInput v-model="formData.endpoint" maxlength="500" placeholder="请输入 HTTP URL、MCP server 或内部 Handler 标识" />
      </ElFormItem>

      <ElFormItem label="标签" prop="tags">
        <ElInput v-model="formData.tags" maxlength="300" placeholder="多个标签用英文逗号分隔，如 rag,summary" />
      </ElFormItem>

      <ElFormItem label="凭据引用">
        <div class="credential-picker">
          <ElSelect
            v-model="selectedCredentialRef"
            clearable
            filterable
            :disabled="credentialSelectDisabled"
            :loading="credentialLoading"
            :placeholder="credentialPlaceholder"
            @change="handleCredentialChange"
          >
            <ElOption
              v-for="credential in credentials"
              :key="credential.credentialRef"
              :label="credential.credentialRef"
              :value="credential.credentialRef"
              :disabled="!credential.enabled"
            >
              <div class="credential-option">
                <span>{{ credential.credentialRef }}</span>
                <span class="credential-option__meta">
                  <ElTag size="small" :type="credential.enabled ? 'success' : 'info'">
                    {{ credential.enabled ? '启用' : '停用' }}
                  </ElTag>
                  <ElTag v-if="credential.hasAuthorization" size="small" type="warning">
                    Authorization
                  </ElTag>
                </span>
              </div>
            </ElOption>
          </ElSelect>
          <ElTooltip content="刷新凭据引用">
            <ElButton
              :icon="Refresh"
              :loading="credentialLoading"
              :disabled="credentialSelectDisabled"
              @click="loadCredentials"
            />
          </ElTooltip>
        </div>
      </ElFormItem>

      <ElFormItem label="协议配置" prop="protocolConfig">
        <ElInput
          v-model="formData.protocolConfig"
          type="textarea"
          :rows="4"
          maxlength="65535"
          placeholder='JSON 对象，如 {"credentialRef":"default-http","timeoutMs":15000,"retryTimes":1}'
        />
      </ElFormItem>

      <ElFormItem label="输入 Schema" prop="inputSchema">
        <ElInput
          v-model="formData.inputSchema"
          type="textarea"
          :rows="4"
          placeholder="JSON Schema，可暂留空"
        />
      </ElFormItem>

      <ElFormItem label="输出 Schema" prop="outputSchema">
        <ElInput
          v-model="formData.outputSchema"
          type="textarea"
          :rows="4"
          placeholder="JSON Schema，可暂留空"
        />
      </ElFormItem>
    </ElForm>

    <template #footer>
      <ElButton @click="handleClose">取消</ElButton>
      <ElButton type="primary" :loading="loading" @click="handleSubmit">
        {{ isEditMode ? '更新' : '确定' }}
      </ElButton>
    </template>
  </ElDialog>
</template>

<script setup lang="ts">
  import { computed, nextTick, reactive, ref, watch } from 'vue'
  import { ElMessage } from 'element-plus'
  import { Refresh } from '@element-plus/icons-vue'
  import type { FormInstance, FormRules } from 'element-plus'
  import { fetchGetSkillCredentials } from '@/api/skill-governance'
  import { fetchCreateSkillRegistry, fetchUpdateSkillRegistry } from '@/api/skill-registry'
  import type { SkillCredentialSummary } from '@/api/model/skillGovernanceModel'
  import type {
    CreateSkillRegistryParams,
    SkillRegistryListItem,
    UpdateSkillRegistryParams
  } from '@/api/model/skillRegistryModel'

  interface Props {
    editItem?: SkillRegistryListItem | null
  }

  const props = withDefaults(defineProps<Props>(), {
    editItem: null
  })

  const visible = defineModel<boolean>('visible', { default: false })
  const emit = defineEmits<{
    success: []
  }>()

  const loading = ref(false)
  const formRef = ref<FormInstance>()
  const credentialLoading = ref(false)
  const credentialLoaded = ref(false)
  const credentials = ref<SkillCredentialSummary[]>([])
  const selectedCredentialRef = ref('')

  const formData = reactive<CreateSkillRegistryParams>({
    skillName: '',
    skillCode: '',
    description: '',
    protocol: 'HTTP',
    endpoint: '',
    version: '1.0.0',
    tags: '',
    status: 'DRAFT',
    visibility: 'PRIVATE',
    inputSchema: '',
    outputSchema: '',
    protocolConfig: ''
  })

  const formRules: FormRules = {
    skillName: [
      { required: true, message: '请输入 Skill 名称', trigger: 'blur' },
      { max: 80, message: 'Skill 名称不能超过80个字符', trigger: 'blur' }
    ],
    skillCode: [
      { required: true, message: '请输入 Skill 编码', trigger: 'blur' },
      {
        pattern: /^[a-z][a-z0-9_-]*$/,
        message: '只能使用小写字母、数字、下划线和短横线，且必须以小写字母开头',
        trigger: 'blur'
      }
    ],
    protocol: [{ required: true, message: '请选择协议', trigger: 'change' }],
    endpoint: [{ required: true, message: '请输入入口地址', trigger: 'blur' }],
    version: [{ required: true, message: '请输入版本', trigger: 'blur' }],
    status: [{ required: true, message: '请选择状态', trigger: 'change' }],
    visibility: [{ required: true, message: '请选择可见范围', trigger: 'change' }]
  }

  const isEditMode = computed(() => !!props.editItem)
  const dialogTitle = computed(() => (isEditMode.value ? '编辑 Skill' : '新增 Skill'))
  const credentialSelectDisabled = computed(() => formData.protocol === 'INTERNAL')
  const credentialPlaceholder = computed(() =>
    credentialSelectDisabled.value ? '内部服务无需配置凭据引用' : '选择后自动写入 credentialRef'
  )

  const resetForm = () => {
    Object.assign(formData, {
      skillName: '',
      skillCode: '',
      description: '',
      protocol: 'HTTP',
      endpoint: '',
      version: '1.0.0',
      tags: '',
      status: 'DRAFT',
      visibility: 'PRIVATE',
      inputSchema: '',
      outputSchema: '',
      protocolConfig: ''
    })
    selectedCredentialRef.value = ''
    nextTick(() => formRef.value?.clearValidate())
  }

  watch(
    () => props.editItem,
    (editItem) => {
      if (!editItem) {
        resetForm()
        return
      }
      Object.assign(formData, {
        skillName: editItem.skillName,
        skillCode: editItem.skillCode,
        description: editItem.description ?? '',
        protocol: editItem.protocol,
        endpoint: editItem.endpoint,
        version: editItem.version,
        tags: editItem.tags ?? '',
        status: editItem.status,
        visibility: editItem.visibility,
        inputSchema: editItem.inputSchema ?? '',
        outputSchema: editItem.outputSchema ?? '',
        protocolConfig: editItem.protocolConfig ?? ''
      })
      selectedCredentialRef.value = readCredentialRefFromProtocolConfig()
    },
    { immediate: true }
  )

  watch(
    () => visible.value,
    (isVisible) => {
      if (!isVisible) return
      selectedCredentialRef.value = readCredentialRefFromProtocolConfig()
      if (!credentialSelectDisabled.value && !credentialLoaded.value) {
        loadCredentials()
      }
    }
  )

  watch(
    () => formData.protocol,
    (protocol) => {
      if (protocol !== 'INTERNAL' && visible.value && !credentialLoaded.value) {
        loadCredentials()
      }
    }
  )

  const loadCredentials = async () => {
    if (credentialSelectDisabled.value) return
    credentialLoading.value = true
    try {
      credentials.value = await fetchGetSkillCredentials()
      credentialLoaded.value = true
    } catch {
      ElMessage.error('获取凭据引用失败')
    } finally {
      credentialLoading.value = false
    }
  }

  const readCredentialRefFromProtocolConfig = () => {
    const config = parseProtocolConfig(false)
    if (!config) return ''
    const credentialRef = config.credentialRef
    return typeof credentialRef === 'string' ? credentialRef : ''
  }

  const parseProtocolConfig = (showError = true): Record<string, unknown> | null => {
    const rawConfig = formData.protocolConfig?.trim()
    if (!rawConfig) return {}

    try {
      const parsed = JSON.parse(rawConfig)
      if (!parsed || Array.isArray(parsed) || typeof parsed !== 'object') {
        throw new Error('protocolConfig must be an object')
      }
      return parsed as Record<string, unknown>
    } catch {
      if (showError) {
        ElMessage.error('协议配置必须是 JSON 对象，无法写入 credentialRef')
      }
      return null
    }
  }

  const handleCredentialChange = (credentialRef?: string) => {
    const config = parseProtocolConfig()
    if (!config) {
      selectedCredentialRef.value = readCredentialRefFromProtocolConfig()
      return
    }

    if (credentialRef) {
      config.credentialRef = credentialRef
    } else {
      delete config.credentialRef
    }
    formData.protocolConfig = Object.keys(config).length ? JSON.stringify(config, null, 2) : ''
  }

  const handleClose = () => {
    resetForm()
    visible.value = false
  }

  const handleSubmit = async () => {
    if (!formRef.value) return
    await formRef.value.validate()
    loading.value = true

    try {
      if (isEditMode.value && props.editItem) {
        await fetchUpdateSkillRegistry(props.editItem.id, formData as UpdateSkillRegistryParams)
        ElMessage.success('编辑成功')
      } else {
        await fetchCreateSkillRegistry(formData)
        ElMessage.success('新增成功')
      }

      emit('success')
      handleClose()
    } finally {
      loading.value = false
    }
  }
</script>

<style scoped lang="scss">
  .credential-picker {
    display: flex;
    width: 100%;
    gap: 8px;

    :deep(.el-select) {
      flex: 1;
      min-width: 0;
    }
  }

  .credential-option {
    display: flex;
    width: 100%;
    align-items: center;
    justify-content: space-between;
    gap: 8px;
  }

  .credential-option__meta {
    display: inline-flex;
    flex-shrink: 0;
    gap: 4px;
  }

  @media (max-width: 640px) {
    .credential-picker {
      flex-wrap: wrap;

      :deep(.el-button) {
        margin-left: 0;
      }
    }
  }
</style>
