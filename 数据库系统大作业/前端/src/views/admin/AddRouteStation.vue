<template>
  <div class="page-container">
    <el-card class="add-card" shadow="hover">
      <template #header>
        <div class="card-header">
          <span class="title">
            <el-icon class="icon"><Connection /></el-icon>
            线路站点关联
          </span>
          <el-tag type="success" effect="plain" size="small">基础数据维护</el-tag>
        </div>
      </template>

      <div class="card-content">
        <el-alert title="操作提示" type="info" :closable="false" show-icon class="mb-4">
          <p>将现有的站点关联到线路中，并指定其在路线中的 <strong>顺序</strong> (例如第 1 站，第 2 站)。</p>
        </el-alert>

        <el-form ref="formRef" :model="form" :rules="rules" label-position="top" size="large" class="add-form" @submit.prevent>
          
          <el-row :gutter="20">
            <el-col :span="12">
              <el-form-item label="线路 ID (Route ID)" prop="routeId">
                <el-input v-model="form.routeId" placeholder="例如: RT001" prefix-icon="Guide" clearable />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="站点 ID (Station ID)" prop="stationId">
                <el-input v-model="form.stationId" placeholder="例如: ST005" prefix-icon="Place" clearable />
              </el-form-item>
            </el-col>
          </el-row>

          <el-form-item label="站点顺序 (Station Order)" prop="stationOrder">
            <el-input-number v-model="form.stationOrder" :min="1" :max="100" style="width: 100%" />
            <span class="form-tip">请输入该站点在线路中的序号（如 1 代表始发站）。</span>
          </el-form-item>

          <div class="form-actions">
            <el-button @click="resetForm">清空输入</el-button>
            <el-button type="primary" :loading="loading" @click="handleSubmit">确认关联</el-button>
          </div>
        </el-form>
      </div>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive } from 'vue'
import { ElMessage, type FormInstance, type FormRules } from 'element-plus'
import { Connection, Guide, Place } from '@element-plus/icons-vue'
import { basicApi } from '@/api/basic'
import type { AddRouteStationRequest } from '@/types/basic'

const formRef = ref<FormInstance>()
const loading = ref(false)

const form = reactive<AddRouteStationRequest>({
  routeId: '',
  stationId: '',
  stationOrder: 1
})

const rules = reactive<FormRules>({
  routeId: [{ required: true, message: '请输入线路ID', trigger: 'blur' }],
  stationId: [{ required: true, message: '请输入站点ID', trigger: 'blur' }],
  stationOrder: [{ required: true, message: '请输入站点顺序', trigger: 'blur' }]
})

const handleSubmit = async () => {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (valid) {
      try {
        loading.value = true
        const response = await basicApi.addRouteStation(form)
        if (response.code === 200) {
          ElMessage.success(`站点关联成功！`)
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
  form.stationOrder = 1
}
</script>

<style scoped>
.page-container { display: flex; justify-content: center; padding-top: 40px; }
.add-card { width: 100%; max-width: 600px; border-radius: 8px; }
.card-header { display: flex; justify-content: space-between; align-items: center; }
.title { font-size: 18px; font-weight: 600; color: #303133; display: flex; align-items: center; gap: 8px; }
.icon { color: #909399; }
.card-content { padding: 10px 20px; }
.mb-4 { margin-bottom: 24px; }
.add-form { margin-top: 20px; }
.form-tip { font-size: 12px; color: #909399; display: block; margin-top: 5px; }
.form-actions { display: flex; justify-content: flex-end; gap: 12px; margin-top: 30px; }
</style>