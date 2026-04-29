import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import { resolve } from 'path'

// https://vitejs.dev/config/
export default defineConfig({
  plugins: [vue()],
  resolve: {
    alias: {
      '@': resolve(__dirname, 'src'),
      '~': resolve(__dirname, 'node_modules')
    }
  },
  server: {
    port: 5173, // 开发服务器端口
    host: '0.0.0.0',
    proxy: {
      // 开发环境代理：保留 /api 前缀，与后端 Controller 路径一致
      '/api': {
        target: 'http://localhost:8080',
        changeOrigin: true
      },
      // 与 SecurityConfig 中 /uploads/** 静态资源一致，便于本地预览上传图片
      '/uploads': {
        target: 'http://localhost:8080',
        changeOrigin: true
      }
    }
  },
  css: {
    // 移除 preprocessorOptions 中的自动导入配置，避免 Sass 警告
    // preprocessorOptions: {
    //   scss: {
    //     additionalData: `@import "@/assets/styles/variables.scss";`
    //   }
    // }
  },
  build: {
    outDir: 'dist',
    assetsDir: 'assets',
    sourcemap: false,
    rollupOptions: {
      output: {
        chunkFileNames: 'js/[name]-[hash].js',
        entryFileNames: 'js/[name]-[hash].js',
        assetFileNames: '[ext]/[name]-[hash].[ext]'
      }
    }
  }
})