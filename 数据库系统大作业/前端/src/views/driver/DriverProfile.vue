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
          <el-descriptions title="个人基本信息" :column="1" border size="large">
            <el-descriptions-item label="工号/ID">
                <el-tag type="success" effect="dark">{{ profile.driverId }}</el-tag>
            </el-descriptions-item>
            <el-descriptions-item label="姓名">{{ profile.name }}</el-descriptions-item>
            <el-descriptions-item label="性别">
              <el-tag :type="profile.gender === 'M' ? 'primary' : 'danger'">
                {{ profile.gender === 'M' ? '男' : '女' }}
              </el-tag>
            </el-descriptions-item>
            <el-descriptions-item label="联系电话">{{ profile.phone }}</el-descriptions-item>
             <el-descriptions-item label="在职状态">
                <el-tag :type="profile.driverStatus === 'active' ? 'success' : 'info'">
                    {{ profile.driverStatus === 'active' ? '在职' : '停职' }}
                </el-tag>
            </el-descriptions-item>
          </el-descriptions>
        </el-col>

        <el-col :span="12">
          <el-descriptions title="所属组织和角色" :column="1" border size="large">
            <el-descriptions-item label="车队名称">
              <el-tag type="warning" size="large">{{ profile.teamName || '未分配' }}</el-tag>
            </el-descriptions-item>
            <el-descriptions-item label="车队 ID">{{ profile.teamId || '-' }}</el-descriptions-item>
            <el-descriptions-item label="任职日期">{{ profile.hireDate || '-' }}</el-descriptions-item>
            <el-descriptions-item label="当前角色">
              <el-tag :type="profile.isRouteLeader ? 'danger' : 'success'" effect="dark">
                {{ profile.isRouteLeader ? '路队长 (Route Leader)' : '普通司机' }}
              </el-tag>
            </el-descriptions-item>
          </el-descriptions>
        </el-col>
      </el-row>

      <el-divider content-position="left">🚌 负责线路信息</el-divider>
      <div class="route-info-box">
        <el-descriptions :column="3" border size="large">
            <el-descriptions-item label="线路名称">
                <el-tag type="success">{{ profile.routeName || '暂无' }}</el-tag>
            </el-descriptions-item>
            <el-descriptions-item label="线路编号">
                {{ profile.routeNumber || '-' }}
            </el-descriptions-item>
            <el-descriptions-item label="线路 ID">
                {{ profile.routeId || '-' }}
            </el-descriptions-item>
        </el-descriptions>
      </div>

    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { User } from '@element-plus/icons-vue'
import { basicApi } from '@/api/basic'
// 引入 DriverDetail 类型
import type { DriverDetail } from '@/types/basic' 

const loading = ref(true)

// 根据 DriverDetail 定义初始状态
const profile = ref<DriverDetail>({
  driverId: '',
  name: '加载中',
  gender: 'M',
  hireDate: '',
  driverStatus: '',
  phone: '',
  routeId: '',
  routeName: '',
  routeNumber: '',
  teamName: '',
  teamId: '',
  isRouteLeader: false,
})

const fetchProfile = async () => {
  loading.value = true
  try {
    // 调用获取司机档案的 API
    const response = await basicApi.getDriverProfile() 
    if (response.code === 200 && response.data) {
      // 成功加载数据，更新 profile 状态
      profile.value = response.data
      ElMessage.success('档案信息加载成功')
    } else {
      ElMessage.error('档案信息加载失败: ' + response.message)
    }
  } catch (error) {
    console.error('获取司机档案失败:', error)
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
.card-header { 
    display: flex; 
    align-items: center; 
    gap: 8px; 
    font-size: 18px; 
    font-weight: bold; 
    /* 司机视图风格 */
    color: #67c23a; 
}
.profile-section { margin-bottom: 20px; }
.route-info-box { margin-top: 10px; }
</style>