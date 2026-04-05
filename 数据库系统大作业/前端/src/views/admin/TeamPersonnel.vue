<template>
  <div class="page-container">
    <!-- 1. 顶部查询卡片 -->
    <el-card class="query-card" shadow="hover">
      <div class="query-wrapper">
        <div class="query-input">
          <el-input
            v-model="searchTeamId"
            placeholder="请输入车队 ID (例如: TM001)"
            size="large"
            clearable
            @keyup.enter="handleSearch"
          >
            <template #prefix>
              <el-icon><Search /></el-icon>
            </template>
          </el-input>
        </div>
        <el-button type="primary" size="large" :loading="loading" @click="handleSearch">
          查询人员
        </el-button>
      </div>
    </el-card>

    <!-- 2. 内容展示区域 (查询有结果时显示) -->
    <transition name="el-fade-in-linear">
      <div v-if="teamData" class="result-section">
        
        <!-- 2.1 车队概览统计 -->
        <el-row :gutter="20" class="stats-row">
          <el-col :span="6">
            <el-card shadow="hover" class="stat-card highlight">
              <template #header>
                <span class="stat-title">车队名称</span>
              </template>
              <div class="stat-value big-text">{{ teamData.teamName }}</div>
              <div class="stat-sub">ID: {{ teamData.teamId }}</div>
            </el-card>
          </el-col>
          <el-col :span="6">
            <el-card shadow="hover" class="stat-card">
               <el-statistic title="总人数" :value="stats.total" />
               <div class="stat-icon-bg"><el-icon><User /></el-icon></div>
            </el-card>
          </el-col>
          <el-col :span="6">
            <el-card shadow="hover" class="stat-card">
               <el-statistic title="司机人数" :value="stats.drivers" />
               <el-progress :percentage="stats.driverPercent" :stroke-width="6" :show-text="false" color="#409EFF" class="mt-2"/>
            </el-card>
          </el-col>
          <el-col :span="6">
            <el-card shadow="hover" class="stat-card">
               <el-statistic title="管理人员 (队长/路队长)" :value="stats.managers" />
               <el-progress :percentage="stats.managerPercent" :stroke-width="6" :show-text="false" color="#E6A23C" class="mt-2"/>
            </el-card>
          </el-col>
        </el-row>

        <!-- 2.2 人员列表表格 -->
        <el-card shadow="never" class="table-card">
          <template #header>
            <div class="table-header">
              <span>人员详细名单</span>
              <el-input v-model="filterText" placeholder="在结果中筛选姓名..." size="small" style="width: 200px" prefix-icon="Filter" />
            </div>
          </template>

          <el-table :data="filteredPersonnel" stripe style="width: 100%" v-loading="loading">
            <el-table-column prop="userId" label="工号 (ID)" width="150" sortable>
              <template #default="{ row }">
                <el-tag type="info" effect="plain">{{ row.userId }}</el-tag>
              </template>
            </el-table-column>

            <el-table-column prop="name" label="姓名" width="180">
               <template #default="{ row }">
                 <span class="name-text">{{ row.name }}</span>
               </template>
            </el-table-column>

            <el-table-column prop="role" label="职位角色" width="180" sortable>
              <template #default="{ row }">
                <el-tag :type="getRoleTagType(row.role)" effect="dark" class="role-tag">
                  <el-icon v-if="row.role === 'CAPTAIN'" class="mr-1"><Avatar /></el-icon>
                  <el-icon v-else-if="row.role === 'ROUTE_LEADER'" class="mr-1"><Medal /></el-icon>
                  <el-icon v-else class="mr-1"><UserFilled /></el-icon>
                  {{ getRoleName(row.role) }}
                </el-tag>
              </template>
            </el-table-column>

            <el-table-column prop="phone" label="联系电话">
              <template #default="{ row }">
                 <div class="phone-cell">
                   <el-icon><Iphone /></el-icon>
                   {{ row.phone || '暂无记录' }}
                 </div>
              </template>
            </el-table-column>
          </el-table>
        </el-card>

      </div>
    </transition>

    <!-- 初始状态或无数据提示 -->
    <el-empty v-if="!teamData && !loading" description="请输入车队 ID 开始查询" :image-size="120" />
  </div>
</template>

<script setup lang="ts">
import { ref, computed } from 'vue'
import { ElMessage } from 'element-plus'
import { Search, User, Avatar, Medal, UserFilled, Iphone, Filter } from '@element-plus/icons-vue'
import { basicApi } from '@/api/basic'
import type { TeamPersonnel, PersonSimple } from '@/types/basic'

// 1. 状态定义
const searchTeamId = ref('')
const loading = ref(false)
const teamData = ref<TeamPersonnel | null>(null)
const filterText = ref('') // 本地筛选文本

// 2. 统计计算属性 (自动计算)
const stats = computed(() => {
  if (!teamData.value || !teamData.value.personnel) {
    return { total: 0, drivers: 0, managers: 0, driverPercent: 0, managerPercent: 0 }
  }
  
  const total = teamData.value.personnel.length
  const drivers = teamData.value.personnel.filter(p => p.role === 'DRIVER').length
  const managers = total - drivers
  
  return {
    total,
    drivers,
    managers,
    driverPercent: total > 0 ? (drivers / total) * 100 : 0,
    managerPercent: total > 0 ? (managers / total) * 100 : 0
  }
})

// 3. 本地过滤 (在已查询结果中搜索)
const filteredPersonnel = computed(() => {
  if (!teamData.value) return []
  if (!filterText.value) return teamData.value.personnel
  
  const keyword = filterText.value.toLowerCase()
  return teamData.value.personnel.filter((p: PersonSimple) => 
    p.name.toLowerCase().includes(keyword) || 
    p.userId.toLowerCase().includes(keyword)
  )
})

// 4. 核心查询逻辑
const handleSearch = async () => {
  if (!searchTeamId.value.trim()) {
    ElMessage.warning('请输入车队 ID')
    return
  }

  loading.value = true
  teamData.value = null // 清空旧数据
  
  try {
    const response = await basicApi.getTeamPersonnel(searchTeamId.value.trim())
    
    if (response.code === 200 && response.data) {
      teamData.value = response.data
      ElMessage.success(`查询成功：找到 ${response.data.personnel.length} 名成员`)
    } else {
        // 如果后端返回 null 数据但 code 是 200 (视后端实现而定)，或者查询不到
        ElMessage.info('未找到该车队信息，请检查 ID 是否正确。')
    }
  } catch (error) {
    console.error('查询失败:', error)
    // 错误已由 request.ts 统一提示，这里不需要额外处理
  } finally {
    loading.value = false
  }
}

// 5. 辅助函数：角色标签样式
const getRoleTagType = (role: string) => {
  switch (role) {
    case 'CAPTAIN': return 'danger' // 红色
    case 'ROUTE_LEADER': return 'warning' // 橙色
    case 'DRIVER': return '' // 默认蓝色
    default: return 'info'
  }
}

const getRoleName = (role: string) => {
   switch (role) {
    case 'CAPTAIN': return '车队长'
    case 'ROUTE_LEADER': return '路队长'
    case 'DRIVER': return '司机'
    default: return role
  }
}
</script>

<style scoped>
.page-container {
  padding: 20px;
  max-width: 1200px; /* 限制最大宽度，大屏更舒适 */
  margin: 0 auto;
}

/* 1. 查询区样式 */
.query-card {
  margin-bottom: 24px;
  border-radius: 8px;
}
.query-wrapper {
  display: flex;
  gap: 16px;
  align-items: center;
}
.query-input {
  flex: 1;
  max-width: 400px;
}

/* 2. 统计区样式 */
.result-section {
  animation: fadeIn 0.5s ease-in-out;
}
.stats-row {
  margin-bottom: 24px;
}
.stat-card {
  height: 140px; /* 统一高度 */
  border-radius: 8px;
  position: relative;
  display: flex;
  flex-direction: column;
  justify-content: center;
  overflow: hidden;
}
.stat-card.highlight {
  background: linear-gradient(135deg, #ecf5ff 0%, #ffffff 100%);
  border: 1px solid #d9ecff;
}
.stat-value.big-text {
  font-size: 24px;
  font-weight: bold;
  color: #303133;
  margin-top: 10px;
}
.stat-sub {
  font-size: 13px;
  color: #909399;
  margin-top: 8px;
}
.stat-icon-bg {
  position: absolute;
  right: -10px;
  bottom: -10px;
  font-size: 80px;
  color: rgba(0, 0, 0, 0.05); /* 背景水印图标 */
  transform: rotate(-15deg);
}
.mt-2 { margin-top: 12px; }

/* 3. 表格区样式 */
.table-card {
  border-radius: 8px;
}
.table-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.name-text {
  font-weight: 500;
}
.role-tag {
  display: inline-flex;
  align-items: center;
  padding: 0 8px;
}
.mr-1 { margin-right: 4px; }
.phone-cell {
  display: flex;
  align-items: center;
  gap: 6px;
  color: #606266;
}

@keyframes fadeIn {
  from { opacity: 0; transform: translateY(10px); }
  to { opacity: 1; transform: translateY(0); }
}
</style>