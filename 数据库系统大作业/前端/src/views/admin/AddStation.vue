<template>
  <div class="page-container">
    <el-card class="add-card" shadow="hover">
      <template #header>
        <div class="card-header">
          <span class="title">
            <el-icon class="icon"><Place /></el-icon>
            新增站点
          </span>
          <el-tag type="success" effect="plain" size="small">基础数据维护</el-tag>
        </div>
      </template>

      <div class="card-content">
        <el-form ref="formRef" :model="form" :rules="rules" label-position="top" size="large" class="add-form" @submit.prevent>
          
          <el-row :gutter="20">
            <el-col :span="12">
              <el-form-item label="站点 ID (Station ID)" prop="stationId">
                <el-input v-model="form.stationId" placeholder="例如: ST001" prefix-icon="CollectionTag" clearable />
              </el-form-item>
            </el-col>
            <el-col :span="12">
               <el-form-item label="站点状态 (Status)" prop="stationStatus">
                <el-select v-model="form.stationStatus" placeholder="请选择状态" style="width: 100%">
                  <el-option label="启用 (Active)" value="active" />
                  <el-option label="停用 (Inactive)" value="inactive" />
                </el-select>
              </el-form-item>
            </el-col>
          </el-row>

          <el-form-item label="站点名称 (Station Name)" prop="stationName">
            <el-input v-model="form.stationName" placeholder="例如: 科技路西口" prefix-icon="Sign" clearable />
          </el-form-item>

          <el-form-item label="站点位置 (Location)" prop="location">
            <el-input v-model="form.location" placeholder="例如: 科技路与丈八北路交叉口" prefix-icon="LocationInformation" clearable />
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
import { Place, CollectionTag,  LocationInformation } from '@element-plus/icons-vue'
import { basicApi } from '@/api/basic'
import type { AddStationRequest } from '@/types/basic'

const formRef = ref<FormInstance>()
const loading = ref(false)

const form = reactive<AddStationRequest>({
  stationId: '',
  stationName: '',
  location: '',
  stationStatus: 'active'
})

const rules = reactive<FormRules>({
  stationId: [{ required: true, message: '请输入站点ID', trigger: 'blur' }],
  stationName: [{ required: true, message: '请输入站点名称', trigger: 'blur' }],
  location: [{ required: true, message: '请输入站点位置', trigger: 'blur' }],
  stationStatus: [{ required: true, message: '请选择状态', trigger: 'change' }]
})

const handleSubmit = async () => {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (valid) {
      try {
        loading.value = true
        const response = await basicApi.addStation(form)
        if (response.code === 200) {
          ElMessage.success(`站点【${form.stationName}】新增成功！`)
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
.add-card { width: 100%; max-width: 650px; border-radius: 8px; }
.card-header { display: flex; justify-content: space-between; align-items: center; }
.title { font-size: 18px; font-weight: 600; color: #303133; display: flex; align-items: center; gap: 8px; }
.icon { color: #67C23A; }
.card-content { padding: 10px 20px; }
.add-form { margin-top: 20px; }
.form-actions { display: flex; justify-content: flex-end; gap: 12px; margin-top: 30px; }
</style>