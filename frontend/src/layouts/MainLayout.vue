<script setup>
import { computed, ref, watch } from 'vue'
import { useRoute } from 'vue-router'
import { useDisplay } from 'vuetify'

const route = useRoute()
const { mdAndUp } = useDisplay()
const drawer = ref(false)

const items = [
  { title: 'Busqueda de cliente', to: '/', icon: 'mdi-account-search' },
  { title: 'Recarga', to: '/recarga', icon: 'mdi-cash-plus' },
  { title: 'Simulacion de consumo', to: '/simulacion', icon: 'mdi-cellphone-wireless' },
]

const currentTitle = computed(() => {
  return items.find((item) => item.to === route.path)?.title || 'Telco Recharge'
})

watch(
  mdAndUp,
  (isDesktop) => {
    drawer.value = isDesktop
  },
  { immediate: true },
)

watch(
  () => route.path,
  () => {
    if (!mdAndUp.value) {
      drawer.value = false
    }
  },
)
</script>

<template>
  <v-app>
    <v-navigation-drawer
      v-model="drawer"
      color="secondary"
      width="280"
      :permanent="mdAndUp"
      :temporary="!mdAndUp"
    >
      <div class="pa-5">
        <div class="d-flex align-center ga-3">
          <v-avatar color="primary" size="36" rounded="lg">
            <v-icon icon="mdi-sim" color="white" />
          </v-avatar>
          <div>
            <div class="text-subtitle-1 font-weight-bold">Telco Recharge</div>
            <div class="text-caption text-medium-emphasis">Simulador prepago</div>
          </div>
        </div>
      </div>

      <v-divider class="mb-2" />

      <v-list nav density="comfortable" class="px-2">
        <v-list-subheader class="text-uppercase text-medium-emphasis">
          Aplicacion
        </v-list-subheader>
        <v-list-item
          v-for="item in items"
          :key="item.to"
          :to="item.to"
          :active="route.path === item.to"
          :prepend-icon="item.icon"
          :title="item.title"
          rounded="lg"
          color="primary"
          class="mb-1"
        />
      </v-list>
    </v-navigation-drawer>

    <v-app-bar color="primary" flat height="56">
      <v-app-bar-nav-icon v-if="!mdAndUp" @click="drawer = !drawer" />
      <v-app-bar-title class="font-weight-medium text-truncate">
        {{ currentTitle }}
      </v-app-bar-title>
    </v-app-bar>

    <v-main>
      <v-container class="py-4 py-md-8 px-3 px-md-6" fluid>
        <router-view />
      </v-container>
    </v-main>
  </v-app>
</template>
