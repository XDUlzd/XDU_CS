<template>
  <div class="page-container">
    <el-card class="query-card" shadow="hover" v-loading="initialLoading">
      <div class="query-wrapper">
        <div class="input-group">
          <el-input
            v-model="query.teamId"
            placeholder="请输入车队 ID (例如: TM001)"
            prefix-icon="OfficeBuilding"
            clearable
            style="width: 240px"
            :disabled="true"
          >
            <template #prepend>车队 ID (自动获取)</template>
          </el-input>
          <el-date-picker
            v-model="dateRange"
            type="datetimerange"
            range-separator="至"
            start-placeholder="开始时间"
            end-placeholder="结束时间"
            format="YYYY-MM-DD HH:mm:ss"
            value-format="YYYY-MM-DD HH:mm:ss"
            style="width: 380px"
          />
        </div>
        <el-button type="primary" :loading="loading || initialLoading" @click="handleSearch" :disabled="!query.teamId">
          <el-icon class="mr-1"><DataAnalysis /></el-icon> 生成统计
        </el-button>
      </div>
    </el-card>

    <transition name="el-zoom-in-top">
      <div v-if="statsData" class="stats-content">
        
        <el-row :gutter="20" class="mb-4">
          <el-col :span="8">
            <el-card shadow="never" class="kpi-card info-bg">
              <div class="kpi-title">车队名称</div>
              <div class="kpi-value text-primary">{{ statsData.teamName }}</div>
              <div class="kpi-sub">ID: {{ statsData.teamId }}</div>
              <el-icon class="kpi-icon"><Flag /></el-icon>
            </el-card>
          </el-col>
          <el-col :span="8">
            <el-card shadow="never" class="kpi-card warning-bg">
              <div class="kpi-title">总违章次数</div>
              <div class="kpi-value text-warning">{{ statsData.totalViolations }} <span class="unit">次</span></div>
              <div class="kpi-sub">统计周期内累计</div>
              <el-icon class="kpi-icon"><Warning /></el-icon>
            </el-card>
          </el-col>
          <el-col :span="8">
            <el-card shadow="never" class="kpi-card danger-bg">
              <div class="kpi-title">总扣分值</div>
              <div class="kpi-value text-danger">-{{ statsData.totalPenaltyPoints }} <span class="unit">分</span></div>
              <div class="kpi-sub">安全绩效影响</div>
              <el-icon class="kpi-icon"><CircleCloseFilled /></el-icon>
            </el-card>
          </el-col>
        </el-row>

        <el-card shadow="hover" class="chart-card">
          <template #header>
            <div class="card-header">
              <span>违章类型分布分析</span>
              <el-tag size="small">Top Issues</el-tag>
            </div>
          </template>
          
          <div class="chart-container">
            <div v-if="hasViolationData" class="bars-wrapper">
              <div 
                v-for="(count, type) in statsData.violationTypeStats" 
                :key="type" 
                class="bar-item"
              >
                <div class="bar-label">
                  <span class="type-name">{{ type }}</span>
                  <span class="type-count">{{ count }} 次</span>
                </div>
                <div class="progress-bg">
                  <div 
                    class="progress-fill" 
                    :style="{ width: calculatePercentage(count) + '%', backgroundColor: getBarColor(count) }"
                  >
                    <span class="progress-tooltip" v-if="calculatePercentage(count) > 10">{{ calculatePercentage(count) }}%</span>
                  </div>
                </div>
              </div>
            </div>
            
            <el-empty v-else description="该时间段内无违章记录，表现优秀！" :image-size="100">
              <template #image>
                <el-icon :size="60" color="#67C23A"><Trophy /></el-icon>
              </template>
            </el-empty>
          </div>
        </el-card>

      </div>
    </transition>

    <el-empty v-if="!statsData && !loading && !initialLoading" description="请选择时间范围进行车队统计分析" :image-size="120" />
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { 
  OfficeBuilding, DataAnalysis, Flag, Warning, CircleCloseFilled, Trophy 
} from '@element-plus/icons-vue'
import { statisticsApi } from '@/api/statistics' // [cite: 20]
import { basicApi } from '@/api/basic' // 导入获取队长信息的 API [cite: 18]
import type { TeamViolationStats } from '@/types/statistics' // [cite: 46]

// 1. 状态定义
const loading = ref(false) // 搜索 Loading
const initialLoading = ref(true) // 初始化加载 Loading
const query = ref({ teamId: '' })
const dateRange = ref<[string, string] | null>(null) // 存储开始和结束时间
const statsData = ref<TeamViolationStats | null>(null)

// 2. 计算属性
const hasViolationData = computed(() => {
  return statsData.value && 
           statsData.value.violationTypeStats && 
           Object.keys(statsData.value.violationTypeStats).length > 0
})

// 计算最大值用于条形图比例
const maxViolationCount = computed(() => {
  if (!hasViolationData.value) return 1
  const counts = Object.values(statsData.value!.violationTypeStats)
  return Math.max(...counts)
})

// 3. 辅助函数
const calculatePercentage = (count: number) => {
  if (maxViolationCount.value === 0) return 0
  return Math.round((count / maxViolationCount.value) * 100)
}

const getBarColor = (count: number) => {
  const ratio = count / maxViolationCount.value
  if (ratio > 0.8) return '#F56C6C' // 高频违章 - 红色
  if (ratio > 0.4) return '#E6A23C' // 中频 - 橙色
  return '#409EFF' // 低频 - 蓝色
}

// 4. 核心业务：获取统计数据
const handleSearch = async () => {
  if (!query.value.teamId) {
    ElMessage.warning('车队 ID 未自动加载，请刷新页面')
    return
  }
  if (!dateRange.value) {
    ElMessage.warning('请选择统计时间范围')
    return
  }

  loading.value = true
  statsData.value = null

  try {
    const [startTime, endTime] = dateRange.value
    // 调用 statisticsApi.getTeamViolationStats [cite: 20]
    const response = await statisticsApi.getTeamViolationStats(
      query.value.teamId,
      startTime,
      endTime
    )

    if (response.code === 200 && response.data) {
      statsData.value = response.data
      ElMessage.success(`统计完成：${response.data.teamName}`)
    } else {
        ElMessage.error(`统计失败: ${response.message}`)
    }
  } catch (error) {
    console.error('获取统计失败:', error)
    ElMessage.error('获取统计数据时发生错误')
  } finally {
    loading.value = false
  }
}

// 5. 初始化：自动获取 Team ID
const initTeamId = async () => {
    initialLoading.value = true
    try {
        const profileRes = await basicApi.getCaptainProfile() // [cite: 18]
        if (profileRes.code === 200 && profileRes.data) {
            query.value.teamId = profileRes.data.teamId
            ElMessage.success(`自动加载车队 ID: ${profileRes.data.teamId}`)
        } else {
            ElMessage.error('自动获取车队 ID 失败，请刷新或检查权限。')
        }
    } catch (error) {
        console.error('自动获取 Team ID 失败:', error)
        ElMessage.error('初始化失败，无法获取队长档案。')
    } finally {
        initialLoading.value = false
    }
}


onMounted(() => {
    initTeamId()
})
</script>

<style scoped>
.page-container { padding: 20px; max-width: 1200px; margin: 0 auto; }

/* 1. 查询区 */
.query-card { margin-bottom: 24px; border-radius: 8px; }
.query-wrapper { display: flex; gap: 16px; align-items: center; flex-wrap: wrap; }
.input-group { display: flex; gap: 12px; align-items: center; }
.mr-1 { margin-right: 6px; }

/* 2. KPI 卡片 */
.kpi-card {
  height: 140px;
  border-radius: 8px;
  position: relative;
  overflow: hidden;
  display: flex;
  flex-direction: column;
  justify-content: center;
  padding-left: 20px;
}
/* ... (保留原有的样式) ... */
.info-bg { background: linear-gradient(135deg, #f0f9eb 0%, #ffffff 100%); border: 1px solid #e1f3d8; }
.warning-bg { background: linear-gradient(135deg, #fdf6ec 0%, #ffffff 100%); border: 1px solid #faecd8; }
.danger-bg { background: linear-gradient(135deg, #fef0f0 0%, #ffffff 100%); border: 1px solid #fde2e2; }

.kpi-title { font-size: 14px; color: #606266; margin-bottom: 8px; }
.kpi-value { font-size: 32px; font-weight: bold; line-height: 1.2; }
.kpi-sub { font-size: 12px; color: #909399; margin-top: 8px; }
.unit { font-size: 14px; font-weight: normal; }

.text-primary { color: #67C23A; }
.text-warning { color: #E6A23C; }
.text-danger { color: #F56C6C; }

.kpi-icon {
  position: absolute;
  right: 16px;
  bottom: 16px;
  font-size: 48px;
  opacity: 0.15;
}

/* 3. 图表区 */
.chart-card { border-radius: 8px; min-height: 300px; }
.card-header { display: flex; justify-content: space-between; align-items: center; font-weight: bold; }

.chart-container { padding: 20px 0; }
.bars-wrapper { display: flex; flex-direction: column; gap: 20px; }

.bar-item { width: 100%; }
.bar-label { display: flex; justify-content: space-between; margin-bottom: 6px; font-size: 14px; color: #303133; }
.type-count { font-weight: bold; color: #606266; }

.progress-bg {
  height: 24px;
  background-color: #ebeef5;
  border-radius: 12px;
  overflow: hidden;
}
.progress-fill {
  height: 100%;
  border-radius: 12px;
  transition: width 1s ease-out;
  display: flex;
  align-items: center;
  justify-content: flex-end;
  padding-right: 8px;
}
.progress-tooltip {
  color: white;
  font-size: 12px;
  font-weight: bold;
}

.mb-4 { margin-bottom: 24px; }
</style>