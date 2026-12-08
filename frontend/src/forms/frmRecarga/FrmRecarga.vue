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
  <v-card class="pa-6" color="surface">
    <div class="mb-6">
      <div class="text-h5 font-weight-bold">Recarga</div>
      <div class="text-body-2 text-medium-emphasis mt-1">
        Acredita saldo USD o paquete de datos (MB / GB).
      </div>
    </div>

    <v-row dense>
      <v-col cols="12" md="4">
        <v-text-field v-model="msisdn" label="MSISDN" hide-details />
      </v-col>
      <v-col cols="12" md="4">
        <v-select v-model="rechargeType" :items="rechargeTypes" label="Tipo de recarga" hide-details />
      </v-col>
      <v-col cols="12" md="4">
        <v-text-field
          v-model.number="amountInput"
          type="number"
          min="0.01"
          step="0.01"
          label="Monto / cantidad"
          hide-details
        />
      </v-col>
    </v-row>

    <v-btn color="primary" size="large" class="mt-6" :loading="loading" @click="recargar">
      Aplicar recarga
    </v-btn>

    <v-alert v-if="error" type="error" class="mt-5" variant="tonal" density="comfortable">
      {{ error }}
    </v-alert>

    <v-alert v-if="result" type="success" class="mt-5" variant="tonal" density="comfortable">
      Recarga {{ result.rechargeType }} aplicada.
      Saldo USD: {{ result.balanceUsd }} |
      Datos MB: {{ result.dataMb }}
    </v-alert>
  </v-card>
</template>
