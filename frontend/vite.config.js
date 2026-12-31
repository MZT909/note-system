import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'

// 开发环境下把 /api 请求代理到后端 Spring Boot 服务
export default defineConfig({
  plugins: [vue()],
  server: {
    port: 5173,
    proxy: {
      '/api': {
        target: 'http://localhost:8080',
        changeOrigin: true
      }
    }
  }
})
