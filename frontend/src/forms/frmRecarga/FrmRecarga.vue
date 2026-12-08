<script setup>
import { ref } from 'vue'
import { rechargeLine } from '@/api/telcoApi'

const msisdn = ref('50370001111')
const rechargeType = ref('BALANCE_USD')
const amountInput = ref(5)
const loading = ref(false)
const error = ref('')
const result = ref(null)

const rechargeTypes = [
  { title: 'Saldo USD', value: 'BALANCE_USD' },
  { title: 'Datos MB', value: 'DATA_MB' },
  { title: 'Datos GB', value: 'DATA_GB' },
]

async function recargar() {
  error.value = ''
  result.value = null

  if (!msisdn.value?.trim() || !amountInput.value || Number(amountInput.value) <= 0) {
    error.value = 'Completa MSISDN y un monto positivo.'
    return
  }

  loading.value = true
  try {
    result.value = await rechargeLine(msisdn.value.trim(), rechargeType.value, amountInput.value)
  } catch (err) {
    error.value = err.message || 'No se pudo aplicar la recarga.'
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <v-card class="pa-4" rounded="lg" elevation="2">
    <v-card-title class="text-h5 font-weight-bold px-0">
      Recarga
    </v-card-title>
    <v-card-subtitle class="px-0 mb-4">
      Acredita saldo USD o paquete de datos (MB / GB).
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
          v-model="rechargeType"
          :items="rechargeTypes"
          label="Tipo de recarga"
          variant="outlined"
          density="comfortable"
        />
      </v-col>
      <v-col cols="12" md="4">
        <v-text-field
          v-model.number="amountInput"
          type="number"
          min="0.01"
          step="0.01"
          label="Monto / cantidad"
          variant="outlined"
          density="comfortable"
        />
      </v-col>
    </v-row>

    <v-btn color="primary" size="large" class="mt-2" :loading="loading" @click="recargar">
      Aplicar recarga
    </v-btn>

    <v-alert v-if="error" type="error" class="mt-4" variant="tonal">
      {{ error }}
    </v-alert>

    <v-alert v-if="result" type="success" class="mt-4" variant="tonal">
      Recarga {{ result.rechargeType }} aplicada.
      Saldo USD: {{ result.balanceUsd }} |
      Datos MB: {{ result.dataMb }}
    </v-alert>
  </v-card>
</template>
