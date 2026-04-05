<template>
  <div class="login-container">
    <div class="login-form">
      <div class="login-header">
        <h2 class="system-title">🚌 公交安全管理系统</h2>
        <p class="login-subtitle">请使用您的账户登录</p>
      </div>

      <el-form
        ref="loginFormRef"
        :model="loginForm"
        :rules="loginRules"
        size="large"
        @keyup.enter="handleLogin"
      >
        <el-form-item prop="userId">
          <el-input
            v-model="loginForm.userId"
            placeholder="请输入用户ID"
            prefix-icon="User"
            clearable
          />
        </el-form-item>

        <el-form-item prop="password">
          <el-input
            v-model="loginForm.password"
            type="password"
            placeholder="请输入密码"
            prefix-icon="Lock"
            show-password
          />
        </el-form-item>

        <el-form-item>
          <el-button
            type="primary"
            :loading="loading"
            @click="handleLogin"
            class="login-button"
          >
            {{ loading ? '验证中...' : '立即登录' }}
          </el-button>
        </el-form-item>
      </el-form>

      <div class="login-footer">
        <el-divider>系统角色说明</el-divider>
        <div class="role-list">
          <div class="role-info">
            <el-tag type="success" effect="dark">管理员</el-tag>
            <span> - 系统管理、基础数据维护</span>
          </div>
          <div class="role-info">
            <el-tag type="warning" effect="dark">队长</el-tag>
            <span> - 车队管理、违章录入</span>
          </div>
          <div class="role-info">
            <el-tag type="info" effect="dark">路队长</el-tag>
            <span> - 线路管理、违章录入</span>
          </div>
          <div class="role-info">
            <el-tag effect="dark">司机</el-tag>
            <span> - 个人档案、违章查询</span>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
// 保持业务逻辑不变，只做组件和类型引用修改
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, type FormInstance, type FormRules } from 'element-plus'
// 导入 authApi 时，请注意您在 api/auth.ts 中是以对象形式导出的，所以应是 authApi.login
import { authApi } from '@/api/auth' 
import { useAuthStore } from '@/stores/auth'
import type { LoginRequest } from '@/types/auth'
// 导入 Element Plus icons，以确保图标正确显示
import { User, Lock } from '@element-plus/icons-vue' 

const router = useRouter()
// 修正：调用 Pinia Store 中的 login Action
const authStore = useAuthStore() 

const loginFormRef = ref<FormInstance>()
const loading = ref(false)

const loginForm = reactive<LoginRequest>({
  userId: '',
  password: ''
})

const loginRules: FormRules = {
  userId: [
    { required: true, message: '请输入用户ID', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, message: '密码长度不能少于6位', trigger: 'blur' }
  ]
}

const handleLogin = async () => {
  if (!loginFormRef.value) return
  
  try {
    const valid = await loginFormRef.value.validate()
    if (!valid) return
    
    loading.value = true
    
    // 调用 Pinia Store 中封装的 login Action
    // Pinia Action 内部会完成：调用API -> 保存状态 -> 跳转
    await authStore.login(loginForm) 
    
    ElMessage.success('登录成功')
    
    // 注意：authStore.login 内部已经包含了跳转逻辑，这里不需要重复写
    
  } catch (error: any) {
    // 捕获 Store Action 中抛出的错误，显示给用户
    const errorMessage = error.message || '网络连接异常，请稍后再试'
    ElMessage.error(errorMessage)
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
/* ------------------------------------- 容器和背景美化 ------------------------------------- */
.login-container {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
  overflow: hidden;
  
  /* 基础背景色 */
  background-color: #f0f2f5; 
  
  /* 模拟背景图案或渐变，增加层次感 */
  &::before {
    content: '';
    position: absolute;
    top: 0;
    left: 0;
    width: 100%;
    height: 40%; /* 上半部分背景 */
    background: linear-gradient(135deg, #1890ff 0%, #096dd9 100%); /* 清爽的蓝色渐变 */
    z-index: 1;
  }
}

/* ------------------------------------- 登录卡片样式 ------------------------------------- */
.login-form {
  width: 420px;
  padding: 40px;
  background: white;
  border-radius: 12px; /* 更柔和的圆角 */
  box-shadow: 0 10px 30px rgba(0, 0, 0, 0.1); /* 更明显的阴影 */
  position: relative;
  z-index: 10; /* 确保在背景图之上 */
}

.login-header {
  text-align: center;
  margin-bottom: 30px;
}

.system-title {
  margin: 0 0 8px 0;
  color: #303133;
  font-size: 26px; /* 标题放大 */
  font-weight: 600;
}

.login-subtitle {
  margin: 0;
  color: #909399;
  font-size: 15px;
}

/* 登录按钮全宽和颜色 */
.login-button {
    width: 100%;
    margin-top: 10px;
}

/* ------------------------------------- 底部信息 ------------------------------------- */
.login-footer {
  margin-top: 20px;
}

.role-list {
    padding: 0 10px;
}

.role-info {
  display: flex;
  align-items: center;
  margin: 6px 0;
  padding: 2px 0;
}

.role-info .el-tag {
  margin-right: 12px;
  min-width: 70px; /* 标签宽度统一 */
  text-align: center;
  font-weight: 500;
}

.role-info span {
  font-size: 13px;
  color: #606266;
}
</style>