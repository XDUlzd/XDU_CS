<template>
  <div class="dashboard-container">
    <el-row :gutter="20" class="content-area">
      <el-col :span="10">
        <el-card header="⚙️ 快捷管理操作" shadow="always" class="quick-actions-card">
          <p class="quick-link-title">基础数据录入 (Create)</p>
          <div class="action-grid basic-data">
            <el-button type="primary" :icon="Plus" @click="goTo('/admin/add-driver')">新增司机</el-button>
            <el-button type="success" :icon="Plus" @click="goTo('/admin/add-team')">新增车队</el-button>
            <el-button type="warning" :icon="Plus" @click="goTo('/admin/add-route')">新增线路</el-button>
            <el-button type="info" :icon="Plus" @click="goTo('/admin/add-station')">新增站点</el-button>
            <el-button type="danger" :icon="Plus" @click="goTo('/admin/add-bus')">新增车辆</el-button>
          </div>
          
          <el-divider content-position="left">人员与权限 (Personnel & Auth)</el-divider>
          <div class="action-grid personnel">
            <el-button type="primary" :icon="Plus" @click="goTo('/admin/add-captain')">新增队长</el-button>
            <el-button type="primary" :icon="Plus" @click="goTo('/admin/add-route-leader')">新增路队长</el-button>
            <el-button type="danger" :icon="RefreshLeft" @click="goTo('/admin/reset-password')">重置用户密码</el-button>
          </div>
        </el-card>
      </el-col>

      <el-col :span="14">
        
        <el-card header="🚨 系统违章处理效率概览" shadow="always" class="chart-card" v-loading="loading">
          
          <el-row class="summary-stats-row">
            <el-col :span="24" class="text-center">
              <el-statistic 
                title="📢 待处理违章记录总数" 
                :value="pendingCount" 
                value-style="color: #f56c6c; font-weight: bold; font-size: 32px;"
              >
                <template #prefix><el-icon><Warning /></el-icon></template>
              </el-statistic>
            </el-col>
          </el-row>

          <el-divider content-position="left">待处理违章线路分布 (前5)</el-divider>
          
          <div v-if="pendingCount > 0" class="route-distribution-list">
             <div v-for="item in routeDistribution" :key="item.routeName" class="route-item">
              <el-progress 
                :percentage="item.percentage" 
                :stroke-width="15" 
                :text-inside="true" 
                :status="item.percentage > 50 ? 'exception' : 'warning'"
              />
              <span class="route-name">{{ item.routeName }}</span>
              <el-tag type="danger">{{ item.count }} 条</el-tag>
            </div>
          </div>
          
          <el-empty v-else description="🎉 系统运行良好，暂无待处理违章" :image-size="80" />
          
          <el-link 
            type="warning" 
            :icon="DataAnalysis" 
            @click="goTo('/admin/update-violation-status')" 
            class="full-stats-link"
          >
              立即处理全部待处理违章 →
          </el-link>
        </el-card>

        <el-card header="🔍 常用查询入口" shadow="always" class="query-card mt-3">
          <el-row :gutter="10">
            <el-col :span="12">
              <el-button :icon="Search" @click="goTo('/admin/team-personnel-query')" style="width: 100%;">车队人员查询 (`getTeamPersonnel`)</el-button>
            </el-col>
            <el-col :span="12">
              <el-button :icon="Search" @click="goTo('/admin/route-stations-query')" style="width: 100%;">线路站点查询 (`getRouteStations`)</el-button>
            </el-col>
          </el-row>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import {
  Plus, Search, RefreshLeft, DataAnalysis, Warning, TrendCharts 
} from '@element-plus/icons-vue'
import { violationApi } from '@/api/violation'
import type { ApiResponse } from '@/types/api' 
import type { ViolationResponse, ViolationResponseList } from '@/types/violation'

const router = useRouter()

// 定义明确的接口，确保 count 是 number 类型
interface RouteDistributionItem { 
  routeName: string; 
  count: number; 
  percentage: number; 
}

// 待处理违章数量
const pendingCount = ref(0)
// 使用明确的接口类型定义 ref
const routeDistribution = ref<RouteDistributionItem[]>([])
const loading = ref(false)

const goTo = (path: string) => {
  router.push(path)
}

/**
 * 聚合待处理违章，按线路名称分组统计。
 * @param violations 全部待处理违章列表
 */
const aggregatePendingByRoute = (violations: ViolationResponseList) => {
    const total = violations.length;
    const routeMap: Record<string, number> = {}; 

    violations.forEach((item: ViolationResponse) => {
        const name = item.routeName || '未知线路'; 
        routeMap[name] = (routeMap[name] || 0) + 1;
    });

    const list: RouteDistributionItem[] = Object.keys(routeMap).map(name => {
        const count = routeMap[name]! as number; 
        
        return {
            routeName: name,
            count: count,
            percentage: parseFloat(((count / total) * 100).toFixed(1))
        };
    });

    list.sort((a, b) => b.count - a.count);
    routeDistribution.value = list.slice(0, 5);
}


// 获取仪表盘数据
const initDashboard = async () => {
    loading.value = true
    try {
        // 1. 获取全部未处理违章数
        const pendingRes: ApiResponse<ViolationResponseList> = await violationApi.getPendingDriverViolations()
        
        if (pendingRes.code === 200 && Array.isArray(pendingRes.data)) {
            const list = pendingRes.data
            pendingCount.value = list.length
            
            // 2. 聚合数据并展示
            aggregatePendingByRoute(list)

        } else {
            pendingCount.value = 0
            routeDistribution.value = []
        }

    } catch (error) {
        console.error('管理员仪表盘数据加载失败', error)
    } finally {
        loading.value = false
    }
}

onMounted(() => {
    initDashboard()
})
</script>

<style scoped>
.dashboard-container { padding: 20px; }
.content-area { margin-bottom: 20px; }

.quick-actions-card { min-height: 480px; } 
.quick-link-title { 
    margin: 10px 0; 
    font-weight: bold; 
    color: #303133;
}

.action-grid {
    display: grid;
    grid-template-columns: repeat(2, 1fr);
    gap: 10px;
    margin-bottom: 10px;
}

/* 概览卡片样式 */
.chart-card { min-height: 300px; position: relative; border-left: 5px solid #F56C6C; }
.summary-stats-row {
    margin-bottom: 15px;
    padding-bottom: 15px;
    border-bottom: 1px solid #ebeef5;
}
/* 新增居中样式 */
.text-center { text-align: center; }

.route-distribution-list {
    display: flex;
    flex-direction: column;
    gap: 15px;
}
.route-item {
    display: flex;
    align-items: center;
    gap: 10px;
}
.route-item .el-progress {
    flex-grow: 1; 
    max-width: 60%; 
}
.route-item .route-name {
    width: 150px; 
    min-width: 100px; 
    font-weight: 500;
    color: #606266;
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
}
.route-item .el-tag {
    flex-shrink: 0;
}

.full-stats-link {
    position: absolute;
    right: 20px;
    top: 20px;
}
.mt-3 { margin-top: 20px; }
</style>