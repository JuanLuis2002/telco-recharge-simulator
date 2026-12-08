<script setup>
import { ref } from 'vue'
import { simulateUsage } from '@/api/telcoApi'

const msisdn = ref('50370001111')
const transactionType = ref('CALL_MIN')
const quantity = ref(1)
const loading = ref(false)
const error = ref('')
const result = ref(null)

const transactionTypes = [
  { title: 'Llamada (minutos)', value: 'CALL_MIN' },
  { title: 'SMS', value: 'SMS' },
  { title: 'Navegacion (MB)', value: 'NAVIGATION_MB' },
]

async function simular() {
  error.value = ''
  result.value = null

  if (!msisdn.value?.trim() || !quantity.value || Number(quantity.value) <= 0) {
    error.value = 'Completa MSISDN y una cantidad positiva.'
    return
  }

  loading.value = true
  try {
    result.value = await simulateUsage(msisdn.value.trim(), transactionType.value, quantity.value)
  } catch (err) {
    error.value = err.message || 'No se pudo simular el consumo.'
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <v-card class="pa-4" rounded="lg" elevation="2">
    <v-card-title class="text-h5 font-weight-bold px-0">
      Simulacion de consumo
    </v-card-title>
    <v-card-subtitle class="px-0 mb-4">
      Simula minutos, SMS o navegacion y muestra el saldo resultante.
    </v-card-subtitle>

    <v-row dense>
      <v-col cols="12" md="4">
        <v-text-field
          v-model="msisdn"
          label="MSISDN"
          variant="outlined"
          density="comfortable"
        />
      </v-col>
      <v-col cols="12" md="4">
        <v-select
          v-model="transactionType"
          :items="transactionTypes"
          label="Tipo de consumo"
          variant="outlined"
          density="comfortable"
        />
      </v-col>
      <v-col cols="12" md="4">
        <v-text-field
          v-model.number="quantity"
          type="number"
          min="1"
          step="1"
          label="Cantidad"
          variant="outlined"
          density="comfortable"
        />
      </v-col>
    </v-row>

    <v-btn color="primary" size="large" class="mt-2" :loading="loading" @click="simular">
      Simular
    </v-btn>

    <v-alert v-if="error" type="error" class="mt-4" variant="tonal">
      {{ error }}
    </v-alert>

    <v-alert
      v-if="result"
      :type="result.status === 'COMPLETED' ? 'success' : 'warning'"
      class="mt-4"
      variant="tonal"
    >
      Estado: {{ result.status }}
      <template v-if="result.failureReason"> ({{ result.failureReason }})</template>
      <div class="mt-2">
        Cobrado USD: {{ result.chargedUsd }} |
        Datos consumidos MB: {{ result.dataMbConsumed }}
      </div>
      <div>
        Saldo USD: {{ result.balanceUsd }} |
        Datos MB restantes: {{ result.dataMb }}
      </div>
    </v-alert>
  </v-card>
</template>
