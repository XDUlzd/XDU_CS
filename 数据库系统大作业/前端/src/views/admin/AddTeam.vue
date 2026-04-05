<template>
  <div class="add-team-container">
    <el-card class="add-card" shadow="hover">
      <template #header>
        <div class="card-header">
          <span class="title">
            <el-icon class="icon"><OfficeBuilding /></el-icon>
            新增车队
          </span>
          <el-tag type="success" effect="plain" size="small">基础数据维护</el-tag>
        </div>
      </template>

      <div class="card-content">
        <el-alert
          title="操作提示"
          type="info"
          :closable="false"
          show-icon
          class="mb-4"
        >
          <p>请准确录入车队的基础信息。<strong>车队 ID</strong> 和 <strong>车队名称</strong> 必须唯一。</p>
        </el-alert>

        <el-form
          ref="formRef"
          :model="form"
          :rules="rules"
          label-position="top"
          size="large"
          class="add-form"
          @submit.prevent
        >
          <el-form-item label="车队 ID (Team ID)" prop="teamId">
            <el-input 
              v-model="form.teamId" 
              placeholder="请输入车队编号 (例如: TM001)"
              prefix-icon="Stamp"
              clearable
            />
          </el-form-item>

          <el-form-item label="车队名称 (Team Name)" prop="teamName">
            <el-input 
              v-model="form.teamName" 
              placeholder="请输入车队全称 (例如: 高新快线车队)"
              prefix-icon="OfficeBuilding"
              clearable
            />
          </el-form-item>

          <el-form-item label="联系电话 (Phone)" prop="contactPhone">
            <el-input 
              v-model="form.contactPhone" 
              placeholder="请输入车队联系电话"
              prefix-icon="Phone"
              clearable
            />
          </el-form-item>

          <el-form-item label="办公地址 (Address)" prop="address">
            <el-input 
              v-model="form.address" 
              placeholder="请输入车队办公地址 (可选)"
              prefix-icon="Location"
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
              确认新增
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
// 导入适合车队页面的图标
import { OfficeBuilding, Stamp, Phone, Location } from '@element-plus/icons-vue'
// 引入 API 和 类型定义
import { basicApi } from '@/api/basic'
import type { AddTeamRequest } from '@/types/basic'

// 1. 定义表单引用和加载状态
const formRef = ref<FormInstance>()
const loading = ref(false)

// 2. 初始化表单数据 (严格遵循 AddTeamRequest 类型 )
const form = reactive<AddTeamRequest>({
  teamId: '',
  teamName: '',
  contactPhone: '',
  address: ''
})

// 3. 表单验证规则
const rules = reactive<FormRules>({
  teamId: [
    { required: true, message: '请输入车队 ID', trigger: 'blur' },
    { min: 3, max: 10, message: '长度在 3 到 10 个字符', trigger: 'blur' }
  ],
  teamName: [
    { required: true, message: '请输入车队名称', trigger: 'blur' }
  ],
  contactPhone: [
    { required: true, message: '请输入联系电话', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '请输入有效的11位手机号', trigger: 'blur' }
  ]
})

// 4. 提交处理逻辑
const handleSubmit = async () => {
  if (!formRef.value) return

  console.log('--- 1. 提交按钮被点击 (Button Clicked) ---')

  // 校验表单
  await formRef.value.validate(async (valid) => {
    if (valid) {
      console.log('--- 2. 表单校验通过 (Validation Passed) ---')
      
      // 构造发送数据，处理可选字段
      const dataToSend: AddTeamRequest = {
        ...form,
        address: form.address || undefined // 如果为空字符串，转为 undefined
      }
      console.log('--- 3. 准备发送的数据:', JSON.stringify(dataToSend))

      try {
        loading.value = true
        
        // 调用 basicApi.addTeam 
        // 注意：此处会自动触发 request.ts 中的请求拦截器添加 Token
        const response = await basicApi.addTeam(dataToSend)
        
        console.log('--- 4. API 响应成功:', response)

        if (response.code === 200) {
          ElMessage.success(`车队【${form.teamName}】新增成功！`)
          resetForm()
        }
      } catch (error) {
        // 错误已被 request.ts 捕获显示，此处仅打印日志
        console.error('--- API 请求失败 (Request Failed) ---', error)
      } finally {
        loading.value = false
      }
    } else {
      console.warn('--- 表单校验失败 ---')
      ElMessage.warning('请检查输入项是否完整')
    }
  })
}

// 5. 重置表单
const resetForm = () => {
  if (!formRef.value) return
  formRef.value.resetFields()
}
</script>

<style scoped>
/* 复用 ResetPassword.vue 的样式结构 */
.add-team-container {
  display: flex;
  justify-content: center;
  padding-top: 40px;
}

.add-card {
  width: 100%;
  max-width: 600px;
  border-radius: 8px;
}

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
  color: #67c23a; /* 绿色代表新增/成功 */
}

.card-content {
  padding: 10px 20px;
}

.mb-4 {
  margin-bottom: 24px;
}

.add-form {
  margin-top: 20px;
}

.form-actions {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
  margin-top: 30px;
}
</style>