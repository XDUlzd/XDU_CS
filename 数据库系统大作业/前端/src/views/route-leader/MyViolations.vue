<template>
  <div class="page-container">
    <el-card class="query-card" shadow="hover">
      <div class="toolbar-wrapper">
        <div class="left-panel">
          <el-icon><WarningFilled /></el-icon>
          <span class="info-text">我的个人违章记录总览</span>
          
          <el-button type="primary" :loading="loading" @click="fetchData">
            <el-icon class="mr-1"><Refresh /></el-icon> 刷新记录
          </el-button>
          
          <el-tag type="warning" effect="dark" class="count-tag" v-if="totalRecords > 0">
            总记录数: {{ totalRecords }} 条
          </el-tag>
          <el-tag type="danger" effect="dark" class="count-tag" v-if="totalPenaltyPoints > 0">
            累计扣分: {{ totalPenaltyPoints }} 分
          </el-tag>
          <el-tag type="info" effect="plain" class="count-tag" v-else>
            暂无违章记录
          </el-tag>
        </div>
        
        <div class="right-panel">
          <el-input
            v-model="searchText"
            placeholder="搜索编号/类型/站点/描述..."
            prefix-icon="Search"
            clearable
            style="width: 300px"
          />
        </div>
      </div>
    </el-card>

    <el-card shadow="never" class="table-card">
      <el-table 
        :data="filteredViolations" 
        v-loading="loading" 
        stripe 
        style="width: 100%"
        empty-text="恭喜您，暂无个人违章记录"
      >
        <el-table-column prop="violationNumber" label="违章编号" width="160" fixed sortable>
          <template #default="{ row }">
            <el-tag type="info" effect="plain" size="small">{{ row.violationNumber }}</el-tag>
          </template>
        </el-table-column>

        <el-table-column prop="typeName" label="违章类型" width="140">
          <template #default="{ row }">
            <el-tag type="danger" effect="light">{{ row.typeName }}</el-tag>
          </template>
        </el-table-column>

        <el-table-column prop="violationTime" label="违章时间" width="180" sortable>
          <template #default="{ row }">
            <div class="time-cell">
              <el-icon><Clock /></el-icon>
              <span>{{ row.violationTime }}</span>
            </div>
          </template>
        </el-table-column>

        <el-table-column prop="penaltyPoints" label="扣分" width="80" align="center">
          <template #default="{ row }">
            <span class="score-text">-{{ row.penaltyPoints }}</span>
          </template>
        </el-table-column>

        <el-table-column prop="status" label="处理状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="getStatusTagType(row.status)" effect="plain">
              {{ formatStatus(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        
        <el-table-column prop="stationName" label="站点" width="120" show-overflow-tooltip />
        <el-table-column prop="description" label="描述" min-width="150" show-overflow-tooltip />
        
      </el-table>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Refresh, Search, Clock, WarningFilled } from '@element-plus/icons-vue'
import { violationApi } from '@/api/violation'
import type { 
  DriverAllViolations, // 司机的个人违章总览对象 (包含总分数和记录数组)
  // DriverAllViolationsList, // 路队长查询线路时用的类型，已移除
  DriverViolationRecord // 违章记录详情类型
} from '@/types/violation'

// 1. 状态定义
const loading = ref(false)
// 原始数据：直接存储扁平化的违章记录数组
const rawViolations = ref<DriverViolationRecord[]>([]) 
const totalPenaltyPoints = ref(0) // 用于显示累计扣分
const searchText = ref('') // 搜索文本

// 2. 计算属性：本地搜索过滤
const filteredViolations = computed(() => {
  if (!searchText.value) return rawViolations.value
  
  const keyword = searchText.value.toLowerCase().trim()
  return rawViolations.value.filter(item => {
    // 搜索逻辑：匹配违章编号、违章类型名称、站点名称或描述
    return (
      item.violationNumber.toLowerCase().includes(keyword) ||
      item.typeName.toLowerCase().includes(keyword) ||
      item.stationName?.toLowerCase().includes(keyword) ||
      item.description?.toLowerCase().includes(keyword)
    )
  })
})

const totalRecords = computed(() => rawViolations.value.length) // 记录总数

// 3. 状态格式化辅助函数
const getStatusTagType = (status: string) => {
  if (status === 'pending') return 'warning'
  if (status === 'processed') return 'success'
  if (status === 'cancelled') return 'info'
  return ''
}

const formatStatus = (status: string) => {
  if (status === 'pending') return '待处理'
  if (status === 'processed') return '已处理'
  if (status === 'cancelled') return '已撤销'
  return status
}

// 4. 获取数据 (查询自己的违章记录)
const fetchData = async () => {
  loading.value = true
  try {
    // 关键修正：调用正确的 API 接口 myViolations
    const response = await violationApi.getMyViolations()
    if (response.code === 200 && response.data) {
      // 关键修正：数据结构是 DriverAllViolations，直接提取 violations 数组和统计数据
      const driverData: DriverAllViolations = response.data
      rawViolations.value = driverData.violations || []
      totalPenaltyPoints.value = driverData.totalPenaltyPoints || 0
      
    } else {
      rawViolations.value = []
      totalPenaltyPoints.value = 0
      ElMessage.warning(response.message || '获取个人违章记录失败')
    }
    
    ElMessage.success(`成功获取 ${rawViolations.value.length} 条个人违章记录`)
  } catch (error) {
    console.error('获取个人违章记录失败:', error)
    ElMessage.error('加载个人违章数据时发生错误')
  } finally {
    loading.value = false
  }
}

// 5. 初始化
onMounted(() => {
  fetchData()
})
</script>

<style scoped>
.page-container { padding: 20px; max-width: 1400px; margin: 0 auto; }

/* 1. 工具栏样式 */
.query-card { margin-bottom: 20px; border-radius: 8px; }
.toolbar-wrapper {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.left-panel { display: flex; align-items: center; gap: 16px; }
.count-tag { font-size: 14px; height: 32px; line-height: 30px; }
.mr-1 { margin-right: 6px; }

/* 2. 表格样式 */
.table-card { border-radius: 8px; }
.time-cell {
  display: flex;
  align-items: center;
  gap: 6px;
  color: #606266;
}
.score-text {
  font-weight: bold;
  color: #F56C6C; /* 扣分用红色 */
  font-size: 15px;
}
.info-text { margin-right: 10px; font-weight: bold; color: #409EFF; } 
</style>