<template>
  <div class="dashboard-container" v-loading="loading">
    
    <el-card shadow="never" class="info-card stat-route">
      <div class="route-header">
        <el-icon><MapLocation /></el-icon> 
        <h3>您驾驶的线路：
          <el-text tag="b" type="success">{{ profile.routeName || '未分配' }}</el-text> 
          <span v-if="profile.routeNumber">({{ profile.routeNumber }})</span>
        </h3>
        <el-tag type="success" size="large" style="margin-left: auto;">司 机</el-tag>
      </div>
      <el-row :gutter="20">
        <el-col :span="8"><p>个人工号：<el-text tag="b" type="primary">{{ profile.driverId || '-' }}</el-text></p></el-col>
        <el-col :span="8"><p>线路站点数量：<el-text tag="b" :type="routeStationInfo.stationCount > 0 ? 'success' : 'warning'">{{ routeStationInfo.stationCount || 0 }} 个</el-text></p></el-col>
        <el-col :span="8"><p>运营时间：{{ routeStationInfo.operateTime || '-' }} <el-link type="success" @click="goTo('/driver/route-stations')">查看详情</el-link></p></el-col>
      </el-row>
    </el-card>

    <el-row :gutter="20" class="content-area">
      <el-col :span="16">
        
        <el-card header="⚠️ 我的个人违章概览 (基于 `getMyViolations`)" shadow="always">
          <el-row :gutter="20" class="violation-row">
            <el-col :span="8">
              <el-statistic title="累计违章次数" :value="personalViolationStats.totalCount" value-style="color: #f56c6c;" />
            </el-col>
            <el-col :span="8">
              <el-statistic title="累计扣分" :value="personalViolationStats.totalPoints" value-style="color: #e6a23c;" />
            </el-col>
            <el-col :span="8">
              <el-statistic title="最近违章时间" :value="personalViolationStats.lastViolationDate" value-style="color: #303133;" />
            </el-col>
          </el-row>
          <el-link type="danger" :icon="Warning" @click="goTo('/driver/my-violations')" class="mt-3">
            查询我的违章记录
          </el-link>
        </el-card>

        <el-card header="我的档案摘要 (基于 `getDriverProfile`)" shadow="always" class="mt-3">
            <el-descriptions :column="3" border>
              <el-descriptions-item label="姓名">{{ profile.name || '-' }}</el-descriptions-item>
              <el-descriptions-item label="电话">{{ profile.phone || '-' }}</el-descriptions-item>
              <el-descriptions-item label="所属线路">{{ profile.routeName || '-' }}</el-descriptions-item>
              <el-descriptions-item label="性别">
                {{ profile.gender === 'M' ? '男' : (profile.gender === 'F' ? '女' : '-') }}
              </el-descriptions-item>
              <el-descriptions-item label="入职时间">{{ profile.hireDate || '-' }}</el-descriptions-item>
              <el-descriptions-item label="操作">
                <el-link type="primary" :icon="Edit" @click="goTo('/driver/profile')">
                    查看完整档案
                </el-link>
              </el-descriptions-item>
            </el-descriptions>
        </el-card>
      </el-col>

      <el-col :span="8">
        <el-card header="⚡ 个人任务与快捷操作" shadow="always" class="quick-tasks-card">
          <p class="task-title">线路与信息</p>
          <div class="action-grid">
            <el-button type="success" :icon="MapLocation" size="large" @click="goTo('/driver/route-stations')">
              查看我的线路站点
            </el-button>
            <el-button type="danger" :icon="Warning" size="large" @click="goTo('/driver/my-violations')">
              查询我的违章
            </el-button>
          </div>
          
          <el-divider content-position="left">个人设置</el-divider>
           <div class="action-grid">
            <el-button type="info" :icon="Edit" @click="goTo('/driver/profile')">
                查看我的档案
            </el-button>
            <el-button type="info" :icon="Setting" @click="goTo('/driver/update-password')">
              修改登录密码
            </el-button>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import {
  MapLocation, Warning, Search, Edit, Setting
} from '@element-plus/icons-vue'

// 导入 API 和 Types
import { basicApi } from '@/api/basic'
import { violationApi } from '@/api/violation'
import type { DriverDetail, RouteStation } from '@/types/basic' 
import type { DriverAllViolations } from '@/types/violation'

const router = useRouter()
const loading = ref(true)

// 1. 个人档案信息 (使用 DriverDetail 结构)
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

// 2. 线路站点信息 (Derived from RouteStation)
const routeStationInfo = ref({
  operateTime: '',
  stationCount: 0 
})

// 3. 个人违章原始数据 (从 getMyViolations 获取)
const personalViolationRaw = ref<DriverAllViolations | null>(null) // DriverAllViolations 是单个司机的统计+记录

// --- Computed Statistics ---

// 计算个人违章统计 - 最终修正版
const personalViolationStats = computed(() => {
    const data = personalViolationRaw.value
    
    // 如果数据为空，直接返回默认值
    if (!data) {
        return { totalCount: 0, totalPoints: 0, lastViolationDate: '暂无' }
    }

    const totalCount = data.totalViolations || 0
    const totalPoints = data.totalPenaltyPoints || 0
    
    // 采用三元表达式安全地获取日期部分，确保最终结果为 string
    const lastViolationDate = 
        data.violations?.[0]?.violationTime 
        ? data.violations[0].violationTime.split(' ')[0] 
        : '暂无'

    return { totalCount, totalPoints, lastViolationDate }
})

const goTo = (path: string) => {
  router.push(path)
}

const fetchData = async () => {
  loading.value = true
  try {
    // 1. 获取司机档案信息 (Profile)
    const profileRes = await basicApi.getDriverProfile() // 对应 API
    if (profileRes.code === 200 && profileRes.data) {
      profile.value = profileRes.data as DriverDetail
      
      // 2. 获取线路站点信息 (RouteInfo - stationCount & operateTime)
      if (profile.value.routeId) {
          const routeRes = await basicApi.getRouteStations(profile.value.routeId) // 对应 API
          if (routeRes.code === 200 && routeRes.data) {
              routeStationInfo.value.operateTime = routeRes.data.operateTime || ''
              routeStationInfo.value.stationCount = routeRes.data.stations?.length || 0 
          }
      } else {
           ElMessage.warning('您未分配线路，无法加载线路信息。')
      }
    } else {
      ElMessage.warning('未能获取司机档案信息')
    }

    // 3. 获取个人违章记录 (Personal Violation Records)
    const personalViolationRes = await violationApi.getMyViolations() // 对应 API (返回 DriverAllViolations)
    if (personalViolationRes.code === 200 && personalViolationRes.data) {
        personalViolationRaw.value = personalViolationRes.data
    } else {
        ElMessage.warning('获取个人违章记录失败')
    }
    
  } catch (error) {
    ElMessage.error('仪表盘数据加载失败')
    console.error('Driver Dashboard Fetch Error:', error)
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  fetchData()
})
</script>