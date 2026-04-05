<template>
  <div class="add-violation-container">
    <el-card class="form-card" shadow="hover">
      <template #header>
        <div class="card-header">
          <el-icon><EditPen /></el-icon>
          <span>违章信息录入</span>
        </div>
      </template>

      <el-form 
        :model="form" 
        :rules="rules" 
        ref="formRef" 
        label-width="120px" 
        v-loading="loading"
        class="violation-form"
      >
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="司机工号" prop="driverId">
              <el-input v-model="form.driverId" placeholder="请输入司机工号" clearable />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="车牌号" prop="plateNo">
              <el-input v-model="form.plateNo" placeholder="请输入车牌号" clearable />
            </el-form-item>
          </el-col>
        </el-row>
        
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="线路 ID" prop="routeId">
              <el-input v-model="form.routeId" placeholder="请输入线路 ID" clearable />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="违章类型 ID" prop="typeId">
              <el-input v-model="form.typeId" placeholder="请输入违章类型 ID (例如: T01)" clearable />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="违章时间" prop="violationTime">
              <el-date-picker
                v-model="form.violationTime"
                type="datetime"
                placeholder="选择违章发生的精确时间"
                format="YYYY-MM-DD HH:mm:ss"
                value-format="YYYY-MM-DD HH:mm:ss"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="站点 ID (可选)" prop="stationId">
              <el-input v-model="form.stationId" placeholder="请输入站点 ID" clearable />
            </el-form-item>
          </el-col>
        </el-row>

        <el-form-item label="详细描述" prop="description">
          <el-input 
            v-model="form.description" 
            type="textarea" 
            :rows="3" 
            placeholder="请输入违章事件的详细描述" 
          />
        </el-form-item>

        <el-form-item>
          <el-button type="primary" @click="submitForm" :loading="loading">
            <el-icon class="mr-1"><UploadFilled /></el-icon> 确认录入
          </el-button>
          <el-button @click="resetForm">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive } from 'vue'
import { ElMessage } from 'element-plus'
import type { FormInstance, FormRules } from 'element-plus'
import { EditPen, UploadFilled } from '@element-plus/icons-vue'
import { violationApi } from '@/api/violation'
import type { AddViolationRequest } from '@/types/violation'

const formRef = ref<FormInstance>()
const loading = ref(false)

const initialForm: AddViolationRequest = {
  driverId: '',
  plateNo: '',
  routeId: '',
  typeId: '',
  violationTime: new Date().toISOString().slice(0, 19).replace('T', ' '), // 默认当前时间
  stationId: undefined,
  description: undefined,
}

const form = reactive<AddViolationRequest>({ ...initialForm })

const rules = reactive<FormRules>({
  driverId: [{ required: true, message: '请输入司机工号', trigger: 'blur' }],
  plateNo: [{ required: true, message: '请输入车牌号', trigger: 'blur' }],
  routeId: [{ required: true, message: '请输入线路 ID', trigger: 'blur' }],
  typeId: [{ required: true, message: '请输入违章类型 ID', trigger: 'blur' }],
  violationTime: [{ required: true, message: '请选择违章时间', trigger: 'change' }],
})

const submitForm = async () => {
  if (!formRef.value) return
  
  await formRef.value.validate(async (valid) => {
    if (valid) {
      loading.value = true
      try {
        const dataToSend: AddViolationRequest = {
          ...form,
          // 确保可选字段为空字符串时发送 undefined
          stationId: form.stationId === '' ? undefined : form.stationId,
          description: form.description === '' ? undefined : form.description,
        };

        const response = await violationApi.addViolation(dataToSend) // [cite: 23]

        if (response.code === 200) {
          ElMessage.success('违章记录录入成功！')
          resetForm()
        } else {
          ElMessage.error('录入失败: ' + response.message)
        }
      } catch (error) {
        console.error('录入违章失败:', error)
        ElMessage.error('录入操作失败，请检查网络或服务器')
      } finally {
        loading.value = false
      }
    } else {
      ElMessage.warning('请完整填写必填信息')
    }
  })
}

const resetForm = () => {
  if (formRef.value) {
    formRef.value.resetFields()
    // 确保重置后时间是当前时间
    form.violationTime = new Date().toISOString().slice(0, 19).replace('T', ' ')
  }
}
</script>

<style scoped>
.add-violation-container { padding: 20px; max-width: 900px; margin: 0 auto; }
.form-card { border-radius: 8px; }
.card-header { display: flex; align-items: center; gap: 8px; font-size: 18px; font-weight: bold; }
.mr-1 { margin-right: 6px; }
.violation-form { padding-top: 10px; }
</style>