<template>
  <v-card class="elevation-1 rounded-xl border-0 overflow-hidden">
    <v-card-title class="d-flex flex-column flex-sm-row align-sm-center justify-space-between px-6 py-4 bg-surface gap-3">
      <div class="d-flex align-center">
        <v-icon color="primary" icon="mdi-bullhorn-outline" class="mr-3"></v-icon>
        <span class="text-h6 font-weight-bold text-secondary">Todos os Anúncios</span>
      </div>

      <v-spacer class="d-none d-sm-block"></v-spacer>

      <v-text-field
        v-model="search"
        prepend-inner-icon="mdi-magnify"
        label="Pesquisar anúncios..."
        variant="solo-filled"
        flat
        density="compact"
        rounded="lg"
        hide-details
        style="max-width: 320px; width: 100%;"
      ></v-text-field>
    </v-card-title>

    <v-divider class="opacity-40"></v-divider>

    <v-card-text class="pa-0">
      <v-data-table
        :headers="headers"
        :items="mensagens"
        :search="search"
        item-key="id"
        class="custom-table"
        hover
      >
        <template v-slot:item.conteudo="{ item }">
          <div class="text-body-2 font-weight-medium text-secondary message-text pr-4">
            {{ item.conteudo }}
          </div>
        </template>

        <template v-slot:item.autorEmail="{ item }">
          <div class="d-flex align-center">
            <v-icon size="small" color="medium-emphasis" icon="mdi-account-circle-outline" class="mr-2"></v-icon>
            <span class="text-body-2 text-medium-emphasis">{{ item.autorEmail }}</span>
          </div>
        </template>

        <template v-slot:item.localNome="{ item }">
          <v-chip color="secondary" variant="tonal" size="small" prepend-icon="mdi-map-marker-outline">
            {{ item.localNome || 'Não atribuído' }}
          </v-chip>
        </template>

        <template v-slot:item.dataPublicacao="{ item }">
          <div class="d-flex flex-column text-left">
            <span class="text-body-2 font-weight-medium text-secondary">
              {{ formatarData(item.dataPublicacao).split(' ')[0] }}
            </span>
            <span class="text-caption text-medium-emphasis mt-n1">
              {{ formatarData(item.dataPublicacao).split(' ')[1] || '' }}
            </span>
          </div>
        </template>

        <template v-slot:item.pontosPremio="{ item }">
          <v-chip
            color="success"
            variant="flat"
            size="small"
            class="font-weight-black text-mono"
            prepend-icon="mdi-star-circle-outline"
          >
            +{{ item.pontosPremio }} pts
          </v-chip>
        </template>
      </v-data-table>
    </v-card-text>
  </v-card>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import api from '@/services/AnunciosLocService'

const search = ref('')
const mensagens = ref([])

const headers = [
  { title: 'Conteúdo do Anúncio', value: 'conteudo', align: 'start', sortable: false },
  { title: 'Autor', value: 'autorEmail', width: '220px' },
  { title: 'Localização', value: 'localNome', width: '180px' },
  { title: 'Data de Publicação', value: 'dataPublicacao', width: '160px' },
  { title: 'Recompensa', value: 'pontosPremio', align: 'end', width: '130px' }
]

function formatarData(timestamp) {
  if (!timestamp) return 'N/A'
  // Garante a conversão caso venha como string ou número
  const ts = typeof timestamp === 'string' ? parseInt(timestamp) : timestamp
  const date = new Date(ts)
  return date.toLocaleString('pt-PT', {
    day: '2-digit',
    month: '2-digit',
    year: 'numeric',
    hour: '2-digit',
    minute: '2-digit'
  })
}

onMounted(async () => {
  try {
    const msgs = await api.listarMensagens()
    mensagens.value = msgs
  } catch (err) {
    console.error(err)
  }
})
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
  padding-top: 12px !important;
  padding-bottom: 12px !important;
  height: auto !important;
  min-height: 64px;
}

/* Evita que textos gigantes de anúncios quebrem o layout horizontal */
.message-text {
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  text-overflow: ellipsis;
  max-width: 450px;
  line-height: 1.4;
}

.text-mono {
  font-family: 'Space Mono', 'Courier New', Courier, monospace;
}

.gap-3 {
  gap: 12px;
}
</style>