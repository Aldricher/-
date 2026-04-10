import { createPinia } from 'pinia'
import persist from 'pinia-plugin-persistedstate'

const pinia = createPinia()
pinia.use(persist)

export default pinia

// 重新导出两个子项目的 store，方便外部直接从这里引入
export * from '@hmdp/stores/modules/user'