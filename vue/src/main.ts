

import { createApp } from 'vue'
import App from './App.vue'
import router from './router'
import ElementPlus from 'element-plus'
import 'element-plus/dist/index.css'
import 'element-plus/theme-chalk/dark/css-vars.css'
import { applyTheme, getStoredTheme } from './utils/theme'

const app = createApp(App)

applyTheme(getStoredTheme())
app.use(router)
app.use(ElementPlus)
app.mount('#app')
