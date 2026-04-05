<template>
  <div class="page-container">
    
    <el-card class="query-card" shadow="hover">
      <template #header>
        <div class="card-header">
          <el-icon><Search /></el-icon>
          <span>线路站点信息查询</span>
        </div>
      </template>
      
      <div class="query-wrapper">
        <div class="query-input">
          <el-input
            v-model="searchRouteId"
            placeholder="请输入线路 ID (例如: RT001)"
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
          查询线路
        </el-button>
      </div>
    </el-card>

    <transition name="el-fade-in-linear">
      <div v-if="routeData" class="result-section mt-4">
        
        <el-card shadow="hover" class="info-card">
          <div class="route-header">
            <div class="route-title-block">
              <h2 class="route-name">{{ routeData.routeName }}</h2>
              <el-tag type="primary" effect="dark" size="large" class="route-no">{{ routeData.routeId }}</el-tag>
            </div>
            <div class="route-meta">
              <div class="meta-item">
                <el-icon><Timer /></el-icon>
                <span title="运营时间">运营: {{ routeData.operateTime }}</span>
              </div>
              <div class="meta-item">
                <el-icon><Place /></el-icon>
                <span title="全程站点数">全程 {{ routeData.stations.length }} 站</span>
              </div>
            </div>
          </div>
        </el-card>

        <el-card shadow="hover" class="station-map-card mt-4">
          <template #header>
            <div class="card-header">
              <el-icon><LocationInformation /></el-icon>
              <span>线路站点流程图</span>
              <el-tag size="small" type="info" style="margin-left: 10px;">←→ 线路顺序示意</el-tag>
            </div>
          </template>
          
          <div class="scroll-container">
            <el-steps :active="routeData.stations.length" align-center class="custom-steps">
              <el-step 
                v-for="(station, index) in sortedStations" 
                :key="station.stationId"
                :title="station.stationName"
              >
                <template #icon>
                  <div class="station-dot">
                    <div class="inner-dot"></div>
                  </div>
                </template>
                <template #description>
                  <div class="station-meta">
                    <el-tag size="small" :type="index === 0 || index === sortedStations.length - 1 ? 'danger' : 'info'" round>
                        {{ index + 1 }}
                    </el-tag>
                  </div>
                </template>
              </el-step>
            </el-steps>
          </div>
        </el-card>

        <el-card shadow="hover" class="table-card mt-4">
          <template #header>
             <div class="card-header">
               <el-icon><List /></el-icon>
               <span>站点详细列表</span>
            </div>
          </template>
          <el-table :data="sortedStations" stripe style="width: 100%" border>
            <el-table-column prop="stationOrder" label="序号" width="80" align="center">
              <template #default="{ row, $index }">
                 <el-tag size="default" :type="$index === 0 || $index === sortedStations.length - 1 ? 'danger' : 'info'">
                     {{ row.stationOrder }}
                 </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="stationName" label="站点名称" width="200">
               <template #default="{ row }">
                 <strong>{{ row.stationName }}</strong>
               </template>
            </el-table-column>
            <el-table-column prop="stationId" label="站点编号" width="150" />
            <el-table-column prop="location" label="位置信息" min-width="200" show-overflow-tooltip>
              <template #default="{ row }">
                <div class="location-text">
                  <el-icon><LocationInformation /></el-icon>
                  {{ row.location }}
                </div>
              </template>
            </el-table-column>
             <el-table-column label="操作" width="100" align="center">
                <template #default>
                    <el-button type="text" size="small">查看</el-button>
                </template>
            </el-table-column>
          </el-table>
        </el-card>

      </div>
    </transition>

    <el-empty v-if="!routeData && !loading" description="请输入线路 ID 查询站点详情" :image-size="120" />
  </div>
</template>

<script setup lang="ts">
import { ref, computed } from 'vue'
import { ElMessage } from 'element-plus'
// 统一 Admin 视图常用的图标
import { Search, Timer, Place, LocationInformation, List } from '@element-plus/icons-vue' 
import { basicApi } from '@/api/basic'
import type { RouteStation } from '@/types/basic'

const searchRouteId = ref('')
const loading = ref(false)
const routeData = ref<RouteStation | null>(null)

// 确保站点按顺序排列
const sortedStations = computed(() => {
  if (!routeData.value?.stations) return []
  return [...routeData.value.stations].sort((a, b) => a.stationOrder - b.stationOrder)
})

const handleSearch = async () => {
  if (!searchRouteId.value.trim()) {
    ElMessage.warning('请输入线路 ID')
    return
  }

  loading.value = true
  routeData.value = null
  
  try {
    // 假设 basicApi.getRouteStations 已经被定义
    const response = await basicApi.getRouteStations(searchRouteId.value.trim())
    if (response.code === 200 && response.data) {
      routeData.value = response.data
      ElMessage.success(`查询成功：${response.data.routeName}`)
    } else {
      ElMessage.info('未找到该线路信息')
    }
  } catch (error) {
    ElMessage.error('查询失败，网络或服务器错误')
    console.error(error)
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
/* 容器和基础布局 */
.page-container { 
    padding: 20px; 
    max-width: 1200px; 
    margin: 0 auto; 
}
.query-card, .info-card, .station-map-card, .table-card { 
    border-radius: 8px; 
}
.mt-4 { margin-top: 20px; }

/* Admin 风格的卡片头部 - 统一标准 */
.card-header {
    display: flex;
    align-items: center;
    gap: 8px;
    font-size: 16px;
    font-weight: 600;
    color: #303133;
}

/* 查询卡片 */
.query-card { margin-bottom: 24px; }
.query-wrapper { display: flex; gap: 16px; align-items: center; }
.query-input { flex: 1; max-width: 400px; }

/* 线路信息卡片 (Admin 风格 - 清爽、简洁) */
.info-card {
  /* 移除渐变和粗边框，改为轻微的背景色或纯白 */
  background: #fcfcfc;
  border: 1px solid #ebeef5; 
}
.route-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  flex-wrap: wrap;
}
.route-title-block {
  display: flex;
  align-items: center;
  gap: 12px;
}
.route-name { margin: 0; font-size: 22px; color: #303133; }
.route-meta {
  display: flex;
  gap: 24px;
  color: #606266;
}
.meta-item {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 14px;
}

/* 站点线路图 (Admin 风格 - 保持可视化但样式更内敛) */
.station-map-card {
  overflow: hidden;
}
.scroll-container {
  overflow-x: auto;
  padding: 40px 20px;
  background-color: #f4f4f4; /* 浅灰色背景，更像 Admin 区块 */
  border-radius: 4px;
}

/* 自定义 Steps 样式 - 保持 Steps 的核心视觉，去除“站牌”的竖排文字 */
.custom-steps {
  min-width: 100%;
  width: max-content;
  padding: 0 20px; 
}

/* 覆盖 Element Plus 样式 */
:deep(.el-step__line) {
  background-color: #67C23A; /* 连接线改为成功色或主要色 */
  height: 4px;
  top: 11px !important;
}

:deep(.el-step__main) {
    margin-top: 10px; /* 调整标题位置 */
}

/* 站点圆点样式 */
.station-dot {
  width: 20px; /* 略微缩小 */
  height: 20px;
  background: white;
  border: 4px solid #67C23A; /* 边框颜色统一 */
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
  z-index: 2;
}
.inner-dot {
  width: 6px; /* 略微缩小 */
  height: 6px;
  background: #67C23A;
  border-radius: 50%;
}

/* 站点名称样式 - 恢复横向，更符合 Admin 风格的流程图 */
:deep(.el-step__title) {
    font-size: 14px;
    font-weight: 600;
    color: #303133;
    white-space: nowrap;
}

.station-meta {
    margin-top: 5px; /* 调整序号位置 */
}

/* 表格样式 */
.location-text {
  display: flex;
  align-items: center;
  gap: 6px;
  color: #606266;
}
</style>