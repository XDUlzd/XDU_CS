import axios, { type AxiosError } from 'axios'; // 导入 AxiosError 类型
import { ElMessage } from 'element-plus';
import { useAuthStore } from '@/stores/auth';
import router from '@/router'; // 导入 router 实例用于 401 跳转

const request = axios.create({
  baseURL: 'http://localhost:8080',
  timeout: 10000,
});

// 请求拦截器 - 自动添加token
request.interceptors.request.use(
  (config) => {
    // ⚠️ 修正：在 Vue Router 钩子外部，必须在函数内部调用 useAuthStore() 获取 store 实例
    const authStore = useAuthStore();
    if (authStore.token) {
      config.headers.Authorization = `Bearer ${authStore.token}`;
    }
    return config;
  },
  (error) => {
    return Promise.reject(error);
  }
);

// 响应拦截器 - 统一错误处理
request.interceptors.response.use(
  (response) => {
    // 处理后端自定义的状态码（Code 200 成功，非 200 业务失败）
    const res = response.data;
    
    if (res.code === 200) {
      return res;
    } else {
      ElMessage.error(res.message || '业务操作失败');
      return Promise.reject(new Error(res.message || '业务操作失败'));
    }
  },
  // 处理 HTTP 状态码错误 (4xx, 5xx)
  (error: AxiosError) => {
    // ⚠️ 关键改进点：处理 401 未授权
    if (error.response && error.response.status === 401) {
      const authStore = useAuthStore();
      
      // 提示用户 Token 失效
      ElMessage.warning('认证信息已失效，请重新登录。');
      
      // 清除本地状态并强制跳转到登录页
      authStore.clearAuth(); 
      router.push('/login');
      
      // 阻止错误继续传播
      return Promise.reject(error);
    }
    
    // 其他 HTTP 错误（如 500、网络中断等）
    let errorMessage = '请求失败：未知错误';
    if (error.response) {
      errorMessage = `服务器错误 (${error.response.status})：${error.response.statusText}`;
    } else if (error.request) {
      errorMessage = '请求未发送：网络中断或服务器无响应';
    } else {
      errorMessage = error.message;
    }

    ElMessage.error(errorMessage);
    return Promise.reject(error);
  }
);

export default request;