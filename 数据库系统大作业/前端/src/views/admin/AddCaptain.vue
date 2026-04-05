<template>
  <div class="page-container">
    <el-card class="add-card" shadow="hover">
      <template #header>
        <div class="card-header">
          <span class="title">
            <el-icon class="icon"><Avatar /></el-icon>
            新增车队长
          </span>
          <el-tag type="success" effect="plain" size="small">人员管理</el-tag>
        </div>
      </template>

      <div class="card-content">
        <el-form ref="formRef" :model="form" :rules="rules" label-position="top" size="large" class="add-form" @submit.prevent>
          
          <el-row :gutter="20">
            <el-col :span="12">
              <el-form-item label="队长工号 (Captain ID)" prop="captainId">
                <el-input v-model="form.captainId" placeholder="例如: CP001" prefix-icon="CreditCard" clearable />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="姓名 (Name)" prop="name">
                <el-input v-model="form.name" placeholder="请输入队长姓名" prefix-icon="User" clearable />
              </el-form-item>
            </el-col>
          </el-row>

          <el-row :gutter="20">
            <el-col :span="8">
              <el-form-item label="性别 (Gender)" prop="gender">
                <el-select v-model="form.gender" placeholder="选择性别" style="width: 100%">
                  <el-option label="男 (Male)" value="M" />
                  <el-option label="女 (Female)" value="F" />
                </el-select>
              </el-form-item>
            </el-col>
            <el-col :span="8">
              <el-form-item label="手机号 (Phone)" prop="phone">
                <el-input v-model="form.phone" placeholder="11位手机号" prefix-icon="Iphone" clearable />
              </el-form-item>
            </el-col>
            <el-col :span="8">
              <el-form-item label="入职日期 (Hire Date)" prop="hireDate">
                <el-date-picker 
                  v-model="form.hireDate" 
                  type="date" 
                  placeholder="选择日期" 
                  format="YYYY-MM-DD"
                  value-format="YYYY-MM-DD"
                  style="width: 100%" 
                />
              </el-form-item>
            </el-col>
          </el-row>

          <el-form-item label="管理车队 ID (Team ID)" prop="teamId">
            <el-input v-model="form.teamId" placeholder="请输入管理的车队ID (如: TM001)" prefix-icon="OfficeBuilding" clearable />
          </el-form-item>

          <div class="form-actions">
            <el-button @click="resetForm">清空输入</el-button>
            <el-button type="primary" :loading="loading" @click="handleSubmit">确认新增</el-button>
          </div>
        </el-form>
      </div>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive } from 'vue'
import { ElMessage, type FormInstance, type FormRules } from 'element-plus'
import { Avatar, CreditCard, User, Iphone, OfficeBuilding } from '@element-plus/icons-vue'
import { basicApi } from '@/api/basic'
import type { AddCaptainRequest } from '@/types/basic'

const formRef = ref<FormInstance>()
const loading = ref(false)

const form = reactive<AddCaptainRequest>({
  captainId: '',
  teamId: '',
  name: '',
  gender: 'M',
  phone: '',
  hireDate: ''
})

const rules = reactive<FormRules>({
  captainId: [{ required: true, message: '请输入队长ID', trigger: 'blur' }],
  name: [{ required: true, message: '请输入姓名', trigger: 'blur' }],
  gender: [{ required: true, message: '请选择性别', trigger: 'change' }],
  hireDate: [{ required: true, message: '请选择入职日期', trigger: 'change' }],
  phone: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '手机号格式不正确', trigger: 'blur' }
  ],
  teamId: [{ required: true, message: '请输入管理车队ID', trigger: 'blur' }]
})

const handleSubmit = async () => {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (valid) {
      try {
        loading.value = true
        const response = await basicApi.addCaptain(form)
        if (response.code === 200) {
          ElMessage.success(`车队长【${form.name}】新增成功！`)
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
.add-card { width: 100%; max-width: 750px; border-radius: 8px; }
.card-header { display: flex; justify-content: space-between; align-items: center; }
.title { font-size: 18px; font-weight: 600; color: #303133; display: flex; align-items: center; gap: 8px; }
.icon { color: #E6A23C; }
.card-content { padding: 10px 20px; }
.add-form { margin-top: 20px; }
.form-actions { display: flex; justify-content: flex-end; gap: 12px; margin-top: 30px; }
</style>