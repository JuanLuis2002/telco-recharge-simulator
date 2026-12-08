<script setup>
import { useFrmRecarga } from './FrmRecarga.js'

const {
  msisdn,
  rechargeType,
  amountInput,
  loading,
  alertType,
  alertMessage,
  result,
  rechargeTypes,
  recargar,
} = useFrmRecarga()
</script>

<template>
  <v-card class="pa-4 pa-md-6" color="surface">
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

    <v-alert
      v-if="alertMessage"
      :type="alertType"
      class="mt-5"
      variant="tonal"
      density="comfortable"
    >
      {{ alertMessage }}
    </v-alert>

    <v-alert v-if="result" type="success" class="mt-5" variant="tonal" density="comfortable">
      Recarga {{ result.rechargeType }} aplicada.
      Saldo USD: {{ result.balanceUsd }} |
      Datos MB: {{ result.dataMb }}
    </v-alert>
  </v-card>
</template>
