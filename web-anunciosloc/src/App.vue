<template>
  <v-app class="bg-baseline">
    <template v-if="autenticado && route.path !== '/login'">
      <v-app-bar app elevation="0" class="top-nav px-4 px-md-6">
        <router-link to="/" class="nav-logo d-flex align-center mr-4 text-decoration-none">
          <img src="/logo.png" alt="AnunciosLoc" class="brand-logo" />
        </router-link>

        <nav class="nav-links d-none d-lg-flex align-center ga-1">
          <v-btn
            v-for="item in navItems"
            :key="item.to"
            :to="item.to"
            :prepend-icon="item.icon"
            variant="text"
            rounded="lg"
            class="nav-link-btn"
            :class="{ 'nav-link-active': isActive(item.to) }"
          >
            {{ item.title }}
          </v-btn>
        </nav>

        <v-menu v-model="mobileMenu" location="bottom" class="d-lg-none">
          <template #activator="{ props }">
            <v-btn
              v-bind="props"
              icon="mdi-menu"
              variant="text"
              color="primary"
              class="d-lg-none ml-2"
            />
          </template>
          <v-list nav density="compact" class="mobile-nav-list rounded-lg">
            <v-list-item
              v-for="item in navItems"
              :key="item.to"
              :to="item.to"
              :prepend-icon="item.icon"
              :title="item.title"
              :active="isActive(item.to)"
              color="primary"
              rounded="lg"
              @click="mobileMenu = false"
            />
          </v-list>
        </v-menu>

        <v-spacer />
         <div class="d-flex flex-wrap gap-3">
              <v-btn
                variant="flat"
                color="info"
                prepend-icon="mdi-pulse"
                class="rounded-lg px-6"
                @click="pingServer"
              >
                Testar Servidor
              </v-btn>
              
              <v-btn
                variant="tonal"
                color="error"
                prepend-icon="mdi-trash-can-outline"
                class="rounded-lg px-9"
                @click="clearAll"
              >
               Resetar Dados
              </v-btn>
            </div>

            <v-expand-transition>
              <div v-if="pingResult" class="mt-4">
                <v-alert
                  :type="pingResult.includes('Erro') ? 'error' : 'success'"
                  variant="tonal"
                  rounded="lg"
                  density="compact"
                  border="start"
                >
                  {{ pingResult }}
                </v-alert>
              </div>
            </v-expand-transition>

        <!--v-btn
          icon="mdi-theme-light-dark"
          variant="text"
          color="primary"
          class="mr-1"
          @click="toggleTheme"
        /-->

        <v-btn
          variant="tonal"
          color="error"
          prepend-icon="mdi-logout"
          rounded="lg"
          size="small"
          class="d-none d-sm-flex font-weight-medium logout-btn"
          @click="logout"
        >
          Sair
        </v-btn>

        <v-btn
          icon="mdi-logout"
          variant="text"
          color="error"
          class="d-sm-none"
          @click="logout"
        />

        <v-avatar size="36" class="ml-2 elevation-1">
          <v-img src="/user-icon.png" alt="Admin" />
        </v-avatar>
      </v-app-bar>
    </template>

    <v-main :class="route.path === '/login' ? 'login-main' : 'app-main'">
      <v-container fluid :class="route.path === '/login' ? 'pa-0' : 'pa-6 fade-in-content'">
        <router-view />
      </v-container>
    </v-main>
  </v-app>
</template>

<script setup>
import { ref, watch } from 'vue'
import { useTheme } from 'vuetify'
import { useRouter, useRoute } from 'vue-router'
import api from '@/services/AnunciosLocService'

const theme = useTheme()
const router = useRouter()
const route = useRoute()
const mobileMenu = ref(false)
const pingResult = ref('')


const navItems = [
  { to: '/', title: 'Dashboard', icon: 'mdi-view-dashboard-outline' },
  { to: '/estatisticas', title: 'Estatísticas', icon: 'mdi-chart-box-outline' },
  { to: '/infraestruturas', title: 'Infraestruturas', icon: 'mdi-server-network' },
  { to: '/mensagens', title: 'Anúncios', icon: 'mdi-post-outline' },
  { to: '/utilizadores', title: 'Utilizadores', icon: 'mdi-account-group-outline' },
  { to: '/locais', title: 'Locais', icon: 'mdi-map-marker-outline' },

]

const autenticado = ref(sessionStorage.getItem('autenticado') === 'true')

function isActive(path) {
  if (path === '/') return route.path === '/'
  return route.path.startsWith(path)
}

function toggleTheme() {
  theme.global.name.value = theme.global.current.value.dark ? 'light' : 'dark'
}

function logout() {
  sessionStorage.removeItem('autenticado')
  autenticado.value = false
  router.push('/login')
}
async function pingServer() {
  pingResult.value = 'A contactar servidor...'
  try {
    const result = await api.ping()
    pingResult.value = result
  } catch (err) {
    pingResult.value = 'Erro ao executar ping'
  }
}

async function clearAll() {
  if (confirm('Atenção: Isto irá apagar todos os dados. Continuar?')) {
    await api.clearAll()
    await carregarEstatisticas()
    pingResult.value = 'Sistema reiniciado com sucesso'
  }
}

watch(route, () => {
  autenticado.value = sessionStorage.getItem('autenticado') === 'true'
}, { immediate: true })
</script>

<style scoped>
.top-nav {
  background: rgba(18, 18, 18, 0.85) !important;
  backdrop-filter: blur(16px);
  border-bottom: 1px solid rgba(0, 229, 255, 0.12) !important;
}

.v-theme--light .top-nav {
  background: rgba(255, 255, 255, 0.9) !important;
  border-bottom: 1px solid rgba(13, 71, 161, 0.1) !important;
}

.brand-logo {
  height: 36px;
  width: auto;
  object-fit: contain;
  filter: drop-shadow(0 0 8px var(--brand-glow));
}

.nav-link-btn {
  font-weight: 500;
  letter-spacing: 0.02em;
  transition: all 0.25s ease;
  text-transform: none;
}

.nav-link-active {
  color: rgb(var(--v-theme-primary)) !important;
  background: rgba(0, 229, 255, 0.08) !important;
  box-shadow: inset 0 -2px 0 rgb(var(--v-theme-primary));
}

.nav-link-btn:hover:not(.nav-link-active) {
  background: rgba(0, 229, 255, 0.05) !important;
}

.mobile-nav-list {
  min-width: 220px;
}

.app-main {
  background: rgb(var(--v-theme-background));
}

.login-main {
  background: transparent;
}

.logout-btn {
  transition: all 0.2s ease;
}

.logout-btn:hover {
  transform: translateY(-1px);
}

.fade-in-content {
  animation: fadeInUp 0.5s ease-in-out;
}

@keyframes fadeInUp {
  from {
    opacity: 0;
    transform: translateY(10px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}
</style>
