<template>
  <div class="profile-container">
    <el-card class="box-card" shadow="hover" v-loading="loading">
      <template #header>
        <div class="card-header">
          <el-icon><User /></el-icon>
          <span>我的档案 - {{ profile.name }}</span>
        </div>
      </template>

      <el-row :gutter="20" class="profile-section">
        <el-col :span="12">
          <el-descriptions title="个人基本信息" :column="1" border>
            <el-descriptions-item label="工号/ID">{{ profile.captainId }}</el-descriptions-item>
            <el-descriptions-item label="姓名">{{ profile.name }}</el-descriptions-item>
            <el-descriptions-item label="性别">
              <el-tag :type="profile.gender === 'M' ? 'primary' : 'danger'">
                {{ profile.gender === 'M' ? '男' : '女' }}
              </el-tag>
            </el-descriptions-item>
            <el-descriptions-item label="联系电话">{{ profile.phone }}</el-descriptions-item>
          </el-descriptions>
        </el-col>

        <el-col :span="12">
          <el-descriptions title="车队信息" :column="1" border>
            <el-descriptions-item label="车队 ID">{{ profile.teamId }}</el-descriptions-item>
            <el-descriptions-item label="车队名称">
              <el-tag type="warning" size="large">{{ profile.teamName }}</el-tag>
            </el-descriptions-item>
            <el-descriptions-item label="我的角色">
              <el-tag type="success" effect="dark">车队队长</el-tag>
            </el-descriptions-item>
             <el-descriptions-item label="任职日期">2020-01-01 (示例)</el-descriptions-item>
          </el-descriptions>
        </el-col>
      </el-row>

      <el-divider content-position="left">负责线路列表 ({{ profile.routes.length }} 条)</el-divider>
      <div v-if="profile.routes.length > 0">
        <el-table :data="profile.routes" stripe style="width: 100%">
          <el-table-column prop="routeNumber" label="线路编号" width="180" />
          <el-table-column prop="routeName" label="线路名称" />
        </el-table>
      </div>
      <el-empty v-else description="暂无负责线路信息" :image-size="80" />

    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { User } from '@element-plus/icons-vue'
import { basicApi } from '@/api/basic'
import type { CaptainProfile } from '@/types/basic'

const loading = ref(true)
const profile = ref<CaptainProfile>({
  captainId: '',
  name: '加载中',
  gender: 'M',
  phone: '',
  teamId: '',
  teamName: '',
  routes: [],
})

const fetchProfile = async () => {
  loading.value = true
  try {
    const response = await basicApi.getCaptainProfile() //
    if (response.code === 200 && response.data) {
      profile.value = response.data
      ElMessage.success('档案信息加载成功')
    } else {
      ElMessage.error('档案信息加载失败: ' + response.message)
    }
  } catch (error) {
    console.error('获取队长档案失败:', error)
    ElMessage.error('获取档案失败，请检查网络或权限')
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  fetchProfile()
})
</script>

<style scoped>
.profile-container { padding: 20px; max-width: 1000px; margin: 0 auto; }
.box-card { border-radius: 8px; }
.card-header { display: flex; align-items: center; gap: 8px; font-size: 18px; font-weight: bold; }
.profile-section { margin-bottom: 20px; }
</style>