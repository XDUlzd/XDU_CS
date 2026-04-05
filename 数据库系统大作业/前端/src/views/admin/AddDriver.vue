<template>
  <div class="page-container">
    <el-card class="add-card" shadow="hover">
      <template #header>
        <div class="card-header">
          <span class="title">
            <el-icon class="icon"><UserFilled /></el-icon>
            新增司机
          </span>
          <el-tag type="success" effect="plain" size="small">人员管理</el-tag>
        </div>
      </template>

      <div class="card-content">
        <el-alert title="操作提示" type="info" :closable="false" show-icon class="mb-4">
          <p>录入司机信息时，请注意 <strong>工号唯一</strong>，并正确关联 <strong>线路 ID</strong>。</p>
        </el-alert>

        <el-form ref="formRef" :model="form" :rules="rules" label-position="top" size="large" class="add-form" @submit.prevent>
          <el-row :gutter="20">
            <el-col :span="12">
              <el-form-item label="司机工号 (Driver ID)" prop="driverId">
                <el-input v-model="form.driverId" placeholder="例如: DR001" prefix-icon="CreditCard" clearable />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="姓名 (Name)" prop="name">
                <el-input v-model="form.name" placeholder="请输入司机姓名" prefix-icon="User" clearable />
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
               <!-- 后端需要 LocalDate 字符串 yyyy-MM-dd -->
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

          <el-form-item label="所属线路 ID (Route ID)" prop="routeId">
            <el-input v-model="form.routeId" placeholder="请输入关联的线路ID (如: RT001)" prefix-icon="Guide" clearable />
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
import { UserFilled, CreditCard, User, Iphone, Guide } from '@element-plus/icons-vue'
import { basicApi } from '@/api/basic'
import type { AddDriverRequest } from '@/types/basic'

const formRef = ref<FormInstance>()
const loading = ref(false)

const form = reactive<AddDriverRequest>({
  driverId: '',
  name: '',
  gender: 'M',
  hireDate: '',
  phone: '',
  routeId: ''
})

const rules = reactive<FormRules>({
  driverId: [{ required: true, message: '请输入司机ID', trigger: 'blur' }],
  name: [{ required: true, message: '请输入姓名', trigger: 'blur' }],
  gender: [{ required: true, message: '请选择性别', trigger: 'change' }],
  hireDate: [{ required: true, message: '请选择入职日期', trigger: 'change' }],
  phone: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '手机号格式不正确', trigger: 'blur' }
  ],
  routeId: [{ required: true, message: '请输入所属线路ID', trigger: 'blur' }]
})

const handleSubmit = async () => {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (valid) {
      try {
        loading.value = true
        const response = await basicApi.addDriver(form)
        if (response.code === 200) {
          ElMessage.success(`司机【${form.name}】新增成功！`)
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
/* 复用通用样式 */
.page-container { display: flex; justify-content: center; padding-top: 40px; }
.add-card { width: 100%; max-width: 750px; border-radius: 8px; }
.card-header { display: flex; justify-content: space-between; align-items: center; }
.title { font-size: 18px; font-weight: 600; color: #303133; display: flex; align-items: center; gap: 8px; }
.icon { color: #E6A23C; }
.card-content { padding: 10px 20px; }
.mb-4 { margin-bottom: 24px; }
.add-form { margin-top: 20px; }
.form-actions { display: flex; justify-content: flex-end; gap: 12px; margin-top: 30px; }
</style>