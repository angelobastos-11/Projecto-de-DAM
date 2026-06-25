<template>
  <v-card class="elevation-1 rounded-xl border-0 overflow-hidden">
    <v-card-title class="d-flex flex-column flex-sm-row align-sm-center justify-space-between px-6 py-4 bg-surface gap-3">
      <div class="d-flex align-center">
        <v-icon color="primary" icon="mdi-account-group-outline" class="mr-3"></v-icon>
        <span class="text-h6 font-weight-bold text-secondary">Utilizadores Registados</span>
      </div>
      
      <v-spacer class="d-none d-sm-block"></v-spacer>

      <v-text-field
        v-model="search"
        prepend-inner-icon="mdi-magnify"
        label="Pesquisar utilizador..."
        variant="solo-filled"
        flat
        density="compact"
        rounded="lg"
        hide-details
        style="max-width: 300px; width: 100%;"
      ></v-text-field>
    </v-card-title>

    <v-divider class="opacity-40"></v-divider>

    <v-card-text class="pa-0">
      <v-data-table
        :headers="headers"
        :items="utilizadores"
        :search="search"
        item-key="email"
        class="custom-table"
        hover
      >
        <template v-slot:item.email="{ item }">
          <span class="font-weight-medium text-secondary">{{ item.email }}</span>
        </template>

        <template v-slot:item.saldo="{ item }">
          <v-chip
            :color="item.saldo >= 0 ? 'success' : 'error'"
            :variant="item.saldo >= 0 ? 'tonal' : 'flat'"
            size="small"
            class="font-weight-bold"
            :prepend-icon="item.saldo >= 0 ? 'mdi-cash-plus' : 'mdi-cash-minus'"
          >
            {{ item.saldo?.toFixed(2) }} &nbsp; <v-icon>mdi-trophy</v-icon>
          </v-chip>
        </template>

        <template v-slot:item.senhaHash="{ item }">
          <div class="d-flex align-center gap-2">
            <span class="text-mono font-weight-medium" :class="item.showPassword ? 'text-primary' : 'text-medium-emphasis'">
              {{ item.showPassword ? item.senhaHash : '••••••••••••••••' }}
            </span>
            
            <v-spacer></v-spacer>

            <v-btn
              :icon="item.showPassword ? 'mdi-eye-off-outline' : 'mdi-eye-outline'"
              variant="text"
              density="comfortable"
              size="small"
              :color="item.showPassword ? 'secondary' : 'primary'"
              class="ml-2"
              @click="togglePasswordVisibility(item)"
            ></v-btn>
          </div>
        </template>
      </v-data-table>
    </v-card-text>
  </v-card>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import api from '@/services/AnunciosLocService'

const search = ref('')
const utilizadores = ref([])

const headers = [
  { title: 'E-mail do Utilizador', value: 'email', align: 'start' },
  { title: 'Saldo Actual', value: 'saldo', width: '150px' },
  { title: 'Senha (Hash de Segurança)', value: 'senhaHash', sortable: false, width: '320px' }
]

onMounted(async () => {
  try {
    const lista = await api.listarUtilizadores()
    // Injetamos a propriedade reativa 'showPassword: false' em cada utilizador vindo da API
    utilizadores.value = lista.map(user => ({
      ...user,
      showPassword: false
    }))
  } catch (err) {
    console.error(err)
  }
})

// Função para alternar a visibilidade da hash apenas na linha clicada
function togglePasswordVisibility(item) {
  item.showPassword = !item.showPassword
}
</script>

<style scoped>
/* Customização fina da tabela */
.custom-table :deep(th) {
  font-weight: 600 !important;
  color: rgba(0, 0, 0, 0.6) !important;
  text-transform: uppercase;
  font-size: 0.75rem !important;
  letter-spacing: 0.5px;
}

.custom-table :deep(td) {
  height: 60px !important;
}

/* Fonte ideal para códigos, tokens e hashes de segurança */
.text-mono {
  font-family: 'Space Mono', 'Courier New', Courier, monospace;
  font-size: 0.85rem;
  letter-spacing: 0.5px;
}

/* Espaçamento auxiliar */
.gap-2 {
  gap: 8px;
}
.gap-3 {
  gap: 12px;
}
</style>