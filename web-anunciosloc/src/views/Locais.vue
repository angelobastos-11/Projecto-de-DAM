<template>
  <v-row class="match-height">
    <v-col cols="12" lg="4">
      <v-card class="elevation-1 rounded-xl border-0 sticky-card">
        <v-card-title class="d-flex align-center px-6 py-4 bg-surface">
          <v-icon color="primary" icon="mdi-map-marker-plus-outline" class="mr-3"></v-icon>
          <span class="text-h6 font-weight-bold text-secondary">Novo Local</span>
        </v-card-title>

        <v-divider class="opacity-40"></v-divider>

        <v-card-text class="pa-6">
          <v-form @submit.prevent="criarLocal">
            <v-text-field
              label="Nome do Local"
              v-model="novoLocal.nome"
              prepend-inner-icon="mdi-format-title"
              variant="outlined"
              density="comfortable"
              class="mb-2"
              color="primary"
              rounded="lg"
              required
            />

            <v-row dense>
              <v-col cols="12" sm="6">
                <v-text-field
                  label="Latitude"
                  v-model.number="novoLocal.latitude"
                  type="number"
                  step="any"
                  prepend-inner-icon="mdi-compass-outline"
                  variant="outlined"
                  density="comfortable"
                  class="mb-2"
                  color="primary"
                  rounded="lg"
                  required
                />
              </v-col>
              <v-col cols="12" sm="6">
                <v-text-field
                  label="Longitude"
                  v-model.number="novoLocal.longitude"
                  type="number"
                  step="any"
                  prepend-inner-icon="mdi-compass-outline"
                  variant="outlined"
                  density="comfortable"
                  class="mb-2"
                  color="primary"
                  rounded="lg"
                  required
                />
              </v-col>
            </v-row>

            <v-select
              label="Infraestrutura Vinculada"
              :items="infraOptions"
              item-title="nome"
              item-value="id"
              v-model="novoLocal.infraestruturaId"
              prepend-inner-icon="mdi-server-network"
              variant="outlined"
              density="comfortable"
              class="mb-4"
              color="primary"
              rounded="lg"
              required
            >
              <template v-slot:item="{ props, item }">
                <v-list-item v-bind="props" prepend-icon="mdi-source-repository-outline"></v-list-item>
              </template>
            </v-select>

            <v-btn
              type="submit"
              color="success"
              variant="flat"
              block
              size="large"
              prepend-icon="mdi-plus"
              class="rounded-lg font-weight-bold elevation-1 submit-btn"
            >
              Criar Local
            </v-btn>
          </v-form>
        </v-card-text>
      </v-card>
    </v-col>

    <v-col cols="12" lg="8">
      <v-card class="elevation-1 rounded-xl border-0 overflow-hidden">
        <v-card-title class="d-flex align-center justify-space-between px-6 py-4 bg-surface">
          <div class="d-flex align-center">
            <v-icon color="primary" icon="mdi-map-marker-multiple-outline" class="mr-3"></v-icon>
            <span class="text-h6 font-weight-bold text-secondary">Locais Registados</span>
          </div>
          <v-chip color="primary" variant="tonal" size="small" class="font-weight-medium">
            {{ locais.length }} Ativos
          </v-chip>
        </v-card-title>

        <v-divider class="opacity-40"></v-divider>

        <v-card-text class="pa-0">
          <v-data-table
            :headers="locaisHeaders"
            :items="locais"
            class="custom-table"
            hover
          >
            <template v-slot:item.nome="{ item }">
              <span class="font-weight-bold text-secondary">{{ item.nome }}</span>
            </template>

            <template v-slot:item.infraestruturaId="{ item }">
              <v-chip color="secondary" variant="outlined" size="small" prepend-icon="mdi-server">
                ID: {{ item.infraestruturaId }}
              </v-chip>
            </template>

            <template v-slot:item.coordenadas="{ item }">
              <v-chip
                color="info"
                variant="tonal"
                size="small"
                prepend-icon="mdi-earth"
                class="font-weight-medium text-mono"
              >
                {{ item.coordenadas }}
              </v-chip>
            </template>
          </v-data-table>
        </v-card-text>
      </v-card>
    </v-col>
  </v-row>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import api from '@/services/AnunciosLocService'

const novoLocal = ref({ nome: '', latitude: 0, longitude: 0, infraestruturaId: '' })
const infraOptions = ref([])
const locais = ref([])

const locaisHeaders = [
  { title: 'Nome do Local', value: 'nome', align: 'start' },
  { title: 'Infraestrutura (ID)', value: 'infraestruturaId' },
  { title: 'Coordenadas (Lat, Lng)', value: 'coordenadas', align: 'end', sortable: false }
]

// Função isolada para evitar duplicação de código ao atualizar dados
async function carregarDados() {
  try {
    const infraList = await api.listarInfraestruturas(-8.8383, 13.2344, 3)
    infraOptions.value = infraList

    let todosLocais = []
    for (const infra of infraList) {
      const locaisInfra = await api.listarLocaisDaInfra(infra.id)
      // Mapeia garantindo que a propriedade dinâmica 'coordenadas' exista se necessário,
      // ou apenas injeta latitude/longitude direto para o template ler
      todosLocais.push(...locaisInfra)
    }
    locais.value = todosLocais
  } catch (err) {
    console.error(err)
  }
}

onMounted(() => {
  carregarDados()
})

async function criarLocal() {
  try {
    await api.criarLocal(novoLocal.value)
    await carregarDados() // Atualiza a tabela de forma limpa
    
    // Faz reset ao formulário de forma amigável
    novoLocal.value = { nome: '', latitude: 0, longitude: 0, infraestruturaId: '' }
  } catch (err) {
    console.error(err)
  }
}
</script>

<style scoped>
/* Mantém o formulário fixo ao fazer scroll na tabela longa */
@media (min-width: 1280px) {
  .sticky-card {
    position: sticky;
    top: 84px;
  }
}

/* Customização fina da tabela */
.custom-table :deep(th) {
  font-weight: 600 !important;
  color: rgba(0, 0, 0, 0.6) !important;
  text-transform: uppercase;
  font-size: 0.75rem !important;
  letter-spacing: 0.5px;
}

.custom-table :deep(td) {
  height: 56px !important;
}

/* Efeito sutil no botão principal */
.submit-btn {
  transition: transform 0.2s ease, box-shadow 0.2s ease;
}
.submit-btn:hover {
  transform: translateY(-1px);
  box-shadow: 0 4px 12px rgba(76, 175, 80, 0.3) !important;
}

.text-mono {
  font-family: 'Courier New', Courier, monospace;
}
</style>