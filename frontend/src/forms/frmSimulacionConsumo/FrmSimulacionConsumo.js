import { ref } from 'vue'
import { simulateUsage } from '@/api/telcoApi'

export function useFrmSimulacionConsumo() {
  const msisdn = ref('50370001111')
  const transactionType = ref('CALL_MIN')
  const quantity = ref(1)
  const loading = ref(false)
  const alertType = ref('warning')
  const alertMessage = ref('')
  const result = ref(null)

  const transactionTypes = [
    { title: 'Llamada (minutos)', value: 'CALL_MIN' },
    { title: 'SMS', value: 'SMS' },
    { title: 'Navegacion (MB)', value: 'NAVIGATION_MB' },
  ]

  async function simular() {
    alertMessage.value = ''
    result.value = null

    if (!msisdn.value?.trim() || !quantity.value || Number(quantity.value) <= 0) {
      alertType.value = 'warning'
      alertMessage.value = 'Completa MSISDN y una cantidad positiva.'
      return
    }

    loading.value = true
    try {
      result.value = await simulateUsage(msisdn.value.trim(), transactionType.value, quantity.value)
    } catch (err) {
      if (err.status === 404 || err.status === 400) {
        alertType.value = 'warning'
        alertMessage.value =
          err.status === 404
            ? `No se encontro la linea ${msisdn.value.trim()}`
            : err.message || 'Datos de simulacion no validos.'
      } else {
        alertType.value = 'error'
        alertMessage.value = err.message || 'No se pudo simular el consumo.'
      }
    } finally {
      loading.value = false
    }
  }

  return {
    msisdn,
    transactionType,
    quantity,
    loading,
    alertType,
    alertMessage,
    result,
    transactionTypes,
    simular,
  }
}
