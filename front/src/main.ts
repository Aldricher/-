import { createApp } from 'vue'
import pinia from '@/stores'
import ElementPlus from 'element-plus'
import { ElMessage } from 'element-plus'
import 'element-plus/dist/index.css'
import 'normalize.css'
import * as echarts from 'echarts'
import dayjs from 'dayjs'
import 'virtual:svg-icons-register'
import SvgIcon from '@sky/components/SvgIcon/index.vue'

// hmdp 全局样式
import '@hmdp/assets/css/main.css'

// sky-admin 全局样式
import '@sky/styles/index.scss'
import '@sky/styles/home.scss'
import '@sky/styles/newRJWMsystem.scss'
import '@sky/styles/icon/iconfont.css'

import App from './App.vue'
import router from './router'

const app = createApp(App)

app.use(pinia)
app.use(router)
app.use(ElementPlus)

app.component('svg-icon', SvgIcon)

app.config.globalProperties.$echarts = echarts
app.config.globalProperties.$dayjs = dayjs
app.config.globalProperties.$message = ElMessage

app.mount('#app')