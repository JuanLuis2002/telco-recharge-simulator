<script setup>
import { useFrmBusquedaCliente } from './FrmBusquedaCliente.js'

const {
  searchType,
  searchValue,
  inputHint,
  loading,
  alertType,
  alertMessage,
  customer,
  searchTypes,
  lines,
  onSearchTypeChange,
  onSearchValueInput,
  buscar,
} = useFrmBusquedaCliente()
</script>

<template>
  <v-card class="pa-4 pa-md-6" color="surface">
    <div class="mb-6">
      <div class="text-h5 font-weight-bold">Busqueda de cliente</div>
      <div class="text-body-2 text-medium-emphasis mt-1">
        Consulta por id, documento o numero de linea.
      </div>
    </div>

    <v-row dense align="center">
      <v-col cols="12" md="4">
        <v-select
          :model-value="searchType"
          :items="searchTypes"
          label="Tipo de busqueda"
          hide-details
          @update:model-value="onSearchTypeChange"
        />
      </v-col>
      <v-col cols="12" md="5">
        <v-text-field
          :model-value="searchValue"
          label="Valor"
          hide-details
          @keyup.enter="buscar"
          @update:model-value="onSearchValueInput"
        />
      </v-col>
      <v-col cols="12" md="3" class="d-flex align-center justify-center">
        <v-btn color="primary" block size="large" :loading="loading" @click="buscar">
          Buscar
        </v-btn>
      </v-col>
    </v-row>
    <div class="text-caption text-medium-emphasis mt-2">
      {{ inputHint }}
    </div>

    <v-alert
      v-if="alertMessage"
      :type="alertType"
      class="mt-5"
      variant="tonal"
      density="comfortable"
    >
      {{ alertMessage }}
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
