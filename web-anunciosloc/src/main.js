import { createApp } from 'vue'
import App from './App.vue'
import router from './router'
import 'vuetify/styles'
import { createVuetify } from 'vuetify'
import * as components from 'vuetify/components'
import * as directives from 'vuetify/directives'
import '@mdi/font/css/materialdesignicons.css'
import './assets/theme.css'

const vuetify = createVuetify({
  components,
  directives,
  theme: {
    defaultTheme: 'dark',
    themes: {
      dark: {
        dark: true,
        colors: {
          background: '#121212',
          surface: '#1a1a2e',
          'surface-bright': '#222236',
          primary: '#00E5FF',
          secondary: '#0D47A1',
          accent: '#00838F',
          error: '#FF5252',
          info: '#29B6F6',
          success: '#00E676',
          warning: '#FFD740',
        },
      },
      light: {
        dark: false,
        colors: {
          background: '#f0f4f8',
          surface: '#ffffff',
          primary: '#00B8D4',
          secondary: '#0D47A1',
          accent: '#00838F',
        },
      },
    },
  },
})

const app = createApp(App)
app.use(router)
app.use(vuetify)
app.mount('#app')
