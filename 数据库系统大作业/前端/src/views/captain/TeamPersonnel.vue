<template>
  <div class="personnel-container">
    <el-card class="query-card" shadow="hover" v-loading="loading">
      <div class="toolbar-wrapper">
        <div class="left-panel">
          <el-icon><OfficeBuilding /></el-icon>
          <span class="team-info-text">车队：<el-text tag="b" type="warning">{{ teamInfo.teamName }}</el-text> ({{ teamInfo.teamId }})</span>
          <el-tag type="success" effect="dark" class="count-tag" v-if="teamInfo.personnel.length > 0">
            总人数: {{ teamInfo.personnel.length }}
          </el-tag>
          <el-button type="primary" :icon="Refresh" @click="fetchPersonnel" plain>刷新列表</el-button>
        </div>
        
        <div class="right-panel">
          <el-input
            v-model="searchText"
            placeholder="搜索姓名或工号..."
            prefix-icon="Search"
            clearable
            style="width: 300px"
          />
        </div>
      </div>
    </el-card>

    <el-card shadow="never" class="table-card">
      <el-table 
        :data="filteredPersonnel" 
        stripe 
        style="width: 100%"
        empty-text="暂无人员记录或搜索结果"
      >
        <el-table-column prop="userId" label="工号/ID" width="160" fixed sortable />
        <el-table-column prop="name" label="姓名" width="120" />
        <el-table-column prop="role" label="角色" width="150">
          <template #default="{ row }">
            <el-tag :type="getRoleTagType(row.role)" effect="light">
              {{ formatRole(row.role) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="phone" label="联系电话" width="180" />
        <el-table-column label="操作" min-width="100" fixed="right" align="center">
          <template #default>
            <el-button type="info" size="small" :icon="InfoFilled" plain>详情</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, computed } from 'vue'
import { ElMessage } from 'element-plus'
import { Refresh, Search, OfficeBuilding, InfoFilled } from '@element-plus/icons-vue'
import { basicApi } from '@/api/basic'
import type { TeamPersonnel, PersonSimple } from '@/types/basic'

const loading = ref(true)
const teamInfo = ref<TeamPersonnel>({
  teamId: 'N/A',
  teamName: 'N/A',
  personnel: [],
})
const searchText = ref('')

// 计算属性：本地搜索过滤
const filteredPersonnel = computed(() => {
  if (!searchText.value) return teamInfo.value.personnel
  
  const keyword = searchText.value.toLowerCase().trim()
  return teamInfo.value.personnel.filter(item => {
    return (
      item.userId.toLowerCase().includes(keyword) ||
      item.name.toLowerCase().includes(keyword)
    )
  })
})

const getRoleTagType = (role: PersonSimple['role']) => {
  switch (role) {
    case 'CAPTAIN': return 'warning'
    case 'ROUTE_LEADER': return 'primary'
    case 'DRIVER': return 'info'
    default: return ''
  }
}

const formatRole = (role: PersonSimple['role']) => {
  switch (role) {
    case 'CAPTAIN': return '车队队长'
    case 'ROUTE_LEADER': return '线路负责人'
    case 'DRIVER': return '驾驶员'
    default: return role
  }
}

// 核心业务：先获取队长信息，再获取车队人员
const fetchPersonnel = async () => {
  loading.value = true
  try {
    // 1. 获取队长个人信息以拿到 TeamID [cite: 18]
    const profileRes = await basicApi.getCaptainProfile()
    if (profileRes.code !== 200 || !profileRes.data) {
      ElMessage.error('无法获取队长信息，请检查登录状态')
      loading.value = false
      return
    }

    const teamId = profileRes.data.teamId
    teamInfo.value.teamName = profileRes.data.teamName
    teamInfo.value.teamId = teamId

    // 2. 使用 TeamID 获取车队人员列表 [cite: 15]
    const personnelRes = await basicApi.getTeamPersonnel(teamId)
    if (personnelRes.code === 200 && personnelRes.data) {
      teamInfo.value.personnel = personnelRes.data.personnel
      ElMessage.success(`成功加载 ${teamInfo.value.teamName} (${teamId}) 的人员列表`)
    } else {
      teamInfo.value.personnel = []
      ElMessage.warning('获取车队人员列表失败: ' + personnelRes.message)
    }
  } catch (error) {
    console.error('获取车队人员失败:', error)
    ElMessage.error('加载车队人员数据时发生错误')
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  fetchPersonnel()
})
</script>

<style scoped>
.personnel-container { padding: 20px; max-width: 1200px; margin: 0 auto; }
.query-card { margin-bottom: 20px; border-radius: 8px; }
.table-card { border-radius: 8px; }
.toolbar-wrapper { display: flex; justify-content: space-between; align-items: center; }
.left-panel { display: flex; align-items: center; gap: 16px; font-size: 16px; color: #606266; }
.team-info-text { margin-right: 10px; }
.count-tag { margin-left: 5px; }
</style>