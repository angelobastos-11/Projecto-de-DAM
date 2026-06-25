<template>
  <div>
    <v-card class="elevation-1 rounded-xl border-0 overflow-hidden">
      <v-card-title class="d-flex align-center justify-between px-6 py-4 bg-surface">
        <div class="d-flex align-center">
          <v-icon color="primary" icon="mdi-server-network" class="mr-3"></v-icon>
          <span class="text-h6 font-weight-bold text-secondary">Infraestruturas</span>
        </div>
        <v-spacer></v-spacer>
        <v-chip color="primary" variant="tonal" size="small" class="font-weight-medium">
          {{ infraestruturas.length }} Total
        </v-chip>
      </v-card-title>

      <v-divider class="opacity-40"></v-divider>

      <v-card-text class="pa-0">
        <v-data-table
          :headers="headers"
          :items="infraestruturas"
          item-key="id"
          class="custom-table"
          hover
        >
          <template v-slot:item.premioEntrega="{ item }">
            <v-chip color="success" variant="flat" size="small" class="font-weight-bold">
              {{ item.premioEntrega }}&nbsp;<v-icon>mdi-trophy</v-icon>
            </v-chip>
          </template>

          <template v-slot:item.conexoesAtuais="{ item }">
            <div class="d-flex align-center">
              <v-progress-linear
                :model-value="(item.conexoesAtuais / item.capacidade) * 100"
                color="primary"
                height="6"
                rounded
                class="mr-2"
                style="width: 60px;"
              ></v-progress-linear>
              <span class="text-caption text-medium-emphasis">{{ item.conexoesAtuais }}</span>
            </div>
          </template>

          <template v-slot:item.acao="{ item }">
            <v-btn
              size="small"
              color="primary"
              variant="tonal"
              prepend-icon="mdi-eye-outline"
              class="rounded-lg font-weight-medium action-btn"
              @click="verDetalhes(item)"
            >
              Detalhes
            </v-btn>
          </template>
        </v-data-table>
      </v-card-text>
    </v-card>

    <v-dialog v-model="dialogDetalhes" max-width="500px" transition="dialog-bottom-transition">
      <v-card class="rounded-xl overflow-hidden dialog-modern">
        <v-card-title class="d-flex align-center justify-space-between pa-5 bg-primary text-white">
          <div class="d-flex align-center">
            <v-icon icon="mdi-information-outline" class="mr-2"></v-icon>
            <span class="font-weight-bold text-h6">Detalhes da Infraestrutura</span>
          </div>
          <v-btn icon="mdi-close" variant="text" color="white" @click="dialogDetalhes = false"></v-btn>
        </v-card-title>

        <v-card-text class="pa-6 bg-baseline">
          <v-row dense>
            <v-col cols="12" class="mb-2">
              <div class="text-caption text-medium-emphasis">ID do Sistema</div>
              <div class="text-body-1 font-weight-bold text-mono">#{{ itemSelecionado.id }}</div>
            </v-col>

            <v-col cols="12" class="mb-4">
              <v-card variant="flat" color="grey-lighten-4" class="pa-3 rounded-lg dark-card">
                <div class="text-caption text-medium-emphasis">Nome da Infraestrutura</div>
                <div class="text-h6 font-weight-bold text-primary">{{ itemSelecionado.nome }}</div>
              </v-card>
            </v-col>

            <v-col cols="6" class="pr-2">
              <div class="d-flex align-center mb-1">
                <v-icon size="small" color="secondary" icon="mdi-database-outline" class="mr-1"></v-icon>
                <span class="text-caption text-medium-emphasis">Capacidade Máx.</span>
              </div>
              <div class="text-body-1 font-weight-bold">{{ itemSelecionado.capacidade }} unidades</div>
            </v-col>

            <v-col cols="6" class="pl-2">
              <div class="d-flex align-center mb-1">
                <v-icon size="small" color="secondary" icon="mdi-lan-connect" class="mr-1"></v-icon>
                <span class="text-caption text-medium-emphasis">Conexões Actuais</span>
              </div>
              <div class="text-body-1 font-weight-bold">{{ itemSelecionado.conexoesAtuais }} activas</div>
            </v-col>

            <v-col cols="12" class="my-3">
              <v-divider></v-divider>
            </v-col>

            <v-col cols="12">
              <div class="d-flex align-center justify-space-between pa-3 rounded-lg bg-success-lighten-5 border-success">
                <div class="d-flex align-center">
                  <v-icon color="success" icon="mdi-cash-marker" class="mr-2"></v-icon>
                  <span class="text-body-2 font-weight-medium text-success-darken-3">Prémio de Entrega</span>
                </div>
                <div class="text-h6 font-weight-black text-success">
                  {{ itemSelecionado.premioEntrega }} <v-icon>mdi-trophy</v-icon>
                </div>
              </div>
            </v-col>
          </v-row>
        </v-card-text>

        <v-card-actions class="pa-4 justify-end bg-grey-lighten-5 dark-actions">
          <v-btn
            color="secondary"
            variant="flat"
            class="rounded-lg px-5 font-weight-medium"
            @click="dialogDetalhes = false"
          >
            Fechar
          </v-btn>
        </v-card-actions>
      </v-card>
    </v-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import api from '@/services/AnunciosLocService'

const headers = [
  { title: 'ID', value: 'id', align: 'start', sortable: true },
  { title: 'Nome', value: 'nome', fontClass: 'font-weight-bold' },
  { title: 'Capacidade', value: 'capacidade' },
  { title: 'Conexões (Uso)', value: 'conexoesAtuais' },
  { title: 'Prémio', value: 'premioEntrega' },
  { title: 'Ações', value: 'acao', sortable: false, align: 'end' }
]

const infraestruturas = ref([])

// Estados para controlo da Modal
const dialogDetalhes = ref(false)
const itemSelecionado = ref({})

onMounted(async () => {
  try {
    const result = await api.listarInfraestruturas(-8.8383, 13.2344, 3)
    infraestruturas.value = result
  } catch (err) {
    console.error(err)
  }
})

// Abre a modal e injeta os dados do item clicado
function verDetalhes(item) {
  itemSelecionado.value = item
  dialogDetalhes.value = true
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
  font-size: 0.875rem !important;
  height: 56px !important;
}

/* Transição do botão de ação */
.action-btn {
  transition: all 0.2s ease;
}
.action-btn:hover {
  transform: scale(1.03);
}

/* Estilos de apoio para a Modal */
.text-mono {
  font-family: 'Courier New', Courier, monospace;
  letter-spacing: 1px;
}

.bg-success-lighten-5 {
  background-color: rgba(76, 175, 80, 0.08);
}
.border-success {
  border: 1px solid rgba(76, 175, 80, 0.2);
}

/* Ajustes finos para Modo Escuro se aplicável */
.v-theme--dark .dark-card {
  background-color: #2a2a3a !important;
}
.v-theme--dark .dark-actions {
  background-color: #1a1a24 !important;
}
</style>