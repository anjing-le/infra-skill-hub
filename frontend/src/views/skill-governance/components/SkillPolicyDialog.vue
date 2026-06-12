<template>
  <ElDialog v-model="visible" title="治理策略" width="680px" @close="handleClose">
    <ElForm ref="formRef" :model="formData" :rules="formRules" label-width="120px">
      <ElFormItem label="Skill 编码" prop="skillCode">
        <div class="flex w-full gap-2">
          <ElInput
            v-model="formData.skillCode"
            maxlength="80"
            placeholder="请输入 Skill 编码"
            :disabled="!!skillCode"
          />
          <ElButton :loading="loading" @click="loadPolicy">加载</ElButton>
        </div>
      </ElFormItem>

      <ElFormItem label="启用调用" prop="enabled">
        <ElSwitch v-model="formData.enabled" />
      </ElFormItem>

      <ElFormItem label="调用方白名单" prop="allowedCallerIds">
        <ElInput
          v-model="formData.allowedCallerIds"
          type="textarea"
          :rows="3"
          maxlength="2000"
          show-word-limit
          placeholder="支持 callerId、caller:service-a、user:1、userName:admin、role:R_ADMIN，多个值用逗号、分号或空格分隔"
        />
      </ElFormItem>

      <div class="grid grid-cols-3 gap-x-4 max-md:grid-cols-1">
        <ElFormItem label="每日配额" prop="dailyQuota">
          <ElInputNumber v-model="formData.dailyQuota" :min="1" :controls="false" class="w-full" />
        </ElFormItem>

        <ElFormItem label="失败阈值" prop="failureThreshold">
          <ElInputNumber v-model="formData.failureThreshold" :min="1" :controls="false" class="w-full" />
        </ElFormItem>

        <ElFormItem label="熔断分钟" prop="circuitOpenMinutes">
          <ElInputNumber v-model="formData.circuitOpenMinutes" :min="1" :controls="false" class="w-full" />
        </ElFormItem>
      </div>

      <ElFormItem v-if="formData.circuitOpenedUntil" label="熔断恢复">
        <ElInput v-model="formData.circuitOpenedUntil" disabled />
      </ElFormItem>
    </ElForm>

    <template #footer>
      <ElButton @click="handleClose">取消</ElButton>
      <ElButton type="primary" :loading="saving" @click="handleSubmit">保存</ElButton>
    </template>
  </ElDialog>
</template>

<script setup lang="ts">
  import { nextTick, reactive, ref, watch } from 'vue'
  import { ElMessage } from 'element-plus'
  import type { FormInstance, FormRules } from 'element-plus'
  import {
    fetchGetSkillGovernancePolicy,
    fetchSaveSkillGovernancePolicy
  } from '@/api/skill-governance'
  import type { SaveSkillGovernancePolicyParams } from '@/api/model/skillGovernanceModel'

  interface Props {
    skillCode?: string
  }

  const props = withDefaults(defineProps<Props>(), {
    skillCode: ''
  })

  const visible = defineModel<boolean>('visible', { default: false })
  const emit = defineEmits<{
    success: []
  }>()

  const loading = ref(false)
  const saving = ref(false)
  const formRef = ref<FormInstance>()

  const formData = reactive({
    skillCode: '',
    enabled: true,
    allowedCallerIds: '',
    dailyQuota: undefined as number | undefined,
    failureThreshold: undefined as number | undefined,
    circuitOpenMinutes: undefined as number | undefined,
    circuitOpenedUntil: ''
  })

  const formRules: FormRules = {
    skillCode: [{ required: true, message: '请输入 Skill 编码', trigger: 'blur' }]
  }

  const resetForm = () => {
    Object.assign(formData, {
      skillCode: props.skillCode || '',
      enabled: true,
      allowedCallerIds: '',
      dailyQuota: undefined,
      failureThreshold: undefined,
      circuitOpenMinutes: undefined,
      circuitOpenedUntil: ''
    })
    nextTick(() => formRef.value?.clearValidate())
  }

  const loadPolicy = async () => {
    if (!formData.skillCode) {
      await formRef.value?.validateField('skillCode')
      return
    }

    loading.value = true
    try {
      const policy = await fetchGetSkillGovernancePolicy(formData.skillCode)
      Object.assign(formData, {
        skillCode: policy.skillCode,
        enabled: policy.enabled,
        allowedCallerIds: policy.allowedCallerIds ?? '',
        dailyQuota: policy.dailyQuota,
        failureThreshold: policy.failureThreshold,
        circuitOpenMinutes: policy.circuitOpenMinutes,
        circuitOpenedUntil: policy.circuitOpenedUntil ?? ''
      })
    } finally {
      loading.value = false
    }
  }

  watch(
    () => visible.value,
    (isVisible) => {
      if (!isVisible) return
      resetForm()
      if (props.skillCode) {
        loadPolicy()
      }
    }
  )

  watch(
    () => props.skillCode,
    (skillCode) => {
      if (visible.value) {
        formData.skillCode = skillCode || ''
      }
    }
  )

  const handleClose = () => {
    resetForm()
    visible.value = false
  }

  const handleSubmit = async () => {
    await formRef.value?.validate()
    saving.value = true

    try {
      const payload: SaveSkillGovernancePolicyParams = {
        enabled: formData.enabled,
        allowedCallerIds: formData.allowedCallerIds || undefined,
        dailyQuota: formData.dailyQuota,
        failureThreshold: formData.failureThreshold,
        circuitOpenMinutes: formData.circuitOpenMinutes
      }
      await fetchSaveSkillGovernancePolicy(formData.skillCode, payload)
      ElMessage.success('保存成功')
      emit('success')
      handleClose()
    } finally {
      saving.value = false
    }
  }
</script>
