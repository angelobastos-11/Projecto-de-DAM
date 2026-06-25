<template>
  <div class="login-page">
    <div class="login-bg">
      <div class="orb orb-teal" />
      <div class="orb orb-blue" />
    </div>

    <div class="login-content d-flex align-center justify-center">
      <v-card width="420" max-width="92vw" class="login-card elevation-0 rounded-xl">
        <div class="d-flex justify-center pt-8 pb-2">
          <img src="../assets/logoapp.png" alt="AnunciosLoc" class="brand-logo" />
        </div>

        <v-card-text class="px-8 pb-8 pt-2">
          <h1 class="text-h5 font-weight-bold text-center mb-1 login-title">
            Bem-vindo
          </h1>
          <p class="text-body-2 text-center text-medium-emphasis mb-6">
            Inicie sessão na área de administração
          </p>

          <v-expand-transition>
            <v-alert
              v-if="erroLogin"
              type="error"
              variant="tonal"
              density="compact"
              rounded="lg"
              class="mb-4"
              closable
              @click:close="erroLogin = false"
            >
              Credenciais inválidas. Tente novamente.
            </v-alert>
          </v-expand-transition>

          <v-form @submit.prevent="login">
            <v-text-field
              v-model="username"
              label="Utilizador"
              prepend-inner-icon="mdi-account-outline"
              variant="solo-filled"
              flat
              density="comfortable"
              color="primary"
              rounded="lg"
              class="login-field mb-3"
              hide-details="auto"
              required
            />

            <v-text-field
              v-model="password"
              label="Senha"
              prepend-inner-icon="mdi-lock-outline"
              :append-inner-icon="showPassword ? 'mdi-eye-off-outline' : 'mdi-eye-outline'"
              :type="showPassword ? 'text' : 'password'"
              variant="solo-filled"
              flat
              density="comfortable"
              color="primary"
              rounded="lg"
              class="login-field mb-5"
              hide-details="auto"
              required
              @click:append-inner="showPassword = !showPassword"
            />

            <v-btn
              type="submit"
              color="primary"
              variant="flat"
              block
              size="large"
              :loading="loading"
              rounded="lg"
              class="submit-btn font-weight-bold text-body-1"
            >
              Entrar
            </v-btn>
          </v-form>
        </v-card-text>

        <div class="text-center pb-6">
          <span class="text-caption text-medium-emphasis">
            &copy; {{ new Date().getFullYear() }} AnunciosLoc
          </span>
        </div>
      </v-card>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'

const router = useRouter()
const username = ref('')
const password = ref('')
const showPassword = ref(false)
const erroLogin = ref(false)
const loading = ref(false)

function login() {
  erroLogin.value = false
  loading.value = true

  setTimeout(() => {
    if (username.value === 'anunciosloc' && password.value === 'anunciosloc2026') {
      sessionStorage.setItem('autenticado', 'true')
      router.push('/')
    } else {
      loading.value = false
      erroLogin.value = true
    }
  }, 600)
}
</script>

<style scoped>
.login-page {
  position: fixed;
  inset: 0;
  z-index: 100;
  overflow: hidden;
}

.login-bg {
  position: absolute;
  inset: 0;
  background: linear-gradient(145deg, #0a0a0f 0%, #121212 40%, #0d1b2a 100%);
}

.orb {
  position: absolute;
  border-radius: 50%;
  filter: blur(80px);
  opacity: 0.45;
  pointer-events: none;
}

.orb-teal {
  width: 420px;
  height: 420px;
  background: #00E5FF;
  top: -120px;
  right: -80px;
  animation: float 8s ease-in-out infinite;
}

.orb-blue {
  width: 360px;
  height: 360px;
  background: #0D47A1;
  bottom: -100px;
  left: -60px;
  animation: float 10s ease-in-out infinite reverse;
}

@keyframes float {
  0%, 100% { transform: translate(0, 0); }
  50% { transform: translate(20px, -20px); }
}

.login-content {
  position: relative;
  z-index: 1;
  min-height: 100vh;
  padding: 24px;
}

.login-card {
  background: rgba(255, 255, 255, 0.07) !important;
  backdrop-filter: blur(24px);
  -webkit-backdrop-filter: blur(24px);
  border: 1px solid rgba(255, 255, 255, 0.12);
  box-shadow:
    0 8px 32px rgba(0, 0, 0, 0.3),
    0 0 60px rgba(0, 229, 255, 0.06);
}

.brand-logo {
  max-width: 120px;
  height: auto;
  filter: drop-shadow(0 0 16px rgba(0, 229, 255, 0.4));
}

.login-title {
  color: rgba(255, 255, 255, 0.95);
}

.login-field :deep(.v-field) {
  background: rgba(255, 255, 255, 0.06) !important;
  border: 1px solid rgba(255, 255, 255, 0.08);
  transition: border-color 0.2s ease, box-shadow 0.2s ease;
}

.login-field :deep(.v-field--focused) {
  border-color: rgba(0, 229, 255, 0.5);
  box-shadow: 0 0 0 3px rgba(0, 229, 255, 0.12);
}

.login-field :deep(.v-field__input),
.login-field :deep(.v-label) {
  color: rgba(255, 255, 255, 0.85) !important;
}

.submit-btn {
  background: linear-gradient(135deg, #00E5FF 0%, #0D47A1 100%) !important;
  color: #fff !important;
  letter-spacing: 0.04em;
  box-shadow: 0 4px 20px rgba(0, 229, 255, 0.35);
  transition: transform 0.2s ease, box-shadow 0.2s ease;
}

.submit-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 28px rgba(0, 229, 255, 0.45);
}
</style>
