import { ref } from 'vue'
import { rechargeLine } from '@/api/telcoApi'

export function useFrmRecarga() {
  const msisdn = ref('50370001111')
  const rechargeType = ref('BALANCE_USD')
  const amountInput = ref(5)
  const loading = ref(false)
  const alertType = ref('warning')
  const alertMessage = ref('')
  const result = ref(null)

  const rechargeTypes = [
    { title: 'Saldo USD', value: 'BALANCE_USD' },
    { title: 'Datos MB', value: 'DATA_MB' },
    { title: 'Datos GB', value: 'DATA_GB' },
  ]

  async function recargar() {
    alertMessage.value = ''
    result.value = null

    if (!msisdn.value?.trim() || !amountInput.value || Number(amountInput.value) <= 0) {
      alertType.value = 'warning'
      alertMessage.value = 'Completa MSISDN y un monto positivo.'
      return
    }

    loading.value = true
    try {
      result.value = await rechargeLine(msisdn.value.trim(), rechargeType.value, amountInput.value)
    } catch (err) {
      if (err.status === 404 || err.status === 400) {
        alertType.value = 'warning'
        alertMessage.value =
          err.status === 404
            ? `No se encontro la linea ${msisdn.value.trim()}`
            : err.message || 'Datos de recarga no validos.'
      } else {
        alertType.value = 'error'
        alertMessage.value = err.message || 'No se pudo aplicar la recarga.'
      }
    } finally {
      loading.value = false
    }
  }

  return {
    msisdn,
    rechargeType,
    amountInput,
    loading,
    alertType,
    alertMessage,
    result,
    rechargeTypes,
    recargar,
  }
}
