<template>
  <div class="reset-password-container">
    <el-card class="reset-card" shadow="hover">
      <template #header>
        <div class="card-header">
          <span class="title">
            <el-icon class="icon"><RefreshLeft /></el-icon>
            重置用户密码
          </span>
          <el-tag type="danger" effect="plain" size="small">仅限管理员</el-tag>
        </div>
      </template>

      <div class="card-content">
        <el-alert
          title="操作提示"
          type="warning"
          :closable="false"
          show-icon
          class="mb-4"
        >
          <p>此操作将把指定用户的密码重置为默认密码 (<strong>123456</strong>)。请确保用户身份确认无误后进行操作。</p>
        </el-alert>

        <el-form
          ref="formRef"
          :model="form"
          :rules="rules"
          label-position="top"
          size="large"
          class="reset-form"
          @submit.prevent
        >
          <el-form-item label="目标用户工号 (Target User ID)" prop="targetUserId">
            <el-input 
              v-model="form.targetUserId" 
              placeholder="请输入要重置密码的员工工号 (例如: DR005)"
              prefix-icon="Search"
              clearable
            />
          </el-form-item>

          <el-form-item label="新密码 (默认)" prop="newPassword">
             <el-input 
              v-model="form.newPassword" 
              disabled 
              prefix-icon="Lock"
            >
              <template #append>默认: 123456</template>
            </el-input>
             <span class="form-tip">当前系统设定重置密码固定为 123456，不可修改。</span>
          </el-form-item>

          <div class="form-actions">
            <el-button @click="resetForm">清空输入</el-button>
            <el-button 
              type="danger" 
              :loading="loading" 
              @click="handleSubmit"
            >
              确认重置密码
            </el-button>
          </div>
        </el-form>
      </div>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive } from 'vue'
import { ElMessage, ElMessageBox, type FormInstance, type FormRules } from 'element-plus'
import { RefreshLeft, Search, Lock } from '@element-plus/icons-vue'
import { authApi } from '@/api/auth'
import type { ResetPasswordRequest } from '@/types/auth'

// 1. 定义表单引用和加载状态
const formRef = ref<FormInstance>()
const loading = ref(false)

// 2. 初始化表单数据 (严格遵循 ResetPasswordRequest 类型)
const form = reactive<ResetPasswordRequest>({
  targetUserId: '',
  newPassword: '123456' // 默认密码，虽然接口可能不需要传，但根据DTO定义需要填充
})

// 3. 表单验证规则
const rules = reactive<FormRules>({
  targetUserId: [
    { required: true, message: '请输入目标用户的工号', trigger: 'blur' },
    { min: 2, max: 20, message: '工号长度需在 2 到 20 个字符之间', trigger: 'blur' }
  ]
})

// 4. 提交处理逻辑
const handleSubmit = async () => {
  if (!formRef.value) return

  // 校验表单
  await formRef.value.validate(async (valid) => {
    if (valid) {
      // 二次确认弹窗
      try {
        await ElMessageBox.confirm(
          `确定要将用户 [ ${form.targetUserId} ] 的密码重置为 123456 吗？此操作不可撤销。`,
          '高风险操作确认',
          {
            confirmButtonText: '立即重置',
            cancelButtonText: '取消',
            type: 'warning',
            confirmButtonClass: 'el-button--danger'
          }
        )

        // 执行 API 调用
        loading.value = true
        // [cite: 196] 调用 authApi.resetPassword
        const response = await authApi.resetPassword(form)
        
        if (response.code === 200) {
          ElMessage.success(`用户 ${form.targetUserId} 的密码已成功重置！`)
          resetForm()
        }
      } catch (error) {
        // 用户取消或 API 报错 (API报错已被 request.ts 统一处理，此处仅处理取消逻辑)
        if (error !== 'cancel' && error !== 'close') {
          console.error(error)
        }
      } finally {
        loading.value = false
      }
    }
  })
}

// 5. 重置表单
const resetForm = () => {
  if (!formRef.value) return
  formRef.value.resetFields()
  form.newPassword = '123456' // 确保重置后默认密码依然存在
}
</script>

<style scoped>
/* 布局容器 */
.reset-password-container {
  display: flex;
  justify-content: center;
  padding-top: 40px; /* 距离顶部一定距离，视觉更聚焦 */
}

/* 卡片样式美化 */
.reset-card {
  width: 100%;
  max-width: 600px; /* 限制最大宽度，防止在大屏上过宽 */
  border-radius: 8px;
}

/* 卡片头部 */
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.title {
  font-size: 18px;
  font-weight: 600;
  color: #303133;
  display: flex;
  align-items: center;
  gap: 8px;
}

.icon {
  color: #f56c6c; /* 红色图标强调敏感操作 */
}

/* 内容区域 */
.card-content {
  padding: 10px 20px;
}

.mb-4 {
  margin-bottom: 24px;
}

.reset-form {
  margin-top: 20px;
}

.form-tip {
  font-size: 12px;
  color: #909399;
  line-height: 1.5;
  margin-top: 6px;
  display: block;
}

/* 底部按钮区 */
.form-actions {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
  margin-top: 30px;
}
</style>