<template>
  <div class="route-violations-container">
    <el-card class="query-card" shadow="hover" v-loading="initialLoading">
      <el-form :inline="true" :model="queryForm" class="query-form-inline" label-position="right">
        
        <el-form-item label="筛选司机">
          <el-select
            v-model="queryForm.driverId"
            placeholder="请选择线路司机（可选）"
            clearable
            filterable
            style="width: 200px"
            :disabled="loading || routeDrivers.length === 0"
          >
            <el-option 
              v-for="driver in routeDrivers"
              :key="driver.driverId"
              :label="driver.driverName + ' (' + driver.driverId + ')'"
              :value="driver.driverId"
            />
          </el-select>
        </el-form-item>

        <el-form-item label="违章时间范围">
          <el-date-picker
            v-model="queryForm.dateRange"
            type="datetimerange"
            range-separator="至"
            start-placeholder="开始时间（可选）"
            end-placeholder="结束时间（可选）"
            format="YYYY-MM-DD HH:mm:ss"
            value-format="YYYY-MM-DD HH:mm:ss"
            style="width: 380px"
            :disabled="loading"
          />
        </el-form-item>

        <el-form-item>
          <el-input
            v-model="queryForm.searchText"
            placeholder="本地搜索编号/姓名/工号..."
            prefix-icon="Search"
            clearable
            style="width: 260px"
          />
        </el-form-item>

        <el-form-item>
          <el-button type="primary" :loading="loading" @click="fetchViolations(true)">
            <el-icon class="mr-1"><Search /></el-icon> 查询/刷新
          </el-button>
        </el-form-item>
        
      </el-form>
      <div class="toolbar-wrapper">
        <div class="left-panel">
          <el-icon><WarningFilled /></el-icon>
          <span class="route-info-text">我管理的线路违章记录总览</span>
          <el-tag type="warning" effect="dark" class="count-tag">
            当前记录数: {{ filteredViolations.length }}
          </el-tag>
        </div>
      </div>
    </el-card>

    <el-card shadow="never" class="table-card" v-loading="loading">
      <el-table 
        :data="filteredViolations" 
        stripe 
        style="width: 100%"
        empty-text="暂无符合查询条件的线路违章记录"
      >
        <el-table-column prop="violationNumber" label="违章编号" width="160" fixed sortable>
          <template #default="{ row }">
            <el-tag type="info" effect="plain" size="small">{{ row.violationNumber }}</el-tag>
          </template>
        </el-table-column>
        
        <el-table-column prop="driverName" label="司机姓名" width="120" />
        <el-table-column prop="driverId" label="司机工号" width="120" />
        <el-table-column prop="typeName" label="违章类型" width="140">
          <template #default="{ row }">
            <el-tag type="danger" effect="light">{{ row.typeName }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="penaltyPoints" label="扣分" width="80" align="center">
          <template #default="{ row }">
            <span class="score-text">-{{ row.penaltyPoints }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="violationTime" label="违章时间" width="180" sortable />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusTagType(row.status)" effect="plain">
              {{ formatStatus(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="description" label="描述" min-width="150" show-overflow-tooltip />
        <el-table-column prop="stationName" label="站点" width="120" show-overflow-tooltip />
      </el-table>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, computed } from 'vue'
import { ElMessage } from 'element-plus'
import { Search, WarningFilled } from '@element-plus/icons-vue'
// 导入您提供的 API 和类型
import { violationApi } from '@/api/violation'
import { basicApi } from '@/api/basic' 
import type { 
  DriverAllViolationsList, 
  DriverViolationRecord,
  DriverAllViolations,
  DriverViolationQuery,
} from '@/types/violation'
import type {
  DriverDetail
} from '@/types/basic'


// ---------------------------
// 1. 类型定义和状态定义
// ---------------------------

// 定义扁平化后的数据结构
interface FlatViolationRecord extends DriverViolationRecord {
  driverId: string;
  driverName: string;
}

interface RouteDriverSimple {
  driverId: string;
  driverName: string;
}

const loading = ref(false) // 查询 loading
const initialLoading = ref(true) // 初始化 loading (获取路队长信息)

// 路队长个人信息，用于确认身份和线路信息（虽然不直接用于查询，但用于初始化）
const routeLeaderProfile = ref<DriverDetail | null>(null) 
// 存储从 API 获取的原始数据
const rawViolationList = ref<DriverAllViolationsList>([]) 

const queryForm = ref({
  driverId: null as string | null, // 筛选司机 ID
  dateRange: null as [string, string] | null, // 筛选时间范围 [startTime, endTime]
  searchText: '', // 文本模糊搜索 (在本地数据中过滤)
})

// ---------------------------
// 2. 计算属性
// ---------------------------

// 1. 提取线路司机列表 (用于下拉框)
// 从当前已加载的违章数据中提取唯一的司机信息
const routeDrivers = computed<RouteDriverSimple[]>(() => {
  const driverMap = new Map<string, string>()
  rawViolationList.value.forEach(record => {
    if (record.driverId && record.driverName && !driverMap.has(record.driverId)) {
      driverMap.set(record.driverId, record.driverName)
    }
  })
  return Array.from(driverMap.entries()).map(([driverId, driverName]) => ({
    driverId,
    driverName
  }))
})


// 2. 扁平化处理：将 DriverAllViolationsList 转换为 FlatViolationRecord[]
const flatViolationList = computed<FlatViolationRecord[]>(() => {
  const flatList: FlatViolationRecord[] = []
  rawViolationList.value.forEach((driverRecord: DriverAllViolations) => {
    if (!driverRecord.driverId || !driverRecord.driverName) return; 

    driverRecord.violations.forEach((violation: DriverViolationRecord) => {
      flatList.push({
        ...violation,
        driverId: driverRecord.driverId,
        driverName: driverRecord.driverName,
      })
    })
  })
  return flatList
})

// 3. 搜索过滤 (本地过滤，使用 queryForm.searchText)
const filteredViolations = computed(() => {
  if (!queryForm.value.searchText) return flatViolationList.value
  
  const keyword = queryForm.value.searchText.toLowerCase().trim()
  return flatViolationList.value.filter(item => {
    // 搜索违章编号、司机姓名、司机工号、违章类型或描述
    return (
      item.violationNumber.toLowerCase().includes(keyword) ||
      item.driverName.toLowerCase().includes(keyword) ||
      item.driverId.toLowerCase().includes(keyword) ||
      item.typeName.toLowerCase().includes(keyword) ||
      item.description?.toLowerCase().includes(keyword)
    )
  })
})

// ---------------------------
// 3. 辅助函数 (状态格式化)
// ---------------------------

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

// ---------------------------
// 4. 核心业务逻辑
// ---------------------------

/**
 * 核心查询函数：根据筛选条件获取线路违章记录
 * @param showSuccessMessage 是否在成功时显示消息
 */
const fetchViolations = async (showSuccessMessage: boolean = false) => {
  if (!routeLeaderProfile.value) {
    ElMessage.error('无法获取路队长档案，请刷新页面。')
    return
  }

  loading.value = true
  rawViolationList.value = [] // 清空旧数据

  const driverId = queryForm.value.driverId
  const startTime = queryForm.value.dateRange ? queryForm.value.dateRange[0] : undefined
  const endTime = queryForm.value.dateRange ? queryForm.value.dateRange[1] : undefined
  
  try {
    let tempRawList: DriverAllViolationsList = []
    
    if (driverId) {
      // 场景一: 筛选了特定司机 -> 使用 getDriverViolationsByPeriod
      const params: DriverViolationQuery = {} as DriverViolationQuery
      // 只有当 startTime 和 endTime 都存在时，才将其添加到 params 中
      if (startTime && endTime) {
          params.startTime = startTime
          params.endTime = endTime
      }
      
      const response = await violationApi.getDriverViolationsByPeriod(driverId, params)
      
      if (response.code === 200 && response.data) {
        // 单个司机结果 (DriverAllViolations) 需要包装成数组 (DriverAllViolationsList)
        tempRawList = [response.data] 
        ElMessage.success(`成功查询司机 ${response.data.driverName} 的记录。`)
      } else {
        ElMessage.warning(`查询司机 ${driverId} 的违章记录失败: ` + (response.message || '未知错误'))
      }

    } else {
      // 场景二: 未筛选特定司机 -> 使用 getMyRouteViolations (无参数)，并在前端进行时间筛选
      const response = await violationApi.getMyRouteViolations()
      
      if (response.code === 200 && Array.isArray(response.data)) {
        tempRawList = response.data
        
        // 核心前端时间筛选逻辑 (因为全线路 API 不支持 time query)
        if (startTime && endTime) {
            const startTimestamp = new Date(startTime).getTime()
            const endTimestamp = new Date(endTime).getTime()

            tempRawList = tempRawList.map(driverRecord => ({
                ...driverRecord,
                // 筛选每个司机记录中的 violations 列表
                violations: driverRecord.violations.filter(v => {
                    const violationTimestamp = new Date(v.violationTime).getTime()
                    // 确保违章时间在 [startTime, endTime] 范围内
                    return violationTimestamp >= startTimestamp && violationTimestamp <= endTimestamp
                })
            })).filter(driverRecord => driverRecord.violations.length > 0) // 移除筛选后没有违章的司机记录
        }
        
        if (showSuccessMessage) {
            const count = tempRawList.reduce((acc, curr) => acc + curr.violations.length, 0)
            ElMessage.success(`成功加载 ${count} 条线路违章记录`)
        }

      } else {
        ElMessage.warning('获取线路违章记录失败: ' + (response.message || '未知错误'))
      }
    }

    rawViolationList.value = tempRawList

  } catch (error) {
    console.error('获取线路违章失败:', error)
    ElMessage.error('加载线路违章数据时发生错误')
  } finally {
    loading.value = false
  }
}

/**
 * 初始化：获取路队长档案，然后加载违章记录
 */
const initData = async () => {
  initialLoading.value = true
  try {
    // 1. 获取路队长档案以确认身份
    const profileRes = await basicApi.getRouteLeaderProfile()
    if (profileRes.code === 200 && profileRes.data) {
      routeLeaderProfile.value = profileRes.data
      
      // 2. 初始加载违章记录 (不带成功消息)
      await fetchViolations()
    } else {
      ElMessage.error('初始化失败：无法获取路队长档案。')
    }
  } catch (error) {
    console.error('初始化数据失败:', error)
    ElMessage.error('初始化失败，请检查网络或权限。')
  } finally {
    initialLoading.value = false
  }
}

// ---------------------------
// 5. 生命周期
// ---------------------------
onMounted(() => {
  initData()
})
</script>

<style scoped>
.route-violations-container { padding: 20px; max-width: 1400px; margin: 0 auto; }
.query-card { margin-bottom: 20px; border-radius: 8px; }
.query-form-inline {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 10px; 
  margin-bottom: 15px; 
  padding-bottom: 15px;
  border-bottom: 1px dashed #ebeef5; 
}
.table-card { border-radius: 8px; }
.toolbar-wrapper { display: flex; justify-content: space-between; align-items: center; }
.left-panel { display: flex; align-items: center; gap: 16px; font-size: 16px; color: #606266; }
.route-info-text { margin-right: 10px; font-weight: bold; color: #409EFF; } 
.count-tag { margin-left: 5px; }
.score-text { font-weight: bold; color: #F56C6C; font-size: 15px; }
.mr-1 { margin-right: 6px; }
</style>