<template>
  <div class="page-container" v-loading="loading">
    <el-card shadow="hover">
      <template #header>
        <div class="card-header">
          <el-icon><User /></el-icon>
          <span>路队长个人档案</span>
          <el-tag type="info" size="large" style="margin-left: auto;">
            {{ profile.routeName || 'N/A' }} ({{ profile.routeNumber || 'N/A' }}) 线路路队长
          </el-tag>
        </div>
      </template>

      <el-descriptions :column="3" border class="profile-descriptions">
        <el-descriptions-item label="工号">
            <el-tag type="primary">{{ profile.driverId || '-' }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="姓名">
            <strong>{{ profile.name || '-' }}</strong>
        </el-descriptions-item>
        <el-descriptions-item label="性别">
            {{ profile.gender === 'M' ? '男' : (profile.gender === 'F' ? '女' : '-') }}
        </el-descriptions-item>
        
        <el-descriptions-item label="入职时间">
            {{ profile.hireDate || '-' }}
        </el-descriptions-item>
        <el-descriptions-item label="联系电话">
            <el-text type="success">{{ profile.phone || '-' }}</el-text>
        </el-descriptions-item>
        <el-descriptions-item label="个人违章总数">
            <el-tag :type="personalViolationCount > 0 ? 'danger' : 'success'">
                {{ personalViolationCount || 0 }} 次
            </el-tag>
            <el-link type="primary" size="small" style="margin-left: 10px;" @click="goTo('/route-leader/my-violations')">
                查看我的违章
            </el-link>
        </el-descriptions-item>
        
        <el-descriptions-item label="所属车队">
            {{ profile.teamName || '-' }}
        </el-descriptions-item>
        <el-descriptions-item label="所属线路 ID">
            <el-tag type="info" effect="plain">{{ profile.routeId || '-' }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="线路编号">
            {{ profile.routeNumber || '-' }}
        </el-descriptions-item>

      </el-descriptions>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { User } from '@element-plus/icons-vue'
import { basicApi } from '@/api/basic'
import { violationApi } from '@/api/violation'
import type { DriverDetail } from '@/types/basic' 

const router = useRouter()
const loading = ref(true)

const profile = ref<Partial<DriverDetail>>({
  driverId: '',
  name: '', 
  gender: 'F', 
  phone: '', 
  hireDate: '',
  routeId: '',
  routeName: '',
  routeNumber: '',
  teamName: '',
})

const personalViolationCount = ref(0) // 用于存储违章总数

const fetchData = async () => {
  loading.value = true
  try {
    // 1. 获取档案信息
    const profileRes = await basicApi.getRouteLeaderProfile()
    if (profileRes.code === 200 && profileRes.data) {
      profile.value = profileRes.data
    } else {
      ElMessage.error(profileRes.message || '获取路队长档案信息失败')
    }

    // 2. 获取个人违章统计
    const violationRes = await violationApi.getMyViolations()
    if (violationRes.code === 200 && violationRes.data) {
        personalViolationCount.value = violationRes.data.totalViolations || 0
    }
    
    ElMessage.success('档案信息加载成功')

  } catch (error) {
    ElMessage.error('网络错误，无法加载档案信息')
    console.error('Fetch Profile Error:', error)
  } finally {
    loading.value = false
  }
}

const goTo = (path: string) => {
    router.push(path)
}

onMounted(() => {
  fetchData()
})
</script>

<style scoped>
.page-container { padding: 20px; max-width: 1200px; margin: 0 auto; }
.card-header { display: flex; align-items: center; gap: 8px; font-size: 16px; font-weight: 600; color: #303133; }
.el-icon { font-size: 18px; }
.profile-descriptions { margin-top: 10px; }
</style>