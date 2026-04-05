<template>
  <div class="page-container">
    <el-card class="add-card" shadow="hover">
      <template #header>
        <div class="card-header">
          <span class="title">
            <el-icon class="icon"><Van /></el-icon>
            新增车辆
          </span>
          <el-tag type="success" effect="plain" size="small">基础数据维护</el-tag>
        </div>
      </template>

      <div class="card-content">
        <el-form ref="formRef" :model="form" :rules="rules" label-position="top" size="large" class="add-form" @submit.prevent>
          
          <el-form-item label="车牌号 (Plate Number)" prop="plateNo">
            <el-input v-model="form.plateNo" placeholder="例如: ShaanA-12345" prefix-icon="postcard" clearable />
          </el-form-item>

          <el-row :gutter="20">
            <el-col :span="12">
              <el-form-item label="所属线路 ID (Route ID)" prop="routeId">
                <el-input v-model="form.routeId" placeholder="例如: RT001" prefix-icon="Guide" clearable />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="座位数 (Seat Count)" prop="seatCount">
                <el-input-number v-model="form.seatCount" :min="1" :max="100" style="width: 100%" />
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
import { Van, Guide, Postcard } from '@element-plus/icons-vue'
import { basicApi } from '@/api/basic'
import type { AddBusRequest } from '@/types/basic'

const formRef = ref<FormInstance>()
const loading = ref(false)

const form = reactive<AddBusRequest>({
  plateNo: '',
  routeId: '',
  seatCount: 20
})

const rules = reactive<FormRules>({
  plateNo: [{ required: true, message: '请输入车牌号', trigger: 'blur' }],
  routeId: [{ required: true, message: '请输入所属线路ID', trigger: 'blur' }],
  seatCount: [{ required: true, message: '请输入座位数', trigger: 'blur' }]
})

const handleSubmit = async () => {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (valid) {
      try {
        loading.value = true
        const response = await basicApi.addBus(form)
        if (response.code === 200) {
          ElMessage.success(`车辆【${form.plateNo}】新增成功！`)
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
  form.seatCount = 20 // 重置数字
}
</script>

<style scoped>
.page-container { display: flex; justify-content: center; padding-top: 40px; }
.add-card { width: 100%; max-width: 600px; border-radius: 8px; }
.card-header { display: flex; justify-content: space-between; align-items: center; }
.title { font-size: 18px; font-weight: 600; color: #303133; display: flex; align-items: center; gap: 8px; }
.icon { color: #F56C6C; } /* 红色汽车 */
.card-content { padding: 10px 20px; }
.add-form { margin-top: 20px; }
.form-actions { display: flex; justify-content: flex-end; gap: 12px; margin-top: 30px; }
</style>