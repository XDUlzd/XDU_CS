<template>
  <div class="update-password-container">
    <el-card class="update-card" shadow="hover">
      <template #header>
        <div class="card-header">
          <span class="title">
            <el-icon class="icon"><Key /></el-icon>
            修改个人密码
          </span>
          <el-tag type="success" effect="plain" size="small">所有用户共享</el-tag>
        </div>
      </template>

      <div class="card-content">
        <el-alert
          title="安全提示"
          type="info"
          :closable="false"
          show-icon
          class="mb-4"
        >
          <p>为了账户安全，修改密码需要提供当前的**旧密码**。新密码必须符合系统安全要求。</p>
        </el-alert>

        <el-form
          ref="formRef"
          :model="form"
          :rules="rules"
          label-position="top"
          size="large"
          class="update-form"
          @submit.prevent
        >
          <el-form-item label="当前密码 (Old Password)" prop="oldPassword">
            <el-input 
              v-model="form.oldPassword" 
              type="password"
              placeholder="请输入您当前的登录密码"
              prefix-icon="Unlock"
              show-password
              clearable
            />
          </el-form-item>

          <el-form-item label="新密码 (New Password)" prop="newPassword">
            <el-input 
              v-model="form.newPassword" 
              type="password"
              placeholder="请输入您的新密码"
              prefix-icon="Lock"
              show-password
              clearable
            />
             <span class="form-tip">新密码长度建议在 6 到 20 个字符之间。</span>
          </el-form-item>
          
          <el-form-item label="确认新密码 (Confirm New Password)" prop="confirmPassword">
            <el-input 
              v-model="form.confirmPassword" 
              type="password"
              placeholder="请再次输入新密码"
              prefix-icon="CircleCheck"
              show-password
              clearable
            />
          </el-form-item>

          <div class="form-actions">
            <el-button @click="resetForm">清空输入</el-button>
            <el-button 
              type="primary" 
              :loading="loading" 
              @click="handleSubmit"
            >
              确认修改密码
            </el-button>
          </div>
        </el-form>
      </div>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive } from 'vue'
import { ElMessage, type FormInstance, type FormRules } from 'element-plus'
// 更改：引入的图标
import { Key, Unlock, Lock, CircleCheck } from '@element-plus/icons-vue' 
import { authApi } from '@/api/auth'
import type { UpdatePersonalRequest } from '@/types/auth'

// 1. 定义扩展的表单数据结构 (用于包含确认密码字段)
interface UpdatePasswordForm extends UpdatePersonalRequest {
  confirmPassword: string;
}

// 1. 定义表单引用和加载状态
const formRef = ref<FormInstance>()
const loading = ref(false)

// 2. 初始化表单数据 (包含确认密码字段)
const form = reactive<UpdatePasswordForm>({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

// 3. 自定义确认新密码校验函数
const validateConfirmPassword = (rule: any, value: any, callback: any) => {
  if (value === '') {
    callback(new Error('请再次输入新密码'))
  } else if (value !== form.newPassword) {
    callback(new Error('两次输入的新密码不一致!'))
  } else {
    callback()
  }
}

// 4. 表单验证规则
const rules = reactive<FormRules<UpdatePasswordForm>>({
  oldPassword: [
    { required: true, message: '请输入您的当前密码', trigger: 'blur' },
  ],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度需在 6 到 20 个字符之间', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请确认新密码', trigger: 'blur' },
    { validator: validateConfirmPassword, trigger: 'blur' }
  ]
})

// 5. 提交处理逻辑
const handleSubmit = async () => {
  if (!formRef.value) return

  // 校验表单
  await formRef.value.validate(async (valid) => {
    if (valid) {
      loading.value = true
      try {
        // 构建请求体，只需要 oldPassword 和 newPassword
        const requestData: UpdatePersonalRequest = {
          oldPassword: form.oldPassword,
          newPassword: form.newPassword
        }

        // 关键调用：使用 updatePersonal 接口
        const response = await authApi.updatePersonal(requestData)
        
        if (response.code === 200) {
          ElMessage.success('密码修改成功！请重新登录以使用新密码。')
          resetForm()
          // 实际应用中，成功修改密码后可能需要强制用户退出登录
        }
      } catch (error) {
        // API 报错已被 request.ts 统一处理，此处不需额外处理，除非需要特殊逻辑
        console.error('密码修改失败:', error)
      } finally {
        loading.value = false
      }
    }
  })
}

// 6. 重置表单
const resetForm = () => {
  if (!formRef.value) return
  formRef.value.resetFields()
  // 重置表单字段
  form.oldPassword = ''
  form.newPassword = ''
  form.confirmPassword = ''
}
</script>

<style scoped>
/* 布局容器 */
.update-password-container {
  display: flex;
  justify-content: center;
  padding-top: 40px; /* 距离顶部一定距离，视觉更聚焦 */
}

/* 卡片样式美化 */
.update-card {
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
  color: #409EFF; /* 蓝色图标强调标准操作 */
}

/* 内容区域 */
.card-content {
  padding: 10px 20px;
}

.mb-4 {
  margin-bottom: 24px;
}

.update-form {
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