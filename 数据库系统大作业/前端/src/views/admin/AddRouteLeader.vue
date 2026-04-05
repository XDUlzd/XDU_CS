<template>
  <div class="page-container">
    <el-card class="add-card" shadow="hover">
      <template #header>
        <div class="card-header">
          <span class="title">
            <el-icon class="icon"><Medal /></el-icon>
            任命路队长
          </span>
          <el-tag type="success" effect="plain" size="small">人员管理</el-tag>
        </div>
      </template>

      <div class="card-content">
        <el-alert title="操作提示" type="info" :closable="false" show-icon class="mb-4">
          <p>请指定一名现有的 <strong>司机</strong> 担任该线路的路队长。录入前请确认该司机已存在。</p>
        </el-alert>

        <el-form ref="formRef" :model="form" :rules="rules" label-position="top" size="large" class="add-form" @submit.prevent>
          
          <el-row :gutter="20">
            <el-col :span="12">
              <el-form-item label="线路 ID (Route ID)" prop="routeId">
                <el-input v-model="form.routeId" placeholder="例如: RT001" prefix-icon="Guide" clearable />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="新任路队长 ID (Driver ID)" prop="leaderId">
                <el-input v-model="form.leaderId" placeholder="例如: DR005" prefix-icon="User" clearable />
              </el-form-item>
            </el-col>
          </el-row>

          <el-form-item label="任命日期 (Appointment Date)" prop="appointmentDate">
            <el-date-picker 
              v-model="form.appointmentDate" 
              type="date" 
              placeholder="选择任命生效日期" 
              format="YYYY-MM-DD"
              value-format="YYYY-MM-DD"
              style="width: 100%" 
            />
          </el-form-item>

          <div class="form-actions">
            <el-button @click="resetForm">清空输入</el-button>
            <el-button type="primary" :loading="loading" @click="handleSubmit">确认任命</el-button>
          </div>
        </el-form>
      </div>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive } from 'vue'
import { ElMessage, type FormInstance, type FormRules } from 'element-plus'
import { Medal, Guide, User } from '@element-plus/icons-vue'
import { basicApi } from '@/api/basic'
import type { AddRouteLeaderRequest } from '@/types/basic'

const formRef = ref<FormInstance>()
const loading = ref(false)

const form = reactive<AddRouteLeaderRequest>({
  routeId: '',
  leaderId: '',
  appointmentDate: ''
})

const rules = reactive<FormRules>({
  routeId: [{ required: true, message: '请输入线路ID', trigger: 'blur' }],
  leaderId: [{ required: true, message: '请输入被任命的司机ID', trigger: 'blur' }],
  appointmentDate: [{ required: true, message: '请选择任命日期', trigger: 'change' }]
})

const handleSubmit = async () => {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (valid) {
      try {
        loading.value = true
        const response = await basicApi.addRouteLeader(form)
        if (response.code === 200) {
          ElMessage.success(`路队长任命成功！`)
          resetForm()
        }
      } catch (error) {
        console.error(error)
      } finally {
        loading.value = false
      }
    }
  })
}

const resetForm = () => {
  if (!formRef.value) return
  formRef.value.resetFields()
}
</script>

<style scoped>
.page-container { display: flex; justify-content: center; padding-top: 40px; }
.add-card { width: 100%; max-width: 600px; border-radius: 8px; }
.card-header { display: flex; justify-content: space-between; align-items: center; }
.title { font-size: 18px; font-weight: 600; color: #303133; display: flex; align-items: center; gap: 8px; }
.icon { color: #F56C6C; }
.card-content { padding: 10px 20px; }
.mb-4 { margin-bottom: 24px; }
.add-form { margin-top: 20px; }
.form-actions { display: flex; justify-content: flex-end; gap: 12px; margin-top: 30px; }
</style>