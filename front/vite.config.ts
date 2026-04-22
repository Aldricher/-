import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import { createSvgIconsPlugin } from 'vite-plugin-svg-icons'
import AutoImport from 'unplugin-auto-import/vite'
import Components from 'unplugin-vue-components/vite'
import { ElementPlusResolver } from 'unplugin-vue-components/resolvers'
import path from 'path'

export default defineConfig({
  plugins: [
    vue(),
    // sky-admin 的 SVG 图标
    createSvgIconsPlugin({
      iconDirs: [path.resolve(process.cwd(), 'src/sky-admin/icons/svg')],
      symbolId: 'icon-[name]'
    }),
    // hmdp 的 Element Plus 按需自动导入
    AutoImport({ resolvers: [ElementPlusResolver()] }),
    Components({ resolvers: [ElementPlusResolver()] })
  ],
  resolve: {
    alias: {
      '@': path.resolve(__dirname, 'src'),
      '@hmdp': path.resolve(__dirname, 'src/hmdp'),
      '@sky': path.resolve(__dirname, 'src/sky-admin'),
      'vue': 'vue/dist/vue.esm-bundler.js'
    }
  },
  css: {
    preprocessorOptions: {
      scss: {
        api: 'modern-compiler',
        additionalData: `
          @use "@sky/styles/_variables.scss" as *;
          @use "@sky/styles/_mixins.scss" as *;
        `
      }
    }
  },
  server: {
    host: '127.0.0.1',
    port: 3000,
    strictPort: false,
    proxy: {
      // hmdp 后端：/api → localhost:8080（去掉 /api 前缀）
      '/api': {
        target: 'http://localhost:8080',
        changeOrigin: true,
        rewrite: (p) => p.replace(/^\/api/, '')
      },
      // hmdp 图片
      '/imgs': {
        target: 'http://localhost:8080',
        changeOrigin: true
      },
      '/blogs': {
        target: 'http://localhost:8080',
        changeOrigin: true
      },
      // sky-admin 后端：/sky-api → localhost:8080，rewrite 到 /admin
      '/sky-api': {
        target: 'http://localhost:8080',
        changeOrigin: true,
        rewrite: (p) => p.replace(/^\/sky-api/, '/admin')
      }
    }
  },
  build: {
    sourcemap: true,
    commonjsOptions: { transformMixedEsModules: true }
  }
})
