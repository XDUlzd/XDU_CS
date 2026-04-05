<template>
  <div class="dashboard-container">
    <el-card shadow="never" class="info-card">
      <div class="team-header">
        <el-icon><OfficeBuilding /></el-icon>
        <h3>您负责的车队：<el-text tag="b" type="warning">{{ teamInfo.teamName }}</el-text> ({{ teamInfo.teamId }})</h3>
        <el-tag type="warning" size="large" effect="dark">队长</el-tag>
      </div>
      <el-row :gutter="20" class="mt-2">
        <el-col :span="8">
          <p>车队人员总数：<el-text tag="b" type="primary" size="large">{{ teamInfo.memberCount }} 人</el-text></p>
        </el-col>
        <el-col :span="8">
          <p>累计违章次数：<el-text tag="b" type="danger" size="large">{{ teamStatsDetail.totalViolations }} 次</el-text></p>
        </el-col>
      </el-row>
    </el-card>

    <el-row :gutter="20" class="content-area">
      <el-col :span="16">
        <el-card header="📊 车队违章数据概览 (基于违章类型)" shadow="always" class="violation-stats-card" v-loading="detailLoading">
          <el-row :gutter="20" class="summary-stats-row">
            <el-col :span="12">
              <el-statistic title="累计违章总次数" :value="teamStatsDetail.totalViolations" value-style="color: #409eff;" />
            </el-col>
            <el-col :span="12">
              <el-statistic title="累计总扣分点数" :value="teamStatsDetail.totalPenaltyPoints" value-style="color: #f56c6c;" />
            </el-col>
          </el-row>

          <el-divider content-position="left">违章类型分布</el-divider>

          <div class="violation-types">
            <el-tag v-for="(count, typeName) in teamStatsDetail.violationTypeStats" 
                    :key="typeName" 
                    size="large" 
                    type="info" 
                    :effect="count > 0 ? 'dark' : 'light'" 
                    class="type-tag">
                {{ typeName }}: <el-text tag="b" :type="count > 0 ? 'danger' : 'default'">{{ count }}</el-text> 次
            </el-tag>

            <el-alert v-if="teamStatsDetail.totalViolations === 0 && !detailLoading" title="暂无车队违章数据统计" type="info" center :closable="false" />
          </div>
          
          <div class="text-center mt-4">
            <el-link type="primary" :icon="DataAnalysis" @click="goTo('/captain/team-violation-stats')">
              查看详细统计报表 →
            </el-link>
          </div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card header="⚡ 任务与快捷操作" shadow="always" class="quick-tasks-card">
          <p class="task-title">待处理事项</p>
          
          <div v-if="violationStats.pendingCount > 0">
            <el-alert 
              :title="`有 ${violationStats.pendingCount} 条违章记录待确认`" 
              type="error" 
              show-icon 
              :closable="false"
              class="mb-3 cursor-pointer"
              @click="goTo('/captain/update-violation-status')" 
            />
          </div>
          <el-alert v-else title="暂无待处理事项" type="success" show-icon :closable="false" class="mb-3" />
          
          <el-divider content-position="left">常用功能</el-divider>
          
          <div class="action-grid">
            <el-button type="danger" :icon="EditPen" plain @click="goTo('/captain/add-violation')">
              录入违章
            </el-button>
            <el-button type="warning" :icon="MessageBox" plain @click="goTo('/captain/update-violation-status')">
              违章处理
            </el-button>
            <el-button type="primary" :icon="User" plain @click="goTo('/captain/team-personnel')">
              人员列表
            </el-button>
            <el-button type="info" :icon="MapLocation" plain @click="goTo('/captain/route-stations')">
              线路查询
            </el-button>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { 
  OfficeBuilding, DataAnalysis, MessageBox, EditPen, User, MapLocation, TrendCharts 
} from '@element-plus/icons-vue'
// 假设这些是正确的导入路径
import { basicApi } from '@/api/basic'
import { violationApi } from '@/api/violation'
import type { ApiResponse } from '@/types/api' // 假设的全局类型
// 引入 Captain Dashboard 所需的类型
import type { DriverAllViolationsList, DriverAllViolations, DriverViolationRecord } from '@/types/violation'

// *** 新增：本地聚合后的车队统计数据结构 ***
interface CaptainTeamStatsSummary {
  totalViolations: number;
  totalPenaltyPoints: number;
  violationTypeStats: Record<string, number>;
}
// **********************************************

const router = useRouter()

const teamInfo = ref({
  teamId: '加载中...',
  teamName: '加载中...',
  memberCount: 0,
})

const violationStats = ref({
  monthlyTotal: 0, 
  pendingCount: 0,
})

const detailLoading = ref(false)
const teamStatsDetail = ref<CaptainTeamStatsSummary>({
  totalViolations: 0,
  totalPenaltyPoints: 0,
  violationTypeStats: {},
})

const goTo = (path: string) => {
  router.push(path)
}

// 核心逻辑：获取并聚合数据
const initDashboard = async () => {
    try {
        // 1. 获取队长个人信息以拿到 TeamID
        const profileRes = await (basicApi as any).getCaptainProfile() //
        if (profileRes.code === 200 && profileRes.data) {
            const teamId = profileRes.data.teamId
            teamInfo.value.teamId = teamId
            teamInfo.value.teamName = profileRes.data.teamName
            
            // 2. 获取人员数量
            const personnelRes = await (basicApi as any).getTeamPersonnel(teamId) //
            if (personnelRes.code === 200 && personnelRes.data) {
                teamInfo.value.memberCount = personnelRes.data.personnel.length
            }
        }

        // 3. 获取待处理违章数
        const pendingRes = await violationApi.getPendingDriverViolations() 
        if (pendingRes.code === 200 && Array.isArray(pendingRes.data)) {
            violationStats.value.pendingCount = pendingRes.data.length
        }

        // 4. 获取车队详细统计数据 (使用 getMyTeamViolations 进行聚合计算)
        detailLoading.value = true
        
        // 调用 API 获取本车队所有司机的违章记录列表
        const violationsRes: ApiResponse<DriverAllViolationsList> = await violationApi.getMyTeamViolations() 
        
        if (violationsRes.code === 200 && violationsRes.data) {
            const driverViolationList: DriverAllViolationsList = violationsRes.data

            // 聚合数据
            let totalViolations = 0;
            let totalPenaltyPoints = 0;
            const violationTypeStats: Record<string, number> = {};

            driverViolationList.forEach((driverStat: DriverAllViolations) => {
                totalViolations += driverStat.totalViolations;
                totalPenaltyPoints += driverStat.totalPenaltyPoints;

                // 统计具体的违章类型
                driverStat.violations.forEach((record: DriverViolationRecord) => {
                    const typeName = record.typeName;
                    // 累加计算
                    violationTypeStats[typeName] = (violationTypeStats[typeName] || 0) + 1;
                });
            });
            
            // 赋值给响应式对象
            teamStatsDetail.value.totalViolations = totalViolations;
            teamStatsDetail.value.totalPenaltyPoints = totalPenaltyPoints;
            teamStatsDetail.value.violationTypeStats = violationTypeStats;
            
            // 将累计总次数同步到顶部的卡片上
            violationStats.value.monthlyTotal = totalViolations;

        } 
    } catch (error) {
        console.error('仪表盘数据加载失败', error)
    } finally {
        detailLoading.value = false
    }
}

onMounted(() => {
    initDashboard()
})
</script>

<style scoped>
.dashboard-container { padding: 20px; }
.info-card { margin-bottom: 20px; border-left: 5px solid #E6A23C; } 
.team-header { display: flex; align-items: center; gap: 12px; margin-bottom: 15px; }
.team-header h3 { margin: 0; color: #303133; }
.mt-2 { margin-top: 12px; }
.text-center { text-align: center; }

.violation-stats-card, .quick-tasks-card { min-height: 380px; }
.task-title { margin: 0 0 12px 0; font-weight: 600; color: #606266; font-size: 14px; }

.summary-stats-row {
    margin-bottom: 15px;
    padding-bottom: 15px;
    border-bottom: 1px solid #ebeef5;
}

.violation-types {
    display: flex;
    flex-wrap: wrap;
    gap: 10px;
    min-height: 100px; /* 保证在数据为空时也有一定高度 */
    align-items: flex-start;
}

.type-tag {
    height: 40px;
    display: flex;
    align-items: center;
    padding: 0 15px;
}

.action-grid { display: grid; grid-template-columns: repeat(2, 1fr); gap: 15px; margin-top: 20px; }
.action-grid .el-button { height: 60px; width: 100%; margin-left: 0; display: flex; flex-direction: column; gap: 4px; } 
.mb-3 { margin-bottom: 15px; }
.cursor-pointer { cursor: pointer; }
</style>