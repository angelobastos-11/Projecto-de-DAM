import { createRouter, createWebHistory } from 'vue-router'
import Dashboard from '../views/Dashboard.vue'
import Infraestruturas from '../views/Infraestruturas.vue'
import Locais from '../views/Locais.vue'
import Estatisticas from '../views/Estatisticas.vue'
import Utilizadores from '@/views/Utilizadores.vue'
import Mensagem  from '@/views/Mensagens.vue'
import Login from '@/views/Login.vue'   

const routes = [
  { path: '/login', name: 'Login', component: Login },  // Rota pública
  { path: '/', name: 'Dashboard', component: Dashboard },
  { path: '/infraestruturas', name: 'Infraestruturas', component: Infraestruturas },
  { path: '/locais', name: 'Locais', component: Locais },
  { path: '/estatisticas', name: 'Estatisticas', component: Estatisticas },
  { path: '/mensagens', name: 'Mensagens', component: Mensagem },
  { path: '/utilizadores', name: 'Utilizadores', component: Utilizadores }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  const publicPages = ['/login']
  const authRequired = !publicPages.includes(to.path)
  const loggedIn = sessionStorage.getItem('autenticado')
  if (authRequired && !loggedIn) {
    return next('/login')
  }
  next()
})

export default router