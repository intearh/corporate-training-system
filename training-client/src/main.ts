import { createApp } from 'vue'
import { createPinia } from 'pinia'
import ElementPlus, { ElMessage } from 'element-plus'
import * as ElementPlusIconsVue from '@element-plus/icons-vue'
import piniaPersist from 'pinia-plugin-persist'
import zhCn from 'element-plus/es/locale/lang/zh-cn'
import App from './App.vue'
import router from './router'
import './styles/element/index.scss'

const app = createApp(App)
const pinia = createPinia()

const originalMessageError = ElMessage.error.bind(ElMessage)

ElMessage.error = ((options: any) => {
  if (typeof options === 'string') {
    const message = options.trim()

    if (!message || message === 'No message available') {
      return
    }

    return originalMessageError(message)
  }

  if (options && typeof options === 'object') {
    const rawMessage = typeof options.message === 'string' ? options.message.trim() : ''

    if (!rawMessage || rawMessage === 'No message available') {
      return
    }

    return originalMessageError({
      ...options,
      message: rawMessage,
    })
  }

  return
}) as typeof ElMessage.error

for (const [key, component] of Object.entries(ElementPlusIconsVue)) {
  app.component(key, component)
}

pinia.use(piniaPersist)

app.use(ElementPlus, { locale: zhCn })
app.use(pinia)
app.use(router)
app.mount('#app')
