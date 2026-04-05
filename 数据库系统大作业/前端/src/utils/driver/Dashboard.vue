<template>
  <div class="dashboard">
    <h2>司机工作台</h2>

    <el-row :gutter="20">
      <el-col :span="8">
        <el-card>
          <template #header>
            <div class="card-header">
              <el-icon><Calendar /></el-icon>
              <span>本月出勤</span>
            </div>
          </template>
          <div class="card-content">
            <h3>{{ attendance.days || '--' }}</h3>
            <p>出勤天数</p>
          </div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card>
          <template #header>
            <div class="card-header">
              <el-icon><Warning /></el-icon>
              <span>本月违章</span>
            </div>
          </template>
          <div class="card-content">
            <h3 :class="violationStats.count > 0 ? 'warning' : 'success'">
              {{ violationStats.count || 0 }}
            </h3>
            <p>违章次数</p>
          </div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card>
          <template #header>
            <div class="card-header">
              <el-icon><Medal /></el-icon>
              <span>安全评分</span>
            </div>
          </template>
          <div class="card-content">
            <h3>{{ safetyScore || '--' }}</h3>
            <p>个人安全评分</p>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top: 20px;">
      <el-col :span="16">
        <el-card>
          <template #header>
            <span>我的违章记录</span>
            <el-button type="primary" text @click="$router.push('/driver/violations')">查看全部</el-button>
          </template>
          <el-table :data="myViolations" style="width: 100%">
            <el-table-column prop="violationTime" label="时间" width="150" />
            <el-table-column prop="typeName" label="违章类型" width="130" />
            <el-table-column prop="penaltyPoints" label="扣分" width="80" align="center" />
            <el-table-column prop="stationName" label="地点" width="130" />
            <el-table-column prop="status" label="状态" width="100">
              <template #default="scope">
                <el-tag :type="getStatusType(scope.row.status)" size="small">
                  {{ getStatusText(scope.row.status) }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="description" label="描述" />
          </el-table>
          <div v-if="myViolations.length === 0" class="empty-data">
            <el-empty description="暂无违章记录，继续保持安全驾驶！" />
          </div>
        </el-card>
      </el-col>

      <el-col :span="8">
        <el-card>
          <template #header>
            <span>个人信息</span>
          </template>
          <div class="profile-info">
            <div class="avatar-section">
              <el-avatar :size="60" style="margin-bottom: 10px;">
                {{ driverProfile.name?.charAt(0) }}
              </el-avatar>
              <h3>{{ driverProfile.name || '--' }}</h3>
              <p>工号：{{ driverProfile.driverId || '--' }}</p>
            </div>

            <el-divider />

            <div class="detail-info">
              <p><el-icon><User /></el-icon><strong>性别：</strong>{{ getGenderText(driverProfile.gender) }}</p>
              <p><el-icon><Phone /></el-icon><strong>电话：</strong>{{ driverProfile.phone || '--' }}</p>
              <p><el-icon><Calendar /></el-icon><strong>入职日期：</strong>{{ driverProfile.hireDate || '--' }}</p>
              <p><el-icon><MapLocation /></el-icon><strong>所属线路：</strong>{{ driverProfile.routeName || '--' }}</p>
              <p><el-icon><OfficeBuilding /></el-icon><strong>所属车队：</strong>{{ driverProfile.teamName || '--' }}</p>
              <p v-if="driverProfile.isRouteLeader" class="role-tag">
                <el-tag type="success" size="small">路队长</el-tag>
              </p>
            </div>
          </div>
        </el-card>

        <el-card style="margin-top: 20px;">
          <template #header>
            <span>安全驾驶提示</span>
          </template>
          <div class="safety-tips">
            <p>🚦 遵守交通信号灯</p>
            <p>🚶 礼让斑马线行人</p>
            <p>🛑 按规定车道行驶</p>
            <p>📱 驾驶时不使用手机</p>
            <p>⏱️ 保持安全车距</p>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useAuthStore } from '@/stores/auth'
import { basicApi } from '@/api/basic'
import { violationApi } from '@/api/violation'
// ⚠️ 假设您已修复了 @/types 的路径问题
import type { DriverDetail } from '@/types/basic' 
import type { DriverViolationRecord } from '@/types/violation'

// ⚠️ 警告 (6133): authStore 已声明但未读取其值。如果您在组件内部不使用它，可以删除此行。
const authStore = useAuthStore() 

// 数据定义
const attendance = ref({
  days: 0,
  hours: 0
})

const violationStats = ref({
  count: 0,
  points: 0
})

const safetyScore = ref('--')
const myViolations = ref<DriverViolationRecord[]>([])

// 🌟 修复 2345 错误: 使用类型断言 {} as DriverDetail 来解决初始值 {} 缺乏必需属性的问题。
// 如果您想更严谨，请在 DriverDetail 接口中将所有属性设为可选 (?:)
const driverProfile = ref<DriverDetail>({} as DriverDetail)

// 状态类型映射
const getStatusType = (status: string) => {
  const statusMap: Record<string, string> = {
    'pending': 'warning',
    'processed': 'success',
    'cancelled': 'info'
  }
  return statusMap[status] || 'info'
}

const getStatusText = (status: string) => {
  const textMap: Record<string, string> = {
    'pending': '待处理',
    'processed': '已处理',
    'cancelled': '已取消'
  }
  return textMap[status] || status
}

// ⚠️ 警告 (6133): getGenderText 接收的 gender 类型可能是 string | undefined，但您的实现只处理 string
const getGenderText = (gender: string | undefined) => {
  return gender === 'M' ? '男' : gender === 'F' ? '女' : '--'
}

// 模拟数据加载
onMounted(async () => {
  try {
    // 获取司机档案信息
    const profileRes = await basicApi.getDriverProfile()
    if (profileRes.code === 200) {
      driverProfile.value = profileRes.data
    }

    // 获取个人违章记录
    const violationsRes = await violationApi.getMyViolations()
    if (violationsRes.code === 200) {
      myViolations.value = violationsRes.data.violations.slice(0, 5) // 只显示最近5条
      violationStats.value.count = violationsRes.data.totalViolations
      violationStats.value.points = violationsRes.data.totalPenaltyPoints
    }

    // 模拟出勤数据
    attendance.value.days = 22
    attendance.value.hours = 176

    // 模拟安全评分
    safetyScore.value = '95.8'

  } catch (error) {
    console.error('加载数据失败:', error)
  }
})
</script>

<style scoped>
.dashboard {
  padding: 20px;
}

.card-header {
  display: flex;
  align-items: center;
  gap: 8px;
}

/* ... (其余样式保持不变) ... */

.card-content {
  text-align: center;
}

.card-content h3 {
  margin: 0 0 10px 0;
  font-size: 24px;
  color: #67c23a;
}

.card-content h3.warning {
  color: #e6a23c;
}

.card-content h3.success {
  color: #67c23a;
}

.card-content p {
  margin: 0;
  color: #909399;
}

.profile-info {
  text-align: center;
}

.avatar-section h3 {
  margin: 10px 0 5px 0;
}

.avatar-section p {
  margin: 0;
  color: #909399;
  font-size: 14px;
}

.detail-info p {
  margin: 8px 0;
  display: flex;
  align-items: center;
  gap: 8px;
}

.role-tag {
  margin-top: 10px;
}

.safety-tips p {
  margin: 8px 0;
  color: #606266;
}

.empty-data {
  padding: 40px 0;
}
</style>