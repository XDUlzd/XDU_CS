// vite.config.ts

import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import * as path from 'path' // 导入 path 模块

// https://vite.dev/config/
export default defineConfig({
  plugins: [vue()],
  
  // 🚀 修复路径别名问题的关键配置
  resolve: {
    alias: {
      // 定义 @ 别名指向项目的 src 目录
      '@': path.resolve(__dirname, './src'), 
    },
  },
})