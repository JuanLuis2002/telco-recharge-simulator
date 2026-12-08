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
  <v-card class="pa-6" color="surface">
    <div class="mb-6">
      <div class="text-h5 font-weight-bold">Simulacion de consumo</div>
      <div class="text-body-2 text-medium-emphasis mt-1">
        Simula minutos, SMS o navegacion y muestra el saldo resultante.
      </div>
    </div>

    <v-row dense>
      <v-col cols="12" md="4">
        <v-text-field v-model="msisdn" label="MSISDN" hide-details />
      </v-col>
      <v-col cols="12" md="4">
        <v-select
          v-model="transactionType"
          :items="transactionTypes"
          label="Tipo de consumo"
          hide-details
        />
      </v-col>
      <v-col cols="12" md="4">
        <v-text-field
          v-model.number="quantity"
          type="number"
          min="1"
          step="1"
          label="Cantidad"
          hide-details
        />
      </v-col>
    </v-row>

    <v-btn color="primary" size="large" class="mt-6" :loading="loading" @click="simular">
      Simular
    </v-btn>

    <v-alert v-if="error" type="error" class="mt-5" variant="tonal" density="comfortable">
      {{ error }}
    </v-alert>

    <v-alert
      v-if="result"
      :type="result.status === 'COMPLETED' ? 'success' : 'warning'"
      class="mt-5"
      variant="tonal"
      density="comfortable"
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
