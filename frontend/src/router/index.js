import { createRouter, createWebHistory } from 'vue-router'
import FrmBusquedaCliente from '@/forms/frmBusquedaCliente/FrmBusquedaCliente.vue'
import FrmRecarga from '@/forms/frmRecarga/FrmRecarga.vue'
import FrmSimulacionConsumo from '@/forms/frmSimulacionConsumo/FrmSimulacionConsumo.vue'
import MainLayout from '@/layouts/MainLayout.vue'

const router = createRouter({
  history: createWebHistory(),
  routes: [
    {
      path: '/',
      component: MainLayout,
      children: [
        { path: '', name: 'busqueda', component: FrmBusquedaCliente },
        { path: 'recarga', name: 'recarga', component: FrmRecarga },
        { path: 'simulacion', name: 'simulacion', component: FrmSimulacionConsumo },
      ],
    },
  ],
})

export default router
