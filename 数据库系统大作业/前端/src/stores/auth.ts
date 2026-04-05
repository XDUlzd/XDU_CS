import { defineStore } from 'pinia';
import { ref, computed } from 'vue'; 

// 导入类型定义
import type { LoginResponse, LoginRequest } from '@/types/auth'; // 修正：导入 LoginRequest
// 导入路由实例
import router from '@/router';
// 导入 API 封装（您的 api/auth.ts 中的 authApi 对象）
import { authApi } from '@/api/auth'; // 假设 authApi 是导出的对象名

export const useAuthStore = defineStore('auth', () => {
    
    // --- 1. 状态定义和初始化 (从 LocalStorage 读取进行持久化) ---
    
    const token = ref<string>(localStorage.getItem('token') || '');
    const userId = ref<string>(localStorage.getItem('userId') || '');
    const userName = ref<string>(localStorage.getItem('userName') || '');
    
    // 角色需要特殊处理，从字符串转为联合类型
    const storedRole = localStorage.getItem('role');
    const role = ref<'ADMIN' | 'CAPTAIN' | 'ROUTE_LEADER' | 'DRIVER' | undefined>(
        storedRole ? (storedRole as 'ADMIN' | 'CAPTAIN' | 'ROUTE_LEADER' | 'DRIVER') : undefined
    );
    
    // --- 2. Getter (计算属性) ---
    const isAuthenticated = computed(() => !!token.value && !!role.value); 

    // --- 3. 辅助 Action (设置/清除状态及持久化) ---
    
    // 设置认证信息 (登录成功时调用)
    function setAuth(data: LoginResponse) {
        token.value = data.token;
        userId.value = data.userId;
        userName.value = data.userName;
        role.value = data.role;

        // 同步写入 LocalStorage
        localStorage.setItem('token', data.token);
        localStorage.setItem('userId', data.userId);
        localStorage.setItem('userName', data.userName);
        localStorage.setItem('role', data.role);
    }

    // 清除认证信息 (登出时调用)
    function clearAuth() {
        token.value = '';
        userId.value = '';
        userName.value = '';
        role.value = undefined;

        // 同步移除 LocalStorage
        localStorage.removeItem('token');
        localStorage.removeItem('userId');
        localStorage.removeItem('userName');
        localStorage.removeItem('role');
    }
    
    // --- 4. 核心业务 Action (登录/登出) ---

    // 【第一步】实现登录 Action：调用 API + 保存状态 + 跳转
    async function login(credentials: LoginRequest) {
        try {
            // 注意：调用的是 api/auth.ts 中定义的 login 方法
            const response = await authApi.login(credentials); 

            if (response.code === 200 && response.data) {
                const data: LoginResponse = response.data;
                
                // 2. 保存状态和持久化
                setAuth(data); 

                // 3. 根据角色重定向到对应的仪表盘
                const targetPath = `/${data.role.toLowerCase()}/dashboard`;
                router.push(targetPath);

                return true;
            } else {
                // 后端返回业务错误，抛出以便组件捕获显示
                throw new Error(response.message || '登录失败，请检查用户名或密码');
            }
        } catch (error) {
            // 网络或程序错误
            console.error('登录请求异常:', error);
            throw error;
        }
    }

    // 【第二步】实现登出 Action：清除状态 + 跳转
    function logout() {
        // 1. 清除状态和持久化
        clearAuth(); 

        // 2. 跳转到登录页
        router.push('/login');
    }

    // --- 5. 返回暴露给外部的属性和方法 ---
    return {
        token,
        userId,
        userName,
        role,
        isAuthenticated,
        setAuth, // 保留，用于可能的手动设置
        clearAuth, // 保留，用于可能的手动清除
        login, // 核心方法
        logout, // 核心方法
    };
});