<template>
  <div class="page-container">
    <!-- 1. 顶部控制栏 -->
    <el-card class="query-card" shadow="hover">
      <div class="toolbar-wrapper">
        <div class="left-panel">
          <el-button type="primary" :loading="loading" @click="fetchData">
            <el-icon class="mr-1"><Refresh /></el-icon> 刷新列表
          </el-button>
          <el-tag type="warning" effect="dark" class="count-tag" v-if="totalPending > 0">
            {{ totalPending }} 条待处理
          </el-tag>
        </div>
        
        <div class="right-panel">
          <el-input
            v-model="searchText"
            placeholder="搜索工号或违章编号..."
            prefix-icon="Search"
            clearable
            style="width: 300px"
          />
        </div>
      </div>
    </el-card>

    <!-- 2. 数据表格 -->
    <el-card shadow="never" class="table-card">
      <el-table 
        :data="filteredViolations" 
        v-loading="loading" 
        stripe 
        style="width: 100%"
        empty-text="暂无待处理的违章记录"
      >
        <!-- 违章基本信息列 -->
        <el-table-column prop="violationNumber" label="违章编号" width="160" fixed sortable>
          <template #default="{ row }">
            <el-tag type="info" effect="plain" size="small">{{ row.violationNumber }}</el-tag>
          </template>
        </el-table-column>

        <el-table-column prop="driverName" label="司机姓名" width="120" />
        <el-table-column prop="plateNo" label="车牌号" width="120" />
        <el-table-column prop="routeName" label="线路" width="120" />
        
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

        <el-table-column prop="status" label="当前状态" width="100" align="center">
          <template #default>
            <el-tag type="warning" effect="plain">待处理</el-tag>
          </template>
        </el-table-column>

        <!-- 核心功能：操作列 -->
        <el-table-column label="操作" min-width="220" fixed="right" align="center">
          <template #default="{ row }">
            <div class="action-buttons">
              <!-- 处理按钮 (Popover 二次确认) -->
              <el-popconfirm
                title="确定将此记录标记为【已处理】吗？"
                confirm-button-text="确认处理"
                cancel-button-text="取消"
                confirm-button-type="success"
                @confirm="handleStatusChange(row, 'processed')"
                width="220"
              >
                <template #reference>
                  <el-button type="success" size="small" :loading="row.processing">
                    <el-icon><Check /></el-icon> 确认处理
                  </el-button>
                </template>
              </el-popconfirm>

              <!-- 撤销按钮 (Popover 二次确认) -->
              <el-popconfirm
                title="确定将此记录标记为【已撤销】吗？"
                confirm-button-text="确认撤销"
                cancel-button-text="取消"
                confirm-button-type="danger"
                @confirm="handleStatusChange(row, 'cancelled')"
                width="220"
              >
                <template #reference>
                  <el-button type="danger" size="small" :loading="row.processing" plain>
                    <el-icon><Close /></el-icon> 撤销
                  </el-button>
                </template>
              </el-popconfirm>
            </div>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Refresh, Search, Clock, Check, Close } from '@element-plus/icons-vue'
import { violationApi } from '@/api/violation'
import type { ViolationResponse, UpdateViolationStatusRequest } from '@/types/violation'

// 1. 状态定义
// 扩展前端专用的 loading 状态到接口数据上
interface ViolationWithLoading extends ViolationResponse {
  processing?: boolean;
}

const loading = ref(false)
const rawList = ref<ViolationWithLoading[]>([]) // 原始数据
const searchText = ref('') // 搜索文本

// 2. 计算属性：本地搜索过滤
const filteredViolations = computed(() => {
  if (!searchText.value) return rawList.value
  
  const keyword = searchText.value.toLowerCase().trim()
  return rawList.value.filter(item => {
    // 搜索逻辑：匹配违章编号 或 司机姓名 或 车牌号 (虽然需求只提了工号和编号，但多匹配几个更方便)
    // 注意：后端返回的 ViolationResponse 中没有 driverId 字段，只有 driverName。
    // 如果需要按工号搜，后端 DTO 需要增加 driverId 字段。目前只能按编号或姓名搜。
    return (
      item.violationNumber.toLowerCase().includes(keyword) ||
      item.driverName.toLowerCase().includes(keyword) ||
      item.plateNo.toLowerCase().includes(keyword)
    )
  })
})

const totalPending = computed(() => rawList.value.length)

// 3. 获取数据 (查询待处理)
const fetchData = async () => {
  loading.value = true
  try {
    const response = await violationApi.getPendingDriverViolations()
    if (response.code === 200 && Array.isArray(response.data)) {
      // 为每个项添加前端控制用的 processing 状态
      rawList.value = response.data.map(item => ({ ...item, processing: false }))
    } else {
      rawList.value = []
    }
  } catch (error) {
    console.error('获取待处理列表失败:', error)
  } finally {
    loading.value = false
  }
}

// 4. 核心业务：修改状态
const handleStatusChange = async (row: ViolationWithLoading, newStatus: 'processed' | 'cancelled') => {
  // 开启行内 Loading
  row.processing = true
  
  try {
    const requestData: UpdateViolationStatusRequest = {
      violationNumber: row.violationNumber, // 自动获取当前行的编号
      status: newStatus,                    // 自动填入用户点击的状态
      remark: newStatus === 'processed' ? '管理员后台确认' : '管理员后台撤销' // 可选：自动备注
    }

    const response = await violationApi.updateViolationStatus(requestData)

    if (response.code === 200) {
      const statusText = newStatus === 'processed' ? '已处理' : '已撤销'
      ElMessage.success(`违章记录 ${row.violationNumber} ${statusText}`)
      
      // 成功后，直接从本地列表中移除该条目 (因为它不再是 pending 状态)
      // 这样用户能立刻看到任务少了，体验更好
      rawList.value = rawList.value.filter(item => item.violationNumber !== row.violationNumber)
    }
  } catch (error) {
    console.error('更新状态失败:', error)
  } finally {
    row.processing = false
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
.action-buttons {
  display: flex;
  justify-content: center;
  gap: 12px;
}
</style>