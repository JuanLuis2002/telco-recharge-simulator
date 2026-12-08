<script setup>
import { computed, ref } from 'vue'
import { getCustomerByDocument, getCustomerById, getCustomerByMsisdn } from '@/api/telcoApi'

const searchType = ref('msisdn')
const searchValue = ref('50370001111')
const loading = ref(false)
const error = ref('')
const customer = ref(null)

const searchTypes = [
  { title: 'MSISDN (linea)', value: 'msisdn' },
  { title: 'Documento', value: 'document' },
  { title: 'ID cliente', value: 'id' },
]

const lines = computed(() => customer.value?.lines || [])

async function buscar() {
  error.value = ''
  customer.value = null
  const value = searchValue.value?.trim()
  if (!value) {
    error.value = 'Ingresa un valor para buscar.'
    return
  }

  loading.value = true
  try {
    if (searchType.value === 'id') {
      customer.value = await getCustomerById(value)
    } else if (searchType.value === 'document') {
      customer.value = await getCustomerByDocument(value)
    } else {
      customer.value = await getCustomerByMsisdn(value)
    }
  } catch (err) {
    error.value = err.message || 'No se pudo buscar el cliente.'
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <v-card class="pa-6" color="surface">
    <div class="mb-6">
      <div class="text-h5 font-weight-bold">Busqueda de cliente</div>
      <div class="text-body-2 text-medium-emphasis mt-1">
        Consulta por id, documento o numero de linea.
      </div>
    </div>

    <v-row dense>
      <v-col cols="12" md="4">
        <v-select v-model="searchType" :items="searchTypes" label="Tipo de busqueda" hide-details />
      </v-col>
      <v-col cols="12" md="5">
        <v-text-field
          v-model="searchValue"
          label="Valor"
          hide-details
          @keyup.enter="buscar"
        />
      </v-col>
      <v-col cols="12" md="3" class="d-flex align-center">
        <v-btn color="primary" block size="large" :loading="loading" @click="buscar">
          Buscar
        </v-btn>
      </v-col>
    </v-row>

    <v-alert v-if="error" type="error" class="mt-5" variant="tonal" density="comfortable">
      {{ error }}
    </v-alert>

    <template v-if="customer">
      <v-divider class="my-6" />

      <div class="d-flex flex-wrap align-center ga-2 mb-4">
        <div class="text-h6 font-weight-medium mr-2">{{ customer.fullName }}</div>
        <v-chip size="small" color="primary" variant="outlined">ID {{ customer.id }}</v-chip>
        <v-chip size="small" variant="outlined">Doc {{ customer.documentNumber }}</v-chip>
        <v-chip
          size="small"
          :color="customer.status === 'ACTIVE' ? 'success' : 'error'"
          variant="outlined"
        >
          {{ customer.status }}
        </v-chip>
      </div>

      <v-table class="rounded-lg" density="comfortable">
        <thead>
          <tr>
            <th>MSISDN</th>
            <th>Estado linea</th>
            <th>Saldo USD</th>
            <th>Datos MB</th>
            <th>Principal</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="line in lines" :key="line.id">
            <td>{{ line.msisdn }}</td>
            <td>
              <v-chip
                size="x-small"
                :color="line.lineStatus === 'ACTIVE' ? 'success' : 'warning'"
                variant="outlined"
              >
                {{ line.lineStatus }}
              </v-chip>
            </td>
            <td>{{ line.balance?.balanceUsd ?? 'Sin saldo' }}</td>
            <td>{{ line.balance?.dataMb ?? '-' }}</td>
            <td>{{ line.primary ? 'Si' : 'No' }}</td>
          </tr>
        </tbody>
      </v-table>
    </template>
  </v-card>
</template>
