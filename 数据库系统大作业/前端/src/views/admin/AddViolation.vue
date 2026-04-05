<template>
  <div class="page-container">
    <el-card class="add-card" shadow="hover">
      <template #header>
        <div class="card-header">
          <span class="title">
            <el-icon class="icon"><WarningFilled /></el-icon>
            录入违章记录
          </span>
          <el-tag type="danger" effect="plain" size="small">违章管理</el-tag>
        </div>
      </template>

      <div class="card-content">
        <el-alert title="操作提示" type="warning" :closable="false" show-icon class="mb-4">
          <p>请准确录入违章信息，特别是 <strong>时间</strong> 和 <strong>类型</strong>。录入后该记录将进入待处理状态。</p>
        </el-alert>

        <el-form ref="formRef" :model="form" :rules="rules" label-position="top" size="large" class="add-form" @submit.prevent>
          
          <el-row :gutter="20">
            <el-col :span="12">
              <el-form-item label="司机工号 (Driver ID)" prop="driverId">
                <el-input v-model="form.driverId" placeholder="例如: DR001" prefix-icon="User" clearable />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="车牌号 (Plate No)" prop="plateNo">
                <el-input v-model="form.plateNo" placeholder="例如: ShaanA-12345" prefix-icon="Van" clearable />
              </el-form-item>
            </el-col>
          </el-row>

          <el-row :gutter="20">
            <el-col :span="12">
              <el-form-item label="线路 ID (Route ID)" prop="routeId">
                <el-input v-model="form.routeId" placeholder="例如: RT001" prefix-icon="Guide" clearable />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="违章类型 (Violation Type)" prop="typeId">
                <el-input v-model="form.typeId" placeholder="例如: VT001 (闯红灯)" prefix-icon="CollectionTag" clearable />
              </el-form-item>
            </el-col>
          </el-row>

          <el-row :gutter="20">
            <el-col :span="12">
              <el-form-item label="违章时间 (Time)" prop="violationTime">
                <el-date-picker
                  v-model="form.violationTime"
                  type="datetime"
                  placeholder="选择日期时间"
                  format="YYYY-MM-DD HH:mm:ss"
                  value-format="YYYY-MM-DD HH:mm:ss"
                  style="width: 100%"
                />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="发生站点 ID (Station ID - 可选)" prop="stationId">
                <el-input v-model="form.stationId" placeholder="例如: ST005" prefix-icon="Place" clearable />
              </el-form-item>
            </el-col>
          </el-row>

          <el-form-item label="违章描述 (Description - 可选)" prop="description">
            <el-input 
              v-model="form.description" 
              type="textarea" 
              :rows="3" 
              placeholder="请输入详细描述或备注..." 
            />
          </el-form-item>

          <div class="form-actions">
            <el-button @click="resetForm">清空输入</el-button>
            <el-button type="primary" :loading="loading" @click="handleSubmit">确认录入</el-button>
          </div>
        </el-form>
      </div>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive } from 'vue'
import { ElMessage, type FormInstance, type FormRules } from 'element-plus'
import { WarningFilled, User, Van, Guide, CollectionTag, Place } from '@element-plus/icons-vue'
import { violationApi } from '@/api/violation' // 修正：从 violationApi 导入
import type { AddViolationRequest } from '@/types/violation' // 修正：从 violation 类型导入

const formRef = ref<FormInstance>()
const loading = ref(false)

// 初始化表单数据
const form = reactive<AddViolationRequest>({
  driverId: '',
  plateNo: '',
  routeId: '',
  typeId: '',
  violationTime: '',
  stationId: '',
  description: ''
})

// 表单验证规则
const rules = reactive<FormRules>({
  driverId: [{ required: true, message: '请输入司机工号', trigger: 'blur' }],
  plateNo: [{ required: true, message: '请输入车牌号', trigger: 'blur' }],
  routeId: [{ required: true, message: '请输入线路ID', trigger: 'blur' }],
  typeId: [{ required: true, message: '请输入违章类型ID', trigger: 'blur' }],
  violationTime: [{ required: true, message: '请选择违章时间', trigger: 'change' }]
  // stationId 和 description 是可选的，不需要必填规则
})

const handleSubmit = async () => {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (valid) {
      try {
        loading.value = true
        
        // 处理可选字段，空字符串转为 undefined 以避免后端解析错误（视后端宽容度而定）
        const dataToSend: AddViolationRequest = {
          ...form,
          stationId: form.stationId || undefined,
          description: form.description || undefined
        }

        const response = await violationApi.addViolation(dataToSend)
        
        if (response.code === 200) {
          ElMessage.success('违章记录录入成功！')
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
.add-card { width: 100%; max-width: 700px; border-radius: 8px; }
.card-header { display: flex; justify-content: space-between; align-items: center; }
.title { font-size: 18px; font-weight: 600; color: #303133; display: flex; align-items: center; gap: 8px; }
.icon { color: #F56C6C; } /* 红色图标强调违章 */
.card-content { padding: 10px 20px; }
.mb-4 { margin-bottom: 24px; }
.add-form { margin-top: 20px; }
.form-actions { display: flex; justify-content: flex-end; gap: 12px; margin-top: 30px; }
</style>