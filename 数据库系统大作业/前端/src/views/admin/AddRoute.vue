<template>
  <div class="page-container">
    <el-card class="add-card" shadow="hover">
      <template #header>
        <div class="card-header">
          <span class="title">
            <el-icon class="icon"><Guide /></el-icon>
            新增线路
          </span>
          <el-tag type="success" effect="plain" size="small">基础数据维护</el-tag>
        </div>
      </template>

      <div class="card-content">
        <el-alert title="操作提示" type="info" :closable="false" show-icon class="mb-4">
          <p>请录入线路的详细运营信息，并准确输入所属的 <strong>车队 ID</strong>。</p>
        </el-alert>

        <el-form ref="formRef" :model="form" :rules="rules" label-position="top" size="large" class="add-form" @submit.prevent>
          
          <el-row :gutter="20">
            <el-col :span="12">
              <el-form-item label="线路 ID (Route ID)" prop="routeId">
                <el-input v-model="form.routeId" placeholder="例如: RT001" prefix-icon="Key" clearable />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="线路编号 (Route Number)" prop="routeNumber">
                <el-input v-model="form.routeNumber" placeholder="例如: 88路 / K100" prefix-icon="Postcard" clearable />
              </el-form-item>
            </el-col>
          </el-row>

          <el-form-item label="线路名称 (Route Name)" prop="routeName">
            <el-input v-model="form.routeName" placeholder="例如: 高新一号线" prefix-icon="MapLocation" clearable />
          </el-form-item>

          <el-row :gutter="20">
            <el-col :span="12">
              <el-form-item label="运营时间 (Operate Time)" prop="operateTime">
                <el-input v-model="form.operateTime" placeholder="例如: 06:00-22:30" prefix-icon="Timer" clearable />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="所属车队 ID (Team ID)" prop="teamId">
                <el-input v-model="form.teamId" placeholder="关联的车队ID (如: TM001)" prefix-icon="OfficeBuilding" clearable />
              </el-form-item>
            </el-col>
          </el-row>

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
import { Guide, Key, Postcard, MapLocation, Timer, OfficeBuilding } from '@element-plus/icons-vue'
import { basicApi } from '@/api/basic'
import type { AddRouteRequest } from '@/types/basic'

const formRef = ref<FormInstance>()
const loading = ref(false)

const form = reactive<AddRouteRequest>({
  routeId: '',
  routeName: '',
  routeNumber: '',
  operateTime: '',
  teamId: ''
})

const rules = reactive<FormRules>({
  routeId: [{ required: true, message: '请输入线路ID', trigger: 'blur' }],
  routeName: [{ required: true, message: '请输入线路名称', trigger: 'blur' }],
  routeNumber: [{ required: true, message: '请输入线路编号', trigger: 'blur' }],
  operateTime: [{ required: true, message: '请输入运营时间', trigger: 'blur' }],
  teamId: [{ required: true, message: '请输入所属车队ID', trigger: 'blur' }]
})

const handleSubmit = async () => {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (valid) {
      try {
        loading.value = true
        const response = await basicApi.addRoute(form)
        if (response.code === 200) {
          ElMessage.success(`线路【${form.routeName}】新增成功！`)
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
.icon { color: #409EFF; }
.card-content { padding: 10px 20px; }
.mb-4 { margin-bottom: 24px; }
.add-form { margin-top: 20px; }
.form-actions { display: flex; justify-content: flex-end; gap: 12px; margin-top: 30px; }
</style>