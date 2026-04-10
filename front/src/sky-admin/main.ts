import { createApp } from 'vue'
import { createPinia } from 'pinia'
import ElementPlus from 'element-plus'
import { ElMessage } from 'element-plus'
import 'element-plus/dist/index.css'
import 'normalize.css'
import * as echarts from 'echarts'
import dayjs from 'dayjs'

import '@sky/styles/element-variables.scss'
import '@sky/styles/index.scss'
import '@sky/styles/home.scss'
import '@sky/styles/newRJWMsystem.scss'
import '@sky/styles/icon/iconfont.css'

import App from '@sky/App.vue'
import router from '@sky/router/index'
import '@sky/permission'

// SVG icons
import 'virtual:svg-icons-register'
import SvgIcon from '@sky/components/SvgIcon/index.vue'

const app = createApp(App)
const pinia = createPinia()

app.use(pinia)
app.use(router)
app.use(ElementPlus)

// 全局注册 SvgIcon 组件
app.component('svg-icon', SvgIcon)

app.config.globalProperties.$echarts = echarts
app.config.globalProperties.$dayjs = dayjs
app.config.globalProperties.$message = ElMessage

app.mount('#app')
