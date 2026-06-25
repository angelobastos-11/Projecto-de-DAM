<template>
  <v-container fluid class="pa-0 fade-in">
    <v-row class="mb-2">
      <v-col cols="12" class="d-flex align-center justify-space-between">
        <div>
          <h1 class="text-h4 font-weight-bold text-secondary mb-1">Painel Administrativo</h1>
          <p class="text-subtitle-1 text-medium-emphasis">Análise Geral dos Dados</p>
        </div>
        <v-btn
          prepend-icon="mdi-refresh"
          variant="tonal"
          color="primary"
          class="rounded-lg"
          @click="carregarEstatisticas"
        >
          Actualizar Dados
        </v-btn>
      </v-col>
    </v-row>

    <v-row>
      <v-col v-for="(card, index) in summaryCards" :key="index" cols="12" sm="6" md="3">
        <v-card class="elevation-1 rounded-xl border-0 pa-2 card-hover">
          <div class="d-flex align-center pa-4">
            <v-avatar :color="card.color" variant="tonal" size="56" class="rounded-lg mr-4">
              <v-icon :icon="card.icon" size="28"></v-icon>
            </v-avatar>
            <div>
              <div class="text-h5 font-weight-black text-secondary">{{ card.value }}</div>
              <div class="text-caption text-uppercase font-weight-bold text-medium-emphasis tracking-wider">
                {{ card.title }}
              </div>
            </div>
          </div>
        </v-card>
      </v-col>
    </v-row>

    <v-row class="mt-4">
      <v-col cols="12" md="7">
        <v-card class="elevation-1 rounded-xl border-0 h-100">
          <v-card-title class="px-6 py-4 font-weight-bold text-secondary">
            <v-icon icon="mdi-chart-bar" class="mr-2" color="primary"></v-icon>
            Locais por Infraestrutura
          </v-card-title>
          <v-divider class="opacity-40"></v-divider>
          <v-card-text class="pa-6">
            <div class="chart-container">
              <canvas ref="barChartCanvas"></canvas>
            </div>
          </v-card-text>
        </v-card>
      </v-col>

      <v-col cols="12" md="5">
        <v-card class="elevation-1 rounded-xl border-0 h-100">
          <v-card-title class="px-6 py-4 font-weight-bold text-secondary">
            <v-icon icon="mdi-chart-donut" class="mr-2" color="primary"></v-icon>
            Anúncios por Infraestrutura
          </v-card-title>
          <v-divider class="opacity-40"></v-divider>
          <v-card-text class="pa-6 d-flex flex-column align-center justify-center">
            <div class="chart-container-pie">
              <canvas ref="pieChartCanvas"></canvas>
            </div>
          </v-card-text>
        </v-card>
      </v-col>
    </v-row>

    <v-row class="mt-4">
      <v-col cols="12">
        <v-card class="elevation-1 rounded-xl border-0 border-s-lg border-primary">
          <v-card-title class="px-6 py-4 font-weight-bold text-secondary">
            Manutenção do Sistema
          </v-card-title>
         
        </v-card>
      </v-col>
    </v-row>
  </v-container>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import api from '@/services/AnunciosLocService'
import { Chart, registerables } from 'chart.js'
Chart.register(...registerables)

// Dados Reativos
const totalMensagens = ref(0)
const totalUtilizadores = ref(0)
const totalLocais = ref(0)
const infraCount = ref(0)
const locaisPorInfra = ref([])
const anunciosPorInfra = ref([])
const pingResult = ref('')

// Referências Gráficos
const barChartCanvas = ref(null)
const pieChartCanvas = ref(null)
let barChart = null
let pieChart = null

// Computada para os cards (facilita o desenho do template)
const summaryCards = computed(() => [
  { title: 'Locais', value: totalLocais.value, icon: 'mdi-map-marker-radius-outline', color: 'success' },
  { title: 'Utilizadores', value: totalUtilizadores.value, icon: 'mdi-account-group-outline', color: 'orange' },
  { title: 'Mensagens', value: totalMensagens.value, icon: 'mdi-message-text-outline', color: 'indigo' },
  { title: 'Infraestruturas', value: infraCount.value, icon: 'mdi-server-network', color: 'blue' },

])

async function carregarEstatisticas() {
  try {
    const infraList = await api.listarInfraestruturas(-8.8383, 13.2344, 10)
    infraCount.value = infraList.length

    const promisesInfo = infraList.map(async (infra) => {
      const infoXml = await api.obterInfoInfraestrutura(infra.id)
      const parser = new DOMParser()
      const xmlDoc = parser.parseFromString(infoXml, 'text/xml')
      const totalAnuncios = parseInt(xmlDoc.getElementsByTagName('totalAnuncios')[0]?.textContent || '0')
      const locais = await api.listarLocaisDaInfra(infra.id)
      
      return {
        nome: infra.nome,
        totalAnuncios: totalAnuncios,
        numLocais: locais.length
      }
    })

    const dadosInfra = await Promise.all(promisesInfo)
    
    totalMensagens.value = dadosInfra.reduce((acc, i) => acc + i.totalAnuncios, 0)
    locaisPorInfra.value = dadosInfra.map(i => ({ nome: i.nome, count: i.numLocais }))
    anunciosPorInfra.value = dadosInfra.map(i => ({ nome: i.nome, count: i.totalAnuncios }))
    totalLocais.value = locaisPorInfra.value.reduce((acc, i) => acc + i.count, 0)

    const users = await api.listarUtilizadores()
    totalUtilizadores.value = users.length

    renderizarGraficos()
  } catch (err) {
    console.error("Erro ao carregar estatísticas:", err)
  }
}

function renderizarGraficos() {
  const chartOptions = {
    responsive: true,
    maintainAspectRatio: false,
    plugins: {
      legend: { display: false }
    },
    scales: {
      y: { beginAtZero: true, grid: { display: false } },
      x: { grid: { display: false } }
    }
  }

  // Gráfico de Barras
  if (barChart) barChart.destroy()
  barChart = new Chart(barChartCanvas.value.getContext('2d'), {
    type: 'bar',
    data: {
      labels: locaisPorInfra.value.map(i => i.nome),
      datasets: [{
        label: 'Locais',
        data: locaisPorInfra.value.map(i => i.count),
        backgroundColor: '#00E5FF',
        borderRadius: 8,
      }]
    },
    options: chartOptions
  })

  // Gráfico Doughnut (Substitui o Pie por ser mais moderno)
  if (pieChart) pieChart.destroy()
  pieChart = new Chart(pieChartCanvas.value.getContext('2d'), {
    type: 'doughnut',
    data: {
      labels: anunciosPorInfra.value.map(i => i.nome),
      datasets: [{
        data: anunciosPorInfra.value.map(i => i.count),
        backgroundColor: ['#00E5FF', '#0D47A1', '#00838F', '#4DD0E1'],
        borderWidth: 0,
        hoverOffset: 10
      }]
    },
    options: {
      responsive: true,
      maintainAspectRatio: false,
      cutout: '70%',
      plugins: {
        legend: { position: 'bottom', labels: { usePointStyle: true, padding: 20 } }
      }
    }
  })
}



onMounted(() => {
  carregarEstatisticas()
})
</script>

<style scoped>
.card-hover {
  transition: transform 0.3s ease, box-shadow 0.3s ease;
}
.card-hover:hover {
  transform: translateY(-5px);
  box-shadow: 0 10px 25px rgba(0,0,0,0.05) !important;
}

.chart-container {
  position: relative;
  height: 300px;
  width: 100%;
}

.chart-container-pie {
  position: relative;
  height: 280px;
  width: 100%;
}

.tracking-wider {
  letter-spacing: 1px !important;
}

.gap-3 {
  gap: 12px;
}

/* Animação suave */
.fade-in {
  animation: fadeIn 0.6s ease-out;
}
@keyframes fadeIn {
  from { opacity: 0; transform: translateY(10px); }
  to { opacity: 1; transform: translateY(0); }
}
</style>