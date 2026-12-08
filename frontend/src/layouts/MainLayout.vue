<script setup>
import { computed, ref } from 'vue'
import { useRoute } from 'vue-router'

const route = useRoute()
const drawer = ref(true)

const items = [
  { title: 'Busqueda de cliente', to: '/', icon: 'mdi-account-search' },
  { title: 'Recarga', to: '/recarga', icon: 'mdi-cash-plus' },
  { title: 'Simulacion de consumo', to: '/simulacion', icon: 'mdi-cellphone-wireless' },
]

const currentTitle = computed(() => {
  return items.find((item) => item.to === route.path)?.title || 'Telco Recharge'
})
</script>

<template>
  <v-app>
    <v-navigation-drawer v-model="drawer" color="secondary" theme="dark" width="280">
      <div class="pa-4">
        <div class="text-h6 font-weight-bold">Telco Recharge</div>
        <div class="text-caption">Simulador prepago</div>
      </div>
      <v-divider />
      <v-list nav>
        <v-list-item
          v-for="item in items"
          :key="item.to"
          :to="item.to"
          :prepend-icon="item.icon"
          :title="item.title"
          rounded="lg"
          class="mx-2"
        />
      </v-list>
    </v-navigation-drawer>

    <v-app-bar color="primary" elevation="1">
      <v-app-bar-nav-icon @click="drawer = !drawer" />
      <v-app-bar-title>{{ currentTitle }}</v-app-bar-title>
    </v-app-bar>

    <v-main class="bg-background">
      <v-container class="py-6" fluid>
        <router-view />
      </v-container>
    </v-main>
  </v-app>
</template>
