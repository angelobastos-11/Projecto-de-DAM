<template>
  <v-container fluid class="pa-0 fade-in">
  
      <v-row class="mb-2">
      <v-col cols="12" class="d-flex align-center justify-space-between">
        <div>
          <h1 class="text-h4 font-weight-bold text-secondary mb-1">Estatísticas</h1>
          <p class="text-subtitle-1 text-medium-emphasis">Painel de monitoramento em tempo real das actividades da rede AnunciosLoc</p>
        </div>
      </v-col>
    </v-row>
      
      <v-row class="mb-4">
        <v-col cols="12" sm="6">
          <v-card class="elevation-1 rounded-xl border-0 card-hover pa-2">
            <div class="d-flex align-center pa-4">
              <v-avatar color="info" variant="tonal" size="56" class="rounded-lg mr-4">
                <v-icon icon="mdi-bullhorn-outline" size="28"></v-icon>
              </v-avatar>
              <div>
                <div class="text-h4 font-weight-black text-secondary">{{ totalAnuncios }}</div>
                <div class="text-caption text-uppercase font-weight-bold text-medium-emphasis tracking-wider">
                  Total de Anúncios
                </div>
              </div>
            </div>
          </v-card>
        </v-col>

        <v-col cols="12" sm="6">
          <v-card class="elevation-1 rounded-xl border-0 card-hover pa-2">
            <div class="d-flex align-center pa-4">
              <v-avatar color="warning" variant="tonal" size="56" class="rounded-lg mr-4">
                <v-icon icon="mdi-truck-delivery-outline" size="28"></v-icon>
              </v-avatar>
              <div>
                <div class="text-h4 font-weight-black text-secondary">{{ totalEntregas }}</div>
                <div class="text-caption text-uppercase font-weight-bold text-medium-emphasis tracking-wider">
                  Total de Entregas
                </div>
              </div>
            </div>
          </v-card>
        </v-col>
      </v-row>

      <v-row>
        <v-col cols="12" md="6">
          <v-card class="elevation-1 rounded-xl border-0 h-100">
            <v-card-title class="px-6 py-4 font-weight-bold text-secondary d-flex align-center">
              <v-icon icon="mdi-trophy-outline" class="mr-2" color="warning"></v-icon>
              Top 5 Utilizadores (Saldo)
            </v-card-title>
            <v-divider class="opacity-40"></v-divider>
            <v-card-text class="pa-6">
              <div class="chart-wrapper">
                <canvas ref="topUsersChartCanvas"></canvas>
              </div>
            </v-card-text>
          </v-card>
        </v-col>

        <v-col cols="12" md="6">
          <v-card class="elevation-1 rounded-xl border-0 h-100">
            <v-card-title class="px-6 py-4 font-weight-bold text-secondary d-flex align-center">
              <v-icon icon="mdi-hubspot" class="mr-2" color="primary"></v-icon>
              Conexões por Infraestrutura
            </v-card-title>
            <v-divider class="opacity-40"></v-divider>
            <v-card-text class="pa-6 d-flex align-center justify-center">
              <div class="chart-wrapper-polar">
                <canvas ref="conexoesChartCanvas"></canvas>
              </div>
            </v-card-text>
          </v-card>
        </v-col>
      </v-row>

      <v-row class="mt-4">
        <v-col cols="12">
          <v-card class="elevation-1 rounded-xl border-0">
            <v-card-title class="px-6 py-4 font-weight-bold text-secondary d-flex align-center">
              <v-icon icon="mdi-chart-gantt" class="mr-2" color="success"></v-icon>
              Fluxo de Anúncios e Entregas por Infraestrutura
            </v-card-title>
            <v-divider class="opacity-40"></v-divider>
            <v-card-text class="pa-6">
              <div class="chart-wrapper-large">
                <canvas ref="anunciosEntregasChartCanvas"></canvas>
              </div>
            </v-card-text>
          </v-card>
        </v-col>
      </v-row>

   
  </v-container>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import api from '@/services/AnunciosLocService'
import { Chart, registerables } from 'chart.js'
Chart.register(...registerables)

const totalAnuncios = ref(0)
const totalEntregas = ref(0)
const topUsersChartCanvas = ref(null)
const conexoesChartCanvas = ref(null)
const anunciosEntregasChartCanvas = ref(null)

let topUsersChart = null
let conexoesChart = null
let anunciosEntregasChart = null

// Paleta de cores moderna reutilizável
const modernColors = ['#6366f1', '#3b82f6', '#10b981', '#f59e0b', '#ef4444', '#8b5cf6', '#ec4899']

async function carregarEstatisticas() {
  try {
    // 1. Top 5 Utilizadores
    const users = await api.listarUtilizadores()
    const topUsers = users.sort((a,b) => b.saldo - a.saldo).slice(0,5)
    
    if (topUsersChart) topUsersChart.destroy()
    topUsersChart = new Chart(topUsersChartCanvas.value.getContext('2d'), {
      type: 'bar',
      data: {
        labels: topUsers.map(u => u.email.split('@')[0]), // Corta o email para não poluir o gráfico
        datasets: [{
          label: 'Saldo (pontos)',
          data: topUsers.map(u => u.saldo),
          backgroundColor: '#3b82f6',
          borderRadius: 6,
          borderSkipped: false
        }]
      },
      options: {
        responsive: true,
        maintainAspectRatio: false,
        plugins: { legend: { display: false } },
        scales: { x: { grid: { display: false } }, y: { grid: { color: '#f3f4f6' } } }
      }
    })

    // 2. Conexões Atuais (Formatado como PolarArea - Mais moderno para métricas de rede)
    const infraList = await api.listarInfraestruturas(-8.8383, 13.2344, 10)
    
    if (conexoesChart) conexoesChart.destroy()
    conexoesChart = new Chart(conexoesChartCanvas.value.getContext('2d'), {
      type: 'polarArea',
      data: {
        labels: infraList.map(i => i.nome),
        datasets: [{
          data: infraList.map(i => i.conexoesAtuais || 0),
          backgroundColor: modernColors.map(color => color + 'cc'), // Opacidade de 80%
          borderWidth: 2,
          borderColor: '#ffffff'
        }]
      },
      options: {
        responsive: true,
        maintainAspectRatio: false,
        scales: { r: { grid: { color: '#f3f4f6' }, ticks: { display: false } } },
        plugins: { legend: { position: 'bottom', labels: { usePointStyle: true, padding: 15 } } }
      }
    })

    // 3. Gráfico de Barras Agrupado (Anúncios vs Entregas)
    const anunciosData = infraList.map(i => i.totalAnuncios || 0)
    const entregasData = infraList.map(i => i.totalEntregas || 0)
    
    if (anunciosEntregasChart) anunciosEntregasChart.destroy()
    anunciosEntregasChart = new Chart(anunciosEntregasChartCanvas.value.getContext('2d'), {
      type: 'bar',
      data: {
        labels: infraList.map(i => i.nome),
        datasets: [
          { label: 'Anúncios', data: anunciosData, backgroundColor: '#f59e0b', borderRadius: 6 },
          { label: 'Entregas', data: entregasData, backgroundColor: '#10b981', borderRadius: 6 }
        ]
      },
      options: { 
        responsive: true, 
        maintainAspectRatio: false,
        scales: { x: { grid: { display: false } }, y: { grid: { color: '#f3f4f6' } } },
        plugins: { legend: { position: 'top', labels: { usePointStyle: true } } }
      }
    })
  } catch (err) {
    console.error(err)
  }
}

onMounted(async () => {
  try {
    await carregarEstatisticas()
    const infraList = await api.listarInfraestruturas(-8.8383, 13.2344, 3)
    let anuncios = 0, entregas = 0
    for (const infra of infraList) {
      anuncios += infra.totalAnuncios || 0
      entregas += infra.totalEntregas || 0
    }
    totalAnuncios.value = anuncios
    totalEntregas.value = entregas
  } catch (err) {
    console.error(err)
  }
})
</script>

<style scoped>
/* Controlo de Alturas Responsivas via CSS para evitar quebras do Chart.js */
.chart-wrapper {
  position: relative;
  height: 280px;
  width: 100%;
}

.chart-wrapper-polar {
  position: relative;
  height: 280px;
  width: 100%;
  max-width: 320px;
}

.chart-wrapper-large {
  position: relative;
  height: 360px;
  width: 100%;
}

/* Efeito de Elevação Suave */
.card-hover {
  transition: transform 0.2s ease, box-shadow 0.2s ease;
}
.card-hover:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 20px rgba(0, 0, 0, 0.04) !important;
}

.tracking-wider {
  letter-spacing: 0.8px !important;
}
</style>