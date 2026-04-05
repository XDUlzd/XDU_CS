<template>
  <div class="dashboard-container" v-loading="loading">
    <el-card shadow="never" class="info-card">
      <div class="route-header">
        <el-icon><MapLocation /></el-icon> 
        <h3>您管理的线路：
          <el-text tag="b" type="info">{{ profile.routeName || '未分配线路' }}</el-text> 
          <span v-if="profile.routeNumber">({{ profile.routeNumber }})</span>
        </h3>
        <el-tag type="info" size="large" style="margin-left: auto;">路队长</el-tag>
      </div>
      <el-row :gutter="20">
        <el-col :span="8"><p>所属车队：<el-text tag="b" type="info">{{ profile.teamName || '-' }}</el-text></p></el-col>
        <el-col :span="8"><p>站点数量：<el-text tag="b" :type="routeStationInfo.stationCount > 0 ? 'primary' : 'warning'">{{ routeStationInfo.stationCount || 0 }} 个</el-text></p></el-col>
        <el-col :span="8"><p>运营时间：{{ routeStationInfo.operateTime || '-' }} 
          <el-link v-if="profile.routeId" type="info" @click="goTo('/route-leader/route-stations')">查看详情</el-link>
          <el-text v-else type="info" size="small"> (无线路信息)</el-text>
        </p></el-col>
      </el-row>
    </el-card>

    <el-row :gutter="20" class="content-area">
      <el-col :span="16">
        <el-card header="⚠️ 线路违章概览 (基于 `getMyRouteViolations`)" shadow="always">
          <el-row :gutter="20" class="violation-row">
            <el-col :span="8">
              <el-statistic title="本线路总违章" :value="routeViolationStats.totalCount" value-style="color: #f56c6c;" />
            </el-col>
            <el-col :span="8">
              <el-statistic title="待处理" :value="routeViolationStats.pendingCount" value-style="color: #e6a23c;" />
            </el-col>
            <el-col :span="8">
              <el-statistic title="已处理" :value="routeViolationStats.processedCount" value-style="color: #67c23a;" />
            </el-col>
          </el-row>
          <el-link v-if="profile.routeId" type="warning" :icon="Warning" @click="goTo('/route-leader/my-route-violations')" class="mt-3">
            查看本线路全部记录
          </el-link>
          <el-text v-else type="danger" size="small"> (线路未分配，无法查看)</el-text>
        </el-card>

        <el-card header="我的档案摘要 (基于 `getRouteLeaderProfile`)" shadow="always" class="mt-3">
          <el-descriptions :column="3" border>
            <el-descriptions-item label="工号">{{ profile.driverId || '-' }}</el-descriptions-item>
            <el-descriptions-item label="姓名">{{ profile.name || '-' }}</el-descriptions-item>
            <el-descriptions-item label="电话">{{ profile.phone || '-' }}</el-descriptions-item>
            <el-descriptions-item label="性别">
              {{ profile.gender === 'M' ? '男' : (profile.gender === 'F' ? '女' : '-') }}
            </el-descriptions-item>
            <el-descriptions-item label="入职时间">{{ profile.hireDate || '-' }}</el-descriptions-item>
            <el-descriptions-item label="我的违章记录总数">
              <el-tag :type="personalViolationCount > 0 ? 'danger' : 'success'">
                {{ personalViolationCount || 0 }} 次
              </el-tag>
              <el-link type="primary" :icon="Search" @click="goTo('/route-leader/my-violations')" style="margin-left: 10px;">
                查询我的记录
              </el-link>
            </el-descriptions-item>
          </el-descriptions>
        </el-card>
      </el-col>

      <el-col :span="8">
        <el-card header="⚡ 任务与快捷操作" shadow="always" class="quick-tasks-card">
          <p class="task-title">线路管理操作</p>
          <div class="action-grid">
            <el-button 
              type="danger" 
              :icon="EditPen" 
              size="large" 
              @click="goTo('/route-leader/add-violation')"
              :disabled="!profile.routeId" 
            >
              录入违章信息
            </el-button>
            <el-button 
              type="warning" 
              :icon="MessageBox" 
              size="large" 
              @click="goTo('/route-leader/update-violation-status')"
              :disabled="!profile.routeId" 
            >
              处理待办违章
            </el-button>
          </div>
          
          <el-divider content-position="left">个人操作</el-divider>
           <div class="action-grid">
            <el-button type="info" :icon="Edit" @click="goTo('/route-leader/profile')">
              查看我的档案
            </el-button>
            <el-button type="info" :icon="Setting" @click="goTo('/route-leader/update-password')">
              修改个人密码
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
  MapLocation, Warning, Search, EditPen, MessageBox, Edit, Setting
} from '@element-plus/icons-vue'
// 导入 API 和官方 Types
import { basicApi } from '@/api/basic'
import { violationApi } from '@/api/violation'
import type { DriverDetail, RouteStation } from '@/types/basic' 
import type { DriverAllViolations, DriverAllViolationsList } from '@/types/violation' 

const router = useRouter()
const loading = ref(true)

// 1. 个人档案信息 - 使用 Partial<DriverDetail> 并移除默认的性别赋值
const profile = ref<Partial<DriverDetail>>({
  driverId: '',
  name: '',
  gender: undefined, // 避免设置默认值，等待后端数据
  phone: '',
  hireDate: '',
  routeId: '',
  routeName: '',
  routeNumber: '',
  teamName: '',
})

// 2. 线路站点信息 
const routeStationInfo = ref({
  operateTime: '',
  stationCount: 0
})

// 3. 个人违章统计
const personalViolationCount = ref(0) 

// 4. 线路违章原始数据 
const routeViolationRaw = ref<DriverAllViolationsList>([])

// --- Computed Statistics (保持与原逻辑一致，但更安全地处理数据) ---
const routeViolationStats = computed(() => {
    let totalCount = 0
    let pendingCount = 0
    let processedCount = 0
    
    routeViolationRaw.value.forEach(driverViolations => {
        // 确保 violations 字段存在且是数组
        if (driverViolations.violations && Array.isArray(driverViolations.violations)) { 
            driverViolations.violations.forEach(record => {
                // 确保 record 和 status 存在
                if (record && record.status) {
                    totalCount++
                    const status = record.status.toLowerCase()
                    if (status === 'pending') { 
                        pendingCount++
                    } else if (status === 'processed') {
                        processedCount++
                    }
                }
            })
        }
    })

    return { totalCount, pendingCount, processedCount }
})

const goTo = (path: string) => {
  router.push(path)
}

const fetchData = async () => {
  loading.value = true
  
  // *** 关键修改：使用 Promise.allSettled 避免一个 API 失败导致页面崩溃 ***
  const [profileResult, personalViolationResult, routeViolationResult] = await Promise.allSettled([
    basicApi.getRouteLeaderProfile(),
    violationApi.getMyViolations(),
    violationApi.getMyRouteViolations()
  ])
  
  try {
    // 1. 处理路队长档案信息 (Profile) - 核心数据，必须成功
    if (profileResult.status === 'fulfilled' && profileResult.value.code === 200 && profileResult.value.data) {
      profile.value = profileResult.value.data as DriverDetail
      
      // 2. 获取线路站点信息 (RouteInfo) - 依赖 profile.routeId
      if (profile.value.routeId) {
          const routeRes = await basicApi.getRouteStations(profile.value.routeId) 
          if (routeRes.code === 200 && routeRes.data) {
              routeStationInfo.value.operateTime = routeRes.data.operateTime || ''
              routeStationInfo.value.stationCount = routeRes.data.stations?.length || 0 
          } else {
             // 线路信息获取失败，仅警告，不中断
             console.warn('线路站点信息获取失败:', routeRes.message || 'API返回空数据')
          }
      } else {
        // 没有 routeId，警告并跳过
        console.warn('路队长 profile 中 routeId 缺失，跳过线路站点查询。')
      }
    } else {
      // 核心数据 (Profile) 加载失败，弹出警告并退出，防止后续依赖它的操作崩溃
      const errorMsg = profileResult.status === 'rejected' ? 
                       `网络错误：${(profileResult.reason as Error).message}` : 
                       `API错误：${profileResult.value.message || '未能获取档案信息'}`
      
      console.error('路队长档案信息加载失败，无法初始化仪表盘:', errorMsg)
      // 使用 return 阻止继续执行
      ElMessage.error(`核心档案信息加载失败，请联系管理员。`)
      return
    }

    // 3. 处理个人违章统计
    if (personalViolationResult.status === 'fulfilled' && personalViolationResult.value.code === 200 && personalViolationResult.value.data) {
        personalViolationCount.value = personalViolationResult.value.data.totalViolations || 0 
    } else {
        // 次要数据失败，仅警告
        console.warn('个人违章统计获取失败，使用默认值 0。')
    }
    
    // 4. 处理本线路违章记录
    if (routeViolationResult.status === 'fulfilled' && routeViolationResult.value.code === 200 && routeViolationResult.value.data) {
        // 确保赋值是一个数组
        routeViolationRaw.value = routeViolationResult.value.data || []
    } else {
        // 次要数据失败，仅警告
        console.warn('本线路违章记录获取失败，使用空列表。')
    }

  } catch (error) {
    // 捕获任何未预期的同步或 Promise 错误（例如，在 await basicApi.getRouteStations 内部发生的错误）
    ElMessage.error('仪表盘数据加载过程中出现意外错误')
    console.error('Dashboard Fetch Unexpected Error:', error)
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  fetchData()
})
</script>

<style scoped>
/* 样式保持不变 */
.dashboard-container { padding: 20px; }
.info-card { 
    margin-bottom: 20px; 
    border-left: 5px solid #909399;
    background-color: #f4f4f5; 
} 
.route-header {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 10px;
}
.route-header h3 { 
    margin: 0; 
    font-size: 18px;
}
.route-header .el-text {
    font-size: 18px;
}
.content-area { margin-bottom: 20px; }

.violation-row {
    margin-bottom: 15px;
}
.quick-tasks-card {
    height: 100%; 
}

.action-grid {
    display: grid;
    grid-template-columns: repeat(2, 1fr);
    gap: 15px;
    margin-top: 10px;
}
.action-grid .el-button {
    height: 50px;
    font-size: 14px;
}
.mt-3 { margin-top: 15px; }
</style>